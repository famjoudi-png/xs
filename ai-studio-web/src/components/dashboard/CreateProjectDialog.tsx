'use client';

/**
 * CreateProjectDialog — working "new project" flow for the dashboard.
 * Creates a real record via POST /api/projects (Express DB); the parent
 * refreshes its list. Fully bilingual (FA/EN) via useT().
 */
import { useEffect, useState } from 'react';
import { useT } from '@/lib/i18n';
import { apiClient } from '@/lib/apiClient';

interface CreateProjectDialogProps {
  open: boolean;
  onClose: () => void;
}

export default function CreateProjectDialog({ open, onClose }: CreateProjectDialogProps) {
  const t = useT();
  const [name, setName] = useState('');
  const [hub, setHub] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [done, setDone] = useState(false);

  useEffect(() => {
    if (open) {
      setName('');
      setHub('');
      setError(null);
      setDone(false);
    }
  }, [open]);

  if (!open) return null;

  const submit = async () => {
    const trimmed = name.trim();
    if (!trimmed) {
      setError(t('proj.name_required'));
      return;
    }
    setBusy(true);
    setError(null);
    try {
      await apiClient.createProject({
        name: trimmed,
        title: trimmed,
        description: hub ? `Hub: ${hub}` : t('proj.created_from_dash'),
        status: 'planning',
        hub,
      });
      setDone(true);
      setTimeout(() => onClose(), 700);
    } catch {
      setError(t('proj.create_error'));
    } finally {
      setBusy(false);
    }
  };

  const hubOptions = [
    { label: t('proj.hub_default'), value: '' },
    { label: t('hub.X_AI_LAB'), value: 'X_AI_LAB' },
    { label: t('hub.X_MEDIA'), value: 'X_MEDIA' },
    { label: t('hub.X_CREATIVE'), value: 'X_CREATIVE' },
    { label: t('hub.X_DIGITAL'), value: 'X_DIGITAL' },
  ];

  return (
    <div className="fixed inset-0 z-[100] flex items-center justify-center p-4">
      <div className="absolute inset-0 bg-black/70 backdrop-blur-sm" onClick={busy ? undefined : onClose} />
      <div className="relative z-10 w-full max-w-md rounded-2xl border border-white/10 bg-[#0d1220] p-6 shadow-2xl">
        <h2 className="mb-1 text-lg font-black text-white">{t('dash.create_project')}</h2>
        <p className="mb-4 text-xs text-white/50">{t('proj.dialog_hint')}</p>

        {done ? (
          <div className="rounded-xl border border-turquoise/30 bg-turquoise/10 px-4 py-3 text-sm font-bold text-turquoise">
            ✅ {t('dash.created_ok')}
          </div>
        ) : (
          <div className="space-y-3">
            <div>
              <label className="mb-1 block text-xs font-bold text-white/70">{t('proj.name_label')}</label>
              <input
                autoFocus
                value={name}
                onChange={(e) => setName(e.target.value)}
                onKeyDown={(e) => { if (e.key === 'Enter' && !busy) void submit(); }}
                placeholder={t('proj.name_placeholder')}
                className="w-full rounded-xl border border-white/10 bg-white/5 px-3.5 py-2.5 text-sm text-white outline-none transition-colors placeholder:text-white/30 focus:border-turquoise/60"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-bold text-white/70">{t('proj.hub_label')}</label>
              <select
                value={hub}
                onChange={(e) => setHub(e.target.value)}
                className="w-full rounded-xl border border-white/10 bg-white/5 px-3.5 py-2.5 text-sm text-white outline-none focus:border-turquoise/60"
              >
                {hubOptions.map((h) => (
                  <option key={h.value} value={h.value} className="bg-[#0d1220]">{h.label}</option>
                ))}
              </select>
            </div>

            {error && (
              <div className="rounded-xl border border-red-400/30 bg-red-400/10 px-3.5 py-2.5 text-xs font-bold text-red-300">
                {error}
              </div>
            )}

            <div className="flex justify-end gap-2 pt-1">
              <button
                type="button"
                onClick={onClose}
                disabled={busy}
                className="rounded-xl border border-white/10 px-4 py-2 text-sm font-bold text-white/70 transition-colors hover:text-white disabled:opacity-50"
              >
                {t('common.cancel')}
              </button>
              <button
                type="button"
                onClick={() => void submit()}
                disabled={busy}
                className="rounded-xl bg-gradient-to-r from-turquoise to-emerald-400 px-5 py-2 text-sm font-black text-[#0a0e1a] shadow-[0_0_18px_rgba(45,212,191,0.35)] transition-all hover:brightness-110 disabled:opacity-60"
              >
                {busy ? t('proj.creating') : t('proj.create_btn')}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}