/**
 * Global Error Handler Middleware
 * Catches all unhandled errors and returns clean JSON responses.
 * Persian-friendly messages for known error types.
 */
import { ZodError } from 'zod';
import { logger } from '../config/logger.js';
export function createApiError(message, statusCode = 500, code, details) {
    const error = new Error(message);
    error.statusCode = statusCode;
    error.code = code;
    error.details = details;
    return error;
}
// Common error factories
export const Errors = {
    notFound: (entity, id) => createApiError(id ? `${entity} با شناسه «${id}» یافت نشد.` : `${entity} یافت نشد.`, 404, 'NOT_FOUND'),
    unauthorized: (message = 'احراز هویت الزامی است.') => createApiError(message, 401, 'UNAUTHORIZED'),
    forbidden: (message = 'دسترسی مجاز نیست.') => createApiError(message, 403, 'FORBIDDEN'),
    badRequest: (message, details) => createApiError(message, 400, 'BAD_REQUEST', details),
    conflict: (message) => createApiError(message, 409, 'CONFLICT'),
    tooManyRequests: (message = 'تعداد درخواست‌ها بیش از حد مجاز. لطفاً کمی صبر کنید.') => createApiError(message, 429, 'TOO_MANY_REQUESTS'),
    internal: (message = 'خطای داخلی سرور رخ داد.') => createApiError(message, 500, 'INTERNAL_ERROR'),
};
export function errorHandler(err, _req, res, _next) {
    // Zod validation errors
    if (err instanceof ZodError) {
        const details = err.issues.map((issue) => ({
            field: issue.path.join('.'),
            message: issue.message,
        }));
        logger.warn('Validation error:', { details });
        res.status(400).json({
            success: false,
            error: 'داده‌های ورودی نامعتبر است.',
            code: 'VALIDATION_ERROR',
            details,
        });
        return;
    }
    // Known API errors
    const statusCode = err.statusCode || 500;
    const code = err.code || 'INTERNAL_ERROR';
    const details = err.details;
    if (statusCode >= 500) {
        logger.error(`[${code}] ${err.message}`, { stack: err.stack });
    }
    else {
        logger.warn(`[${code}] ${err.message}`);
    }
    res.status(statusCode).json({
        success: false,
        error: err.message || 'خطای ناشناخته رخ داد.',
        code,
        ...(details ? { details } : {}),
        ...(process.env.NODE_ENV === 'development' && err.stack ? { stack: err.stack } : {}),
    });
}
//# sourceMappingURL=errorHandler.js.map