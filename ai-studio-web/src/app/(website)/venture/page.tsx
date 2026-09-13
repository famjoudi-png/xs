'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { VenturePage as VenturePageComponent } from '@/components/website/VenturePage';

export default function VentureRoutePage() {
  return (
    <WebsiteLayout>
      <VenturePageComponent />
    </WebsiteLayout>
  );
}