/**
 * Global Error Handler Middleware
 * Catches all unhandled errors and returns clean JSON responses.
 * Persian-friendly messages for known error types.
 */

import type { Request, Response, NextFunction } from 'express';
import { ZodError } from 'zod';
import { logger } from '../config/logger.js';

export interface ApiError extends Error {
  statusCode?: number;
  code?: string;
  details?: unknown;
}

export function createApiError(
  message: string,
  statusCode: number = 500,
  code?: string,
  details?: unknown
): ApiError {
  const error = new Error(message) as ApiError;
  error.statusCode = statusCode;
  error.code = code;
  error.details = details;
  return error;
}

// Common error factories
export const Errors = {
  notFound: (entity: string, id?: string) =>
    createApiError(
      id ? `${entity} با شناسه «${id}» یافت نشد.` : `${entity} یافت نشد.`,
      404,
      'NOT_FOUND'
    ),
  unauthorized: (message = 'احراز هویت الزامی است.') =>
    createApiError(message, 401, 'UNAUTHORIZED'),
  forbidden: (message = 'دسترسی مجاز نیست.') =>
    createApiError(message, 403, 'FORBIDDEN'),
  badRequest: (message: string, details?: unknown) =>
    createApiError(message, 400, 'BAD_REQUEST', details),
  conflict: (message: string) =>
    createApiError(message, 409, 'CONFLICT'),
  tooManyRequests: (message = 'تعداد درخواست‌ها بیش از حد مجاز. لطفاً کمی صبر کنید.') =>
    createApiError(message, 429, 'TOO_MANY_REQUESTS'),
  internal: (message = 'خطای داخلی سرور رخ داد.') =>
    createApiError(message, 500, 'INTERNAL_ERROR'),
};

export function errorHandler(
  err: ApiError | ZodError | Error,
  _req: Request,
  res: Response,
  _next: NextFunction
): void {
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
  const statusCode = (err as ApiError).statusCode || 500;
  const code = (err as ApiError).code || 'INTERNAL_ERROR';
  const details = (err as ApiError).details;

  if (statusCode >= 500) {
    logger.error(`[${code}] ${err.message}`, { stack: err.stack });
  } else {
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
