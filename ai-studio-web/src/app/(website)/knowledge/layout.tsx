import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "دانش‌نامه",
  enT: "Knowledge Base",
  faD: "جستجوی زنده در پایگاه دانش ایکس استودیو؛ اسناد حاکمیتی، بلوپرینت و معماری",
  enD: "Live search across the X Studio knowledge base — governance docs, blueprint and architecture",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
