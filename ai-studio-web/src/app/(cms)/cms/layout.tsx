import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: 'سیستم مدیریت محتوا',
  enT: 'Content Management System — X Studio',
  faD: 'مدیریت طرح‌واره‌ها، رکوردها و خط لوله تولید محتوا',
  enD: 'Manage schemas, records and the AI-powered content pipeline',
});

export default function CmsLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
