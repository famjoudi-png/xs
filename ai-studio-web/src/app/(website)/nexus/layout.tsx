import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "نکسوس",
  enT: "Nexus",
  faD: "شبکه هوشمند اتصال همه ابزارها، هاب‌ها و دانش ایکس استودیو در یک نقطه",
  enD: "The intelligent network connecting all X Studio tools, hubs and knowledge in one place",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
