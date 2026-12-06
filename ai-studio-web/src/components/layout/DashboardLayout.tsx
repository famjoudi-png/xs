'use client';

import { Sidebar } from './Sidebar';
import { TopBar } from './TopBar';
import { clsx } from 'clsx';
import { useNavigationStore } from '@/stores/navigationStore';
import { useEffect } from 'react';
import { usePathname } from 'next/navigation';

export function DashboardLayout({ children }: { children: React.ReactNode }) {
  const { sidebarCollapsed } = useNavigationStore();
  const pathname = usePathname();
  const { setCurrentScreen } = useNavigationStore();

  // Sync navigation store with URL pathname so sidebar tabs highlight correctly
  useEffect(() => {
    if (!pathname) return;
    const p = pathname.toLowerCase();
    if (p.includes('/dashboard/content-factory')) setCurrentScreen('CMS_PORTAL');
    else if (p.includes('/dashboard/erp')) setCurrentScreen('ERP');
    else if (p.includes('/dashboard/crm')) setCurrentScreen('CRM');
    else if (p.includes('/dashboard/projects')) setCurrentScreen('PROJECTS');
    else if (p.includes('/dashboard/profile')) setCurrentScreen('PROFILE');
    else if (p.includes('/dashboard/phase0')) setCurrentScreen('PHASE0');
    else if (p === '/dashboard' || p === '/dashboard/') setCurrentScreen('HOME');
  }, [pathname, setCurrentScreen]);

  return (
    <div className="min-h-screen bg-midnight">
      <Sidebar />
      <TopBar />
      <main
        id="main-content"
        className={clsx(
          'pt-16 min-h-screen transition-all duration-300',
          sidebarCollapsed ? 'pr-0 lg:pr-16' : 'pr-0 lg:pr-64',
          'pl-0 sm:pl-6 lg:pl-8 pb-8'
        )}
        role="main"
      >
        <div className="container-main">{children}</div>
      </main>
    </div>
  );
}