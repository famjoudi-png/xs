'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { HubsGrid } from '@/components/website/HubsGrid';
import { useNavigationStore } from '@/stores/navigationStore';

/**
 * Hubs index page (/hubs).
 * The sidebar and WEBSITE_SECTIONS route `HUBS` → '/hubs', but only the
 * `/hubs/[hub]` detail page existed before, so this route 404'd.
 * Renders the existing HubsGrid and bridges HubsGrid's store-based
 * selection (navigateToWebsiteSection('HUBS', hub)) to the route-based
 * detail page (/hubs/[hub]).
 */
export default function HubsIndexPage() {
  const router = useRouter();
  const selectedHub = useNavigationStore((s) => s.selectedHub);
  const setSelectedHub = useNavigationStore((s) => s.setSelectedHub);

  useEffect(() => {
    if (selectedHub) {
      router.push(`/hubs/${selectedHub}`);
      setSelectedHub(null);
    }
  }, [selectedHub, router, setSelectedHub]);

  return (
    <WebsiteLayout>
      <HubsGrid />
    </WebsiteLayout>
  );
}
