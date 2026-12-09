'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { Bell, Shield, Palette, Globe, Key, Database, Download, Upload, Trash2, Moon, Sun, CheckCircle2 } from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';
import { useAuthStore } from '@/stores/authStore';
import { useEffect, useRef } from 'react';
import { apiClient } from '@/lib/apiClient';

export default function DashboardSettingsPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { themeMode, setThemeMode, isPersian, setLanguagePersian } = useNavigationStore();
  const { user } = useAuthStore();

  // T-036: sync UI preferences with the backend (GET/PUT /api/os/settings).
  // The local navigationStore stays the source of truth; the backend is a
  // best-effort mirror so preferences survive across devices. Any failure
  // (offline, unauthorized) is ignored on purpose — local state still works.
  const prefsLoaded = useRef(false);

  useEffect(() => {
    let cancelled = false;
    apiClient.getOsSettings().then(({ data }) => {
      if (cancelled) return;
      const prefs = data?.preferences || {};
      if (prefs.themeMode === 'LIGHT' || prefs.themeMode === 'DARK') {
        setThemeMode(prefs.themeMode);
      }
      if (typeof prefs.isPersian === 'boolean') {
        setLanguagePersian(prefs.isPersian);
      }
      prefsLoaded.current = true;
    }, () => {
      // Offline: allow persistence attempts anyway; they will just no-op.
      prefsLoaded.current = true;
    });
    return () => { cancelled = true; };
  }, [setThemeMode, setLanguagePersian]);

  useEffect(() => {
    if (!prefsLoaded.current) return;
    void apiClient.updateOsSettings({ themeMode, isPersian }).catch(() => {});
  }, [themeMode, isPersian]);

  return (
    <DashboardLayout>
      <div className="max-w-3xl mx-auto space-y-6">
        <header>
          <h1 className="text-2xl font-black text-text-primary">{tr('تنظیمات')}</h1>
          <p className="text-text-secondary">{tr('مدیریت ترجیحات و تنظیمات حساب')}</p>
        </header>

        {/* Appearance */}
        <Card className="p-6">
          <h3 className="font-semibold text-text-primary mb-6 flex items-center gap-2">
            <Palette className="w-5 h-5 text-turquoise" />
            ظاهر
          </h3>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-text-secondary mb-3">{tr('تم')}</label>
              <div className="flex gap-3">
                <button
                  onClick={() => setThemeMode('LIGHT')}
                  className={clsx(
                    'flex-1 p-4 rounded-[var(--radius-lg)] border-2 transition-all',
                    themeMode === 'LIGHT' ? 'border-turquoise bg-turquoise/10' : 'border-border hover:border-border-light'
                  )}
                >
                  <div className="flex items-center justify-center gap-2">
                    <Sun className="w-5 h-5" />
                    <span className="font-medium">{tr('روشن')}</span>
                  </div>
                </button>
                <button
                  onClick={() => setThemeMode('DARK')}
                  className={clsx(
                    'flex-1 p-4 rounded-[var(--radius-lg)] border-2 transition-all',
                    themeMode === 'DARK' ? 'border-turquoise bg-turquoise/10' : 'border-border hover:border-border-light'
                  )}
                >
                  <div className="flex items-center justify-center gap-2">
                    <Moon className="w-5 h-5" />
                    <span className="font-medium">{tr('تیره')}</span>
                  </div>
                </button>
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-text-secondary mb-3">{tr('زبان')}</label>
              <div className="flex gap-3">
                <button
                  onClick={() => setLanguagePersian(true)}
                  className={clsx(
                    'flex-1 p-4 rounded-[var(--radius-lg)] border-2 transition-all text-right',
                    isPersian ? 'border-turquoise bg-turquoise/10 text-turquoise' : 'border-border hover:border-border-light'
                  )}
                >
                  <span className="font-medium">{tr('فارسی')}</span>
                </button>
                <button
                  onClick={() => setLanguagePersian(false)}
                  className={clsx(
                    'flex-1 p-4 rounded-[var(--radius-lg)] border-2 transition-all',
                    !isPersian ? 'border-turquoise bg-turquoise/10 text-turquoise' : 'border-border hover:border-border-light'
                  )}
                >
                  <span className="font-medium">English</span>
                </button>
              </div>
            </div>
          </div>
        </Card>

        {/* Notifications */}
        <Card className="p-6">
          <h3 className="font-semibold text-text-primary mb-6 flex items-center gap-2">
            <Bell className="w-5 h-5 text-turquoise" />
            اعلان‌ها
          </h3>
          <div className="space-y-4">
            {[
              { label: 'اعلان‌های پروژه', desc: 'تغییرات وضعیت، نظرات، و مهلت‌ها', enabled: true },
              { label: 'اعلان‌های امنیتی', desc: 'ورودهای مشکوکه، تغییر رمز عبور', enabled: true },
              { label: 'اخبار و آپدیت‌ها', desc: 'ویژگی‌های جدید، وبلاگ، خبرنامه', enabled: false },
              { label: 'یادآوری‌های تسک', desc: 'مهلت‌های نزدیک، تسک‌های معوق', enabled: true },
            ].map((item, i) => (
              <div key={i} className="flex items-center justify-between p-4 rounded-[var(--radius-lg)] bg-surface hover:bg-surface-hover transition-colors cursor-pointer">
                <div className="flex-1">
                  <p className="font-medium text-text-primary">{item.label}</p>
                  <p className="text-sm text-text-secondary">{item.desc}</p>
                </div>
                <input
                  type="checkbox"
                  defaultChecked={item.enabled}
                  className="w-5 h-5 rounded border-border text-turquoise focus:ring-turquoise"
                />
              </div>
            ))}
            </div>
        </Card>

        {/* Security */}
        <Card className="p-6">
          <h3 className="font-semibold text-text-primary mb-6 flex items-center gap-2">
            <Shield className="w-5 h-5 text-turquoise" />
            امنیت
          </h3>
          <div className="space-y-4">
            <div className="flex items-center justify-between p-4 bg-surface rounded-[var(--radius-lg)]">
              <div>
                <p className="font-medium text-text-primary">{tr('احراز هویت دو مرحله‌ای (2FA)')}</p>
                <p className="text-sm text-text-muted">{tr('محافظت اضافی با Google Authenticator')}</p>
              </div>
              <Badge variant="success" dot>{tr('فعال')}</Badge>
            </div>
            <Button variant="outline" onClick={() => alert('صفحه تنظیمات 2FA')}>
              مدیریت 2FA
            </Button>
          </div>
        </Card>

        {/* Data & Privacy */}
        <Card className="p-6">
          <h3 className="font-semibold text-text-primary mb-6 flex items-center gap-2">
            <Database className="w-5 h-5 text-turquoise" />
            داده‌ها و حریم خصوصی
          </h3>
          <div className="flex flex-wrap gap-3">
            <Button variant="outline" leftIcon={<Download className="w-4 h-4" />}>{tr('صادرات داده‌ها')}</Button>
            <Button variant="outline" leftIcon={<Upload className="w-4 h-4" />}>{tr('واردات داده‌ها')}</Button>
            <Button variant="danger" leftIcon={<Trash2 className="w-4 h-4" />}>{tr('حذف حساب')}</Button>
          </div>
        </Card>
      </div>
    </DashboardLayout>
  );
}
