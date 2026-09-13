import { describe, it, expect, vi } from 'vitest';
import request from 'supertest';
import { createApp } from '../src/app.js';
import { ERPOKRRepository } from '../src/services/erp.repository.js';

describe('ERP Engine Tests', () => {
  const app = createApp();

  describe('OKR Key Result Progress Calculation', () => {
    it('accurately computes overall OKR progress from multiple key results', async () => {
      const repo = new ERPOKRRepository();

      const mockOKR = {
        id: 'okr-1',
        title: 'توسعه بازار و درآمد Q1',
        quarter: 'Q1 2026',
        progress: 0,
        status: 'on_track' as const,
        keyResults: [
          { id: 'kr-1', title: 'جذب ۵ لید اینترپرایز', target: 5, current: 0, unit: 'تعداد' },
          { id: 'kr-2', title: 'درآمد ۲ میلیارد تومانی', target: 2000, current: 0, unit: 'میلیون تومان' },
        ],
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      vi.spyOn(repo, 'findByIdOrThrow').mockResolvedValue(mockOKR as any);
      vi.spyOn(repo, 'update').mockImplementation(async (_id, partial) => ({
        ...mockOKR,
        ...partial,
      } as any));

      // Update kr-1 to 5 (100%), kr-2 is 0 (0%) -> Average 50% -> 'at_risk'
      const updated = await repo.updateKeyResultProgress('okr-1', 'kr-1', 5);
      expect(updated.progress).toBe(50);
      expect(updated.status).toBe('at_risk');
    });
  });

  describe('ERP Endpoints Protection', () => {
    it('protects /api/erp/invoices with 401 when unauthenticated', async () => {
      const res = await request(app).get('/api/erp/invoices');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
      expect(res.body.code).toBe('UNAUTHORIZED');
    });

    it('protects /api/erp/reports/financial-summary with 401 when unauthenticated', async () => {
      const res = await request(app).get('/api/erp/reports/financial-summary');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });

    it('protects /api/erp/okrs with 401 when unauthenticated', async () => {
      const res = await request(app).get('/api/erp/okrs');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });

    it('protects /api/erp/vendors with 401 when unauthenticated', async () => {
      const res = await request(app).get('/api/erp/vendors');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });

    it('protects /api/erp/nexus-partners with 401 when unauthenticated', async () => {
      const res = await request(app).get('/api/erp/nexus-partners');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
    });
  });
});
