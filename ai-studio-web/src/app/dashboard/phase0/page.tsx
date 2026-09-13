'use client';

import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Phase0LeadIntake } from '@/components/dashboard/Phase0LeadIntake';

export default function DashboardPhase0Page() {
  return (
    <DashboardLayout>
      <Phase0LeadIntake />
    </DashboardLayout>
  );
}