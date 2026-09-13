import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "تأیید دومرحله‌ای",
  enT: "Two-Factor Auth",
  faD: "لایه دوم امنیت حساب ایکس استودیو",
  enD: "Second security layer for your X Studio account",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
