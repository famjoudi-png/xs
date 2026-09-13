import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ایکس نتورک",
  enT: "X Network",
  faD: "شبکه شرکا، متخصصان و شتاب‌دهنده‌های اکوسیستم ایکس استودیو",
  enD: "Partners, specialists and accelerators of the X Studio ecosystem",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
