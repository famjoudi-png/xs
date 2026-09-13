import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ایکس آکادمی",
  enT: "X Academy",
  faD: "آموزش‌های تخصصی هوش مصنوعی و تولید محتوا",
  enD: "Specialized AI and content production training",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
