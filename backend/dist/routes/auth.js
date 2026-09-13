/**
 * Auth & User Routes
 * Endpoints for token verification, user profile, role management, and audit logs.
 */
import { Router } from 'express';
import { requireAuth, requireRole } from '../middleware/auth.js';
import { validate } from '../middleware/validate.js';
import { userUpdateRoleSchema } from '../models/schemas.js';
import { userService } from '../services/user.service.js';
import { auditService } from '../services/audit.service.js';
import { paginationDefaults } from '../utils/helpers.js';
import { Errors } from '../middleware/errorHandler.js';
export const authRouter = Router();
/**
 * POST /api/auth/verify
 * Public endpoint to verify Firebase ID token and return user profile
 */
authRouter.post('/auth/verify', async (req, res, next) => {
    try {
        const authHeader = req.headers.authorization;
        if (!authHeader || !authHeader.startsWith('Bearer ')) {
            throw Errors.unauthorized('توکن ارسال نشده است.');
        }
        // requireAuth handles verification and attaches req.user
        // But for verify endpoint we can call requireAuth directly or decode here
        await new Promise((resolve, reject) => {
            requireAuth(req, res, (err) => {
                if (err)
                    reject(err);
                else
                    resolve();
            });
        });
        res.status(200).json({
            success: true,
            user: req.user,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/auth/me
 * Current authenticated user profile
 */
authRouter.get('/auth/me', requireAuth, (req, res) => {
    res.status(200).json({
        success: true,
        user: req.user,
    });
});
/**
 * GET /api/auth/users
 * List all users (admin or manager only)
 */
authRouter.get('/auth/users', requireAuth, requireRole('admin', 'manager'), async (req, res, next) => {
    try {
        const { page, limit } = paginationDefaults(req.query);
        const result = await userService.findMany({
            page,
            limit,
            orderBy: { field: 'createdAt', direction: 'desc' },
        });
        res.status(200).json({
            success: true,
            ...result,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PUT /api/auth/role
 * Update user role (admin only)
 */
authRouter.put('/auth/role', requireAuth, requireRole('admin'), validate(userUpdateRoleSchema, 'body'), async (req, res, next) => {
    try {
        const { targetUid, role } = req.body;
        const adminUser = req.user;
        const updated = await userService.setUserRole({ uid: adminUser.uid, email: adminUser.email }, targetUid, role, req.ip);
        res.status(200).json({
            success: true,
            message: `نقش کاربر به «${role}» تغییر یافت.`,
            user: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/auth/audit-logs
 * Query platform audit logs (admin or manager only)
 */
authRouter.get('/auth/audit-logs', requireAuth, requireRole('admin', 'manager'), async (req, res, next) => {
    try {
        const { page, limit } = paginationDefaults(req.query);
        const entity = req.query.entity ? String(req.query.entity) : undefined;
        const filters = entity ? [{ field: 'entity', op: '==', value: entity }] : undefined;
        const result = await auditService.findMany({
            filters,
            orderBy: { field: 'timestamp', direction: 'desc' },
            page,
            limit,
        });
        res.status(200).json({
            success: true,
            ...result,
        });
    }
    catch (err) {
        next(err);
    }
});
//# sourceMappingURL=auth.js.map