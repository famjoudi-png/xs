import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ریمیکسر هوشمند",
  enT: "AI Remixer",
  faD: "بازترکیب و تولید مجدد محتوا با هوش مصنوعی",
  enD: "Remix and regenerate content with AI",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
