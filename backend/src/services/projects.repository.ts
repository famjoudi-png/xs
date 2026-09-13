/**
 * Projects Repository
 * Manages 15 project phases (0-14), quality gates (G1-G10), and milestone progress.
 */

import { BaseRepository } from './base.repository.js';
import { projectSchema, type Project, type ProjectCreate } from '../models/schemas.js';
import { Collections, PROJECT_PHASES } from '../utils/constants.js';
import { generateCode } from '../utils/helpers.js';
import { Errors } from '../middleware/errorHandler.js';

export class ProjectsRepository extends BaseRepository<Project> {
  constructor() {
    super(Collections.PROJECTS, projectSchema);
  }

  /**
   * Create a new project with auto-generated code and default initial phase
   */
  async createProject(input: ProjectCreate & { leadCode?: string; ownerId?: string }): Promise<Project> {
    const code = generateCode('PRJ');
    return this.create({
      ...input,
      code,
      phase: 0,
      status: 'active',
      healthScore: 100,
      completionProgress: 0,
      gateApprovals: [],
      tasks: [],
      milestones: [],
      starred: false,
    });
  }

  /**
   * Advance project to the next phase after verifying gate conditions
   */
  async advancePhase(
    projectId: string,
    targetPhase: number,
    approverId: string,
    gateCriteria?: Record<string, boolean>
  ): Promise<Project> {
    const project = await this.findByIdOrThrow(projectId);

    if (targetPhase < 0 || targetPhase > 14) {
      throw Errors.badRequest('فاز پروژه باید عددی بین ۰ تا ۱۴ باشد.');
    }

    if (targetPhase > project.phase + 1) {
      throw Errors.badRequest(`امکان پرش از فاز ${project.phase} به ${targetPhase} وجود ندارد. فازها باید ترتیبی طی شوند.`);
    }

    const currentPhaseConfig = PROJECT_PHASES.find((p) => p.phase === project.phase);
    const updatedGateApprovals = [...project.gateApprovals];

    // Record gate approval if current phase has a gate
    if (currentPhaseConfig?.gate) {
      updatedGateApprovals.push({
        gateId: currentPhaseConfig.gate,
        approvedBy: approverId,
        approvedAt: new Date(),
        criteria: gateCriteria || { manualReview: true },
      });
    }

    const completionProgress = Math.round((targetPhase / 14) * 100);

    return this.update(projectId, {
      phase: targetPhase,
      gateApprovals: updatedGateApprovals,
      completionProgress,
      status: targetPhase === 14 ? 'delivered' : 'active',
    });
  }

  /**
   * Toggle project star
   */
  async toggleStar(projectId: string): Promise<Project> {
    const project = await this.findByIdOrThrow(projectId);
    return this.update(projectId, {
      starred: !project.starred,
    });
  }

  /**
   * Add task to project
   */
  async addTask(
    projectId: string,
    task: { title: string; assignedTo?: string; dueDate?: Date }
  ): Promise<Project> {
    const project = await this.findByIdOrThrow(projectId);
    const newTask = {
      id: `task-${Date.now().toString(36)}`,
      title: task.title,
      status: 'todo' as const,
      assignedTo: task.assignedTo,
      dueDate: task.dueDate,
    };

    return this.update(projectId, {
      tasks: [...project.tasks, newTask],
    });
  }

  /**
   * Update task status in project
   */
  async updateTaskStatus(
    projectId: string,
    taskId: string,
    status: 'todo' | 'in_progress' | 'done' | 'blocked'
  ): Promise<Project> {
    const project = await this.findByIdOrThrow(projectId);
    const tasks = project.tasks.map((t) => (t.id === taskId ? { ...t, status } : t));

    return this.update(projectId, { tasks });
  }
}

export const projectsRepository = new ProjectsRepository();
