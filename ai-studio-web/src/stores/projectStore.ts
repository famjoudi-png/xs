import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { CreativeProject, ProjectStatus, StudioHub, ProjectTask, ProjectMilestone } from '@/types';

interface ProjectFilters {
  hub: StudioHub | null;
  status: ProjectStatus | 'ALL';
  tags: string[];
  search: string;
  sortBy: 'createdAt' | 'updatedAt' | 'title' | 'healthScore' | 'completionProgress';
  sortOrder: 'asc' | 'desc';
  showStarredOnly: boolean;
}

interface BulkSelectionState {
  isBulkMode: boolean;
  selectedIds: Set<string>;
}

interface ProjectState {
  projects: CreativeProject[];
  currentProject: CreativeProject | null;
  filters: ProjectFilters;
  bulkSelection: BulkSelectionState;
  isLoading: boolean;
  error: string | null;
  setProjects: (projects: CreativeProject[]) => void;
  addProject: (project: CreativeProject) => void;
  updateProject: (id: string, data: Partial<CreativeProject>) => void;
  deleteProject: (id: string) => void;
  setCurrentProject: (project: CreativeProject | null) => void;
  setFilters: (filters: Partial<ProjectFilters>) => void;
  resetFilters: () => void;
  setLoading: (loading: boolean) => void;
  setError: (error: string | null) => void;
  toggleBulkMode: () => void;
  toggleProjectSelection: (id: string) => void;
  selectAllProjects: () => void;
  clearSelection: () => void;
  bulkArchive: () => void;
  bulkDelete: () => void;
  bulkAddTag: (tag: string) => void;
  updateTask: (projectId: string, taskId: string, data: Partial<ProjectTask>) => void;
  addTask: (projectId: string, task: ProjectTask) => void;
  deleteTask: (projectId: string, taskId: string) => void;
  updateMilestone: (projectId: string, milestoneId: string, data: Partial<ProjectMilestone>) => void;
  addMilestone: (projectId: string, milestone: ProjectMilestone) => void;
  deleteMilestone: (projectId: string, milestoneId: string) => void;
}

const defaultFilters: ProjectFilters = {
  hub: null,
  status: 'ALL',
  tags: [],
  search: '',
  sortBy: 'updatedAt',
  sortOrder: 'desc',
  showStarredOnly: false,
};

