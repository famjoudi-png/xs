import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ایکس هاب‌ها",
  enT: "X Hubs",
  faD: "هشت هاب تخصصی ایکس استودیو؛ از AI Lab تا Media OS — هر هاب یک موتور مستقل با سرویس‌ها، SOPها و ایجنت‌های اختصاصی",
  enD: "Eight specialized X Studio hubs — from AI Lab to Media OS. Each hub is an independent engine with dedicated services, SOPs and agents",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
