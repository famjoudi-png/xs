/**
 * Headless CMS Routes
 * Dynamic Schemas, Content Records, Publishing Workflow, and Public Content Delivery.
 */
import { Router } from 'express';
import { requireAuth, requireRole, requirePermission } from '../middleware/auth.js';
import { validate } from '../middleware/validate.js';
import { cmsSchemaCreateSchema, cmsRecordCreateSchema } from '../models/schemas.js';
import { cmsSchemaRepository, cmsRecordRepository } from '../services/cms.repository.js';
import { auditService } from '../services/audit.service.js';
import { paginationDefaults, slugify } from '../utils/helpers.js';
import { PERMISSIONS } from '../utils/constants.js';
import { Errors } from '../middleware/errorHandler.js';
import { z } from 'zod';
export const cmsRouter = Router();
const statusUpdateSchema = z.object({
    status: z.enum(['draft', 'review', 'published', 'archived']),
});
// ─── Public Content Delivery (No Auth Required) ───────
/**
 * GET /api/cms/content/:schemaSlug
 * Public endpoint to fetch published articles/records for frontend display
 */
cmsRouter.get('/cms/content/:schemaSlug', async (req, res, next) => {
    try {
        const schemaSlug = String(req.params.schemaSlug);
        const { page, limit } = paginationDefaults(req.query);
        const result = await cmsRecordRepository.findBySchemaSlug(schemaSlug, 'published', page, limit);
        res.status(200).json({
            success: true,
            schemaSlug,
            ...result,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/cms/content/:schemaSlug/:slug
 * Public endpoint to fetch single published record by slug
 */
cmsRouter.get('/cms/content/:schemaSlug/:slug', async (req, res, next) => {
    try {
        const schemaSlug = String(req.params.schemaSlug);
        const slug = String(req.params.slug);
        const record = await cmsRecordRepository.findByRecordSlug(schemaSlug, slug);
        if (!record || record.status !== 'published') {
            throw Errors.notFound('محتوای درخواستی', `${schemaSlug}/${slug}`);
        }
        res.status(200).json({
            success: true,
            record,
        });
    }
    catch (err) {
        next(err);
    }
});
// ─── CMS Schemas Management ────────────────────────────
/**
 * GET /api/cms/schemas
 * List all defined schemas
 */
cmsRouter.get('/cms/schemas', requireAuth, requirePermission(PERMISSIONS.CMS_READ), async (_req, res, next) => {
    try {
        const result = await cmsSchemaRepository.findMany({
            orderBy: { field: 'createdAt', direction: 'desc' },
        });
        res.status(200).json({
            success: true,
            schemas: result.data,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * POST /api/cms/schemas
 * Create new content schema (admin or manager only)
 */
cmsRouter.post('/cms/schemas', requireAuth, requireRole('admin', 'manager'), validate(cmsSchemaCreateSchema, 'body'), async (req, res, next) => {
    try {
        const existing = await cmsSchemaRepository.findBySlug(req.body.slug);
        if (existing) {
            throw Errors.conflict(`اسکیمایی با شناسه «${req.body.slug}» از قبل وجود دارد.`);
        }
        const schema = await cmsSchemaRepository.create({
            ...req.body,
            createdBy: req.user.uid,
        });
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'create',
            entity: 'cms_schema',
            entityId: schema.id,
            changes: { name: schema.name, slug: schema.slug },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(201).json({
            success: true,
            message: 'اسکیمای جدید با موفقیت ایجاد شد.',
            schema,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/cms/schemas/:slug
 * Retrieve schema definition by slug
 */
cmsRouter.get('/cms/schemas/:slug', requireAuth, requirePermission(PERMISSIONS.CMS_READ), async (req, res, next) => {
    try {
        const slug = String(req.params.slug);
        const schema = await cmsSchemaRepository.findBySlugOrThrow(slug);
        res.status(200).json({
            success: true,
            schema,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PUT /api/cms/schemas/:slug
 * Update schema definition
 */
cmsRouter.put('/cms/schemas/:slug', requireAuth, requireRole('admin', 'manager'), async (req, res, next) => {
    try {
        const slug = String(req.params.slug);
        const existing = await cmsSchemaRepository.findBySlugOrThrow(slug);
        const updated = await cmsSchemaRepository.update(existing.id, req.body);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'update',
            entity: 'cms_schema',
            entityId: existing.id,
            changes: req.body,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'اسکیما با موفقیت به‌روزرسانی شد.',
            schema: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * DELETE /api/cms/schemas/:slug
 * Delete schema if no records exist
 */
cmsRouter.delete('/cms/schemas/:slug', requireAuth, requireRole('admin'), async (req, res, next) => {
    try {
        const slug = String(req.params.slug);
        const schema = await cmsSchemaRepository.findBySlugOrThrow(slug);
        // Check if records exist
        const records = await cmsRecordRepository.findBySchemaSlug(slug, undefined, 1, 1);
        if (records.pagination.total > 0) {
            throw Errors.conflict(`امکان حذف اسکیما وجود ندارد؛ ${records.pagination.total} رکورد با این اسکیما ثبت شده است.`);
        }
        await cmsSchemaRepository.delete(schema.id);
        res.status(200).json({
            success: true,
            message: 'اسکیما با موفقیت حذف شد.',
        });
    }
    catch (err) {
        next(err);
    }
});
// ─── CMS Records Management ────────────────────────────
/**
 * GET /api/cms/records
 * Query records (with schemaSlug, status, and pagination)
 */
cmsRouter.get('/cms/records', requireAuth, requirePermission(PERMISSIONS.CMS_READ), async (req, res, next) => {
    try {
        const schemaSlug = req.query.schemaSlug ? String(req.query.schemaSlug) : undefined;
        const status = req.query.status ? String(req.query.status) : undefined;
        const { page, limit } = paginationDefaults(req.query);
        const filters = [];
        if (schemaSlug)
            filters.push({ field: 'schemaSlug', op: '==', value: schemaSlug });
        if (status)
            filters.push({ field: 'status', op: '==', value: status });
        const result = await cmsRecordRepository.findMany({
            filters,
            orderBy: { field: 'createdAt', direction: 'desc' },
            page,
            limit,
        });
        res.status(200).json({
            success: true,
            ...result,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * POST /api/cms/records
 * Create new content record with dynamic schema validation
 */
cmsRouter.post('/cms/records', requireAuth, requirePermission(PERMISSIONS.CMS_WRITE), validate(cmsRecordCreateSchema, 'body'), async (req, res, next) => {
    try {
        const { schemaSlug, data } = req.body;
        // Validate against schema if schema exists
        const schema = await cmsSchemaRepository.findBySlug(schemaSlug);
        if (schema) {
            const validationErrors = cmsRecordRepository.validateAgainstSchema(schema, data);
            if (validationErrors.length > 0) {
                throw Errors.badRequest('اعتبارسنجی فیلدهای اسکیما ناموفق بود.', validationErrors);
            }
        }
        // Generate auto slug if not provided and title exists in data
        let slug = req.body.slug;
        if (!slug && data.title && typeof data.title === 'string') {
            slug = slugify(data.title);
        }
        const record = await cmsRecordRepository.create({
            schemaSlug,
            data,
            slug,
            status: 'draft',
            authorId: req.user.uid,
            version: 1,
        });
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'create',
            entity: 'cms_record',
            entityId: record.id,
            changes: { schemaSlug, slug },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(201).json({
            success: true,
            message: 'محتوا به صورت پیش‌نویس ذخیره شد.',
            record,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/cms/records/:id
 * Retrieve record by ID
 */
cmsRouter.get('/cms/records/:id', requireAuth, requirePermission(PERMISSIONS.CMS_READ), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const record = await cmsRecordRepository.findByIdOrThrow(id);
        res.status(200).json({
            success: true,
            record,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PUT /api/cms/records/:id
 * Update record data
 */
cmsRouter.put('/cms/records/:id', requireAuth, requirePermission(PERMISSIONS.CMS_WRITE), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const existing = await cmsRecordRepository.findByIdOrThrow(id);
        const updated = await cmsRecordRepository.update(id, {
            ...req.body,
            version: existing.version + 1,
        });
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'update',
            entity: 'cms_record',
            entityId: id,
            changes: req.body,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'محتوا به‌روزرسانی شد.',
            record: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PATCH /api/cms/records/:id/status
 * Transition publishing status (draft -> review -> published -> archived)
 */
cmsRouter.patch('/cms/records/:id/status', requireAuth, validate(statusUpdateSchema, 'body'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const { status } = req.body;
        // Publishing requires CMS_PUBLISH permission
        if (status === 'published' && !req.user.permissions.includes(PERMISSIONS.CMS_PUBLISH)) {
            throw Errors.forbidden('شما مجوز انتشار محتوا را ندارید.');
        }
        const updated = await cmsRecordRepository.updateStatus(id, status);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: status === 'published' ? 'publish' : 'update',
            entity: 'cms_record',
            entityId: id,
            changes: { status },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: `وضعیت انتشار به «${status}» تغییر یافت.`,
            record: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PATCH /api/cms/records/:id/publish
 * Fast publishing shortcut
 */
cmsRouter.patch('/cms/records/:id/publish', requireAuth, requirePermission(PERMISSIONS.CMS_PUBLISH), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const published = await cmsRecordRepository.publishRecord(id);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'publish',
            entity: 'cms_record',
            entityId: id,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'محتوا با موفقیت منتشر شد.',
            record: published,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * DELETE /api/cms/records/:id
 * Delete record
 */
cmsRouter.delete('/cms/records/:id', requireAuth, requireRole('admin', 'manager'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        await cmsRecordRepository.delete(id);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'delete',
            entity: 'cms_record',
            entityId: id,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'رکورد با موفقیت حذف شد.',
        });
    }
    catch (err) {
        next(err);
    }
});
//# sourceMappingURL=cms.js.map