import { createApp } from './app.js';
import { env } from './config/env.js';
import { logger } from './config/logger.js';
import { initFirebaseAdmin } from './config/firebase.js';
async function bootstrap() {
    logger.info('🚀 Starting XStudio Backend Service...');
    // Initialize Firebase Admin SDK
    try {
        initFirebaseAdmin();
    }
    catch (err) {
        const message = err instanceof Error ? err.message : String(err);
        logger.warn(`Firebase Admin initialization warning: ${message}`);
    }
    const app = createApp();
    const port = env.PORT;
    const server = app.listen(port, () => {
        logger.info(`✅ XStudio Backend listening on port ${port} [env: ${env.NODE_ENV}]`);
        logger.info(`🔗 Healthcheck available at: http://localhost:${port}/api/health`);
    });
    // Graceful shutdown
    const shutdown = (signal) => {
        logger.info(`Received ${signal}. Shutting down gracefully...`);
        server.close(() => {
            logger.info('Server closed. Process terminated.');
            process.exit(0);
        });
        // Force exit after 10s if dangling connections remain
        setTimeout(() => {
            logger.error('Forced shutdown due to timeout.');
            process.exit(1);
        }, 10000).unref();
    };
    process.on('SIGTERM', () => shutdown('SIGTERM'));
    process.on('SIGINT', () => shutdown('SIGINT'));
}
bootstrap().catch((err) => {
    logger.error('Fatal error during backend startup:', err);
    process.exit(1);
});
//# sourceMappingURL=server.js.map