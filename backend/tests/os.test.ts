import { describe, it, expect } from 'vitest';
import request from 'supertest';
import { createApp } from '../src/app.js';
import { PROJECT_PHASES } from '../src/utils/constants.js';

describe('Studio OS & Projects Engine Tests', () => {
  const app = createApp();

  describe('Project Phases & Gates Reference', () => {
    it('returns all 15 project lifecycle phases with gate definitions', async () => {
      const res = await request(app).get('/api/projects/phases');
      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.phases).toHaveLength(15);
      expect(res.body.phases[0]).toHaveProperty('nameFa', 'دریافت درخواست');
      expect(res.body.phases[1]).toHaveProperty('gate', 'G1_Discovery');
      expect(res.body.phases[14]).toHaveProperty('phase', 14);
    });
  });

  describe('Projects Route Protection', () => {
    it('protects /api/projects with 401 when unauthenticated', async () => {
      const res = await request(app).get('/api/projects');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
      expect(res.body.code).toBe('UNAUTHORIZED');
    });

    it('protects POST /api/projects with 401 when unauthenticated', async () => {
      const res = await request(app).post('/api/projects').send({
        title: 'پروژه جدید',
      });
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });

    it('protects /api/projects/:id/advance-phase with 401 when unauthenticated', async () => {
      const res = await request(app).post('/api/projects/p-1/advance-phase').send({
        targetPhase: 1,
      });
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });
  });

  describe('Studio Hubs & Knowledge Directory', () => {
    it('provides public access to hubs list without auth error', async () => {
      const res = await request(app).get('/api/hubs');
      expect(res.status).not.toBe(401);
    });

    it('provides public access to knowledge SOPs list without auth error', async () => {
      const res = await request(app).get('/api/knowledge/sops');
      expect(res.status).not.toBe(401);
    });

    it('provides public access to prompts library without auth error', async () => {
      const res = await request(app).get('/api/knowledge/prompts');
      expect(res.status).not.toBe(401);
    });
  });
});
