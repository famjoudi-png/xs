/**
 * Projects Repository
 * Manages 15 project phases (0-14), quality gates (G1-G10), and milestone progress.
 */
import { BaseRepository } from './base.repository.js';
import { type Project, type ProjectCreate } from '../models/schemas.js';
export declare class ProjectsRepository extends BaseRepository<Project> {
    constructor();
    /**
     * Create a new project with auto-generated code and default initial phase
     */
    createProject(input: ProjectCreate & {
        leadCode?: string;
        ownerId?: string;
    }): Promise<Project>;
    /**
     * Advance project to the next phase after verifying gate conditions
     */
    advancePhase(projectId: string, targetPhase: number, approverId: string, gateCriteria?: Record<string, boolean>): Promise<Project>;
    /**
     * Toggle project star
     */
    toggleStar(projectId: string): Promise<Project>;
    /**
     * Add task to project
     */
    addTask(projectId: string, task: {
        title: string;
        assignedTo?: string;
        dueDate?: Date;
    }): Promise<Project>;
    /**
     * Update task status in project
     */
    updateTaskStatus(projectId: string, taskId: string, status: 'todo' | 'in_progress' | 'done' | 'blocked'): Promise<Project>;
}
export declare const projectsRepository: ProjectsRepository;
//# sourceMappingURL=projects.repository.d.ts.map