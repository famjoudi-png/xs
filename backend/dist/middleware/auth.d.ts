/**
 * Authentication & RBAC Middleware
 * Verifies Firebase ID tokens, resolves user profile from Firestore,
 * and enforces Role / Permission constraints.
 */
import type { Request, Response, NextFunction } from 'express';
import type { Permission, UserRole } from '../utils/constants.js';
export interface AuthenticatedUser {
    uid: string;
    email?: string;
    displayName?: string;
    photoURL?: string;
    role: UserRole;
    permissions: Permission[];
}
declare global {
    namespace Express {
        interface Request {
            user?: AuthenticatedUser;
        }
    }
}
/**
 * Require authentication — verifies Firebase ID token and resolves user profile
 */
export declare function requireAuth(req: Request, _res: Response, next: NextFunction): Promise<void>;
/**
 * Require specific role(s)
 */
export declare function requireRole(...roles: UserRole[]): (req: Request, _res: Response, next: NextFunction) => void;
/**
 * Require specific granular permission(s)
 */
export declare function requirePermission(...permissions: Permission[]): (req: Request, _res: Response, next: NextFunction) => void;
/**
 * Optional authentication
 */
export declare function optionalAuth(req: Request, _res: Response, next: NextFunction): Promise<void>;
//# sourceMappingURL=auth.d.ts.map