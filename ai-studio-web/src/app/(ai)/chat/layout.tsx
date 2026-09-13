import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "چت هوش مصنوعی",
  enT: "AI Chat",
  faD: "دستیار هوشمند ایکس استودیو متصل به پایگاه دانش داخلی و وب",
  enD: "X Studio AI assistant connected to internal knowledge base and the web",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
