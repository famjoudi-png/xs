/**
 * Leads & Sales Pipeline Routes
 * Endpoints for intake, status updates, filtering, and project conversion.
 */
import { Router } from 'express';
import { requireAuth, requireRole, requirePermission, optionalAuth } from '../middleware/auth.js';
import { validate } from '../middleware/validate.js';
import { leadCreateSchema } from '../models/schemas.js';
import { leadsRepository } from '../services/leads.repository.js';
import { projectsRepository } from '../services/projects.repository.js';
import { auditService } from '../services/audit.service.js';
import { paginationDefaults } from '../utils/helpers.js';
import { PERMISSIONS } from '../utils/constants.js';
import { z } from 'zod';
export const leadsRouter = Router();
const stageUpdateSchema = z.object({
    stage: z.enum(['new', 'qualified', 'proposal', 'negotiation', 'won', 'lost']),
    lostReason: z.string().optional(),
});
/**
 * GET /api/leads/stats
 * Aggregated sales pipeline metrics
 */
leadsRouter.get('/leads/stats', requireAuth, requirePermission(PERMISSIONS.LEADS_READ), async (_req, res, next) => {
    try {
        const stats = await leadsRepository.getStats();
        res.status(200).json({
            success: true,
            stats,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/leads
 * Paginated list of leads with filtering
 */
leadsRouter.get('/leads', requireAuth, requirePermission(PERMISSIONS.LEADS_READ), async (req, res, next) => {
    try {
        const { page, limit } = paginationDefaults(req.query);
        const stage = req.query.stage ? String(req.query.stage) : undefined;
        const budgetTier = req.query.budgetTier ? String(req.query.budgetTier) : undefined;
        const filters = [];
        if (stage) {
            filters.push({ field: 'pipelineStage', op: '==', value: stage });
        }
        if (budgetTier) {
            filters.push({ field: 'budgetTier', op: '==', value: budgetTier });
        }
        const result = await leadsRepository.findMany({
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
 * POST /api/leads
 * Intake new lead (publicly accessible from website forms or created by staff)
 */
leadsRouter.post('/leads', optionalAuth, validate(leadCreateSchema, 'body'), async (req, res, next) => {
    try {
        const lead = await leadsRepository.createLead(req.body);
        // Record audit log asynchronously
        auditService.log({
            userId: req.user?.uid || 'anonymous',
            userEmail: req.user?.email || req.body.email,
            action: 'create',
            entity: 'lead',
            entityId: lead.id,
            changes: { code: lead.code, clientName: lead.contactName },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(201).json({
            success: true,
            message: 'درخواست با موفقیت ثبت شد.',
            lead,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/leads/:id
 * Retrieve single lead details
 */
leadsRouter.get('/leads/:id', requireAuth, requirePermission(PERMISSIONS.LEADS_READ), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const lead = await leadsRepository.findByIdOrThrow(id);
        res.status(200).json({
            success: true,
            lead,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PUT /api/leads/:id
 * Update lead information
 */
leadsRouter.put('/leads/:id', requireAuth, requirePermission(PERMISSIONS.LEADS_WRITE), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const updated = await leadsRepository.update(id, req.body);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'update',
            entity: 'lead',
            entityId: id,
            changes: req.body,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'اطلاعات لید به‌روزرسانی شد.',
            lead: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PATCH /api/leads/:id/stage
 * Move lead across sales pipeline stages
 */
leadsRouter.patch('/leads/:id/stage', requireAuth, requirePermission(PERMISSIONS.LEADS_WRITE), validate(stageUpdateSchema, 'body'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const { stage, lostReason } = req.body;
        const updated = await leadsRepository.updateStage(id, stage, lostReason);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'update',
            entity: 'lead',
            entityId: id,
            changes: { pipelineStage: stage, probability: updated.probability, lostReason },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: `مرحله لید به «${stage}» تغییر یافت.`,
            lead: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * POST /api/leads/:id/convert-to-project
 * Convert qualified lead into a live Project
 */
leadsRouter.post('/leads/:id/convert-to-project', requireAuth, requirePermission(PERMISSIONS.PROJECTS_WRITE), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const lead = await leadsRepository.findByIdOrThrow(id);
        // Create new project from lead
        const project = await projectsRepository.createProject({
            title: lead.projectTitle || `پروژه ${lead.contactName}`,
            clientName: lead.contactName,
            description: lead.notes || `تبدیل‌شده از لید ${lead.code}`,
            leadCode: lead.code,
            ownerId: req.user?.uid,
            tags: [lead.serviceFamily, lead.budgetTier || 'standard'],
        });
        // Mark lead as converted and won
        const updatedLead = await leadsRepository.convertToProject(lead.id, project.id);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'create',
            entity: 'project',
            entityId: project.id,
            changes: { convertedFromLead: lead.code, projectCode: project.code },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(201).json({
            success: true,
            message: `لید با موفقیت به پروژه «${project.code}» تبدیل شد.`,
            project,
            lead: updatedLead,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * DELETE /api/leads/:id
 * Delete lead (admin or manager only)
 */
leadsRouter.delete('/leads/:id', requireAuth, requireRole('admin', 'manager'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        await leadsRepository.delete(id);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'delete',
            entity: 'lead',
            entityId: id,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'لید با موفقیت حذف شد.',
        });
    }
    catch (err) {
        next(err);
    }
});
//# sourceMappingURL=leads.js.map