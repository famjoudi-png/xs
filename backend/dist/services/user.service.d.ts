/**
 * User & RBAC Service
 * Synchronizes Firebase Auth users with Firestore profile, manages roles and permissions.
 */
import { BaseRepository } from './base.repository.js';
import { type UserProfile } from '../models/schemas.js';
import { type Permission, type UserRole } from '../utils/constants.js';
export declare class UserService extends BaseRepository<UserProfile> {
    constructor();
    /**
     * Sync user from verified Firebase ID token.
     * If new user, creates document. If first user in system, assigns 'admin'.
     */
    syncFromToken(decoded: {
        uid: string;
        email?: string;
        name?: string;
        picture?: string;
    }, ipAddress?: string): Promise<UserProfile>;
    /**
     * Get permissions array for a given user profile
     */
    getPermissions(role: UserRole): Permission[];
    /**
     * Update a user's role (admin only)
     */
    setUserRole(adminUser: {
        uid: string;
        email?: string;
    }, targetUid: string, newRole: UserRole, ipAddress?: string): Promise<UserProfile>;
}
export declare const userService: UserService;
//# sourceMappingURL=user.service.d.ts.map