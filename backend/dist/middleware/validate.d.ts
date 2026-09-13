/**
 * Zod Validation Middleware
 * Validates request body, query, or params against a Zod schema.
 */
import type { Request, Response, NextFunction } from 'express';
import { ZodSchema } from 'zod';
type ValidationTarget = 'body' | 'query' | 'params';
/**
 * Validate request data against a Zod schema.
 *
 * Usage:
 *   router.post('/leads', validate(leadSchema, 'body'), createLead);
 *   router.get('/search', validate(searchQuerySchema, 'query'), searchHandler);
 */
export declare function validate(schema: ZodSchema, target?: ValidationTarget): (req: Request, _res: Response, next: NextFunction) => void;
export {};
//# sourceMappingURL=validate.d.ts.map