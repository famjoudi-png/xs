import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ایکس ونچر",
  enT: "X Venture",
  faD: "شتاب‌دهی و سرمایه‌گذاری روی ایده‌های خلاق",
  enD: "Accelerating and investing in creative ideas",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
