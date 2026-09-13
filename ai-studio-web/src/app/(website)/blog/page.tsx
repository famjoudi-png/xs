'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { BlogPage as BlogPageComponent } from '@/components/website/BlogPage';

export default function BlogRoutePage() {
  return (
    <WebsiteLayout>
      <BlogPageComponent />
    </WebsiteLayout>
  );
}