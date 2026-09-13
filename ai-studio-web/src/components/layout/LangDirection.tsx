'use client';

/**
 * Keeps <html lang/dir> in sync with the active language (fa → rtl, en → ltr).
 * Mounted once in the root layout.
 */
import { useEffect } from 'react';
import { useLang } from '@/lib/i18n';

export default function LangDirection() {
  const lang = useLang((s) => s.lang);

  useEffect(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === 'fa' ? 'rtl' : 'ltr';
  }, [lang]);

  return null;
}
