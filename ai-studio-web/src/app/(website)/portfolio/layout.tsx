import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "نمونه‌کارها",
  enT: "Portfolio",
  faD: "پروژه‌های منتخب تولید محتوا، برندینگ و کمپین‌های هوشمند ایکس استودیو",
  enD: "Selected content production, branding and intelligent campaign projects by X Studio",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
