/**
 * Authentication & RBAC Middleware
 * Verifies Firebase ID tokens, resolves user profile from Firestore,
 * and enforces Role / Permission constraints.
 */
import { getAdminAuth } from '../config/firebase.js';
import { logger } from '../config/logger.js';
import { Errors } from './errorHandler.js';
import { userService } from '../services/user.service.js';
/**
 * Require authentication — verifies Firebase ID token and resolves user profile
 */
export async function requireAuth(req, _res, next) {
    const authHeader = req.headers.authorization;
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
        next(Errors.unauthorized('توکن احراز هویت ارسال نشده. هدر Authorization: Bearer <token> الزامی است.'));
        return;
    }
    const token = authHeader.split('Bearer ')[1];
    try {
        const decodedToken = await getAdminAuth().verifyIdToken(token);
        // Sync or fetch user profile from Firestore
        const profile = await userService.syncFromToken({
            uid: decodedToken.uid,
            email: decodedToken.email,
            name: decodedToken.name,
            picture: decodedToken.picture,
        }, req.ip);
        req.user = {
            uid: profile.id,
            email: profile.email,
            displayName: profile.displayName,
            photoURL: profile.photoURL,
            role: profile.role,
            permissions: userService.getPermissions(profile.role),
        };
        next();
    }
    catch (error) {
        const message = error instanceof Error ? error.message : String(error);
        logger.warn('Token verification failed:', { error: message });
        next(Errors.unauthorized('توکن نامعتبر یا منقضی‌شده است.'));
    }
}
/**
 * Require specific role(s)
 */
export function requireRole(...roles) {
    return (req, _res, next) => {
        if (!req.user) {
            next(Errors.unauthorized());
            return;
        }
        if (!roles.includes(req.user.role)) {
            next(Errors.forbidden(`نقش «${req.user.role}» دسترسی به این عملیات ندارد. نقش‌های مجاز: ${roles.join(', ')}`));
            return;
        }
        next();
    };
}
/**
 * Require specific granular permission(s)
 */
export function requirePermission(...permissions) {
    return (req, _res, next) => {
        if (!req.user) {
            next(Errors.unauthorized());
            return;
        }
        const hasAll = permissions.every((p) => req.user?.permissions.includes(p));
        if (!hasAll) {
            next(Errors.forbidden(`دسترسی لازم برای این عملیات وجود ندارد. مجوزهای مورد نیاز: ${permissions.join(', ')}`));
            return;
        }
        next();
    };
}
/**
 * Optional authentication
 */
export async function optionalAuth(req, _res, next) {
    const authHeader = req.headers.authorization;
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
        next();
        return;
    }
    const token = authHeader.split('Bearer ')[1];
    try {
        const decodedToken = await getAdminAuth().verifyIdToken(token);
        const profile = await userService.findById(decodedToken.uid);
        if (profile) {
            req.user = {
                uid: profile.id,
                email: profile.email,
                displayName: profile.displayName,
                photoURL: profile.photoURL,
                role: profile.role,
                permissions: userService.getPermissions(profile.role),
            };
        }
        next();
    }
    catch {
        // Auth is optional — proceed without user
        next();
    }
}
//# sourceMappingURL=auth.js.map