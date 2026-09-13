'use client';

import TopNav from '@/components/layout/TopNav';
import NavDrawer from '@/components/layout/NavDrawer';
import { ScrollProgress } from '@/components/motion/ScrollProgress';
import { AiAssistantWidget } from '@/components/ai/AiAssistantWidget';
import { clsx } from 'clsx';

export function WebsiteLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="min-h-screen bg-midnight">
      <ScrollProgress />
      <TopNav  />
      <NavDrawer />
      <main
        id="main-content"
        className="pt-16 min-h-screen pb-8"
        role="main"
      >
        <div className="container-main">{children}</div>
      </main>
      <AiAssistantWidget />
    </div>
  );
}