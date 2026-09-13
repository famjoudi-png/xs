'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { ContactPage as ContactPageComponent } from '@/components/website/ContactPage';

export default function ContactRoutePage() {
  return (
    <WebsiteLayout>
      <ContactPageComponent />
    </WebsiteLayout>
  );
}