import { describe, it, expect, vi } from 'vitest';
import { BaseRepository } from '../src/services/base.repository.js';
import { LeadsRepository } from '../src/services/leads.repository.js';
import { ProjectsRepository } from '../src/services/projects.repository.js';
import { ERPInvoiceRepository } from '../src/services/erp.repository.js';
import { leadSchema } from '../src/models/schemas.js';

describe('Repository Layer Unit Tests', () => {
  describe('LeadsRepository pipeline progression', () => {
    it('calculates win probability based on pipeline stage', async () => {
      const repo = new LeadsRepository();

      // Mock update method
      const updateSpy = vi.spyOn(repo, 'update').mockImplementation(async (id, data) => {
        return {
          id,
          code: 'XST-LEAD-001',
          contactName: 'تست مشتری',
          email: 'test@client.ir',
          serviceFamily: 'AI',
          budgetTier: 'growth',
          source: 'website',
          createdAt: new Date(),
          updatedAt: new Date(),
          ...data,
        } as any;
      });

      const resQualified = await repo.updateStage('lead-1', 'qualified');
      expect(resQualified.probability).toBe(25);

      const resWon = await repo.updateStage('lead-1', 'won');
      expect(resWon.probability).toBe(100);

      const resLost = await repo.updateStage('lead-1', 'lost', 'بودجه ناکافی');
      expect(resLost.probability).toBe(0);
      expect(resLost.lostReason).toBe('بودجه ناکافی');

      updateSpy.mockRestore();
    });
  });

  describe('ProjectsRepository Phase & Gate Progression', () => {
    it('advances phase sequentially and records gate approvals', async () => {
      const repo = new ProjectsRepository();

      const mockProject = {
        id: 'prj-100',
        code: 'XST-PRJ-100',
        title: 'پروژه تست',
        phase: 0,
        status: 'active' as const,
        healthScore: 100,
        completionProgress: 0,
        gateApprovals: [],
        tasks: [],
        milestones: [],
        tags: [],
        starred: false,
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      vi.spyOn(repo, 'findByIdOrThrow').mockResolvedValue(mockProject as any);
      vi.spyOn(repo, 'update').mockImplementation(async (_id, partial) => ({
        ...mockProject,
        ...partial,
      } as any));

      // Advance from 0 to 1
      const updated = await repo.advancePhase('prj-100', 1, 'user-admin-1');
      expect(updated.phase).toBe(1);
      expect(updated.completionProgress).toBe(7); // 1/14 ~ 7%
    });

    it('rejects skipping phases', async () => {
      const repo = new ProjectsRepository();
      const mockProject = {
        id: 'prj-100',
        phase: 1,
      };

      vi.spyOn(repo, 'findByIdOrThrow').mockResolvedValue(mockProject as any);

      // Attempt jump from 1 to 5
      await expect(repo.advancePhase('prj-100', 5, 'admin')).rejects.toThrow(
        'امکان پرش از فاز 1 به 5 وجود ندارد'
      );
    });
  });

  describe('ERPInvoiceRepository payment reconciliation', () => {
    it('updates invoice status to partial or paid on payment additions', async () => {
      const repo = new ERPInvoiceRepository();

      const mockInvoice = {
        id: 'inv-1',
        invoiceNumber: 'XST-INV-001',
        clientName: 'شرکت مشتری',
        totalAmount: 10000000,
        paidAmount: 0,
        status: 'draft' as const,
        items: [{ description: 'خدمات طراحی', quantity: 1, unitPrice: 10000000 }],
        currency: 'IRR' as const,
        dueAt: new Date(),
        issuedAt: new Date(),
        payments: [],
        createdAt: new Date(),
        updatedAt: new Date(),
      };

      vi.spyOn(repo, 'findByIdOrThrow').mockResolvedValue(mockInvoice as any);
      const updateSpy = vi.spyOn(repo, 'update').mockImplementation(async (_id, partial) => ({
        ...mockInvoice,
        ...partial,
      } as any));

      // Partial payment
      const partialRes = await repo.addPayment('inv-1', {
        amount: 4000000,
        method: 'shaba',
        note: 'پیش پرداخت ۴۰٪',
      });
      expect(partialRes.paidAmount).toBe(4000000);
      expect(partialRes.status).toBe('partial');

      // Now mock already having 4M and paying 6M to complete
      mockInvoice.paidAmount = 4000000;
      mockInvoice.payments = [{ amount: 4000000, method: 'shaba', paidAt: new Date() }];

      const paidRes = await repo.addPayment('inv-1', {
        amount: 6000000,
        method: 'shaba',
        note: 'تسویه نهایی',
      });
      expect(paidRes.paidAmount).toBe(10000000);
      expect(paidRes.status).toBe('paid');

      updateSpy.mockRestore();
    });
  });
});
