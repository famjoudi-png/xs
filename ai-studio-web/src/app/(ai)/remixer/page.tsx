'use client';

import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { AiRemixer } from '@/components/ai/AiRemixer';

export default function RemixerPage() {
  return (
    <DashboardLayout>
      <AiRemixer />
    </DashboardLayout>
  );
}