'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { StorePage as StorePageComponent } from '@/components/website/StorePage';

export default function StoreRoutePage() {
  return (
    <WebsiteLayout>
      <StorePageComponent />
    </WebsiteLayout>
  );
}