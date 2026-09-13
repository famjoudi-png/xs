'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { useNavigationStore } from '@/stores/navigationStore';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Badge } from '@/components/ui/Badge';
import { PackageComparator } from '@/components/website/PackageComparator';
import { Zap, Calculator, ArrowRight, CheckCircle, XCircle } from 'lucide-react';
import { clsx } from 'clsx';

const SCALE_OPTIONS = [
  { id: 'starter', label: { fa: 'استارتاپی / خرد', en: 'Starter' }, base: 1500, desc: { fa: 'مناسب پروژه‌های کوچک', en: 'Small projects' } },
  { id: 'enterprise', label: { fa: 'سازمانی پریمیوم', en: 'Enterprise' }, base: 4500, desc: { fa: 'پروژه‌های متوسط و بزرگ', en: 'Medium to large projects' } },
  { id: 'cinematic', label: { fa: 'کمپین سینمایی کامل', en: 'Cinematic Campaign' }, base: 12000, desc: { fa: 'تولید‌های سینمایی حرفه‌ای', en: 'Professional cinematic' } },
];

const QUALITY_OPTIONS = [
  { id: 'hd', label: { fa: '1080p HD استاندارد', en: '1080p HD Standard' }, multiplier: 1.0 },
  { id: '4k', label: { fa: '4K سینمایی AI', en: '4K Cinematic AI' }, multiplier: 1.3 },
  { id: '8k', label: { fa: '8K Ultra Render', en: '8K Ultra Render' }, multiplier: 1.8 },
];

const HUB_OPTIONS = [
  { id: 'X_PRODUCTION', label: { fa: 'تولید ویدیو AI', en: 'AI Video Production' }, icon: 'Clapperboard' },
  { id: 'X_CREATIVE', label: { fa: 'استراتژی خلاق', en: 'Creative Strategy' }, icon: 'Palette' },
  { id: 'X_DIGITAL', label: { fa: 'محصولات دیجیتال', en: 'Digital Products' }, icon: 'Monitor' },
  { id: 'X_ADVERTISING', label: { fa: 'کمپین‌های تبلیغاتی', en: 'Ad Campaigns' }, icon: 'Megaphone' },
];

