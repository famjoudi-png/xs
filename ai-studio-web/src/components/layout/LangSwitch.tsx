'use client';

import { Globe } from 'lucide-react';
import { useLang } from '@/lib/i18n';

/** Bilingual FA/EN switch — a pill toggle used in the top bar. */
export function LangSwitch() {
  const lang = useLang((s) => s.lang);
  const setLang = useLang((s) => s.setLang);

  return (
    <div
      className="flex items-center rounded-full border border-border bg-surface/60 p-0.5"
      role="group"
      aria-label="Language / زبان"
    >
      <Globe className="w-3.5 h-3.5 mx-1.5 text-text-muted" aria-hidden />
      <span
        className="text-[10px] font-bold text-text-muted"
        title={lang === 'fa' ? 'تغییر زبان فارسی / English' : 'Switch language English / فارسی'}
      >
        {lang === 'fa' ? 'FA' : 'EN'}
      </span>
      {(['fa', 'en'] as const).map((l) => (
        <button
          key={l}
          onClick={() => setLang(l)}
          aria-pressed={lang === l}
          className={`px-2.5 py-1 rounded-full text-xs font-bold transition-all duration-200 ${
            lang === l
              ? 'bg-turquoise text-midnight shadow-[var(--shadow-glow-turquoise)]'
              : 'text-text-secondary hover:text-text-primary hover:bg-surface-hover'
          }`}
        >
          {l === 'fa' ? 'فا' : 'EN'}
        </button>
      ))}
    </div>
  );
}
