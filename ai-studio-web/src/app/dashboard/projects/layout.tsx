import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "پروژه‌ها",
  enT: "Projects",
  faD: "مدیریت چرخه کامل پروژه‌ها با فازبندی ۱۵ مرحله‌ای و گیت‌های کیفیت",
  enD: "Full project lifecycle management with 15 phases and quality gates",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