export function NexusTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();
  const [selectedScale, setSelectedScale] = useState('enterprise');
  const [selectedQuality, setSelectedQuality] = useState('4k');
  const [selectedHub, setSelectedHub] = useState('X_PRODUCTION');
  const [briefText, setBriefText] = useState('');

  const baseCost = SCALE_OPTIONS.find(o => o.id === selectedScale)?.base || 4500;
  const qualityMult = QUALITY_OPTIONS.find(o => o.id === selectedQuality)?.multiplier || 1.3;
  const totalCost = Math.round(baseCost * qualityMult);

  return (
    <section id="nexus-teaser" aria-labelledby="nexus-teaser-title" className="relative">
      <div className="absolute inset-0 opacity-5" aria-hidden="true">
        <div className="absolute top-0 right-0 w-full h-full bg-gradient-to-bl from-turquoise/10 to-transparent" />
      </div>

      <div className="relative container-main">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <Badge variant="primary" className="mb-4" dot>
            سامانه X Nexus
          </Badge>
          <h2 id="nexus-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            محاسبه‌گر هوشمند <span className="gradient-text">{tr('سرمایه‌گذاری پروژه')}</span>
          </h2>
          <p className="text-lg text-text-secondary">
            بریف خود را ثبت کنید، هزینه و زمان تحویل را به طور لحظه‌ای محاسبه کنید
          </p>
        </header>

        <div className="grid lg:grid-cols-2 gap-8 max-w-5xl mx-auto">
          {/* Intake Form */}
          <div className="glass-card p-6 lg:p-8 space-y-6">
            <h3 className="text-lg font-bold text-text-primary flex items-center gap-2">
              <Zap className="w-5 h-5 text-turquoise" />
              بریف پروژه
            </h3>

            <Input
              label="عنوان پروژه"
              placeholder={tr('مثال: کمپین راه‌اندازی محصول جدید')}
              value={briefText}
              onChange={(e) => setBriefText(e.target.value)}
              leftIcon={<Calculator className="w-5 h-5" />}
            />

            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('هاب تخصصی')}</label>
              <div className="grid grid-cols-2 gap-3">
                {HUB_OPTIONS.map((hub) => (
                  <button
                    key={hub.id}
                    onClick={() => setSelectedHub(hub.id)}
                    className={clsx(
                      'p-3 rounded-[var(--radius-md)] border-2 transition-all text-right',
                      selectedHub === hub.id
                        ? 'border-turquoise bg-turquoise/10 text-turquoise'
                        : 'border-border hover:border-border-light hover:bg-surface'
                    )}
                  >
                    <span className="font-medium">{L(hub.label)}</span>
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('مقیاس پروژه')}</label>
              <div className="space-y-2">
                {SCALE_OPTIONS.map((opt) => (
                  <button
                    key={opt.id}
                    onClick={() => setSelectedScale(opt.id)}
                    className={clsx(
                      'w-full p-4 rounded-[var(--radius-md)] border-2 transition-all text-right',
                      selectedScale === opt.id
                        ? 'border-copper bg-copper/10 text-copper'
                        : 'border-border hover:border-border-light hover:bg-surface'
                    )}
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-medium">{L(opt.label)}</span>
                      <Badge variant="neutral" className="text-xs">${opt.base.toLocaleString()}</Badge>
                    </div>
                    <p className="text-xs text-text-muted mt-1">{L(opt.desc)}</p>
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('کیفیت خروجی')}</label>
              <div className="grid grid-cols-3 gap-2">
                {QUALITY_OPTIONS.map((opt) => (
                  <button
                    key={opt.id}
                    onClick={() => setSelectedQuality(opt.id)}
                    className={clsx(
                      'p-3 rounded-[var(--radius-md)] border-2 transition-all text-center',
                      selectedQuality === opt.id
                        ? 'border-turquoise bg-turquoise/10 text-turquoise'
                        : 'border-border hover:border-border-light hover:bg-surface'
                    )}
                  >
                    <span className="font-medium text-sm">{L(opt.label)}</span>
                    <div className="text-xs text-text-muted mt-1">{Math.round(opt.multiplier * 100)}%</div>
                  </button>
                ))}
              </div>
            </div>

            <Button
              size="lg"
              fullWidth
              leftIcon={<ArrowRight className="w-5 h-5" />}
              onClick={() => navigateToWebsiteSection('NEXUS')}
            >
              محاسبه و ورود به سامانه Nexus
            </Button>
          </div>

          {/* Cost Breakdown */}
          <div className="glass-card p-6 lg:p-8 space-y-6">
            <h3 className="text-lg font-bold text-text-primary flex items-center gap-2">
              <Calculator className="w-5 h-5 text-copper" />
              تخمین هزینه
            </h3>

            <div className="bg-midnight/50 rounded-[var(--radius-lg)] p-6 space-y-4">
              <div className="flex items-center justify-between text-lg">
                <span className="text-text-secondary">مقیاس: {SCALE_OPTIONS.find(o => o.id === selectedScale)?.label.fa}</span>
                <Badge variant="secondary">${baseCost.toLocaleString()}</Badge>
              </div>
              <div className="flex items-center justify-between text-lg">
                <span className="text-text-secondary">کیفیت: {QUALITY_OPTIONS.find(o => o.id === selectedQuality)?.label.fa}</span>
                <Badge variant="primary">×{QUALITY_OPTIONS.find(o => o.id === selectedQuality)?.multiplier}</Badge>
              </div>
              <hr className="border-border" />
              <div className="flex items-center justify-between text-xl font-bold pt-2">
                <span className="text-text-primary">{tr('مجموع تخمینی')}</span>
                <span className="gradient-text">${totalCost.toLocaleString()} USD</span>
              </div>
            </div>

            <div className="grid grid-cols-4 gap-4 text-center">
              <div className="p-4 bg-turquoise/10 rounded-[var(--radius-lg)]">
                <div className="text-2xl font-bold text-turquoise">${Math.round(totalCost * 0.2).toLocaleString()}</div>
                <div className="text-xs text-text-secondary">{tr('استراتژی (۲۰٪)')}</div>
              </div>
              <div className="p-4 bg-copper/10 rounded-[var(--radius-lg)]">
                <div className="text-2xl font-bold text-copper">${Math.round(totalCost * 0.5).toLocaleString()}</div>
                <div className="text-xs text-text-secondary">{tr('تولید AI (۵۰٪)')}</div>
              </div>
              <div className="p-4 bg-warning/10 rounded-[var(--radius-lg)]">
                <div className="text-2xl font-bold text-warning">${Math.round(totalCost * 0.15).toLocaleString()}</div>
                <div className="text-xs text-text-secondary">{tr('QA (۱۵٪)')}</div>
              </div>
              <div className="p-4 bg-info/10 rounded-[var(--radius-lg)]">
                <div className="text-2xl font-bold text-info">${Math.round(totalCost * 0.15).toLocaleString()}</div>
                <div className="text-xs text-text-secondary">{tr('تحویل (۱۵٪)')}</div>
              </div>
            </div>

            <div className="p-4 bg-success/10 rounded-[var(--radius-lg)] border border-success/20">
              <div className="flex items-center gap-2 text-success mb-2">
                <CheckCircle className="w-5 h-5" />
                <span className="font-medium">{tr('زمان تحویل پیش‌بینی‌شده')}</span>
              </div>
              <p className="text-text-secondary">
                {selectedScale === 'starter' ? '۳ تا ۵ روز' : selectedScale === 'enterprise' ? '۱ تا ۲ هفته' : '۳ تا ۴ هفته'}
              </p>
            </div>

            <Button
              variant="outline"
              fullWidth
              onClick={() => navigateToWebsiteSection('NEXUS')}
            >
              مشاهده کامل در Nexus
              <ArrowRight className="w-5 h-5" />
            </Button>
          </div>
        </div>

        {/* Package Comparator Preview */}
        <PackageComparator />
      </div>
    </section>
  );
}