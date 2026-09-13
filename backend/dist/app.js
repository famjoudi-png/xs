import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import { env } from './config/env.js';
import { logger } from './config/logger.js';
import { errorHandler, Errors } from './middleware/errorHandler.js';
import { apiRouter } from './routes/index.js';
export function createApp() {
    const app = express();
    // Security & standard middlewares
    app.use(helmet({
        contentSecurityPolicy: env.NODE_ENV === 'production' ? undefined : false,
    }));
    const allowedOrigins = env.CORS_ORIGINS.split(',').map((origin) => origin.trim());
    app.use(cors({
        origin: (origin, callback) => {
            // Allow requests with no origin (e.g., mobile apps, curl, server-to-server)
            if (!origin || allowedOrigins.includes('*') || allowedOrigins.includes(origin)) {
                return callback(null, true);
            }
            return callback(new Error(`CORS blocked for origin: ${origin}`));
        },
        credentials: true,
    }));
    app.use(express.json({ limit: '10mb' }));
    app.use(express.urlencoded({ extended: true, limit: '10mb' }));
    // Request logging middleware
    app.use((req, _res, next) => {
        logger.debug(`${req.method} ${req.originalUrl}`, {
            ip: req.ip,
            userAgent: req.headers['user-agent'],
        });
        next();
    });
    // Base API routes mounting
    app.use('/api', apiRouter);
    // 404 Handler for undefined routes
    app.use((req, _res, next) => {
        next(Errors.notFound('مسیر درخواستی', `${req.method} ${req.originalUrl}`));
    });
    // Global Error Handler
    app.use(errorHandler);
    return app;
}
//# sourceMappingURL=app.js.map