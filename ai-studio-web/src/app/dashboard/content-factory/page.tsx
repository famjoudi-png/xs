'use client';

import { ContentFactory } from '@/components/cms/ContentFactory';
import { DashboardLayout } from '@/components/layout/DashboardLayout';

export default function ContentFactoryPage() {
  return (
    <DashboardLayout>
      <div className="py-6">
        <ContentFactory />
      </div>
    </DashboardLayout>
  );
}
