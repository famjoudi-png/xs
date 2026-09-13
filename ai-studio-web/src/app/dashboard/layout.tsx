import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "داشبورد مدیریت",
  enT: "Management Dashboard",
  faD: "مرکز فرمان پروژه‌ها، CRM و عملیات ایکس استودیو",
  enD: "Command center for projects, CRM and X Studio operations",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
