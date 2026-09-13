'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { NexusPage as NexusPageComponent } from '@/components/website/NexusPage';

export default function NexusRoutePage() {
  return (
    <WebsiteLayout>
      <NexusPageComponent />
    </WebsiteLayout>
  );
}