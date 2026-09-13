'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { AcademyPage as AcademyPageComponent } from '@/components/website/AcademyPage';

export default function AcademyRoutePage() {
  return (
    <WebsiteLayout>
      <AcademyPageComponent />
    </WebsiteLayout>
  );
}