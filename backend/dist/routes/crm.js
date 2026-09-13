/**
 * CRM Contacts & Activities Routes
 * Manages customer directory and customer interaction history.
 */
import { Router } from 'express';
import { requireAuth, requireRole, requirePermission } from '../middleware/auth.js';
import { validate } from '../middleware/validate.js';
import { crmContactCreateSchema, crmActivityCreateSchema } from '../models/schemas.js';
import { crmContactRepository, crmActivityRepository } from '../services/crm.repository.js';
import { auditService } from '../services/audit.service.js';
import { paginationDefaults } from '../utils/helpers.js';
import { PERMISSIONS } from '../utils/constants.js';
export const crmRouter = Router();
// ─── Contacts ──────────────────────────────────────────
/**
 * GET /api/crm/contacts
 * List contacts with pagination
 */
crmRouter.get('/crm/contacts', requireAuth, requirePermission(PERMISSIONS.LEADS_READ), async (req, res, next) => {
    try {
        const { page, limit } = paginationDefaults(req.query);
        const result = await crmContactRepository.findMany({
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
 * POST /api/crm/contacts
 * Create a new customer contact
 */
crmRouter.post('/crm/contacts', requireAuth, requirePermission(PERMISSIONS.LEADS_WRITE), validate(crmContactCreateSchema, 'body'), async (req, res, next) => {
    try {
        const contact = await crmContactRepository.create({
            ...req.body,
            status: 'active',
        });
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'create',
            entity: 'contact',
            entityId: contact.id,
            changes: { name: contact.name, email: contact.email },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(201).json({
            success: true,
            message: 'مخاطب با موفقیت ثبت شد.',
            contact,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/crm/contacts/:id
 * Retrieve contact by ID
 */
crmRouter.get('/crm/contacts/:id', requireAuth, requirePermission(PERMISSIONS.LEADS_READ), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const contact = await crmContactRepository.findByIdOrThrow(id);
        res.status(200).json({
            success: true,
            contact,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PUT /api/crm/contacts/:id
 * Update contact
 */
crmRouter.put('/crm/contacts/:id', requireAuth, requirePermission(PERMISSIONS.LEADS_WRITE), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const updated = await crmContactRepository.update(id, req.body);
        res.status(200).json({
            success: true,
            message: 'مخاطب به‌روزرسانی شد.',
            contact: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * DELETE /api/crm/contacts/:id
 * Delete contact (admin or manager only)
 */
crmRouter.delete('/crm/contacts/:id', requireAuth, requireRole('admin', 'manager'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        await crmContactRepository.delete(id);
        res.status(200).json({
            success: true,
            message: 'مخاطب با موفقیت حذف شد.',
        });
    }
    catch (err) {
        next(err);
    }
});
// ─── Activities ────────────────────────────────────────
/**
 * GET /api/crm/activities
 * List activities (filtered by contactId if provided)
 */
crmRouter.get('/crm/activities', requireAuth, requirePermission(PERMISSIONS.LEADS_READ), async (req, res, next) => {
    try {
        const contactId = req.query.contactId ? String(req.query.contactId) : undefined;
        const { page, limit } = paginationDefaults(req.query);
        const filters = contactId ? [{ field: 'contactId', op: '==', value: contactId }] : undefined;
        const result = await crmActivityRepository.findMany({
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
 * POST /api/crm/activities
 * Record communication activity (call, meeting, note, email, task)
 */
crmRouter.post('/crm/activities', requireAuth, requirePermission(PERMISSIONS.LEADS_WRITE), validate(crmActivityCreateSchema, 'body'), async (req, res, next) => {
    try {
        const activity = await crmActivityRepository.create({
            ...req.body,
            createdBy: req.user.uid,
        });
        // Update contact's lastContactAt timestamp
        await crmContactRepository.update(req.body.contactId, {
            lastContactAt: new Date(),
        }).catch(() => { });
        res.status(201).json({
            success: true,
            message: 'فعالیت با موفقیت ثبت شد.',
            activity,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PATCH /api/crm/activities/:id/complete
 * Mark activity as completed
 */
crmRouter.patch('/crm/activities/:id/complete', requireAuth, requirePermission(PERMISSIONS.LEADS_WRITE), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const completed = await crmActivityRepository.markComplete(id);
        res.status(200).json({
            success: true,
            message: 'فعالیت تکمیل شد.',
            activity: completed,
        });
    }
    catch (err) {
        next(err);
    }
});
//# sourceMappingURL=crm.js.map