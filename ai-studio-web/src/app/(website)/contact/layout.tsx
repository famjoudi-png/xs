import type { Metadata } from 'next';
import { biMeta } from '@/lib/meta';

export const metadata: Metadata = biMeta({
  faT: "ارتباط با ما",
  enT: "Contact Us",
  faD: "شروع همکاری با ایکس استودیو — مشاوره، استعلام و ثبت درخواست",
  enD: "Start working with X Studio — consulting, inquiries and request submission",
});

export default function MetaLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
