import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { HubDetail } from '@/components/website/HubDetail';
import { STUDIO_HUB_LABELS, type StudioHub } from '@/types';

interface HubDetailPageProps {
  params: Promise<{ hub: string }>;
}

export async function generateStaticParams() {
  return Object.keys(STUDIO_HUB_LABELS).map((hub) => ({
    hub: hub as StudioHub,
  }));
}

export default async function HubDetailPage({ params }: { params: Promise<{ hub: string }> }) {
  const resolvedParams = await params;
  return (
    <WebsiteLayout>
      <HubDetail hubId={resolvedParams.hub} />
    </WebsiteLayout>
  );
}