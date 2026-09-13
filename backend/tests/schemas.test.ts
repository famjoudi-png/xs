import { describe, it, expect } from 'vitest';
import {
  leadCreateSchema,
  projectCreateSchema,
  crmContactCreateSchema,
  cmsSchemaCreateSchema,
  erpInvoiceCreateSchema,
} from '../src/models/schemas.js';
import { generateCode, slugify } from '../src/utils/helpers.js';

describe('Zod Validation Schemas & Utilities', () => {
  describe('Helper Functions', () => {
    it('generateCode creates formatted codes', () => {
      const code = generateCode('LEAD', 42);
      expect(code).toBe('XST-LEAD-042');

      const randCode = generateCode('PRJ');
      expect(randCode).toMatch(/^XST-PRJ-[A-Z0-9]+$/);
    });

    it('slugify properly handles Persian and English characters', () => {
      expect(slugify('پروژه هوش مصنوعی ۲۰۲۶')).toBe('پروژه-هوش-مصنوعی-۲۰۲۶');
      expect(slugify('Brand Strategy & Architecture')).toBe('brand-strategy-architecture');
    });
  });

  describe('Entity Validation Schemas', () => {
    it('validates lead creation input', () => {
      const validLead = {
        contactName: 'پیمان جودی',
        email: 'peyman@xstudio.local',
        serviceFamily: 'AI Architecture',
        budgetTier: 'growth',
      };
      const parsed = leadCreateSchema.safeParse(validLead);
      expect(parsed.success).toBe(true);

      const invalidLead = {
        contactName: 'A', // too short
        email: 'not-an-email',
        serviceFamily: '',
      };
      const failed = leadCreateSchema.safeParse(invalidLead);
      expect(failed.success).toBe(false);
    });

    it('validates project creation input', () => {
      const valid = projectCreateSchema.safeParse({
        title: 'برندینگ نکسوس استودیو',
        tags: ['branding', 'ai'],
      });
      expect(valid.success).toBe(true);
    });

    it('validates CRM contact creation input', () => {
      const valid = crmContactCreateSchema.safeParse({
        name: 'علی حسینی',
        email: 'ali@company.com',
      });
      expect(valid.success).toBe(true);
    });

    it('validates CMS schema creation input', () => {
      const valid = cmsSchemaCreateSchema.safeParse({
        name: 'پست‌های بلاگ',
        slug: 'blog-posts',
        fields: [
          { name: 'title', type: 'text', required: true },
          { name: 'content', type: 'richtext' },
        ],
      });
      expect(valid.success).toBe(true);
    });

    it('validates ERP invoice creation input', () => {
      const valid = erpInvoiceCreateSchema.safeParse({
        clientName: 'شرکت فناوران عصر نو',
        items: [
          { description: 'طراحی هویت بصری', quantity: 1, unitPrice: 85000000 },
        ],
        dueAt: new Date(),
      });
      expect(valid.success).toBe(true);
    });
  });
});
