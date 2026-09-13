'use client';

import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { ProjectsDashboard } from '@/components/dashboard/ProjectsDashboard';

export default function DashboardProjectsPage() {
  return (
    <DashboardLayout>
      <ProjectsDashboard />
    </DashboardLayout>
  );
}