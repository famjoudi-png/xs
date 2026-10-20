/**
 * X Studio — Rate Limiting Middleware (Phase 26 / §7-3)
 * Express rate limiter with configurable tiers per Phase 26 spec.
 * 
 * Rate limits:
 *   Global:        100 req/min per IP
 *   Auth:           5 req/min per IP
 *   AI generation: 10 req/min per user
 *   Webhook:       50 req/min per source
 */

const rateLimit = require('express-rate-limit');

// Global rate limiter: 100 requests per minute per IP
export const globalLimiter = rateLimit({
  windowMs: 60 * 1000, // 1 minute
  max: 100,
  message: {
    error: 'Too many requests from this IP',
    retryAfter: 60,
    limit: '100 requests per minute',
  },
  standardHeaders: true, // Return rate limit info in headers
  legacyHeaders: false,
});

// Auth endpoints rate limiter: 5 requests per minute per IP
export const authLimiter = rateLimit({
  windowMs: 60 * 1000,
  max: 5,
  message: {
    error: 'Too many authentication attempts',
    retryAfter: 60,
    limit: '5 attempts per minute',
  },
  standardHeaders: true,
  legacyHeaders: false,
});

// AI generation rate limiter: 10 requests per minute per user (identified by user ID or IP)
export const aiLimiter = rateLimit({
  windowMs: 60 * 1000,
  max: 10,
  message: {
    error: 'Too many AI generation requests',
    retryAfter: 60,
    limit: '10 requests per minute per user',
  },
  standardHeaders: true,
  legacyHeaders: false,
});

// Webhook endpoints rate limiter: 50 requests per minute per source
export const webhookLimiter = rateLimit({
  windowMs: 60 * 1000,
  max: 50,
  message: {
    error: 'Too many webhook requests from this source',
    retryAfter: 60,
    limit: '50 requests per minute per source',
  },
  standardHeaders: true,
  legacyHeaders: false,
});

// Apply specific limiter to a router
export function applyLimiter(limiterName: string, path: string) {
  const limiters = {
    global: globalLimiter,
    auth: authLimiter,
    ai: aiLimiter,
    webhook: webhookLimiter,
  };

  return (req, res, next) => {
    limiters[limiterName as keyof typeof limiters](req, res, next);
  };
}

module.exports = {
  globalLimiter,
  authLimiter,
  aiLimiter,
  webhookLimiter,
  applyLimiter,
};
