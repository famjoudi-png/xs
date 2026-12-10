/**
 * Migration Script: Store.json -> Firestore
 * Migrates all legacy JSON collections into Firestore with batching
 * Run with: npm run db:migrate
 *
 * Flags / env (T-041, G1 = Firestore):
 *   --dry-run            Print the per-collection record counts and exit
 *                        WITHOUT initialising Firebase or writing anything.
 *   STORE_JSON_PATH      Override the source file (default: web/data/store.json)
 *                        so the migration can run against a backup copy.
 *
 * Security (P2-1): credential-shaped keys (defaultPasskey, passwordHash,
 * tokens, secrets) are STRIPPED from the migrated settings document — they
 * must never leave the local platform for a cloud collection.
 */

import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { initFirebaseAdmin, getAdminDb } from '../src/config/firebase.js';
import { logger } from '../src/config/logger.js';
import { Collections } from '../src/utils/constants.js';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const STORE_PATH = process.env.STORE_JSON_PATH
  ? path.resolve(process.env.STORE_JSON_PATH)
  : path.resolve(__dirname, '../../web/data/store.json');
const DRY_RUN = process.argv.includes('--dry-run');
const CREDENTIAL_KEY_PATTERN = /passkey|password|secret|token/i;

/** Remove credential-shaped keys (shallow) from a settings-like object. */
function stripCredentials<T extends Record<string, unknown>>(obj: T): Partial<T> {
  const clean: Record<string, unknown> = {};
  for (const [key, value] of Object.entries(obj)) {
    if (CREDENTIAL_KEY_PATTERN.test(key)) continue;
    clean[key] = value;
  }
  return clean as Partial<T>;
}

async function migrate() {
  logger.info(`📦 Starting JSON to Firestore migration... (${DRY_RUN ? 'DRY RUN' : 'LIVE'})`);

  if (!fs.existsSync(STORE_PATH)) {
    throw new Error(`store.json not found at ${STORE_PATH}`);
  }

  const raw = fs.readFileSync(STORE_PATH, 'utf-8');
  const store = JSON.parse(raw);

  // Mapping store.json keys to Firestore collection names
  const migrationMap: Record<string, string> = {
    leads: Collections.LEADS,
    projects: Collections.PROJECTS,
    hubs: Collections.HUBS,
    services: Collections.SERVICES,
    agents: Collections.AGENTS,
    cms_schemas: Collections.CMS_SCHEMAS,
    cms_records: Collections.CMS_RECORDS,
    invoices: Collections.ERP_INVOICES,
    team: Collections.ERP_TEAM,
    vendors: Collections.ERP_VENDORS,
    okrs: Collections.ERP_OKRS,
    documents: Collections.KNOWLEDGE_DOCS,
    audit_logs: Collections.AUDIT_LOGS,
  };

  if (DRY_RUN) {
    let total = 0;
    for (const [storeKey, colName] of Object.entries(migrationMap)) {
      const items = store[storeKey];
      const count = Array.isArray(items) ? items.length : 0;
      total += count;
      logger.info(`   ${storeKey} → ${colName}: ${count} records`);
    }
    if (store.settings && typeof store.settings === 'object') {
      const kept = Object.keys(stripCredentials(store.settings)).length;
      const dropped = Object.keys(store.settings).length - kept;
      total += 1;
      logger.info(`   settings → ${Collections.SETTINGS}/general: 1 document (${kept} keys kept, ${dropped} credential keys stripped)`);
    }
    logger.info(`✅ DRY RUN complete — ${total} records/documents would be migrated. No writes performed.`);
    return;
  }

  initFirebaseAdmin();
  const db = getAdminDb();

  let totalMigrated = 0;

  for (const [storeKey, colName] of Object.entries(migrationMap)) {
    const items = store[storeKey];
    if (!items || !Array.isArray(items) || items.length === 0) {
      logger.info(`⏩ Skipping empty collection: ${storeKey}`);
      continue;
    }

    logger.info(`⏳ Migrating ${items.length} records into ${colName}...`);

    // Firestore batch writes max 500 ops per batch
    const batchSize = 400;
    for (let i = 0; i < items.length; i += batchSize) {
      const chunk = items.slice(i, i + batchSize);
      const batch = db.batch();

      for (const item of chunk) {
        const id = item.id || item.code || db.collection(colName).doc().id;
        const ref = db.collection(colName).doc(String(id));

        const docData = {
          ...item,
          id: String(id),
          _migratedAt: new Date().toISOString(),
          updatedAt: item.updatedAt ? new Date(item.updatedAt) : new Date(),
          createdAt: item.createdAt ? new Date(item.createdAt) : new Date(),
        };

        batch.set(ref, docData, { merge: true });
      }

      await batch.commit();
      totalMigrated += chunk.length;
      logger.info(`   ✓ Committed ${chunk.length} items to ${colName}`);
    }
  }

  // Handle settings singleton object — credentials are stripped (P2-1)
  if (store.settings && typeof store.settings === 'object') {
    logger.info('⏳ Migrating settings document (credentials stripped)...');
    await db.collection(Collections.SETTINGS).doc('general').set({
      ...stripCredentials(store.settings),
      _migratedAt: new Date().toISOString(),
    }, { merge: true });
    totalMigrated += 1;
    logger.info('   ✓ Committed settings/general');
  }

  logger.info(`🎉 Migration completed successfully! Total records migrated: ${totalMigrated}`);
}

migrate().catch((err) => {
  logger.error('❌ Migration failed:', err);
  process.exit(1);
});
