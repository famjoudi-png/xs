import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ورود",
  enT: "Login",
  faD: "ورود به اکوسیستم ایکس استودیو",
  enD: "Sign in to the X Studio ecosystem",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
