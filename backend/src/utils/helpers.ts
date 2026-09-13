/**
 * Code Generators — Unique project/lead codes
 * Pattern: XST-{TYPE}-{TIMESTAMP_BASE36}{RANDOM}
 */

/**
 * Generate a unique code like XST-LEAD-001, XST-PRJ-042
 */
export function generateCode(prefix: string, counter?: number): string {
  if (counter !== undefined) {
    return `XST-${prefix}-${String(counter).padStart(3, '0')}`;
  }
  // Timestamp-based unique code
  const ts = Date.now().toString(36).toUpperCase().slice(-4);
  const rand = Math.random().toString(36).toUpperCase().slice(2, 5);
  return `XST-${prefix}-${ts}${rand}`;
}

/**
 * Generate a URL-safe slug from a string
 */
export function slugify(text: string): string {
  return text
    .toLowerCase()
    .trim()
    .replace(/[\s_]+/g, '-')
    .replace(/[^\w\u0600-\u06FF-]+/g, '') // Keep Persian chars
    .replace(/--+/g, '-')
    .replace(/^-+|-+$/g, '');
}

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

export function paginationDefaults(query: Record<string, unknown>): PaginationParams {
  const page = Math.max(1, Number(query.page) || 1);
  const limit = Math.min(100, Math.max(1, Number(query.limit) || 20));
  return { page, limit };
}
