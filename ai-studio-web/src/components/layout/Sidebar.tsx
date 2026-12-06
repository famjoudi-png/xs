'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { clsx } from 'clsx';
import {
  LayoutDashboard,
  FolderKanban,
  BarChart,
  Users,
  Settings,
  ChevronLeft,
  ChevronRight,
  Brain,
  Palette,
  Mic,
  Clapperboard,
  Monitor,
  MousePointer,
  Megaphone,
  Search,
  Plus,
  Zap,
  GraduationCap,
  FileText,
  Factory,
  ShoppingBag,
  TrendingUp,
  Mail,
  Home,
} from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';
import { useProjectStore } from '@/stores/projectStore';
import { useAuthStore } from '@/stores/authStore';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { Avatar } from '@/components/ui/Avatar';
import type { StudioHub, Screen } from '@/types';
import { STUDIO_HUB_LABELS, HUB_ORDER } from '@/types';
import type { LucideIcon } from 'lucide-react';

const HUB_ICONS: Record<StudioHub, LucideIcon> = {
  X_ARCHITECTURY: LayoutDashboard,
  X_CREATIVE: Palette,
  X_MEDIA: Mic,
  X_PRODUCTION: Clapperboard,
  X_DIGITAL: Monitor,
  X_EXPERIENCE: MousePointer,
  X_ADVERTISING: Megaphone,
  X_AI_LAB: Brain,
};

const NAV_ITEMS: Array<{ screen: Screen; label: { en: string; fa: string }; icon: React.ComponentType<{ className?: string }>; href?: string }> = [
  { screen: 'HOME', label: { en: 'Dashboard', fa: 'داشبورد' }, icon: LayoutDashboard, href: '/dashboard' },
  { screen: 'PROJECTS', label: { en: 'Projects', fa: 'پروژه‌ها' }, icon: FolderKanban, href: '/dashboard/projects' },
  { screen: 'PHASE0', label: { en: 'Phase 0 Lead', fa: 'فاز ۰ لید' }, icon: Zap, href: '/dashboard/phase0' },
  { screen: 'CMS_PORTAL', label: { en: 'Content Factory', fa: 'کارخانه محتوا' }, icon: Factory, href: '/dashboard/content-factory' },
  { screen: 'ERP', label: { en: 'ERP Center', fa: 'مرکز ERP' }, icon: BarChart, href: '/dashboard/erp' },
  { screen: 'CRM', label: { en: 'CRM Pipeline', fa: 'CRM مشتریان' }, icon: Users, href: '/dashboard/crm' },
  { screen: 'AI_REMIXER', label: { en: 'AI Remixer', fa: 'ریمیکسر AI' }, icon: Brain, href: '/remixer' },
  { screen: 'CHAT', label: { en: 'AI Chat', fa: 'چت هوش مصنوعی' }, icon: Search, href: '/chat' },
];

const WEBSITE_SECTIONS = [
  { id: 'OVERVIEW', label: { en: 'Overview', fa: 'صفحه نخست' }, icon: Home, href: '/' },
  { id: 'HUBS', label: { en: 'X Hubs', fa: 'ایکس هاب‌ها' }, icon: LayoutDashboard, href: '/hubs' },
  { id: 'PORTFOLIO', label: { en: 'Portfolio', fa: 'نمونه کارها' }, icon: FolderKanban, href: '/portfolio' },
  { id: 'CLIENTS', label: { en: 'Clients', fa: 'مشتریان' }, icon: Users, href: '/clients' },
  { id: 'NEXUS', label: { en: 'X Nexus', fa: 'ایکس نکسیوس' }, icon: Zap, href: '/nexus' },
  { id: 'KNOWLEDGE', label: { en: 'Knowledge Base', fa: 'دانش‌نامه' }, icon: Search, href: '/knowledge' },
  { id: 'ACADEMY', label: { en: 'X Academy', fa: 'ایکس آکادمی' }, icon: GraduationCap, href: '/academy' },
  { id: 'BLOG', label: { en: 'X Blog', fa: 'ایکس بلاگ' }, icon: FileText, href: '/blog' },
  { id: 'STORE', label: { en: 'X Store', fa: 'ایکس استور' }, icon: ShoppingBag, href: '/store' },
  { id: 'VENTURE', label: { en: 'X Venture', fa: 'ایکس ونچر' }, icon: TrendingUp, href: '/venture' },
  { id: 'CONTACT', label: { en: 'Contact', fa: 'ارتباط با ما' }, icon: Mail, href: '/contact' },
];

