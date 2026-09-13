/**
 * Studio OS Routes
 * 8 Hubs, 30 AI Agents Directory, SOPs, Prompts, and Knowledge Docs.
 */

import { Router, type Request, type Response } from 'express';
import {
  hubsRepository,
  agentsRepository,
  sopsRepository,
  promptsRepository,
  knowledgeDocsRepository,
} from '../services/os.repository.js';
import { projectsRepository } from '../services/projects.repository.js';
import { paginationDefaults } from '../utils/helpers.js';
import { Errors } from '../middleware/errorHandler.js';

export const osRouter = Router();

// ─── Hubs Directory ────────────────────────────────────

/**
 * GET /api/hubs
 * List all Studio Hubs
 */
osRouter.get('/hubs', async (_req: Request, res: Response, next) => {
  try {
    const result = await hubsRepository.findMany({
      orderBy: { field: 'code', direction: 'asc' },
    });

    res.status(200).json({
      success: true,
      hubs: result.data,
    });
  } catch (err) {
    next(err);
  }
});

/**
 * GET /api/hubs/:code
 * Get hub details and active projects
 */
osRouter.get('/hubs/:code', async (req: Request, res: Response, next) => {
  try {
    const code = String(req.params.code).toUpperCase();
    const hub = await hubsRepository.findByCode(code);

    if (!hub) {
      throw Errors.notFound('هاب استودیو', code);
    }

    // Also fetch active projects in this hub
    const projects = await projectsRepository.findMany({
      filters: [{ field: 'hubId', op: '==', value: hub.id }],
      limit: 10,
    });

    res.status(200).json({
      success: true,
      hub,
      activeProjects: projects.data,
    });
  } catch (err) {
    next(err);
  }
});

// ─── AI Agents Directory ───────────────────────────────

/**
 * GET /api/agents
 * List AI agents with optional hubCode filter
 */
osRouter.get('/agents', async (req: Request, res: Response, next) => {
  try {
    const hubCode = req.query.hubCode ? String(req.query.hubCode) : undefined;
    const { page, limit } = paginationDefaults(req.query);

    const filters = hubCode ? [{ field: 'hubCode', op: '==' as const, value: hubCode }] : undefined;

    const result = await agentsRepository.findMany({
      filters,
      page,
      limit,
    });

    res.status(200).json({
      success: true,
      ...result,
    });
  } catch (err) {
    next(err);
  }
});

/**
 * GET /api/agents/:id
 * Retrieve single AI agent profile
 */
osRouter.get('/agents/:id', async (req: Request, res: Response, next) => {
  try {
    const id = String(req.params.id);
    const agent = await agentsRepository.findByIdOrThrow(id);
    res.status(200).json({
      success: true,
      agent,
    });
  } catch (err) {
    next(err);
  }
});

// ─── Knowledge / SOPs / Prompts ────────────────────────

/**
 * GET /api/knowledge/sops
 * Standard Operating Procedures
 */
osRouter.get('/knowledge/sops', async (req: Request, res: Response, next) => {
  try {
    const phase = req.query.phase !== undefined ? Number(req.query.phase) : undefined;
    const filters = phase !== undefined && !isNaN(phase) ? [{ field: 'phase', op: '==' as const, value: phase }] : undefined;

    const result = await sopsRepository.findMany({
      filters,
    });

    res.status(200).json({
      success: true,
      sops: result.data,
    });
  } catch (err) {
    next(err);
  }
});

/**
 * GET /api/knowledge/prompts
 * System Prompts Library
 */
osRouter.get('/knowledge/prompts', async (req: Request, res: Response, next) => {
  try {
    const category = req.query.category ? String(req.query.category) : undefined;
    const filters = category ? [{ field: 'category', op: '==' as const, value: category }] : undefined;

    const result = await promptsRepository.findMany({
      filters,
    });

    res.status(200).json({
      success: true,
      prompts: result.data,
    });
  } catch (err) {
    next(err);
  }
});

/**
 * GET /api/knowledge/docs
 * Studio Knowledge Base Documents
 */
osRouter.get('/knowledge/docs', async (req: Request, res: Response, next) => {
  try {
    const { page, limit } = paginationDefaults(req.query);
    const result = await knowledgeDocsRepository.findMany({
      orderBy: { field: 'updatedAt', direction: 'desc' },
      page,
      limit,
    });

    res.status(200).json({
      success: true,
      ...result,
    });
  } catch (err) {
    next(err);
  }
});
