import { describe, it, expect, vi } from 'vitest';
import request from 'supertest';
import { createApp } from '../src/app.js';
import { userService } from '../src/services/user.service.js';
import { ROLE_PERMISSIONS, PERMISSIONS } from '../src/utils/constants.js';

describe('Auth & RBAC Layer Tests', () => {
  describe('Permissions & Role Mapping', () => {
    it('grants all permissions to admin', () => {
      const perms = userService.getPermissions('admin');
      expect(perms).toContain(PERMISSIONS.USERS_MANAGE);
      expect(perms).toContain(PERMISSIONS.PROJECTS_ADVANCE);
      expect(perms.length).toBe(Object.keys(PERMISSIONS).length);
    });

    it('grants correct subset of permissions to editor', () => {
      const perms = userService.getPermissions('editor');
      expect(perms).toContain(PERMISSIONS.CMS_WRITE);
      expect(perms).not.toContain(PERMISSIONS.USERS_MANAGE);
      expect(perms).not.toContain(PERMISSIONS.PROJECTS_ADVANCE);
    });

    it('grants read-only permissions to viewer', () => {
      const perms = userService.getPermissions('viewer');
      expect(perms).toContain(PERMISSIONS.PROJECTS_READ);
      expect(perms).not.toContain(PERMISSIONS.PROJECTS_WRITE);
      expect(perms).not.toContain(PERMISSIONS.CMS_WRITE);
    });
  });

  describe('Auth Endpoints & Protection', () => {
    const app = createApp();

    it('rejects /api/auth/me without authorization header', async () => {
      const res = await request(app).get('/api/auth/me');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
      expect(res.body.code).toBe('UNAUTHORIZED');
    });

    it('rejects /api/auth/users without authorization header', async () => {
      const res = await request(app).get('/api/auth/users');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });

    it('rejects /api/auth/role without admin authorization', async () => {
      const res = await request(app).put('/api/auth/role').send({
        targetUid: 'user-2',
        role: 'manager',
      });
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });
  });
});
