/**
 * Authentication & RBAC Middleware
 * Verifies Firebase ID tokens, resolves user profile from Firestore,
 * and enforces Role / Permission constraints.
 */

import type { Request, Response, NextFunction } from 'express';
import { getAdminAuth } from '../config/firebase.js';
import { logger } from '../config/logger.js';
import { Errors } from './errorHandler.js';
import { userService } from '../services/user.service.js';
import type { Permission, UserRole } from '../utils/constants.js';

export interface AuthenticatedUser {
  uid: string;
  email?: string;
  displayName?: string;
  photoURL?: string;
  role: UserRole;
  permissions: Permission[];
}

// Extend Express Request type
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
export async function requireAuth(req: Request, _res: Response, next: NextFunction): Promise<void> {
  const authHeader = req.headers.authorization;

  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    next(Errors.unauthorized('توکن احراز هویت ارسال نشده. هدر Authorization: Bearer <token> الزامی است.'));
    return;
  }

  const token = authHeader.split('Bearer ')[1];

  try {
    const decodedToken = await getAdminAuth().verifyIdToken(token);

    // Sync or fetch user profile from Firestore
    const profile = await userService.syncFromToken(
      {
        uid: decodedToken.uid,
        email: decodedToken.email,
        name: decodedToken.name,
        picture: decodedToken.picture,
      },
      req.ip
    );

    req.user = {
      uid: profile.id,
      email: profile.email,
      displayName: profile.displayName,
      photoURL: profile.photoURL,
      role: profile.role,
      permissions: userService.getPermissions(profile.role),
    };

    next();
  } catch (error: unknown) {
    const message = error instanceof Error ? error.message : String(error);
    logger.warn('Token verification failed:', { error: message });
    next(Errors.unauthorized('توکن نامعتبر یا منقضی‌شده است.'));
  }
}

/**
 * Require specific role(s)
 */
export function requireRole(...roles: UserRole[]) {
  return (req: Request, _res: Response, next: NextFunction): void => {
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
export function requirePermission(...permissions: Permission[]) {
  return (req: Request, _res: Response, next: NextFunction): void => {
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
export async function optionalAuth(req: Request, _res: Response, next: NextFunction): Promise<void> {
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
  } catch {
    // Auth is optional — proceed without user
    next();
  }
}
