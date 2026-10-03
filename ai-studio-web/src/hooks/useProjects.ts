/**
 * X Studio — Projects Hook (Phase 18)
 *
 * Single source of truth for project data. Uses apiClient (auto-auth).
 * Replaces: raw fetch('/api/projects') in ProjectsDashboard.tsx.
 */

import { useEffect, useState } from 'react';
import { apiClient } from '@/lib/apiClient';

interface BackendProject {
  id: string;
  code: string;
  title: string;
  client?: string;
  description?: string;
  hubId?: string;
  currentPhaseName?: string;
  track?: string;
  progress?: number;
  tasks?: Array<{ id: string; title: string; status: string }>;
  stageGates?: Array<{ gate: number; name: string; status: string }>;
  createdAt?: string;
}

export function useProjects() {
  const [projects, setProjects] = useState<BackendProject[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    try {
      setLoading(true);
      setError(null);
      const { data } = await apiClient.getProjects();
      setProjects(Array.isArray(data) ? data : []);
    } catch (err: any) {
      setError(err?.message || 'Failed to load projects');
      setProjects([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  const createProject = async (data: Parameters<typeof apiClient.createProject>[0]) => {
    const result = await apiClient.createProject(data);
    await load();
    return result;
  };

  const deleteProject = async (id: string) => {
    await apiClient.deleteProject(id);
    setProjects((prev) => prev.filter((p) => p.id !== id));
  };

  return { projects, loading, error, createProject, deleteProject, refresh: load };
}