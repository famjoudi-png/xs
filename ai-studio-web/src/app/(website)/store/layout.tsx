import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ایکس استور",
  enT: "X Store",
  faD: "محصولات دیجیتال و ابزارهای آماده تولید محتوا",
  enD: "Digital products and ready-to-use content production tools",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
