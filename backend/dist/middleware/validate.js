/**
 * Zod Validation Middleware
 * Validates request body, query, or params against a Zod schema.
 */
import { ZodError } from 'zod';
/**
 * Validate request data against a Zod schema.
 *
 * Usage:
 *   router.post('/leads', validate(leadSchema, 'body'), createLead);
 *   router.get('/search', validate(searchQuerySchema, 'query'), searchHandler);
 */
export function validate(schema, target = 'body') {
    return (req, _res, next) => {
        try {
            const parsed = schema.parse(req[target]);
            // Replace raw input with parsed & validated data
            req[target] = parsed;
            next();
        }
        catch (err) {
            if (err instanceof ZodError) {
                next(err); // Will be caught by errorHandler
            }
            else {
                next(err);
            }
        }
    };
}
//# sourceMappingURL=validate.js.map