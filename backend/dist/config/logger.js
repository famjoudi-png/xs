/**
 * Winston Structured Logger
 * JSON format برای production، pretty print برای development
 * هر log شامل timestamp + level + message + context
 */
import winston from 'winston';
import { env } from './env.js';
const { combine, timestamp, json, colorize, printf, errors } = winston.format;
// Pretty format for development
const devFormat = combine(colorize({ all: true }), timestamp({ format: 'HH:mm:ss' }), errors({ stack: true }), printf(({ timestamp, level, message, stack, ...meta }) => {
    const metaStr = Object.keys(meta).length ? ` ${JSON.stringify(meta)}` : '';
    const stackStr = stack ? `\n${stack}` : '';
    return `${timestamp} [${level}] ${message}${metaStr}${stackStr}`;
}));
// JSON format for production (structured logging)
const prodFormat = combine(timestamp({ format: 'ISO' }), errors({ stack: true }), json());
export const logger = winston.createLogger({
    level: env.LOG_LEVEL,
    format: env.NODE_ENV === 'production' ? prodFormat : devFormat,
    defaultMeta: { service: 'xstudio-backend' },
    transports: [
        new winston.transports.Console(),
    ],
    // Don't exit on uncaught exceptions — let the error handler do it
    exitOnError: false,
});
// Stream for Morgan HTTP logging
export const morganStream = {
    write: (message) => {
        logger.http(message.trim());
    },
};
//# sourceMappingURL=logger.js.map