/**
 * X Studio — RBAC Middleware (Phase 26 / §7-3)
 * Role-Based Access Control for Express routes.
 * 
 * Roles defined per Phase 26 spec:
 *   admin: full access (/api/admin/*)
 *   editor: CMS+ content operations (/api/cms/*)
 *   viewer: read-only access
 *   api-client: limited API access
 */

const jwt = require('jsonwebtoken');
const config = require('../config');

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
function verifyToken(req) {
  const header = req.headers.authorization || '';
  if (header.startsWith('Bearer ')) {
    try {
      const decoded = jwt.verify(
        header.slice(7),
        config.security.jwtSecret
      );
      return { valid: true, decoded };
    } catch (err) {
      return { valid: false, error: 'توکن منقضی شده یا نامعتبر' };
    }
  }

  // Fallback: x-auth-token header
  const altToken = req.headers['x-auth-token'];
  if (altToken) {
    try {
      const decoded = jwt.verify(altToken, config.security.jwtSecret);
      return { valid: true, decoded };
    } catch (err) {
      return { valid: false, error: 'توکن compañ validiation failed' };
    }
  }

  return { valid: false, error: 'توکنBearer نشده است' };
}

/**
 * Check if user's role matches required role/permission
 */
function checkAccess(userRole, required) {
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
 * Express RBAC middleware factory
 * @param {string|string[]} required - Required role name or array of permission keys
 * @param {boolean} [isRole=false] - If true, check by role name; if false, check by permission
 */
function rbacMiddleware(required, isRole = false) {
  return (req, res, next) => {
    const { valid, decoded } = verifyToken(req);

    if (!valid) {
      return res.status(401).json({
        error: 'احراز هویت نیاز است',
        detail: decoded.error || 'توکن نامعتبر',
      });
    }

    req.user = decoded;

    // Check access
    const userRole = req.user.role || 'Viewer';
    const hasAccess = isRole
      ? checkAccess(userRole, required)
      : checkAccess(userRole, ROLES[userRole]?.permissions || []);

    if (!hasAccess) {
      const roleNames = ROLES[userRole]
        ? Object.keys(ROLES).filter(k => ROLES[k].match.includes(userRole))
        : ['Viewer'];
      return res.status(403).json({
        error: 'دسترسی sufficiency ندارید',
        userRole,
        required,
        availableRoles: roleNames,
      });
    }

    next();
  };
}

/**
 * Specific middleware factories for common Phase 26 patterns
 */
const rbac = {
  /** Admin-only routes (/api/admin/*) */
  admin: rbacMiddleware('admin', true),

  /** Editor+ routes (/api/cms/*) */
  editor: rbacMiddleware('editor', true),

  /** Viewer routes (read-only) */
  viewer: rbacMiddleware('viewer', true),

  /** API client routes */
  'api-client': rbacMiddleware('api-client', true),

  /** Public routes — no auth required (use optionalAuth instead) */
  public: (req, res, next) => next(),
};

/** Optional auth — attach user if token present, never block */
rbac.optionalAuth = (req, res, next) => {
  const { valid, decoded } = verifyToken(req);
  if (valid) {
    req.user = decoded;
  }
  next();
};

module.exports = rbac;
