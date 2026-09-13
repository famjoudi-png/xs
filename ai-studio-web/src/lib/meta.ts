import type { Metadata } from 'next';

/**
 * Bilingual (FA/EN) page metadata helper.
 * Produces combined titles/descriptions so both language users and
 * search engines see both languages, with OG locales declared.
 */
export interface BiMetaInput {
  faT: string;
  enT: string;
  faD: string;
  enD: string;
}

export function biMeta({ faT, enT, faD, enD }: BiMetaInput): Metadata {
  return {
    title: `${faT} — ${enT}`,
    description: `${faD} | ${enD}`,
    keywords: [faT, enT, 'X Studio', 'ایکس استودیو', 'هوش مصنوعی', 'AI Studio'],
    openGraph: {
      title: `${faT} — ${enT} | X Studio`,
      description: `${faD} | ${enD}`,
      locale: 'fa_IR',
      alternateLocale: ['en_US'],
      type: 'website',
      siteName: 'X Studio',
    },
    twitter: {
      card: 'summary_large_image',
      title: `${faT} — ${enT} | X Studio`,
      description: `${faD} | ${enD}`,
    },
  };
}