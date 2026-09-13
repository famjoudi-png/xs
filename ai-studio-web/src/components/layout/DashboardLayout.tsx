'use client';

import { Sidebar } from './Sidebar';
import { TopBar } from './TopBar';
import { clsx } from 'clsx';
import { useNavigationStore } from '@/stores/navigationStore';

export function DashboardLayout({ children }: { children: React.ReactNode }) {
  const { sidebarCollapsed } = useNavigationStore();

  return (
    <div className="min-h-screen bg-midnight">
      <Sidebar />
      <TopBar />
      <main
        id="main-content"
        className={clsx(
          'pt-16 min-h-screen transition-all duration-300',
          sidebarCollapsed ? 'pr-16' : 'pr-64',
          'pl-4 sm:pl-6 lg:pl-8 pb-8'
        )}
        role="main"
      >
        <div className="container-main">{children}</div>
      </main>
    </div>
  );
}