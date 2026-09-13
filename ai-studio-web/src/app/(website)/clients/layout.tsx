import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "مشتریان",
  enT: "Clients",
  faD: "برندها و سازمان‌هایی که با ایکس استودیو رشد کرده‌اند",
  enD: "Brands and organizations growing with X Studio",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
