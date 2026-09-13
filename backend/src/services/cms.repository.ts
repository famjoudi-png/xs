/**
 * CMS Repository
 * Handles dynamic content schemas, records, validation, and publishing lifecycle.
 */

import { BaseRepository } from './base.repository.js';
import {
  cmsSchemaSchema,
  cmsRecordSchema,
  type CMSSchema,
  type CMSRecord,
} from '../models/schemas.js';
import { Collections } from '../utils/constants.js';
import { Errors } from '../middleware/errorHandler.js';

export class CMSSchemaRepository extends BaseRepository<CMSSchema> {
  constructor() {
    super(Collections.CMS_SCHEMAS, cmsSchemaSchema);
  }

  async findBySlug(slug: string): Promise<CMSSchema | null> {
    const res = await this.findMany({
      filters: [{ field: 'slug', op: '==', value: slug }],
      limit: 1,
    });
    return res.data[0] || null;
  }

  async findBySlugOrThrow(slug: string): Promise<CMSSchema> {
    const schema = await this.findBySlug(slug);
    if (!schema) {
      throw Errors.notFound('اسکیمای محتوا', slug);
    }
    return schema;
  }
}

export class CMSRecordRepository extends BaseRepository<CMSRecord> {
  constructor() {
    super(Collections.CMS_RECORDS, cmsRecordSchema);
  }

  async findBySchemaSlug(schemaSlug: string, status?: CMSRecord['status'], page = 1, limit = 20) {
    const filters = [{ field: 'schemaSlug', op: '==' as const, value: schemaSlug }];
    if (status) {
      filters.push({ field: 'status', op: '==' as const, value: status });
    }
    return this.findMany({
      filters,
      orderBy: { field: 'createdAt', direction: 'desc' },
      page,
      limit,
    });
  }

  async findByRecordSlug(schemaSlug: string, slug: string): Promise<CMSRecord | null> {
    const res = await this.findMany({
      filters: [
        { field: 'schemaSlug', op: '==', value: schemaSlug },
        { field: 'slug', op: '==', value: slug },
      ],
      limit: 1,
    });
    return res.data[0] || null;
  }

  async updateStatus(id: string, status: CMSRecord['status']): Promise<CMSRecord> {
    const isPublishing = status === 'published';
    return this.update(id, {
      status,
      ...(isPublishing ? { publishedAt: new Date() } : {}),
    });
  }

  async publishRecord(id: string): Promise<CMSRecord> {
    return this.updateStatus(id, 'published');
  }

  /**
   * Validate content record payload against schema field requirements
   */
  validateAgainstSchema(schema: CMSSchema, data: Record<string, unknown>): string[] {
    const errors: string[] = [];

    for (const field of schema.fields) {
      const val = data[field.name];

      if (field.required && (val === undefined || val === null || val === '')) {
        errors.push(`فیلد «${field.name}» الزامی است.`);
        continue;
      }

      if (val !== undefined && val !== null) {
        if (field.type === 'number' && typeof val !== 'number') {
          errors.push(`فیلد «${field.name}» باید عدد باشد.`);
        } else if (field.type === 'boolean' && typeof val !== 'boolean') {
          errors.push(`فیلد «${field.name}» باید بولین (true/false) باشد.`);
        } else if (field.type === 'select' && field.options && !field.options.includes(String(val))) {
          errors.push(`مقدار فیلد «${field.name}» باید یکی از گزینه‌های [${field.options.join(', ')}] باشد.`);
        }
      }
    }

    return errors;
  }
}

export const cmsSchemaRepository = new CMSSchemaRepository();
export const cmsRecordRepository = new CMSRecordRepository();
