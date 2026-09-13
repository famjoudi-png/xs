'use client';

/**
 * X Studio — Resident AI Assistant widget.
 * Floating launcher + compact chat panel wired to the existing /api/ai
 * pipeline (Query Router → RAG / Web Search → Qwen). Bilingual via useT().
 * Route badges show the answering source (Internal KB / Web / Hybrid / General).
 */
import { useEffect, useRef, useState } from 'react';
import { useT } from '@/lib/i18n';

interface Msg {
  role: 'user' | 'assistant';
  content: string;
  route?: string;
}

const ROUTE_STYLES: Record<string, string> = {
  X_STUDIO_KNOWLEDGE: 'bg-turquoise/15 text-turquoise border-turquoise/30',
  WEB_REQUIRED: 'bg-orange/15 text-orange border-orange/30',
  HYBRID: 'bg-purple/15 text-purple border-purple/30',
  GENERAL_KNOWLEDGE: 'bg-white/10 text-white/70 border-white/20',
  NO_SEARCH: 'bg-white/10 text-white/70 border-white/20',
};

export function AiAssistantWidget() {
  const t = useT();
  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState<Msg[]>([]);
  const [input, setInput] = useState('');
  const [busy, setBusy] = useState(false);
  const listRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (open && messages.length === 0) {
      setMessages([{ role: 'assistant', content: t('assistant.greeting') }]);
    }
  }, [open]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    listRef.current?.scrollTo({ top: listRef.current.scrollHeight, behavior: 'smooth' });
  }, [messages, busy]);

  // Global shortcuts: Ctrl+I / Cmd+I toggles the assistant; custom event
  // 'xstudio:assistant' opens it (used by NavDrawer and other entry points).
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'i') {
        e.preventDefault();
        setOpen((v) => !v);
      }
    };
    const onEvt = () => setOpen(true);
    window.addEventListener('keydown', onKey);
    window.addEventListener('xstudio:assistant', onEvt);
    return () => {
      window.removeEventListener('keydown', onKey);
      window.removeEventListener('xstudio:assistant', onEvt);
    };
  }, []);

  async function send() {
    const text = input.trim();
    if (!text || busy) return;
    const history = messages.map((m) => ({ role: m.role, content: m.content }));
    setMessages((prev) => [...prev, { role: 'user', content: text }]);
    setInput('');
    setBusy(true);
    try {
      const res = await fetch('/api/ai/', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ messages: [...history, { role: 'user', content: text }] }),
      });
      const data = await res.json();
      if (data?.content) {
        setMessages((prev) => [...prev, { role: 'assistant', content: data.content, route: data.route }]);
      } else {
        setMessages((prev) => [...prev, { role: 'assistant', content: data?.error ?? t('assistant.error') }]);
      }
    } catch {
      setMessages((prev) => [...prev, { role: 'assistant', content: t('assistant.error') }]);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div style={{ position: 'fixed', insetInlineEnd: '1.25rem', bottom: '1.25rem', zIndex: 60 }}>
      {open && (
        <div
          className="mb-3 flex w-[min(92vw,380px)] flex-col overflow-hidden rounded-2xl border border-white/10 bg-midnight/95 shadow-[0_20px_60px_-15px_rgba(0,0,0,0.7)] backdrop-blur-xl"
          role="dialog"
          aria-label={t('assistant.title')}
        >
          <div className="flex items-start justify-between gap-2 bg-gradient-to-l from-turquoise/20 via-graphite/10 to-transparent p-4">
            <div>
              <div className="text-sm font-bold text-white">{t('assistant.title')}</div>
              <div className="mt-0.5 text-[11px] text-white/50">{t('assistant.subtitle')}</div>
            </div>
            <button
              onClick={() => setOpen(false)}
              className="rounded-lg border border-white/10 px-2 py-1 text-xs text-white/60 transition hover:bg-white/10 hover:text-white"
              aria-label={t('assistant.close')}
            >
              ✕
            </button>
          </div>

          <div ref={listRef} className="flex max-h-[52vh] min-h-[240px] flex-col gap-2 overflow-y-auto px-4 py-3">
            {messages.map((m, i) => (
              <div key={i} className={m.role === 'user' ? 'flex justify-end' : 'flex justify-start'}>
                <div className="max-w-[85%]">
                  {m.role === 'assistant' && m.route && (
                    <span className={`mb-1 inline-block rounded-full border px-2 py-0.5 text-[10px] ${ROUTE_STYLES[m.route] ?? ROUTE_STYLES.GENERAL_KNOWLEDGE}`}>
                      {t(`assistant.route.${m.route}`, m.route)}
                    </span>
                  )}
                  <div
                    className={
                      m.role === 'user'
                        ? 'rounded-2xl bg-turquoise/20 px-3 py-2 text-[13px] leading-6 text-white'
                        : 'rounded-2xl border border-white/10 bg-white/5 px-3 py-2 text-[13px] leading-6 text-white/90'
                    }
                  >
                    {m.content}
                  </div>
                </div>
              </div>
            ))}
            {busy && <div className="text-[12px] text-white/40">{t('assistant.thinking')}</div>}
          </div>

          <div className="flex items-center gap-2 border-t border-white/10 p-3">
            <input
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter') send(); }}
              placeholder={t('assistant.placeholder')}
              className="flex-1 rounded-xl border border-white/10 bg-white/5 px-3 py-2 text-[13px] text-white outline-none transition placeholder:text-white/30 focus:border-turquoise/50"
            />
            <button
              onClick={send}
              disabled={busy || !input.trim()}
              className="rounded-xl bg-turquoise px-3 py-2 text-[13px] font-bold text-midnight transition hover:brightness-110 disabled:opacity-40"
            >
              ➤
            </button>
          </div>
        </div>
      )}

      <button
        onClick={() => setOpen((v) => !v)}
        aria-label={open ? t('assistant.close') : t('assistant.open')}
        title={t('دستیار هوشمند — Ctrl+I', 'AI Assistant — Ctrl+I')}
        className="group relative flex h-14 w-14 items-center justify-center rounded-full bg-gradient-to-br from-turquoise to-graphite shadow-[0_10px_30px_-8px_rgba(45,212,191,0.55)] ring-1 ring-turquoise/40 transition-all duration-300 hover:scale-110 hover:shadow-[0_14px_40px_-8px_rgba(45,212,191,0.75)]"
      >
        <span className="text-2xl text-midnight transition group-hover:rotate-12">{open ? '✕' : '✦'}</span>
        {!open && (
          <span className="absolute -top-1 -end-1 rounded-md border border-turquoise/40 bg-midnight px-1 py-0.5 text-[8px] font-black text-turquoise">
            Ctrl+I
          </span>
        )}
      </button>
    </div>
  );
}