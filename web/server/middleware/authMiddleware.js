/**
 * X Studio Universal — Authentication & RBAC Middleware
 * JWT verification + role-based access control (RBAC)
 */

const jwt = require('jsonwebtoken');
const config = require('../config');

// Role hierarchy — permissions per role
const ROLES = {
  SuperAdmin: ['*'],
  Admin: ['projects:write', 'leads:write', 'cms:write', 'erp:write', 'agents:run', 'knowledge:read', 'audit:read'],
  PM: ['projects:write', 'leads:write', 'agents:run', 'knowledge:read', 'erp:read'],
  Creative: ['projects:read', 'agents:run', 'knowledge:read'],
  Client: ['projects:read', 'knowledge:read'],
  Partner: ['projects:read'],
  Viewer: ['projects:read', 'knowledge:read']
};

function issueToken(user, opts = {}) {
  const payload = {
    sub: user.id || user.username,
    username: user.username,
    role: user.role || 'Viewer',
    displayName: user.displayName || user.username
  };
  return jwt.sign(payload, config.security.jwtSecret, {
    expiresIn: opts.refresh ? config.security.jwtRefreshExpiresIn : config.security.jwtExpiresIn
  });
}

function verifyToken(token) {
  try {
    return { valid: true, decoded: jwt.verify(token, config.security.jwtSecret) };
  } catch (err) {
    return { valid: false, error: err.name === 'TokenExpiredError' ? 'توکن منقضی شده است.' : 'توکن نامعتبر است.' };
  }
}

/** Extract Bearer token from request */
function extractToken(req) {
  const header = req.headers.authorization || '';
  if (header.startsWith('Bearer ')) return header.slice(7);
  return req.headers['x-auth-token'] || req.query.token || null;
}

/** Middleware: require a valid JWT (unless route is public) */
function requireAuth(req, res, next) {
  const token = extractToken(req);
  if (!token) {
    return res.status(401).json({ error: 'احراز هویت لازم است. توکن Bearer ارسال کنید.' });
  }
  const { valid, decoded, error } = verifyToken(token);
  if (!valid) return res.status(401).json({ error });

  req.user = decoded;
  next();
}

/** Middleware factory: require one of the given roles (or a specific permission) */
function requireRole(...allowedRolesOrPerms) {
  return (req, res, next) => {
    if (!req.user) return res.status(401).json({ error: 'احراز هویت لازم است.' });

    const role = req.user.role || 'Viewer';
    const rolePerms = ROLES[role] || [];

    const hasAccess = allowedRolesOrPerms.some(need => {
      if (ROLES[need]) return need === role; // role name
      return rolePerms.includes('*') || rolePerms.includes(need); // permission key
    });

    if (!hasAccess) {
      return res.status(403).json({ error: `دسترسی کافی ندارید. نقش فعلی: ${role}` });
    }
    next();
  };
}

/** Optional auth — attach user if token present, never block */
function optionalAuth(req, res, next) {
  const token = extractToken(req);
  if (token) {
    const { decoded } = verifyToken(token);
    if (decoded) req.user = decoded;
  }
  next();
}

module.exports = { ROLES, issueToken, verifyToken, extractToken, requireAuth, requireRole, optionalAuth };
