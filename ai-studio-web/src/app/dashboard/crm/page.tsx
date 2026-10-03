'use client';

import { useState } from 'react';
import { useT } from '@/lib/i18n';
import { useLeads } from '@/hooks/useLeads';
import { apiClient } from '@/lib/apiClient';

const inputCls =
  'w-full rounded-xl border border-white/10 bg-white/5 px-3 py-2 text-sm text-white outline-none transition placeholder:text-white/30 focus:border-turquoise/50';

export default function CrmPage() {
  const t = useT();
  const { leads, loading, error } = useLeads();

  const [form, setForm] = useState({
    clientName: '',
    contactPerson: '',
    serviceType: '',
    brief: '',
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.clientName.trim()) return;
    try {
      await apiClient.createLead(form);
      setForm({ clientName: '', contactPerson: '', serviceType: '', brief: '' });
    } catch (err) {
      console.error('Failed to create lead:', err);
    }
  };
};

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
          {error && (
            <div className="mb-3 rounded-xl border border-red-400/30 bg-red-400/10 px-4 py-2 text-sm font-bold text-red-300">
              {error}
            </div>
          )}
          <form onSubmit={handleSubmit} className="space-y-3">
            <div>
              <label className="mb-1 block text-xs font-bold text-white/70">{t('crm.client_name')}</label>
              <input className={inputCls} placeholder={t('crm.client_name')} value={form.clientName} onChange={(e) => setForm({ ...form, clientName: e.target.value })} required />
            </div>
            <div>
              <label className="mb-1 block text-xs font-bold text-white/70">{t('crm.contact')}</label>
              <input className={inputCls} placeholder={t('crm.contact')} value={form.contactPerson} onChange={(e) => setForm({ ...form, contactPerson: e.target.value })} required />
            </div>
            <div>
              <label className="mb-1 block text-xs font-bold text-white/70">{t('crm.service')}</label>
              <input className={inputCls} placeholder={t('crm.service')} value={form.serviceType} onChange={(e) => setForm({ ...form, serviceType: e.target.value })} required />
            </div>
            <div>
              <label className="mb-1 block text-xs font-bold text-white/70">{t('crm.brief')}</label>
              <textarea className={`${inputCls} min-h-[80px]`} placeholder={t('crm.brief')} value={form.brief} onChange={(e) => setForm({ ...form, brief: e.target.value })} />
            </div>
            <button type="submit" className="w-full rounded-xl bg-turquoise px-4 py-2.5 text-sm font-bold text-midnight transition hover:brightness-110">
              {t('crm.submit')}
            </button>
          </form>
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
                    <p className="mt-1 truncate text-xs text-white/50"><span className="whitespace-nowrap inline-block">{l.contactPerson || '—'}</span>{l.serviceType ? ` · ${l.serviceType}` : ''}</p>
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