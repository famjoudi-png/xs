import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

/**
 * Cache policy middleware (Next.js 16 `proxy.ts`).
 * Ensures HTML and API responses are always fresh so a production
 * rebuild (new BUILD_ID) can never be shadowed by a stale browser
 * cache pointing to deleted chunks. Immutable build assets under
 * /_next/static keep their long-lived cache headers.
 */
export function proxy(request: NextRequest) {
  const res = NextResponse.next();
  const p = request.nextUrl.pathname;
  if (!p.startsWith('/_next')) {
    res.headers.set('Cache-Control', 'no-store, must-revalidate');
  }
  return res;
}

export const config = {
  matcher: ['/((?!_next/static|_next/image|favicon.ico).*)'],
};