/**
 * Global Error Handler Middleware
 * Catches all unhandled errors and returns clean JSON responses.
 * Persian-friendly messages for known error types.
 */
import type { Request, Response, NextFunction } from 'express';
import { ZodError } from 'zod';
export interface ApiError extends Error {
    statusCode?: number;
    code?: string;
    details?: unknown;
}
export declare function createApiError(message: string, statusCode?: number, code?: string, details?: unknown): ApiError;
export declare const Errors: {
    notFound: (entity: string, id?: string) => ApiError;
    unauthorized: (message?: string) => ApiError;
    forbidden: (message?: string) => ApiError;
    badRequest: (message: string, details?: unknown) => ApiError;
    conflict: (message: string) => ApiError;
    tooManyRequests: (message?: string) => ApiError;
    internal: (message?: string) => ApiError;
};
export declare function errorHandler(err: ApiError | ZodError | Error, _req: Request, res: Response, _next: NextFunction): void;
//# sourceMappingURL=errorHandler.d.ts.map