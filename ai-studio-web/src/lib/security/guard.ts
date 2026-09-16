/**
 * X Studio — Security & Authorization Guard (Phase 13.1)
 *
 * Backend & Service level permission enforcement. Deny-by-default architecture.
 */

import {
  Role,
  Permission,
  UserIdentity,
  getRolePermissions,
  isValidRole,
} from './rbac';

export interface AuthorizationResult {
  allowed: boolean;
  reason?: string;
  code?: 'UNAUTHENTICATED' | 'UNAUTHORIZED' | 'INVALID_ROLE' | 'ESCALATION_DENIED';
}

/**
 * Pure check if user has permission. Returns boolean.
 * Deny by default: if user is missing, invalid role, or lacks permission -> false.
 */
export function hasPermission(
  user: UserIdentity | null | undefined,
  permission: Permission,
): boolean {
  if (!user || !user.role || !isValidRole(user.role)) {
    return false;
  }

  const permissions = getRolePermissions(user.role);
  return permissions.includes(permission);
}

/**
 * Enforces permission with detailed diagnostic result.
 * Deny by default.
 */
export function enforcePermission(
  user: UserIdentity | null | undefined,
  permission: Permission,
): AuthorizationResult {
  if (!user) {
    return {
      allowed: false,
      code: 'UNAUTHENTICATED',
      reason: 'Authentication token or user identity missing.',
    };
  }

  if (!isValidRole(user.role)) {
    return {
      allowed: false,
      code: 'INVALID_ROLE',
      reason: `User role "${user.role}" is invalid or untrusted.`,
    };
  }

  const permissions = getRolePermissions(user.role);
  if (!permissions.includes(permission)) {
    return {
      allowed: false,
      code: 'UNAUTHORIZED',
      reason: `Role "${user.role}" lacks the required permission "${permission}".`,
    };
  }

  return { allowed: true };
}

/**
 * Protection against privilege escalation.
 * An actor cannot assign a role higher than or equal to their own unless they are SUPER_ADMIN or ADMIN.
 * EDITOR or VIEWER or MANAGER cannot perform role changes.
 */
export function validateRoleChange(
  actor: UserIdentity | null | undefined,
  targetNewRole: Role,
): AuthorizationResult {
  const permCheck = enforcePermission(actor, 'users.manage');
  if (!permCheck.allowed) return permCheck;

  if (!actor) return { allowed: false, code: 'UNAUTHENTICATED' };

  if (!isValidRole(targetNewRole)) {
    return {
      allowed: false,
      code: 'INVALID_ROLE',
      reason: `Target role "${targetNewRole}" is invalid.`,
    };
  }

  // Only SUPER_ADMIN can assign SUPER_ADMIN
  if (targetNewRole === 'SUPER_ADMIN' && actor.role !== 'SUPER_ADMIN') {
    return {
      allowed: false,
      code: 'ESCALATION_DENIED',
      reason: 'Only SUPER_ADMIN can grant SUPER_ADMIN privileges.',
    };
  }

  // ADMIN can assign MANAGER, EDITOR, VIEWER, ADMIN
  if (actor.role === 'ADMIN' && targetNewRole === 'SUPER_ADMIN') {
    return {
      allowed: false,
      code: 'ESCALATION_DENIED',
      reason: 'ADMIN cannot escalate privileges to SUPER_ADMIN.',
    };
  }

  return { allowed: true };
}
