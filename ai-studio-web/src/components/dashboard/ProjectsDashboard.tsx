'use client';

/**
 * ProjectsDashboard — fully operational, DB-backed project management.
 * Loads real projects from the Express database (GET /api/projects),
 * creates via the dialog (POST), deletes (DELETE), exports JSON.
 * Fully bilingual (FA/EN) via useT().
 */
import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import CreateProjectDialog from '@/components/dashboard/CreateProjectDialog';
import { PhasePipeline } from '@/components/dashboard/PhasePipeline';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Search, Plus, Trash2, Download, RefreshCw, FolderKanban, GitBranch } from 'lucide-react';
import { useT } from '@/lib/i18n';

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

export function ProjectsDashboard() {
  const t = useT();
  const [projects, setProjects] = useState<BackendProject[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [search, setSearch] = useState('');
  const [showCreate, setShowCreate] = useState(false);
  const [deleting, setDeleting] = useState<string | null>(null);

  // Keep latest `t` in a ref so `load` stays referentially stable.
  // (An unstable `load` here caused an infinite fetch/render loop = dashboard flicker.)
  const tRef = useRef(t);
  tRef.current = t;

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await (await fetch('/api/projects')).json();
      setProjects(Array.isArray(data) ? data : []);
    } catch {
      setError(tRef.current('proj.load_error'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void load(); }, [load]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return projects;
    return projects.filter((p) =>
      [p.title, p.code, p.client, p.currentPhaseName, p.description]
        .some((v) => (v ?? '').toLowerCase().includes(q)),
    );
  }, [projects, search]);

  async function handleDelete(p: BackendProject) {
    if (deleting) return;
    if (!window.confirm(t('proj.delete_confirm', 'Delete?').replace('{title}', p.title))) return;
    setDeleting(p.id);
    try {
      const res = await fetch(`/api/projects/${p.id}`, { method: 'DELETE' });
      if (res.ok) setProjects((prev) => prev.filter((x) => x.id !== p.id));
      else setError(t('proj.delete_error'));
    } catch {
      setError(t('proj.delete_error'));
    } finally {
      setDeleting(null);
    }
  }

  function handleExport(p: BackendProject) {
    const blob = new Blob([JSON.stringify(p, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${p.code || p.id}.json`;
    a.click();
    URL.revokeObjectURL(url);
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="flex items-center gap-2 text-2xl font-black text-text-primary">
            <FolderKanban className="h-6 w-6 text-turquoise" />
            {t('dash.projects')}
          </h1>
          <p className="mt-1 text-sm text-text-secondary">
            {loading ? t('common.loading') : `${filtered.length} / ${projects.length} ${t('dash.count_of')}`}
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          <button
            onClick={() => void load()}
            className="flex items-center gap-2 rounded-xl border border-white/10 px-3 py-2 text-sm text-white/70 transition hover:bg-white/10 hover:text-white"
          >
            <RefreshCw className="h-4 w-4" /> {t('proj.refresh')}
          </button>
          <button
            onClick={() => setShowCreate(true)}
            className="flex items-center gap-2 rounded-xl bg-turquoise px-4 py-2 text-sm font-black text-midnight shadow-[0_0_18px_rgba(45,212,191,0.35)] transition hover:brightness-110"
          >
            <Plus className="h-4 w-4" /> {t('dash.new_project')}
          </button>
        </div>
      </div>

      <div className="relative max-w-md">
        <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-white/30" />
        <input
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder={t('proj.search_placeholder')}
          className="w-full rounded-xl border border-white/10 bg-white/5 py-2.5 pl-10 pr-4 text-sm text-white outline-none transition placeholder:text-white/30 focus:border-turquoise/50"
        />
      </div>

      {error && (
        <div className="rounded-xl border border-red-400/30 bg-red-400/10 px-4 py-3 text-sm font-bold text-red-300">{error}</div>
      )}

      {loading ? (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {[1, 2, 3].map((i) => <Card key={i} className="h-40 animate-pulse" />)}
        </div>
      ) : filtered.length === 0 ? (
        <Card className="p-10 text-center">
          <FolderKanban className="mx-auto mb-3 h-10 w-10 text-white/20" />
          <p className="font-bold text-text-primary">{t('dash.no_projects')}</p>
          <p className="mt-1 text-sm text-text-secondary">{t('dash.start_first')}</p>
          <button
            onClick={() => setShowCreate(true)}
            className="mt-4 rounded-xl bg-turquoise px-4 py-2 text-sm font-black text-midnight transition hover:brightness-110"
          >
            <Plus className="mr-1 inline h-4 w-4" /> {t('dash.new_project')}
          </button>
        </Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {filtered.map((p) => {
            const gates = p.stageGates ?? [];
            const passed = gates.filter((g) => g.status === 'passed').length;
            const progress = p.progress ?? 0;
            return (
              <Card key={p.id} variant="interactive" className="group relative flex flex-col p-5">
                <div className="mb-2 flex items-start justify-between gap-2">
                  <div className="min-w-0">
                    <div className="mb-1 font-mono text-[10px] tracking-wider text-turquoise/80">{p.code}</div>
                    <h3 className="truncate font-semibold text-text-primary">{p.title}</h3>
                    {p.client && <p className="mt-0.5 truncate text-xs text-text-secondary">{p.client}</p>}
                  </div>
                  <Badge variant="neutral" className="shrink-0 whitespace-nowrap">{progress}%</Badge>
                </div>
                <div className="mb-3 flex items-center gap-2 text-xs text-text-secondary">
                  <GitBranch className="h-3.5 w-3.5 text-copper" />
                  <span className="truncate">{p.currentPhaseName ?? '—'}</span>
                </div>
                <div className="mb-4">
                  <div className="mb-2 flex items-center justify-between text-[10px] text-text-muted">
                    <span>{t('proj.gates')}: {passed}/{gates.length}</span>
                    <span>{p.track ?? ''}</span>
                  </div>
                  <PhasePipeline progress={progress} />
                </div>
                {p.tasks && p.tasks.length > 0 && (
                  <div className="mb-4 text-[11px] text-text-muted">
                    {t('proj.tasks')}: {p.tasks.filter((x) => x.status === 'done').length}/{p.tasks.length}
                  </div>
                )}
                <div className="mt-auto flex items-center justify-between border-t border-border pt-3">
                  <span className="text-[10px] text-text-muted">
                    {p.createdAt ? new Date(p.createdAt).toLocaleDateString('fa-IR') : ''}
                  </span>
                  <div className="flex items-center gap-1">
                    <button
                      onClick={() => handleExport(p)}
                      title={t('proj.export')}
                      className="rounded-lg p-2 text-text-secondary transition hover:bg-surface-hover hover:text-text-primary"
                    >
                      <Download className="h-4 w-4" />
                    </button>
                    <button
                      onClick={() => void handleDelete(p)}
                      disabled={deleting === p.id}
                      title={t('proj.delete')}
                      className="rounded-lg p-2 text-text-secondary transition hover:bg-error/10 hover:text-error disabled:opacity-40"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              </Card>
            );
          })}
        </div>
      )}

      <CreateProjectDialog open={showCreate} onClose={() => { setShowCreate(false); void load(); }} />
    </div>
  );
}