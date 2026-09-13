'use client';
import { FA_EN } from '@/lib/faEn';

/**
 * TopNav — polished bilingual (FA/EN) sticky glass navigation.
 * Self-contained: routes verified live (/hubs/, /nexus/, /network/, /portfolio/,
 * /clients/, /chat/, /remixer/, /dashboard/). Active-item indicator, mobile
 * drawer, and a language toggle that also flips document dir (rtl/ltr).
 */
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useCallback, useEffect, useState } from 'react';
import { useLang } from '@/lib/i18n';

const NAV_ITEMS = [
  { fa: 'خانه', en: 'Home', href: '/' },
  { fa: 'ایکس هاب‌ها', en: 'X Hubs', href: '/hubs/' },
  { fa: 'نکسوس', en: 'Nexus', href: '/nexus/' },
  { fa: 'شبکه', en: 'Network', href: '/network/' },
  { fa: 'نمونه‌کارها', en: 'Portfolio', href: '/portfolio/' },
  { fa: 'مشتریان', en: 'Clients', href: '/clients/' },
];

const ACTION_ITEMS = [
  { fa: 'چت هوشمند', en: 'AI Chat', href: '/chat/' },
  { fa: 'ریمیکسر', en: 'Remixer', href: '/remixer/' },
  { fa: 'داشبورد', en: 'Dashboard', href: '/dashboard/' },
];

const LANG_KEY = 'xstudio-lang';

export default function TopNav() {
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const pathname = usePathname() || '/';
  // Shared bilingual store (single source of truth) — flips dir/lang site-wide.
  const lang = useLang((s) => s.lang);
  const setLangStore = useLang((s) => s.setLang);
  const [open, setOpen] = useState(false);
  const [scrolled, setScrolled] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 12);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  const applyLang = useCallback((next: 'fa' | 'en') => {
    setLangStore(next);
    try {
      window.dispatchEvent(new CustomEvent('xstudio:lang', { detail: next }));
    } catch { /* SSR guard */ }
  }, [setLangStore]);

  const isActive = (href: string) =>
    href === '/' ? pathname === '/' : pathname.startsWith(href.replace(/\/$/, ''));

  const t = (fa: string, en: string) => (lang === 'fa' ? fa : en);

  return (
    <header
      className={`sticky top-0 z-50 w-full transition-all duration-300 ${
        scrolled
          ? 'border-b border-white/10 bg-[#0a0e1a]/85 shadow-[0_8px_32px_rgba(0,0,0,0.45)] backdrop-blur-xl'
          : 'border-b border-transparent bg-transparent'
      }`}
    >
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6">
        {/* Brand */}
        <Link href="/" className="group flex shrink-0 items-center gap-2">
          <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-turquoise to-orange text-lg font-black text-[#0a0e1a] shadow-lg transition-transform duration-300 group-hover:scale-110 group-hover:rotate-6">
            X
          </span>
          <span className="text-lg font-black tracking-tight text-white">
            X Studio
            <span className="ms-2 hidden text-[11px] font-medium text-turquoise sm:inline">
              {t('اکوسیستم خلاق', 'Creative Ecosystem')}
            </span>
          </span>
        </Link>
        {/* Desktop nav */}
        <nav className="hidden items-center gap-1 lg:flex">
          {NAV_ITEMS.map((item) => {
            const active = isActive(item.href);
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`relative rounded-lg px-3 py-2 text-sm font-semibold transition-all duration-200 ${
                  active ? 'text-turquoise' : 'text-white/70 hover:bg-white/5 hover:text-white'
                }`}
              >
                {lang === 'fa' ? item.fa : item.en}
                <span
                  className={`absolute inset-x-3 -bottom-0.5 h-0.5 rounded-full bg-gradient-to-r from-turquoise to-orange transition-all duration-300 ${
                    active ? 'opacity-100' : 'opacity-0'
                  }`}
                />
              </Link>
            );
          })}
        </nav>

        {/* Actions */}
        <div className="flex items-center gap-2">
          {ACTION_ITEMS.map((item) => (
            <Link
              key={item.href}
              href={item.href}
              className={`hidden rounded-xl px-3.5 py-2 text-sm font-bold transition-all duration-200 md:inline-flex ${
                item.href === '/chat/'
                  ? 'bg-gradient-to-r from-turquoise to-emerald-400 text-[#0a0e1a] shadow-[0_0_18px_rgba(45,212,191,0.35)] hover:shadow-[0_0_26px_rgba(45,212,191,0.55)] hover:brightness-110'
                  : 'border border-white/10 bg-white/5 text-white/85 backdrop-blur hover:border-turquoise/40 hover:text-white'
              }`}
            >
              {lang === 'fa' ? item.fa : item.en}
            </Link>
          ))}

          {/* Quick-access drawer button (all screens) */}
          <button
            type="button"
            onClick={() => window.dispatchEvent(new CustomEvent('xstudio:drawer'))}
            aria-label="Quick access (Ctrl+K)"
            title="Ctrl+K"
            className="inline-flex h-9 w-9 items-center justify-center rounded-xl border border-white/15 bg-white/5 text-white/90 backdrop-blur transition-all duration-200 hover:border-turquoise/50 hover:text-turquoise active:scale-95"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
              <rect x="3" y="4" width="18" height="16" rx="3" />
              <path d="M3 9h18M9 9v11" />
            </svg>
          </button>

          {/* Language toggle */}
          <button
            type="button"
            onClick={() => applyLang(lang === 'fa' ? 'en' : 'fa')}
            aria-label="Switch language"
            className="inline-flex h-9 min-w-[3.25rem] items-center justify-center gap-1 rounded-xl border border-white/15 bg-white/5 px-2 text-xs font-black text-white/90 backdrop-blur transition-all duration-200 hover:border-orange/50 hover:text-orange active:scale-95"
          >
            <span className={lang === 'fa' ? 'opacity-40' : 'opacity-100'}>EN</span>
            <span className="text-white/30">|</span>
            <span className={lang === 'fa' ? 'opacity-100' : 'opacity-40'}>{tr('فا')}</span>
          </button>

          {/* Mobile hamburger */}
          <button
            type="button"
            onClick={() => setOpen((v) => !v)}
            aria-label="Menu"
            className="inline-flex h-9 w-9 items-center justify-center rounded-xl border border-white/15 bg-white/5 text-white lg:hidden"
          >
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round">
              {open ? <path d="M6 6l12 12M18 6L6 18" /> : <path d="M4 7h16M4 12h16M4 17h16" />}
            </svg>
          </button>
        </div>
      </div>

      {/* Mobile drawer */}
      <div
        className={`overflow-hidden border-t border-white/5 bg-[#0a0e1a]/95 backdrop-blur-xl transition-[max-height] duration-300 lg:hidden ${
          open ? 'max-h-[26rem]' : 'max-h-0'
        }`}
      >
        <nav className="flex flex-col gap-1 px-4 py-3">
          {[...NAV_ITEMS, ...ACTION_ITEMS].map((item) => (
            <Link
              key={item.href}
              href={item.href}
              onClick={() => setOpen(false)}
              className={`rounded-lg px-3 py-2.5 text-sm font-semibold transition-colors ${
                isActive(item.href) ? 'bg-turquoise/10 text-turquoise' : 'text-white/80 hover:bg-white/5 hover:text-white'
              }`}
            >
              {lang === 'fa' ? item.fa : item.en}
            </Link>
          ))}
        </nav>
      </div>
    </header>
  );
}
