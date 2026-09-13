'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { ClientsPage as ClientsPageComponent } from '@/components/website/ClientsPage';

export default function ClientsRoutePage() {
  return (
    <WebsiteLayout>
      <ClientsPageComponent />
    </WebsiteLayout>
  );
}