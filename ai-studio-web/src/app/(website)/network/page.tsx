'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { NetworkTeaser } from '@/components/website/NetworkTeaser';

/**
 * X Network page (/network).
 * WEBSITE_SECTIONS route `NETWORK` → '/network' but this page never existed,
 * so every "کاوش شبکه / پیوستن به X Network" button 404'd.
 * Renders the full interactive NetworkTeaser (filter tabs, specialist cards
 * linking to hub detail pages and the AI chat).
 */
export default function NetworkPage() {
  return (
    <WebsiteLayout>
      <div className="pt-10">
        <NetworkTeaser />
      </div>
    </WebsiteLayout>
  );
}