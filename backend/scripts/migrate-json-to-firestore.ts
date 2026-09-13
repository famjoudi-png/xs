/**
 * Migration Script: Store.json -> Firestore
 * Migrates all legacy JSON collections into Firestore with batching
 * Run with: npm run db:migrate
 */

import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { initFirebaseAdmin, getAdminDb } from '../src/config/firebase.js';
import { logger } from '../src/config/logger.js';
import { Collections } from '../src/utils/constants.js';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const STORE_PATH = path.resolve(__dirname, '../../web/data/store.json');

async function migrate() {
  logger.info('📦 Starting JSON to Firestore migration...');

  if (!fs.existsSync(STORE_PATH)) {
    throw new Error(`store.json not found at ${STORE_PATH}`);
  }

  const raw = fs.readFileSync(STORE_PATH, 'utf-8');
  const store = JSON.parse(raw);

  initFirebaseAdmin();
  const db = getAdminDb();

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

  // Handle settings singleton object
  if (store.settings && typeof store.settings === 'object') {
    logger.info('⏳ Migrating settings document...');
    await db.collection(Collections.SETTINGS).doc('general').set({
      ...store.settings,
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
