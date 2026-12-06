'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { clsx } from 'clsx';
import {
  Menu,
  X,
  Sun,
  Moon,
  Globe,
  Bell,
  Search,
  User,
  LogOut,
  Settings,
  HelpCircle,
  ChevronDown,
  Zap,
  Brain,
  Plus,
} from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';
import { useAuthStore } from '@/stores/authStore';
import { useProjectStore } from '@/stores/projectStore';
import { Button } from '@/components/ui/Button';
import { Avatar } from '@/components/ui/Avatar';
import { Input } from '@/components/ui/Input';
import { WEBSITE_SECTIONS } from '@/types';
import type { Screen, ThemeMode } from '@/types';

export function TopBar() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [searchQuery, setSearchQuery] = useState('');
  const [showUserMenu, setShowUserMenu] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);
  const [showLanguageMenu, setShowLanguageMenu] = useState(false);

  const { currentScreen, setCurrentScreen, sidebarOpen, setSidebarOpen, themeMode, setThemeMode, isPersian, setLanguagePersian, navigateTo } = useNavigationStore();
  const { user, logout } = useAuthStore();
  const { filters, setFilters } = useProjectStore();
  const pathname = usePathname();
  const isDashboard = pathname?.startsWith('/dashboard');
  const isWebsite = pathname?.startsWith('/') && !pathname.startsWith('/dashboard') && !pathname.startsWith('/ai') && !pathname.startsWith('/cms');

  const handleSearch = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSearchQuery(e.target.value);
    if (isDashboard) {
      setFilters({ search: e.target.value });
    }
  };

  const handleQuickAction = (screen: Screen) => {
    navigateTo(screen);
  };

  return (
    <header
      className={clsx(
        'fixed top-0 h-16 z-40 glass-strong border-b border-border flex items-center',
        isDashboard ? 'right-0 lg:right-16' : 'right-0',
        'left-0 px-4 sm:px-6'
      )}
      role="banner"
    >
      {/* Mobile Menu Button */}
      <Button
        variant="ghost"
        size="sm"
        className="lg:hidden"
        onClick={() => setSidebarOpen(!sidebarOpen)}
        aria-label={sidebarOpen ? 'بستن منو' : 'باز کردن منو'}
        aria-expanded={sidebarOpen}
      >
        {sidebarOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
      </Button>

      {/* Logo / Brand */}
      <Link
        href={isDashboard ? '/dashboard' : '/'}
        className={clsx('flex items-center gap-3 mr-4 sm:mr-6 flex-shrink-0', isDashboard && 'hidden lg:flex')}
        aria-label={tr('خانه')}
      >
        <div className="w-8 h-8 rounded-[var(--radius-md)] bg-turquoise flex items-center justify-center">
          <span className="text-midnight font-black text-lg">X</span>
        </div>
        <span className="text-sm font-bold text-text-primary whitespace-nowrap hidden sm:block">X STUDIO</span>
      </Link>

      {/* Search (Dashboard only) */}
      {isDashboard && (
        <div className="flex-1 max-w-md hidden md:block">
          <Input
            type="search"
            placeholder={tr('جستجوی پروژه، هاب یا برچسب...')}
            value={searchQuery}
            onChange={handleSearch}
            leftIcon={<Search className="w-5 h-5" />}
            className="bg-surface/50"
            aria-label={tr('جستجو')}
          />
        </div>
      )}

      {/* Website Navigation Tabs (Website only) */}
      {isWebsite && !isDashboard && (
        <nav className="flex-1 flex items-center justify-center" aria-label={tr('بخش‌های سایت')}>
          <div className="flex items-center gap-1 bg-surface/50 rounded-[var(--radius-lg)] p-1">
            {WEBSITE_SECTIONS.filter(s => ['OVERVIEW', 'HUBS', 'PORTFOLIO', 'CLIENTS', 'NEXUS', 'CONTACT'].includes(s.id)).map((section) => {
              const isActive = useNavigationStore((state) => state.currentWebsiteSection === section.id);
              const setSection = useNavigationStore((state) => state.setCurrentWebsiteSection);
              return (
                <button
                  key={section.id}
                  onClick={() => setSection(section.id)}
                  className={clsx(
                    'px-3 py-1.5 rounded-[var(--radius-md)] text-sm font-medium transition-all duration-200 whitespace-nowrap',
                    isActive
                      ? 'bg-turquoise text-midnight font-semibold shadow-[var(--shadow-glow-turquoise)]'
                      : 'text-text-secondary hover:text-text-primary hover:bg-surface-hover'
                  )}
                  aria-current={isActive ? 'page' : undefined}
                >
                  {isPersian ? section.labelFa : section.labelEn}
                </button>
              );
            })}
          </div>
        </nav>
      )}

      {/* Right Side Actions */}
      <div className="flex items-center gap-2 ml-4">
        {/* Theme Toggle */}
        <Button
          variant="ghost"
          size="sm"
          onClick={() => setThemeMode(themeMode === 'DARK' ? 'LIGHT' : 'DARK')}
          aria-label={themeMode === 'DARK' ? 'حالت روشن' : 'حالت تیره'}
        >
          {themeMode === 'DARK' ? <Sun className="w-5 h-5" /> : <Moon className="w-5 h-5" />}
        </Button>

        {/* Language Toggle */}
        <div className="relative">
          <Button
            variant="ghost"
            size="sm"
            onClick={() => setShowLanguageMenu(!showLanguageMenu)}
            aria-label={tr('تغییر زبان')}
            aria-expanded={showLanguageMenu}
            aria-haspopup="true"
          >
            <Globe className="w-5 h-5" />
            <span className="hidden sm:inline font-medium text-text-secondary">{isPersian ? 'فا' : 'EN'}</span>
            <ChevronDown className="w-4 h-4" />
          </Button>
          {showLanguageMenu && (
            <>
              <div className="fixed inset-0 z-40" onClick={() => setShowLanguageMenu(false)} />
              <div className="absolute right-0 top-full mt-2 z-50 glass-strong rounded-[var(--radius-lg)] border border-border shadow-lg min-w-[120px] animate-slide-down">
                <button
                  onClick={() => { setLanguagePersian(true); setShowLanguageMenu(false); }}
                  className={clsx('w-full px-4 py-2 text-right text-sm transition-colors', isPersian ? 'bg-turquoise/10 text-turquoise' : 'text-text-secondary hover:bg-surface-hover')}
                >
                  فارسی
                </button>
                <button
                  onClick={() => { setLanguagePersian(false); setShowLanguageMenu(false); }}
                  className={clsx('w-full px-4 py-2 text-right text-sm transition-colors', !isPersian ? 'bg-turquoise/10 text-turquoise' : 'text-text-secondary hover:bg-surface-hover')}
                >
                  English
                </button>
              </div>
            </>
          )}
        </div>

        {/* Notifications */}
        <Button
          variant="ghost"
          size="sm"
          onClick={() => setShowNotifications(!showNotifications)}
          aria-label={tr('اعلان‌ها')}
          aria-expanded={showNotifications}
          aria-haspopup="true"
        >
          <Bell className="w-5 h-5" />
        </Button>

        {/* Quick AI Actions (Dashboard only) */}
        {isDashboard && (
          <>
            <Button
              variant="outline"
              size="sm"
              leftIcon={<Zap className="w-4 h-4" />}
              onClick={() => handleQuickAction('AI_REMIXER')}
              className="hidden sm:flex"
            >
              ریمیکسر
            </Button>
            <Button
              variant="primary"
              size="sm"
              leftIcon={<Brain className="w-4 h-4" />}
              onClick={() => handleQuickAction('CHAT')}
              className="hidden sm:flex"
            >
              چت AI
            </Button>
          </>
        )}

        {/* Create Project Button */}
        {isDashboard && (
          <Button
            variant="primary"
            size="sm"
            leftIcon={<Plus className="w-4 h-4" />}
            onClick={() => useProjectStore.getState().setCurrentProject(null)}
            className="hidden sm:flex"
          >
            پروژه جدید
          </Button>
        )}

        {/* User Menu */}
        <div className="relative">
          <Button
            variant="ghost"
            size="sm"
            className="gap-2"
            onClick={() => setShowUserMenu(!showUserMenu)}
            aria-label={tr('منوی کاربر')}
            aria-expanded={showUserMenu}
            aria-haspopup="true"
          >
            <Avatar
              src={user?.photoURL || undefined}
              name={user?.displayName || 'کاربر'}
              size="sm"
              status="online"
            />
            <span className="hidden sm:block text-sm font-medium text-text-primary">{user?.displayName || 'کاربر'}</span>
            <ChevronDown className="w-4 h-4 hidden sm:block" />
          </Button>

          {showUserMenu && (
            <>
              <div className="fixed inset-0 z-40" onClick={() => setShowUserMenu(false)} />
              <div className="absolute right-0 top-full mt-2 z-50 glass-strong rounded-[var(--radius-lg)] border border-border shadow-lg w-56 animate-slide-down">
                <div className="p-3 border-b border-border">
                  <p className="text-sm font-medium text-text-primary">{user?.displayName || 'کاربر'}</p>
                  <p className="text-xs text-text-muted">{user?.email || ''}</p>
                </div>
                <Link href="/dashboard/profile" className="block px-4 py-2.5 text-sm text-text-secondary hover:bg-surface-hover hover:text-text-primary flex items-center gap-2">
                  <User className="w-5 h-5" />
                  پروفایل
                </Link>
                <Link href="/dashboard/settings" className="block px-4 py-2.5 text-sm text-text-secondary hover:bg-surface-hover hover:text-text-primary flex items-center gap-2">
                  <Settings className="w-5 h-5" />
                  تنظیمات
                </Link>
                <Link href="/help" className="block px-4 py-2.5 text-sm text-text-secondary hover:bg-surface-hover hover:text-text-primary flex items-center gap-2">
                  <HelpCircle className="w-5 h-5" />
                  راهنما
                </Link>
                <hr className="my-2 border-border" />
                <button
                  onClick={logout}
                  className="w-full px-4 py-2.5 text-sm text-error hover:bg-error/10 flex items-center gap-2 text-right"
                >
                  <LogOut className="w-5 h-5" />
                  خروج
                </button>
              </div>
            </>
          )}
        </div>
      </div>
    </header>
  );
}