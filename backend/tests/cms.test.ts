import { describe, it, expect } from 'vitest';
import request from 'supertest';
import { createApp } from '../src/app.js';
import { cmsRecordRepository } from '../src/services/cms.repository.js';
import type { CMSSchema } from '../src/models/schemas.js';

describe('CMS Engine Tests', () => {
  const app = createApp();

  describe('Dynamic Schema Validation Logic', () => {
    const mockSchema: CMSSchema = {
      id: 'schema-1',
      name: 'پروژه‌ها و مقالات',
      slug: 'case-studies',
      fields: [
        { name: 'title', type: 'text', required: true },
        { name: 'readTime', type: 'number', required: false },
        { name: 'featured', type: 'boolean', required: false },
        { name: 'category', type: 'select', required: true, options: ['AI', 'Design', 'Architecture'] },
      ],
      createdAt: new Date(),
      updatedAt: new Date(),
    };

    it('passes validation when all required fields and valid types are present', () => {
      const validData = {
        title: 'طراحی پارامتریک در استودیو ایکس',
        readTime: 5,
        featured: true,
        category: 'Architecture',
      };

      const errors = cmsRecordRepository.validateAgainstSchema(mockSchema, validData);
      expect(errors).toHaveLength(0);
    });

    it('returns error when a required field is missing', () => {
      const invalidData = {
        readTime: 5,
        category: 'AI',
      };

      const errors = cmsRecordRepository.validateAgainstSchema(mockSchema, invalidData);
      expect(errors).toContain('فیلد «title» الزامی است.');
    });

    it('returns error when field type is incorrect', () => {
      const invalidData = {
        title: 'تست تایپ',
        readTime: 'not-a-number' as any,
        category: 'AI',
      };

      const errors = cmsRecordRepository.validateAgainstSchema(mockSchema, invalidData);
      expect(errors).toContain('فیلد «readTime» باید عدد باشد.');
    });

    it('returns error when select option is outside allowed choices', () => {
      const invalidData = {
        title: 'تست انتخابگر',
        category: 'NonExistentCategory',
      };

      const errors = cmsRecordRepository.validateAgainstSchema(mockSchema, invalidData);
      expect(errors[0]).toContain('یکی از گزینه‌های [AI, Design, Architecture] باشد');
    });
  });

  describe('Public vs Protected CMS Endpoints', () => {
    it('allows public access to /api/cms/content/:schemaSlug without auth header', async () => {
      const res = await request(app).get('/api/cms/content/articles');
      // Even if empty or DB mock, public route doesn't return 401
      expect(res.status).not.toBe(401);
    });

    it('protects /api/cms/schemas with 401 when no token is provided', async () => {
      const res = await request(app).get('/api/cms/schemas');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
      expect(res.body.code).toBe('UNAUTHORIZED');
    });

    it('protects /api/cms/records with 401 when no token is provided', async () => {
      const res = await request(app).get('/api/cms/records');
      expect(res.status).toBe(401);
      expect(res.body.success).toBe(false);
      expect(res.body.code).toBe('UNAUTHORIZED');
    });
  });
});
