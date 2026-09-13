'use client';

/**
 * NavDrawer — slide-in navigation panel with live search (Ctrl+K).
 * Groups: website pages, AI tools, dashboard/CRM, enterprise portals
 * (OS/CMS/ERP). RTL/LTR aware, Esc to close, opens via event
 * 'xstudio:drawer' from anywhere (TopNav / floating edge tab).
 */
import { useEffect, useMemo, useRef, useState } from 'react';
import { useRouter } from 'next/navigation';
import { Search, X, ArrowLeftRight, Sparkles } from 'lucide-react';
import { useLang } from '@/lib/i18n';

interface NavEntry { fa: string; en: string; href: string; group: string; portal?: boolean }

const ENTRIES: NavEntry[] = [
  { fa: 'خانه', en: 'Home', href: '/', group: 'site' },
  { fa: 'ایکس هاب‌ها', en: 'X Hubs', href: '/hubs/', group: 'site' },
  { fa: 'نکسوس', en: 'Nexus', href: '/nexus/', group: 'site' },
  { fa: 'ایکس نتورک', en: 'X Network', href: '/network/', group: 'site' },
  { fa: 'نمونه‌کارها', en: 'Portfolio', href: '/portfolio/', group: 'site' },
  { fa: 'مشتریان', en: 'Clients', href: '/clients/', group: 'site' },
  { fa: 'دانش‌نامه', en: 'Knowledge Base', href: '/knowledge/', group: 'site' },
  { fa: 'ارتباط با ما', en: 'Contact Us', href: '/contact/', group: 'site' },
  { fa: 'چت هوش مصنوعی', en: 'AI Chat', href: '/chat/', group: 'ai' },
  { fa: 'ریمیکسر', en: 'AI Remixer', href: '/remixer/', group: 'ai' },
  { fa: 'داشبورد', en: 'Dashboard', href: '/dashboard/', group: 'dash' },
  { fa: 'پروژه‌ها', en: 'Projects', href: '/dashboard/projects/', group: 'dash' },
  { fa: 'CRM مشتریان', en: 'CRM Pipeline', href: '/dashboard/crm/', group: 'dash' },
  { fa: 'استودیو اواس — دسکتاپ سازمانی', en: 'Studio OS — Enterprise Desktop', href: '/os', group: 'portal', portal: true },
  { fa: 'سیستم مدیریت محتوا', en: 'Headless CMS', href: '/cms', group: 'portal', portal: true },
  { fa: 'برنامه‌ریزی منابع سازمانی', en: 'ERP Suite', href: '/erp', group: 'portal', portal: true },
];

const GROUP_LABELS: Record<string, { fa: string; en: string }> = {
  site: { fa: 'صفحات سایت', en: 'Website' },
  ai: { fa: 'ابزارهای هوش مصنوعی', en: 'AI Tools' },
  dash: { fa: 'داشبورد و مدیریت', en: 'Dashboard & Management' },
  portal: { fa: 'پورتال‌های سازمانی', en: 'Enterprise Portals' },
};

const PORTAL_STYLE: Record<string, string> = {
  '/os': 'from-amber-500/20 to-amber-300/5 border-amber-400/40 text-amber-300',
  '/cms': 'from-teal-500/20 to-teal-300/5 border-teal-400/40 text-teal-300',
  '/erp': 'from-violet-500/20 to-violet-300/5 border-violet-400/40 text-violet-300',
};

