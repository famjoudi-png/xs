/**
 * Zod Validation Middleware
 * Validates request body, query, or params against a Zod schema.
 */

import type { Request, Response, NextFunction } from 'express';
import { ZodSchema, ZodError } from 'zod';

type ValidationTarget = 'body' | 'query' | 'params';

/**
 * Validate request data against a Zod schema.
 * 
 * Usage:
 *   router.post('/leads', validate(leadSchema, 'body'), createLead);
 *   router.get('/search', validate(searchQuerySchema, 'query'), searchHandler);
 */
export function validate(schema: ZodSchema, target: ValidationTarget = 'body') {
  return (req: Request, _res: Response, next: NextFunction): void => {
    try {
      const parsed = schema.parse(req[target]);
      // Replace raw input with parsed & validated data
      (req as unknown as Record<string, unknown>)[target] = parsed;
      next();
    } catch (err) {
      if (err instanceof ZodError) {
        next(err); // Will be caught by errorHandler
      } else {
        next(err);
      }
    }
  };
}
