'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { PortfolioPage as PortfolioPageComponent } from '@/components/website/PortfolioPage';

export default function PortfolioRoutePage() {
  return (
    <WebsiteLayout>
      <PortfolioPageComponent />
    </WebsiteLayout>
  );
}