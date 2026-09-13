'use client';

import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { ERPDashboard } from '@/components/dashboard/ERPDashboard';

export default function DashboardERPPage() {
  return (
    <DashboardLayout>
      <ERPDashboard />
    </DashboardLayout>
  );
}