/**
 * Projects Lifecycle & OS Routes
 * 15-phase project management, quality gates (G1-G10), task tracking, and star pinning.
 */
import { Router } from 'express';
import { requireAuth, requireRole, requirePermission } from '../middleware/auth.js';
import { validate } from '../middleware/validate.js';
import { projectCreateSchema } from '../models/schemas.js';
import { projectsRepository } from '../services/projects.repository.js';
import { auditService } from '../services/audit.service.js';
import { paginationDefaults } from '../utils/helpers.js';
import { PERMISSIONS, PROJECT_PHASES } from '../utils/constants.js';
import { z } from 'zod';
export const projectsRouter = Router();
const advancePhaseSchema = z.object({
    targetPhase: z.number().min(0).max(14),
    gateCriteria: z.record(z.boolean()).optional(),
});
const taskCreateSchema = z.object({
    title: z.string().min(1, 'عنوان تسک الزامی است'),
    assignedTo: z.string().optional(),
    dueDate: z.coerce.date().optional(),
});
const taskStatusSchema = z.object({
    status: z.enum(['todo', 'in_progress', 'done', 'blocked']),
});
/**
 * GET /api/projects/phases
 * Reference list of 15 project phases and quality gates
 */
projectsRouter.get('/projects/phases', (_req, res) => {
    res.status(200).json({
        success: true,
        phases: PROJECT_PHASES,
    });
});
/**
 * GET /api/projects
 * List projects with filtering and pagination
 */
projectsRouter.get('/projects', requireAuth, requirePermission(PERMISSIONS.PROJECTS_READ), async (req, res, next) => {
    try {
        const { page, limit } = paginationDefaults(req.query);
        const phase = req.query.phase !== undefined ? Number(req.query.phase) : undefined;
        const status = req.query.status ? String(req.query.status) : undefined;
        const hubId = req.query.hubId ? String(req.query.hubId) : undefined;
        const starred = req.query.starred !== undefined ? req.query.starred === 'true' : undefined;
        const filters = [];
        if (phase !== undefined && !isNaN(phase))
            filters.push({ field: 'phase', op: '==', value: phase });
        if (status)
            filters.push({ field: 'status', op: '==', value: status });
        if (hubId)
            filters.push({ field: 'hubId', op: '==', value: hubId });
        if (starred !== undefined)
            filters.push({ field: 'starred', op: '==', value: starred });
        const result = await projectsRepository.findMany({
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
 * POST /api/projects
 * Create a new project
 */
projectsRouter.post('/projects', requireAuth, requirePermission(PERMISSIONS.PROJECTS_WRITE), validate(projectCreateSchema, 'body'), async (req, res, next) => {
    try {
        const project = await projectsRepository.createProject({
            ...req.body,
            ownerId: req.user.uid,
        });
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'create',
            entity: 'project',
            entityId: project.id,
            changes: { code: project.code, title: project.title },
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(201).json({
            success: true,
            message: 'پروژه با موفقیت ایجاد شد.',
            project,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * GET /api/projects/:id
 * Retrieve single project details
 */
projectsRouter.get('/projects/:id', requireAuth, requirePermission(PERMISSIONS.PROJECTS_READ), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const project = await projectsRepository.findByIdOrThrow(id);
        res.status(200).json({
            success: true,
            project,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PUT /api/projects/:id
 * Update project details
 */
projectsRouter.put('/projects/:id', requireAuth, requirePermission(PERMISSIONS.PROJECTS_WRITE), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const updated = await projectsRepository.update(id, req.body);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'update',
            entity: 'project',
            entityId: id,
            changes: req.body,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'اطلاعات پروژه به‌روزرسانی شد.',
            project: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * POST /api/projects/:id/advance-phase
 * Advance project to target phase with quality gate validation
 */
projectsRouter.post('/projects/:id/advance-phase', requireAuth, requirePermission(PERMISSIONS.PROJECTS_ADVANCE), validate(advancePhaseSchema, 'body'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const { targetPhase, gateCriteria } = req.body;
        const updated = await projectsRepository.advancePhase(id, targetPhase, req.user.uid, gateCriteria);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'advance_phase',
            entity: 'project',
            entityId: id,
            changes: { newPhase: targetPhase, progress: updated.completionProgress },
            ipAddress: req.ip,
        }).catch(() => { });
        const phaseInfo = PROJECT_PHASES.find((p) => p.phase === targetPhase);
        res.status(200).json({
            success: true,
            message: `پروژه به فاز «${phaseInfo?.nameFa || targetPhase}» ارتقا یافت.`,
            project: updated,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PATCH /api/projects/:id/star
 * Toggle project star/pin status
 */
projectsRouter.patch('/projects/:id/star', requireAuth, requirePermission(PERMISSIONS.PROJECTS_WRITE), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const updated = await projectsRepository.toggleStar(id);
        res.status(200).json({
            success: true,
            starred: updated.starred,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * POST /api/projects/:id/tasks
 * Add a task to project
 */
projectsRouter.post('/projects/:id/tasks', requireAuth, requirePermission(PERMISSIONS.PROJECTS_WRITE), validate(taskCreateSchema, 'body'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const updated = await projectsRepository.addTask(id, req.body);
        res.status(201).json({
            success: true,
            message: 'تسک با موفقیت افزوده شد.',
            tasks: updated.tasks,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * PATCH /api/projects/:id/tasks/:taskId
 * Update task status
 */
projectsRouter.patch('/projects/:id/tasks/:taskId', requireAuth, requirePermission(PERMISSIONS.PROJECTS_WRITE), validate(taskStatusSchema, 'body'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        const taskId = String(req.params.taskId);
        const updated = await projectsRepository.updateTaskStatus(id, taskId, req.body.status);
        res.status(200).json({
            success: true,
            message: 'وضعیت تسک به‌روزرسانی شد.',
            tasks: updated.tasks,
        });
    }
    catch (err) {
        next(err);
    }
});
/**
 * DELETE /api/projects/:id
 * Delete project (admin or manager only)
 */
projectsRouter.delete('/projects/:id', requireAuth, requireRole('admin', 'manager'), async (req, res, next) => {
    try {
        const id = String(req.params.id);
        await projectsRepository.delete(id);
        auditService.log({
            userId: req.user.uid,
            userEmail: req.user.email,
            action: 'delete',
            entity: 'project',
            entityId: id,
            ipAddress: req.ip,
        }).catch(() => { });
        res.status(200).json({
            success: true,
            message: 'پروژه با موفقیت حذف شد.',
        });
    }
    catch (err) {
        next(err);
    }
});
//# sourceMappingURL=projects.js.map