export const useProjectStore = create<ProjectState>()(
  persist(
    (set, get) => ({
      projects: [],
      currentProject: null,
      filters: defaultFilters,
      bulkSelection: { isBulkMode: false, selectedIds: new Set() },
      isLoading: false,
      error: null,
      setProjects: (projects) => set({ projects }),
      addProject: (project) => set((state) => ({ projects: [project, ...state.projects] })),
      updateProject: (id, data) => set((state) => ({
        projects: state.projects.map((p) => (p.id === id ? { ...p, ...data, updatedAt: new Date() } : p)),
        currentProject: state.currentProject?.id === id ? { ...state.currentProject, ...data, updatedAt: new Date() } : state.currentProject,
      })),
      deleteProject: (id) => set((state) => ({
        projects: state.projects.filter((p) => p.id !== id),
        currentProject: state.currentProject?.id === id ? null : state.currentProject,
      })),
      setCurrentProject: (currentProject) => set({ currentProject }),
      setFilters: (filters) => set((state) => ({ filters: { ...state.filters, ...filters } })),
      resetFilters: () => set({ filters: defaultFilters }),
      setLoading: (isLoading) => set({ isLoading }),
      setError: (error) => set({ error }),
      toggleBulkMode: () => set((state) => ({
        bulkSelection: { isBulkMode: !state.bulkSelection.isBulkMode, selectedIds: new Set() },
      })),
      toggleProjectSelection: (id) => set((state) => {
        const newSelected = new Set(state.bulkSelection.selectedIds);
        if (newSelected.has(id)) newSelected.delete(id);
        else newSelected.add(id);
        return { bulkSelection: { ...state.bulkSelection, selectedIds: newSelected } };
      }),
      selectAllProjects: () => set((state) => ({
        bulkSelection: {
          isBulkMode: true,
          selectedIds: new Set(state.projects.map((p) => p.id)),
        },
      })),
      clearSelection: () => set({ bulkSelection: { isBulkMode: false, selectedIds: new Set() } }),
      bulkArchive: () => set((state) => ({
        projects: state.projects.map((p) =>
          state.bulkSelection.selectedIds.has(p.id) ? { ...p, status: 'ARCHIVED' as ProjectStatus } : p
        ),
        bulkSelection: { isBulkMode: false, selectedIds: new Set() },
      })),
      bulkDelete: () => set((state) => ({
        projects: state.projects.filter((p) => !state.bulkSelection.selectedIds.has(p.id)),
        bulkSelection: { isBulkMode: false, selectedIds: new Set() },
      })),
      bulkAddTag: (tag) => set((state) => ({
        projects: state.projects.map((p) =>
          state.bulkSelection.selectedIds.has(p.id) && !p.tags.includes(tag)
            ? { ...p, tags: [...p.tags, tag] }
            : p
        ),
        bulkSelection: { isBulkMode: false, selectedIds: new Set() },
      })),
      updateTask: (projectId, taskId, data) => set((state) => ({
        projects: state.projects.map((p) =>
          p.id === projectId
            ? { ...p, tasks: p.tasks.map((t) => (t.id === taskId ? { ...t, ...data } : t)) }
            : p
        ),
        currentProject: state.currentProject?.id === projectId
          ? { ...state.currentProject, tasks: state.currentProject.tasks.map((t) => (t.id === taskId ? { ...t, ...data } : t)) }
          : state.currentProject,
      })),
      addTask: (projectId, task) => set((state) => ({
        projects: state.projects.map((p) =>
          p.id === projectId ? { ...p, tasks: [...p.tasks, task] } : p
        ),
        currentProject: state.currentProject?.id === projectId
          ? { ...state.currentProject, tasks: [...state.currentProject.tasks, task] }
          : state.currentProject,
      })),
      deleteTask: (projectId, taskId) => set((state) => ({
        projects: state.projects.map((p) =>
          p.id === projectId ? { ...p, tasks: p.tasks.filter((t) => t.id !== taskId) } : p
        ),
        currentProject: state.currentProject?.id === projectId
          ? { ...state.currentProject, tasks: state.currentProject.tasks.filter((t) => t.id !== taskId) }
          : state.currentProject,
      })),
      updateMilestone: (projectId, milestoneId, data) => set((state) => ({
        projects: state.projects.map((p) =>
          p.id === projectId
            ? { ...p, milestones: p.milestones.map((m) => (m.id === milestoneId ? { ...m, ...data } : m)) }
            : p
        ),
        currentProject: state.currentProject?.id === projectId
          ? { ...state.currentProject, milestones: state.currentProject.milestones.map((m) => (m.id === milestoneId ? { ...m, ...data } : m)) }
          : state.currentProject,
      })),
      addMilestone: (projectId, milestone) => set((state) => ({
        projects: state.projects.map((p) =>
          p.id === projectId ? { ...p, milestones: [...p.milestones, milestone] } : p
        ),
        currentProject: state.currentProject?.id === projectId
          ? { ...state.currentProject, milestones: [...state.currentProject.milestones, milestone] }
          : state.currentProject,
      })),
      deleteMilestone: (projectId, milestoneId) => set((state) => ({
        projects: state.projects.map((p) =>
          p.id === projectId ? { ...p, milestones: p.milestones.filter((m) => m.id !== milestoneId) } : p
        ),
        currentProject: state.currentProject?.id === projectId
          ? { ...state.currentProject, milestones: state.currentProject.milestones.filter((m) => m.id !== milestoneId) }
          : state.currentProject,
      })),
    }),
    {
      name: 'project-storage',
      partialize: (state) => ({
        filters: state.filters,
        bulkSelection: { isBulkMode: false, selectedIds: new Set() },
      }),
    }
  )
);