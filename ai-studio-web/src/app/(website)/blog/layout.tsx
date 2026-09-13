import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "بلاگ ایکس استودیو",
  enT: "X Blog",
  faD: "مقالات، تحلیل‌ها و تجربیات اکوسیستم محتوا",
  enD: "Articles, insights and experiences from the content ecosystem",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
