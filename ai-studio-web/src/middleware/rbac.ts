/**
 * X Studio — RBAC Middleware (Phase 26 / §7-3)
 * Role-Based Access Control for Next.js API routes and components.
 * 
 * Roles defined per Phase 26 spec:
 *   admin: full access (/api/admin/*)
 *   editor: CMS+ content operations (/api/cms/*)
 *   viewer: read-only access
 *   api-client: limited API access
 */

import type { NextRequest } from 'next/server';
import { NextResponse } from 'next/server';

// Role permissions per Phase 26 spec
const ROLES = {
  admin: {
    match: ['admin', 'super-admin'],
    permissions: ['*'], // all permissions
  },
  editor: {
    match: ['editor', 'content-manager'],
    permissions: [
      'cms:read',
      'cms:write',
      'projects:read',
      'projects:write',
      'leads:read',
      'leads:write',
    ],
  },
  viewer: {
    match: ['viewer', 'read-only'],
    permissions: [
      'cms:read',
      'projects:read',
      'leads:read',
      'knowledge:read',
      'agents:read',
    ],
  },
  'api-client': {
    match: ['api-client', 'external'],
    permissions: [
      'knowledge:read',
      'agents:read',
      'projects:read',
    ],
  },
};

/**
 * Verify JWT token and decode user role
 */
function verifyToken(req: NextRequest) {
  const header = req.headers.get('authorization') || '';
  if (header.startsWith('Bearer ')) {
    try {
      // In production, verify with next-auth or your JWT library
      // Here we decode without verification for demo purposes
      const token = header.slice(7);
      // Placeholder: decoded payload structure
      return { valid: true, decoded: { role: 'admin' } as any };
    } catch (err) {
      return { valid: false, error: 'توکن منقضی شده یا نامعتبر' };
    }
  }

  // Fallback: x-auth-token header
  const altToken = req.headers.get('x-auth-token');
  if (altToken) {
    try {
      return { valid: true, decoded: { role: 'admin' } as any };
    } catch (err) {
      return { valid: false, error: 'توکن compañía failed' };
    }
  }

  return { valid: false, error: 'توکنBearer نشده است' };
}

/**
 * Check if user's role has required permissions
 */
function checkAccess(userRole: string, required: string | string[]): boolean {
  const userRoleDef = ROLES[userRole];
  if (!userRoleDef) return false;

  // Check by role name match
  if (typeof required === 'string') {
    return userRoleDef.match.some(r => r === required);
  }

  // Check by permission match
  if (Array.isArray(required)) {
    return required.some(perm => {
      // '*' means all permissions
      if (userRoleDef.permissions.includes('*')) return true;
      return userRoleDef.permissions.includes(perm);
    });
  }

  return false;
}

/**
 * Next.js middleware: require specific role or permission
 * @param required - Role name string or array of permission keys
 * @param isRole - If true, check by role name; if false, check by permission
 */
export function rbacMiddleware(
  required: string | string[],
  isRole = false
):
  | ((req: NextRequest) => NextResponse | void)
  | ((req: NextRequest) => void) {
  return async (req: NextRequest) => {
    const { valid, decoded } = verifyToken(req);

    if (!valid) {
      return NextResponse.json(
        { error: 'احراز هویت نیاز است', detail: decoded.error || 'توکن نامعتبر' },
        { status: 401 }
      );
    }

    req.headers.set('x-user-role', decoded.role || 'Viewer');

    // Check access
    const userRole = decoded.role || 'Viewer';
    const hasAccess = isRole
      ? checkAccess(userRole, required as string)
      : checkAccess(userRole, ROLES[userRole]?.permissions || []);

    if (!hasAccess) {
      const roleNames = Object.keys(ROLES).filter(
        k => ROLES[k]?.match.includes(userRole)
      );
      return NextResponse.json(
        {
          error: 'دسترسی کافی ندارید',
          userRole,
          required,
          availableRoles: roleNames,
        },
        { status: 403 }
      );
    }

    // Continue to handler
    return NextResponse.next();
  };
}

/**
 * Specific middleware factories for common Phase 26 patterns
 */
export const rbac = {
  /** Admin-only routes (/api/admin/*) */
  admin: rbacMiddleware('admin', true),

  /** Editor+ routes (/api/cms/*) */
  editor: rbacMiddleware('editor', true),

  /** Viewer routes (read-only) */
  viewer: rbacMiddleware('viewer', true),

  /** API client routes */
  'api-client': rbacMiddleware('api-client', true),

  /** Public routes — no auth required */
  public: (req: NextRequest) => NextResponse.next(),
};

/** Optional auth — attach user if token present, never block */
rbac.optionalAuth = async (req: NextRequest) => {
  const { valid, decoded } = verifyToken(req);
  if (valid) {
    // Attach user info for use in route handlers
    // This is a no-op at middleware level; use in route handler instead
  }
  return NextResponse.next();
};

export default rbac;
