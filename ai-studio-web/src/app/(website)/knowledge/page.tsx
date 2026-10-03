'use client';

import { useEffect, useState } from 'react';
import { useT } from '@/lib/i18n';
import { apiClient } from '@/lib/apiClient';

interface RagHit { title: string; section: string; source: string; score: number; content: string }
interface Doc { id: string; filename: string; title: string; category: string; wordCount: number; readingTimeMin: number; sizeBytes: number }

export default function KnowledgePage() {
  const t = useT();
  const [q, setQ] = useState('');
  const [hits, setHits] = useState<RagHit[]>([]);
  const [searched, setSearched] = useState(false);
  const [busy, setBusy] = useState(false);
  const [stats, setStats] = useState<{ documents?: number; chunks?: number; sources?: number } | null>(null);
  const [docs, setDocs] = useState<Doc[]>([]);

  useEffect(() => {
    apiClient.getGovernanceDocuments()
      .then(({ data }) => {
        setDocs(Array.isArray(data) ? data : []);
      })
      .catch(() => {
        setDocs([]);
      });
  }, []);

  async function search() {
    const query = q.trim();
    if (!query || busy) return;
    setBusy(true);
    try {
      const { data } = await apiClient.searchKnowledge(query, 6);
      setHits(Array.isArray(data?.results) ? data.results : []);
      if (data?.stats) {
        setStats({
          documents: data.stats.documents,
          chunks: data.stats.chunks,
        });
      }
      setSearched(true);
    } catch {
      setHits([]);
      setSearched(true);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="mx-auto max-w-6xl py-8">
      <header className="mb-8 text-center">
        <div className="mb-2 inline-block rounded-full border border-turquoise/30 bg-turquoise/10 px-3 py-1 text-xs text-turquoise">
          RAG · Scripts/ · Qwen 2.5
        </div>
        <h1 className="text-3xl font-black text-white md:text-4xl">{t('knowledge.title')}</h1>
        <p className="mx-auto mt-3 max-w-2xl text-sm leading-7 text-white/60">{t('knowledge.subtitle')}</p>
        {stats && (
          <div className="mt-4 flex flex-wrap items-center justify-center gap-3 text-xs text-white/60">
            <span className="rounded-full border border-white/10 bg-white/5 px-3 py-1">{stats.documents ?? '—'} {t('knowledge.docs_count')}</span>
            <span className="rounded-full border border-white/10 bg-white/5 px-3 py-1">{stats.chunks ?? '—'} chunks</span>
            <span className="rounded-full border border-white/10 bg-white/5 px-3 py-1">{stats.sources ?? '—'} sources</span>
          </div>
        )}
      </header>

      {/* RAG Search */}
      <section className="mb-10">
        <div className="flex gap-2">
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            onKeyDown={(e) => { if (e.key === 'Enter') search(); }}
            placeholder={t('knowledge.search_placeholder')}
            className="flex-1 rounded-xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-white outline-none transition placeholder:text-white/30 focus:border-turquoise/50"
          />
          <button
            onClick={search}
            disabled={busy || !q.trim()}
            className="rounded-xl bg-turquoise px-5 py-3 text-sm font-bold text-midnight transition hover:brightness-110 disabled:opacity-40"
          >
            {t('knowledge.search_btn')}
          </button>
        </div>

        {searched && hits.length === 0 && (
          <p className="mt-4 rounded-xl border border-white/10 bg-white/5 p-4 text-sm text-white/60">{t('knowledge.no_results')}</p>
        )}

        <div className="mt-4 grid gap-3">
          {hits.map((h, i) => (
            <article key={i} className="glass-card rounded-xl p-4">
              <div className="mb-2 flex flex-wrap items-center gap-2 text-[11px]">
                <span className="rounded-full bg-turquoise/15 px-2 py-0.5 font-bold text-turquoise">#{i + 1} · {(h.score ?? 0).toFixed(3)}</span>
                <span className="rounded-full border border-white/10 bg-white/5 px-2 py-0.5 text-white/60">{h.source}{h.section ? ` / ${h.section}` : ''}</span>
              </div>
              <h3 className="text-sm font-bold text-white">{h.title || '—'}</h3>
              <p className="mt-1 line-clamp-3 text-[13px] leading-6 text-white/60">{(h.content ?? '').slice(0, 300)}…</p>
            </article>
          ))}
        </div>
      </section>

      {/* Document catalog */}
      <section>
        <h2 className="mb-1 text-xl font-bold text-white">{t('knowledge.catalog_title')}</h2>
        <p className="mb-4 text-xs text-white/50">{t('knowledge.catalog_desc')}</p>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {docs.map((d) => (
            <article key={d.id ?? d.filename} className="glass-card rounded-xl p-4 transition hover:border-turquoise/30">
              <div className="mb-2 text-[10px] font-bold uppercase tracking-wider text-turquoise/80">{d.category}</div>
              <h3 className="text-[13px] font-bold leading-5 text-white">{d.title || d.filename}</h3>
              <div className="mt-3 flex items-center gap-2 text-[10px] text-white/40">
                <span>{d.wordCount} words</span>
                <span>·</span>
                <span>{d.readingTimeMin} {t('knowledge.reading_min')}</span>
              </div>
            </article>
          ))}
        </div>
        {docs.length === 0 && (
          <p className="mt-2 text-sm text-white/40">{t('common.loading')}</p>
        )}
      </section>
    </div>
  );
}