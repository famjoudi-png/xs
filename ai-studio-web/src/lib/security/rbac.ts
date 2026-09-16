/**
 * X Studio — CMS Governance & Security (Phase 13.1)
 *
 * Strongly-typed Role-Based Access Control (RBAC) System.
 */

export type Role = 'SUPER_ADMIN' | 'ADMIN' | 'MANAGER' | 'EDITOR' | 'VIEWER';

export type Permission =
  | 'cms.read'
  | 'cms.write'
  | 'knowledge.read'
  | 'knowledge.write'
  | 'knowledge.delete'
  | 'ai.read'
  | 'ai.configure'
  | 'tools.read'
  | 'tools.configure'
  | 'conversations.read'
  | 'conversations.manage'
  | 'memory.read'
  | 'memory.manage'
  | 'users.read'
  | 'users.manage'
  | 'settings.read'
  | 'settings.write'
  | 'analytics.read'
  | 'security.read'
  | 'audit.read';

export interface UserIdentity {
  id: string;
  name: string;
  role: Role;
  token?: string;
}

/**
 * Default permission mappings by Role.
 */
export const ROLE_PERMISSIONS: Record<Role, Permission[]> = {
  SUPER_ADMIN: [
    'cms.read',
    'cms.write',
    'knowledge.read',
    'knowledge.write',
    'knowledge.delete',
    'ai.read',
    'ai.configure',
    'tools.read',
    'tools.configure',
    'conversations.read',
    'conversations.manage',
    'memory.read',
    'memory.manage',
    'users.read',
    'users.manage',
    'settings.read',
    'settings.write',
    'analytics.read',
    'security.read',
    'audit.read',
  ],
  ADMIN: [
    'cms.read',
    'cms.write',
    'knowledge.read',
    'knowledge.write',
    'knowledge.delete',
    'ai.read',
    'ai.configure',
    'tools.read',
    'tools.configure',
    'conversations.read',
    'conversations.manage',
    'memory.read',
    'memory.manage',
    'users.read',
    'users.manage',
    'settings.read',
    'settings.write',
    'analytics.read',
    'security.read',
    'audit.read',
  ],
  MANAGER: [
    'cms.read',
    'cms.write',
    'knowledge.read',
    'knowledge.write',
    'ai.read',
    'tools.read',
    'conversations.read',
    'conversations.manage',
    'memory.read',
    'users.read',
    'settings.read',
    'analytics.read',
  ],
  EDITOR: [
    'cms.read',
    'cms.write',
    'knowledge.read',
    'knowledge.write',
    'ai.read',
    'tools.read',
    'conversations.read',
    'memory.read',
    'settings.read',
  ],
  VIEWER: [
    'cms.read',
    'knowledge.read',
    'ai.read',
    'tools.read',
    'conversations.read',
    'memory.read',
    'settings.read',
    'analytics.read',
  ],
};

export const VALID_ROLES: Role[] = ['SUPER_ADMIN', 'ADMIN', 'MANAGER', 'EDITOR', 'VIEWER'];

/**
 * Check if a role isValid.
 */
export function isValidRole(role: string): role is Role {
  return VALID_ROLES.includes(role as Role);
}

/**
 * Get permissions for a given role.
 */
export function getRolePermissions(role: Role): Permission[] {
  return ROLE_PERMISSIONS[role] || ROLE_PERMISSIONS.VIEWER;
}
