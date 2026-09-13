import { Router } from 'express';
import { getAdminDb } from '../config/firebase.js';
import { env } from '../config/env.js';
export const healthRouter = Router();
healthRouter.get('/health', async (_req, res) => {
    let dbStatus = 'unknown';
    try {
        const db = getAdminDb();
        if (db) {
            dbStatus = 'connected';
        }
    }
    catch {
        dbStatus = 'uninitialized';
    }
    const memoryUsage = process.memoryUsage();
    res.status(200).json({
        success: true,
        status: 'healthy',
        timestamp: new Date().toISOString(),
        uptimeSeconds: Math.floor(process.uptime()),
        environment: env.NODE_ENV,
        version: '1.0.0',
        database: {
            provider: 'firestore',
            status: dbStatus,
        },
        system: {
            nodeVersion: process.version,
            memory: {
                rssMb: Math.round(memoryUsage.rss / 1024 / 1024),
                heapUsedMb: Math.round(memoryUsage.heapUsed / 1024 / 1024),
                heapTotalMb: Math.round(memoryUsage.heapTotal / 1024 / 1024),
            },
        },
    });
});
//# sourceMappingURL=health.js.map