export function Sidebar() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [isMobile, setIsMobile] = useState(false);
  const { sidebarCollapsed, setSidebarCollapsed, sidebarOpen, setSidebarOpen, currentScreen, currentWebsiteSection, selectedHub } = useNavigationStore();
  const { user } = useAuthStore();
  const pathname = usePathname();
  const isDashboard = pathname?.startsWith('/dashboard');
  const isWebsite = pathname?.startsWith('/') && !pathname.startsWith('/dashboard') && !pathname.startsWith('/ai') && !pathname.startsWith('/cms');

  useEffect(() => {
    const checkMobile = () => setIsMobile(window.innerWidth < 1024);
    checkMobile();
    window.addEventListener('resize', checkMobile);
    return () => window.removeEventListener('resize', checkMobile);
  }, []);

  const handleNavClick = (screen: Screen, hub?: StudioHub) => {
    useNavigationStore.getState().setCurrentScreen(screen);
    if (hub) useNavigationStore.getState().setSelectedHub(hub);
    if (isMobile) setSidebarOpen(false);
  };

  const handleWebsiteSectionClick = (sectionId: string) => {
    useNavigationStore.getState().setCurrentWebsiteSection(sectionId);
    if (isMobile) setSidebarOpen(false);
  };

  if (isMobile && !sidebarOpen) return null;

  return (
    <>
      {isMobile && sidebarOpen && (
        <div
          className="fixed inset-0 bg-black/50 z-40 lg:hidden"
          onClick={() => setSidebarOpen(false)}
          aria-hidden="true"
        />
      )}

      <aside
        className={clsx(
          'fixed top-0 right-0 h-full z-50 glass-strong border-l border-border transition-all duration-300 ease-out flex flex-col',
          sidebarCollapsed ? 'w-16' : 'w-64',
          isMobile ? (sidebarOpen ? 'translate-x-0' : '-translate-x-full') : 'translate-x-0',
          'lg:translate-x-0'
        )}
        aria-label={tr('منوی ناوبری اصلی')}
      >
        {/* Logo / Brand */}
        <div className={clsx('flex items-center justify-between h-16 px-4 border-b border-border', sidebarCollapsed && 'justify-center')}>
          <Link href={isDashboard ? '/dashboard' : '/'} className="flex items-center gap-3" aria-label={tr('خانه')}>
            <div className="w-8 h-8 rounded-[var(--radius-md)] bg-turquoise flex items-center justify-center flex-shrink-0">
              <span className="text-midnight font-black text-lg">X</span>
            </div>
            {!sidebarCollapsed && (
              <span className="text-sm font-bold text-text-primary whitespace-nowrap">X STUDIO</span>
            )}
          </Link>
          {!isMobile && (
            <Button
              variant="ghost"
              size="sm"
              onClick={() => setSidebarCollapsed(!sidebarCollapsed)}
              aria-label={sidebarCollapsed ? 'باز کردن منو' : 'بستن منو'}
              className="text-text-secondary hover:text-text-primary"
            >
              {sidebarCollapsed ? <ChevronRight className="w-5 h-5" /> : <ChevronLeft className="w-5 h-5" />}
            </Button>
          )}
        </div>

        {/* Navigation Sections */}
        <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-6" aria-label={tr('بخش‌های ناوبری')}>
          {/* Dashboard Navigation */}
          {isDashboard && (
            <>
              <div className={clsx('px-2 py-1 text-[10px] font-semibold text-text-muted uppercase tracking-wider', sidebarCollapsed && 'text-center')}>
                داشبورد
              </div>
              <ul className="space-y-1" role="list">
                {NAV_ITEMS.map((item) => {
                  const isActive = currentScreen === item.screen;
                  const Icon = item.icon;
                  return (
                    <li key={item.screen}>
                      <Link
                        href={item.href || '#'}
                        onClick={() => handleNavClick(item.screen)}
                        className={clsx(
                          'flex items-center gap-3 px-3 py-2.5 rounded-[var(--radius-md)] transition-all duration-200',
                          'text-text-secondary hover:text-text-primary hover:bg-surface-hover',
                          isActive && 'bg-turquoise/10 text-turquoise font-medium shadow-[var(--shadow-glow-turquoise)]',
                          sidebarCollapsed && 'justify-center'
                        )}
                        aria-current={isActive ? 'page' : undefined}
                        title={sidebarCollapsed ? item.label.fa : undefined}
                      >
                        <Icon className="w-5 h-5 flex-shrink-0" aria-hidden="true" />
                        {!sidebarCollapsed && <span className="font-medium">{L(item.label)}</span>}
                      </Link>
                    </li>
                  );
                })}
              </ul>
            </>
          )}

          {/* Website Sections */}
          {isWebsite && (
            <>
              <div className={clsx('px-2 py-1 text-[10px] font-semibold text-text-muted uppercase tracking-wider', sidebarCollapsed && 'text-center')}>
                بخش‌های سایت
              </div>
              <ul className="space-y-1" role="list">
                {WEBSITE_SECTIONS.map((section) => {
                  const isActive = currentWebsiteSection === section.id;
                  const Icon = section.icon;
                  return (
                    <li key={section.id}>
                      <Link
                        href={section.href}
                        onClick={(e) => { e.preventDefault(); handleWebsiteSectionClick(section.id); }}
                        className={clsx(
                          'flex items-center gap-3 px-3 py-2.5 rounded-[var(--radius-md)] transition-all duration-200',
                          'text-text-secondary hover:text-text-primary hover:bg-surface-hover',
                          isActive && 'bg-turquoise/10 text-turquoise font-medium shadow-[var(--shadow-glow-turquoise)]',
                          sidebarCollapsed && 'justify-center'
                        )}
                        aria-current={isActive ? 'page' : undefined}
                        title={sidebarCollapsed ? section.label.fa : undefined}
                      >
                        <Icon className="w-5 h-5 flex-shrink-0" aria-hidden="true" />
                        {!sidebarCollapsed && <span className="font-medium">{L(section.label)}</span>}
                      </Link>
                    </li>
                  );
                })}
              </ul>
            </>
          )}

          {/* Hubs Filter */}
          {!sidebarCollapsed && (
            <div>
              <div className="px-2 py-1 text-[10px] font-semibold text-text-muted uppercase tracking-wider">
                هاب‌های تخصصی
              </div>
              <div className="space-y-1">
                {HUB_ORDER.map((hub) => {
                  const Icon = HUB_ICONS[hub];
                  const isActive = selectedHub === hub;
                  const hubInfo = STUDIO_HUB_LABELS[hub];
                  return (
                    <button
                      key={hub}
                      onClick={() => handleNavClick('HOME', hub)}
                      className={clsx(
                        'w-full flex items-center gap-3 px-3 py-2.5 rounded-[var(--radius-md)] transition-all duration-200',
                        'text-text-secondary hover:text-text-primary hover:bg-surface-hover',
                        isActive && 'bg-turquoise/10 text-turquoise font-medium shadow-[var(--shadow-glow-turquoise)]'
                      )}
                      aria-pressed={isActive}
                    >
                      <Icon className="w-5 h-5 flex-shrink-0" style={{ color: hubInfo.color }} aria-hidden="true" />
                      <span className="font-medium truncate">{L(hubInfo)}</span>
                    </button>
                  );
                })}
              </div>
            </div>
          )}
        </nav>

        {/* User Section */}
        <div className={clsx('p-4 border-t border-border', sidebarCollapsed && 'hidden')}>
          <div className="flex items-center gap-3">
            <Avatar
              src={user?.photoURL || undefined}
              name={user?.displayName || 'کاربر'}
              size="md"
              status="online"
            />
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium text-text-primary truncate">{user?.displayName || 'کاربر'}</p>
              <p className="text-xs text-text-muted truncate">{user?.hubRole || 'Creative Director'}</p>
            </div>
          </div>
          <div className="mt-3 flex items-center gap-2">
            <Button variant="outline" size="sm" className="flex-1" asChild>
              <Link href="/dashboard/profile">{tr('پروفایل')}</Link>
            </Button>
            <Button variant="ghost" size="sm" onClick={() => useAuthStore.getState().logout()}>
              <Settings className="w-5 h-5" />
            </Button>
          </div>
        </div>
      </aside>
    </>
  );
}