export default function NavDrawer() {
  const lang = useLang((s) => s.lang);
  const router = useRouter();
  const [open, setOpen] = useState(false);
  const [q, setQ] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);

  const t = (fa: string, en: string) => (lang === 'fa' ? fa : en);

  // Global shortcuts: Ctrl+K / Cmd+K toggles; Esc closes; custom event opens.
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault();
        setOpen((v) => !v);
      } else if (e.key === 'Escape') {
        setOpen(false);
      }
    };
    const onEvt = () => setOpen(true);
    window.addEventListener('keydown', onKey);
    window.addEventListener('xstudio:drawer', onEvt);
    return () => {
      window.removeEventListener('keydown', onKey);
      window.removeEventListener('xstudio:drawer', onEvt);
    };
  }, []);

  useEffect(() => {
    if (open) setTimeout(() => inputRef.current?.focus(), 80);
    else setQ('');
  }, [open]);

  const results = useMemo(() => {
    const needle = q.trim().toLowerCase();
    if (!needle) return ENTRIES;
    return ENTRIES.filter(
      (e) =>
        e.fa.toLowerCase().includes(needle) ||
        e.en.toLowerCase().includes(needle) ||
        e.href.toLowerCase().includes(needle)
    );
  }, [q]);

  const go = (href: string) => {
    setOpen(false);
    router.push(href);
  };

  const grouped = ['site', 'ai', 'dash', 'portal']
    .map((g) => ({ g, items: results.filter((r) => r.group === g) }))
    .filter(({ items }) => items.length > 0);

  return (
    <>
      {/* Floating edge tab (always visible) */}
      <button
        type="button"
        onClick={() => setOpen(true)}
        aria-label={t('همه دسترسی‌ها', 'Quick access')}
        title={t('همه دسترسی‌ها — Ctrl+K', 'Quick access — Ctrl+K')}
        className="fixed top-1/2 z-40 -translate-y-1/2 rounded-e-2xl border border-white/10 bg-[#0a0e1a]/80 px-1.5 py-4 text-turquoise shadow-[0_0_18px_rgba(45,212,191,0.25)] backdrop-blur transition-all duration-300 hover:bg-turquoise/20 hover:text-white start-0"
      >
        <span className="block rotate-90 whitespace-nowrap text-[10px] font-black tracking-widest">
          {t('دسترسی سریع', 'QUICK ACCESS')}
        </span>
      </button>

      {/* Backdrop */}
      <div
        onClick={() => setOpen(false)}
        className={`fixed inset-0 z-[70] bg-black/60 backdrop-blur-sm transition-opacity duration-300 ${
          open ? 'opacity-100' : 'pointer-events-none opacity-0'
        }`}
      />

      {/* Panel */}
      <aside
        className={`fixed inset-y-0 start-0 z-[80] flex w-[20.5rem] max-w-[88vw] flex-col border-e border-white/10 bg-[#0a0e1a]/95 shadow-2xl backdrop-blur-2xl transition-transform duration-300 ease-out ${
          open ? 'translate-x-0 rtl:translate-x-0' : '-translate-x-full rtl:translate-x-full'
        }`}
        role="dialog"
        aria-modal="true"
      >
        <div className="flex items-center justify-between border-b border-white/10 px-4 py-3">
          <div className="flex items-center gap-2">
            <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-turquoise to-orange text-sm font-black text-[#0a0e1a]">
              X
            </span>
            <span className="text-sm font-black text-white">{t('مرکز دسترسی', 'Navigation Hub')}</span>
          </div>
          <button
            type="button"
            onClick={() => setOpen(false)}
            aria-label={t('بستن', 'Close')}
            className="rounded-lg p-1.5 text-white/60 transition-colors hover:bg-white/10 hover:text-white"
          >
            <X size={16} />
          </button>
        </div>

        <div className="px-4 py-3">
          <div className="relative">
            <Search size={15} className="absolute top-1/2 -translate-y-1/2 text-white/40 start-3" />
            <input
              ref={inputRef}
              value={q}
              onChange={(e) => setQ(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter' && results[0]) go(results[0].href);
              }}
              placeholder={t('جستجو در دسترسی‌ها…', 'Search destinations…')}
              className="w-full rounded-xl border border-white/10 bg-white/5 py-2.5 pe-14 ps-9 text-sm text-white placeholder-white/35 outline-none transition-colors focus:border-turquoise/50"
            />
            <kbd className="absolute top-1/2 -translate-y-1/2 rounded-md border border-white/15 bg-white/5 px-1.5 py-0.5 text-[10px] font-bold text-white/50 end-2.5">
              ⏎
            </kbd>
          </div>
        </div>
        <div className="flex-1 overflow-y-auto px-3 pb-4">
          {grouped.length === 0 && (
            <p className="px-2 py-6 text-center text-sm text-white/40">
              {t('چیزی یافت نشد', 'Nothing found')}
            </p>
          )}
          {grouped.map(({ g, items }) => (
            <div key={g} className="mb-3">
              <p className="px-2 pb-1 pt-2 text-[10px] font-black uppercase tracking-widest text-white/35">
                {t(GROUP_LABELS[g].fa, GROUP_LABELS[g].en)}
              </p>
              {items.map((e) => (
                <button
                  key={e.href}
                  type="button"
                  onClick={() => go(e.href)}
                  className={`mb-0.5 flex w-full items-center justify-between gap-2 rounded-xl border px-3 py-2.5 text-start text-sm font-semibold transition-all duration-200 ${
                    e.portal && PORTAL_STYLE[e.href]
                      ? `bg-gradient-to-r ${PORTAL_STYLE[e.href]} hover:brightness-125`
                      : 'border-transparent text-white/80 hover:bg-white/5 hover:text-white'
                  }`}
                >
                  <span>{lang === 'fa' ? e.fa : e.en}</span>
                  {e.portal && <ArrowLeftRight size={13} className="shrink-0 opacity-60" aria-hidden />}
                </button>
              ))}
            </div>
          ))}
        </div>

        <div className="border-t border-white/10 px-4 py-3">
          <button
            type="button"
            onClick={() => {
              setOpen(false);
              window.dispatchEvent(new CustomEvent('xstudio:assistant'));
            }}
            className="flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-turquoise to-emerald-400 px-3 py-2.5 text-sm font-black text-[#0a0e1a] shadow-[0_0_18px_rgba(45,212,191,0.35)] transition-all hover:brightness-110"
          >
            <Sparkles size={15} />
            {t('دستیار هوشمند — Ctrl+I', 'AI Assistant — Ctrl+I')}
          </button>
        </div>
      </aside>
    </>
  );
}
