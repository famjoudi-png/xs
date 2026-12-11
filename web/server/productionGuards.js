/**
 * Production-only security guards. Development and tests remain frictionless,
 * but a production process must never boot with the repository's default JWT
 * secret (or a short/empty replacement).
 */
const DEFAULT_JWT_SECRET = 'xstudio-super-secret-jwt-key-change-in-production';

function validateProductionSecurity(env = process.env) {
  if ((env.NODE_ENV || 'development') !== 'production') {
    return { ok: true, skipped: true };
  }

  const problems = [];
  const secret = env.JWT_SECRET || '';
  if (!secret) problems.push('JWT_SECRET is not set');
  else if (secret === DEFAULT_JWT_SECRET) problems.push('JWT_SECRET is the repository default');
  else if (secret.length < 32) problems.push('JWT_SECRET must be at least 32 characters');

  if (problems.length > 0) {
    throw new Error(`Production security check failed: ${problems.join('; ')}`);
  }
  return { ok: true, skipped: false };
}

module.exports = { validateProductionSecurity, DEFAULT_JWT_SECRET };
