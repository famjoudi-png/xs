/**
 * User & RBAC Service
 * Synchronizes Firebase Auth users with Firestore profile, manages roles and permissions.
 */
import { BaseRepository } from './base.repository.js';
import { userProfileSchema } from '../models/schemas.js';
import { Collections, ROLE_PERMISSIONS } from '../utils/constants.js';
import { auditService } from './audit.service.js';
export class UserService extends BaseRepository {
    constructor() {
        super(Collections.USERS, userProfileSchema);
    }
    /**
     * Sync user from verified Firebase ID token.
     * If new user, creates document. If first user in system, assigns 'admin'.
     */
    async syncFromToken(decoded, ipAddress) {
        const existing = await this.findById(decoded.uid);
        if (existing) {
            // Update last login
            const updated = await this.update(decoded.uid, {
                displayName: decoded.name || existing.displayName,
                photoURL: decoded.picture || existing.photoURL,
                lastLoginAt: new Date(),
            });
            await auditService.log({
                userId: decoded.uid,
                userEmail: decoded.email,
                action: 'login',
                entity: 'user',
                entityId: decoded.uid,
                ipAddress,
            });
            return updated;
        }
        // Determine initial role: if no users exist, first user is admin!
        const usersCount = await this.collectionRef.count().get();
        const isFirstUser = usersCount.data().count === 0;
        const initialRole = isFirstUser ? 'admin' : 'viewer';
        const newUser = await this.create({
            id: decoded.uid,
            email: decoded.email || `${decoded.uid}@xstudio.local`,
            displayName: decoded.name || 'کاربر استودیو',
            photoURL: decoded.picture || '',
            role: initialRole,
            isActive: true,
            lastLoginAt: new Date(),
        });
        await auditService.log({
            userId: decoded.uid,
            userEmail: decoded.email,
            action: 'create',
            entity: 'user',
            entityId: decoded.uid,
            changes: { role: initialRole, isFirstUser },
            ipAddress,
        });
        return newUser;
    }
    /**
     * Get permissions array for a given user profile
     */
    getPermissions(role) {
        return ROLE_PERMISSIONS[role] || ROLE_PERMISSIONS.viewer;
    }
    /**
     * Update a user's role (admin only)
     */
    async setUserRole(adminUser, targetUid, newRole, ipAddress) {
        const target = await this.findByIdOrThrow(targetUid);
        const oldRole = target.role;
        if (oldRole === newRole) {
            return target;
        }
        const updated = await this.update(targetUid, { role: newRole });
        await auditService.log({
            userId: adminUser.uid,
            userEmail: adminUser.email,
            action: 'role_change',
            entity: 'user',
            entityId: targetUid,
            changes: { oldRole, newRole },
            ipAddress,
        });
        return updated;
    }
}
export const userService = new UserService();
//# sourceMappingURL=user.service.js.map