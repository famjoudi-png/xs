import { describe, it, expect, vi } from 'vitest';
import request from 'supertest';
import { createApp } from '../src/app.js';
import { leadsRepository } from '../src/services/leads.repository.js';

describe('CRM & Leads Endpoints Tests', () => {
  const app = createApp();

  describe('Public Lead Intake Endpoint (POST /api/leads)', () => {
    it('successfully accepts a valid lead submission', async () => {
      const mockLead = {
        id: 'lead-test-1',
        code: 'XST-LEAD-TEST',
        contactName: 'مهرداد رضایی',
        email: 'mehrdad@example.com',
        phone: '09121112233',
        serviceFamily: 'X AI Lab',
        projectTitle: 'سیستم توصیه هوشمند',
        budgetTier: 'growth' as const,
        pipelineStage: 'new' as const,
        probability: 10,
        source: 'website' as const,
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      const spy = vi.spyOn(leadsRepository, 'createLead').mockResolvedValue(mockLead as any);

      const res = await request(app)
        .post('/api/leads')
        .send({
          contactName: 'مهرداد رضایی',
          email: 'mehrdad@example.com',
          phone: '09121112233',
          serviceFamily: 'X AI Lab',
          projectTitle: 'سیستم توصیه هوشمند',
          budgetTier: 'growth',
        });

      expect(res.status).toBe(201);
      expect(res.body.success).toBe(true);
      expect(res.body.lead).toHaveProperty('code', 'XST-LEAD-TEST');
      expect(res.body.lead).toHaveProperty('contactName', 'مهرداد رضایی');

      spy.mockRestore();
    });

    it('rejects invalid lead submission with 400 validation error', async () => {
      const res = await request(app)
        .post('/api/leads')
        .send({
          contactName: '', // empty name
          email: 'invalid-email',
          serviceFamily: '',
        });

      expect(res.status).toBe(400);
      expect(res.body.success).toBe(false);
      expect(res.body.code).toBe('VALIDATION_ERROR');
      expect(res.body).toHaveProperty('details');
    });
  });

  describe('Protected CRM Endpoints Protection', () => {
    it('requires authentication for /api/leads/stats', async () => {
      const res = await request(app).get('/api/leads/stats');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });

    it('requires authentication for /api/crm/contacts', async () => {
      const res = await request(app).get('/api/crm/contacts');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });

    it('requires authentication for /api/crm/activities', async () => {
      const res = await request(app).get('/api/crm/activities');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });
  });
});
