/**
 * CMS Repository
 * Handles dynamic content schemas, records, validation, and publishing lifecycle.
 */
import { BaseRepository } from './base.repository.js';
import { cmsSchemaSchema, cmsRecordSchema, } from '../models/schemas.js';
import { Collections } from '../utils/constants.js';
import { Errors } from '../middleware/errorHandler.js';
export class CMSSchemaRepository extends BaseRepository {
    constructor() {
        super(Collections.CMS_SCHEMAS, cmsSchemaSchema);
    }
    async findBySlug(slug) {
        const res = await this.findMany({
            filters: [{ field: 'slug', op: '==', value: slug }],
            limit: 1,
        });
        return res.data[0] || null;
    }
    async findBySlugOrThrow(slug) {
        const schema = await this.findBySlug(slug);
        if (!schema) {
            throw Errors.notFound('اسکیمای محتوا', slug);
        }
        return schema;
    }
}
export class CMSRecordRepository extends BaseRepository {
    constructor() {
        super(Collections.CMS_RECORDS, cmsRecordSchema);
    }
    async findBySchemaSlug(schemaSlug, status, page = 1, limit = 20) {
        const filters = [{ field: 'schemaSlug', op: '==', value: schemaSlug }];
        if (status) {
            filters.push({ field: 'status', op: '==', value: status });
        }
        return this.findMany({
            filters,
            orderBy: { field: 'createdAt', direction: 'desc' },
            page,
            limit,
        });
    }
    async findByRecordSlug(schemaSlug, slug) {
        const res = await this.findMany({
            filters: [
                { field: 'schemaSlug', op: '==', value: schemaSlug },
                { field: 'slug', op: '==', value: slug },
            ],
            limit: 1,
        });
        return res.data[0] || null;
    }
    async updateStatus(id, status) {
        const isPublishing = status === 'published';
        return this.update(id, {
            status,
            ...(isPublishing ? { publishedAt: new Date() } : {}),
        });
    }
    async publishRecord(id) {
        return this.updateStatus(id, 'published');
    }
    /**
     * Validate content record payload against schema field requirements
     */
    validateAgainstSchema(schema, data) {
        const errors = [];
        for (const field of schema.fields) {
            const val = data[field.name];
            if (field.required && (val === undefined || val === null || val === '')) {
                errors.push(`فیلد «${field.name}» الزامی است.`);
                continue;
            }
            if (val !== undefined && val !== null) {
                if (field.type === 'number' && typeof val !== 'number') {
                    errors.push(`فیلد «${field.name}» باید عدد باشد.`);
                }
                else if (field.type === 'boolean' && typeof val !== 'boolean') {
                    errors.push(`فیلد «${field.name}» باید بولین (true/false) باشد.`);
                }
                else if (field.type === 'select' && field.options && !field.options.includes(String(val))) {
                    errors.push(`مقدار فیلد «${field.name}» باید یکی از گزینه‌های [${field.options.join(', ')}] باشد.`);
                }
            }
        }
        return errors;
    }
}
export const cmsSchemaRepository = new CMSSchemaRepository();
export const cmsRecordRepository = new CMSRecordRepository();
//# sourceMappingURL=cms.repository.js.map