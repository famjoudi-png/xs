import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "CRM مشتریان",
  enT: "Client CRM",
  faD: "خط لوله سرنخ‌ها و مدیریت ارتباط با مشتریان",
  enD: "Lead pipeline and customer relationship management",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
