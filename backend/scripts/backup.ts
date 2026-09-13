/**
 * Backup Script: Exports Firestore collections back to JSON snapshot
 * Run with: npm run db:backup
 */

import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { initFirebaseAdmin, getAdminDb } from '../src/config/firebase.js';
import { logger } from '../src/config/logger.js';
import { Collections } from '../src/utils/constants.js';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

async function backup() {
  logger.info('🔄 Starting Firestore backup to JSON...');

  initFirebaseAdmin();
  const db = getAdminDb();

  const backupData: Record<string, unknown> = {};

  for (const [key, colName] of Object.entries(Collections)) {
    try {
      const snapshot = await db.collection(colName).get();
      backupData[colName] = snapshot.docs.map((doc) => ({
        id: doc.id,
        ...doc.data(),
      }));
      logger.info(`   ✓ Exported ${snapshot.size} docs from ${colName}`);
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : String(err);
      logger.warn(`Could not export ${colName}: ${message}`);
    }
  }

  const backupDir = path.resolve(__dirname, '../backups');
  if (!fs.existsSync(backupDir)) {
    fs.mkdirSync(backupDir, { recursive: true });
  }

  const timestamp = new Date().toISOString().replace(/[:.]/g, '-');
  const backupFilePath = path.join(backupDir, `backup-${timestamp}.json`);

  fs.writeFileSync(backupFilePath, JSON.stringify(backupData, null, 2), 'utf-8');
  logger.info(`💾 Backup saved successfully to: ${backupFilePath}`);
}

backup().catch((err) => {
  logger.error('Backup failed:', err);
  process.exit(1);
});
