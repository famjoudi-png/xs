/**
 * Code Generators — Unique project/lead codes
 * Pattern: XST-{TYPE}-{TIMESTAMP_BASE36}{RANDOM}
 */
/**
 * Generate a unique code like XST-LEAD-001, XST-PRJ-042
 */
export declare function generateCode(prefix: string, counter?: number): string;
/**
 * Generate a URL-safe slug from a string
 */
export declare function slugify(text: string): string;
/**
 * Paginate Firestore results
 */
export interface PaginationParams {
    page: number;
    limit: number;
}
export interface PaginatedResult<T> {
    data: T[];
    pagination: {
        page: number;
        limit: number;
        total: number;
        totalPages: number;
        hasNext: boolean;
        hasPrev: boolean;
    };
}
export declare function paginationDefaults(query: Record<string, unknown>): PaginationParams;
//# sourceMappingURL=helpers.d.ts.map