'use client';

import { useEffect, useState } from 'react';
import { useT } from '@/lib/i18n';

interface Lead {
  id?: string; code?: string; clientName?: string; contactPerson?: string;
  serviceType?: string; brief?: string; status?: string; phase?: string; createdAt?: string;
}

const inputCls =
  'w-full rounded-xl border border-white/10 bg-white/5 px-3 py-2 text-sm text-white outline-none transition placeholder:text-white/30 focus:border-turquoise/50';

export default function CrmPage() {
  const t = useT();
  const [leads, setLeads] = useState<Lead[]>([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [ok, setOk] = useState(false);
  const [form, setForm] = useState({ clientName: '', contactPerson: '', serviceType: '', brief: '' });

  async function load() {
    try {
      const r = await fetch('/api/leads');
      const d = await r.json();
      setLeads(Array.isArray(d) ? d : []);
    } catch {
      setLeads([]);
    } finally {
      setLoading(false);
    }
  }
  useEffect(() => { load(); }, []);

  async function submit() {
    if (!form.clientName.trim() || busy) return;
    setBusy(true);
    try {
      const r = await fetch('/api/leads', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      });
      if (r.ok) {
        setOk(true);
        setForm({ clientName: '', contactPerson: '', serviceType: '', brief: '' });
        await load();
        setTimeout(() => setOk(false), 4000);
      }
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-6xl py-8">
      <header className="mb-8">
        <h1 className="text-2xl font-black text-white md:text-3xl">{t('crm.title')}</h1>
        <p className="mt-2 text-sm text-white/60">{t('crm.subtitle')}</p>
        <div className="mt-4 flex flex-wrap gap-3 text-xs">
          <span className="rounded-full border border-turquoise/30 bg-turquoise/10 px-3 py-1 font-bold text-turquoise">
            {loading ? '…' : leads.length} {t('crm.leads_count')}
          </span>
        </div>
      </header>

      <div className="grid gap-6 lg:grid-cols-[380px_1fr]">
        {/* New lead form */}
        <section className="glass-card h-fit rounded-2xl p-5">
          <h2 className="mb-4 text-sm font-bold text-white">{t('crm.new_lead')}</h2>
          {ok && (
            <div className="mb-3 rounded-xl border border-turquoise/30 bg-turquoise/10 px-3 py-2 text-xs text-turquoise">
              {t('crm.created_ok')}
            </div>
          )}
          <div className="space-y-3">
            <input className={inputCls} placeholder={t('crm.client_name')} value={form.clientName} onChange={(e) => setForm({ ...form, clientName: e.target.value })} />
            <input className={inputCls} placeholder={t('crm.contact')} value={form.contactPerson} onChange={(e) => setForm({ ...form, contactPerson: e.target.value })} />
            <input className={inputCls} placeholder={t('crm.service')} value={form.serviceType} onChange={(e) => setForm({ ...form, serviceType: e.target.value })} />
            <textarea className={`${inputCls} min-h-[80px]`} placeholder={t('crm.brief')} value={form.brief} onChange={(e) => setForm({ ...form, brief: e.target.value })} />
            <button
              onClick={submit}
              disabled={busy || !form.clientName.trim()}
              className="w-full rounded-xl bg-turquoise px-4 py-2.5 text-sm font-bold text-midnight transition hover:brightness-110 disabled:opacity-40"
            >
              {t('crm.submit')}
            </button>
          </div>
        </section>

        {/* Pipeline */}
        <section>
          <h2 className="mb-4 text-sm font-bold text-white">{t('crm.pipeline_title')}</h2>
          {loading ? (
            <p className="text-sm text-white/40">{t('common.loading')}</p>
          ) : leads.length === 0 ? (
            <p className="glass-card rounded-xl p-6 text-center text-sm text-white/50">{t('crm.no_leads')}</p>
          ) : (
            <div className="grid gap-3">
              {leads.map((l, i) => (
                <article key={l.id ?? i} className="glass-card flex flex-wrap items-center justify-between gap-3 rounded-xl p-4">
                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      <h3 className="text-sm font-bold text-white">{l.clientName || '—'}</h3>
                      {l.status && (
                        <span className="rounded-full bg-white/10 px-2 py-0.5 text-[10px] text-white/70">{l.status}</span>
                      )}
                    </div>
                    <p className="mt-1 truncate text-xs text-white/50">
                      {l.contactPerson || '—'}{l.serviceType ? ` · ${l.serviceType}` : ''}
                    </p>
                    {l.brief && <p className="mt-1 line-clamp-2 text-[11px] text-white/40">{l.brief}</p>}
                  </div>
                  <div className="text-end text-[10px] text-white/40">
                    {l.code && <div className="font-mono text-turquoise/80">{l.code}</div>}
                    {l.phase && <div>{t('crm.phase')}: {l.phase}</div>}
                    {l.createdAt && <div>{new Date(l.createdAt).toLocaleDateString()}</div>}
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}