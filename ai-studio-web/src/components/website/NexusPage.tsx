'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { Calculator, Zap, ArrowRight, CheckCircle, Target, DollarSign, Clock, Package, Users, Shield, BarChart, TrendingUp } from 'lucide-react';
import { PackageComparator } from './PackageComparator';
import { HyperframesSection } from './HyperframesSection';
import { useNavigationStore } from '@/stores/navigationStore';

const SCALE_OPTIONS = [
  { id: 'starter', label: { fa: 'استارتاپی / خرد', en: 'Starter' }, base: 1500, desc: { fa: 'مناسب پروژه‌های کوچک و MVP', en: 'Small projects & MVPs' }, timeline: '۳-۵ روز' },
  { id: 'enterprise', label: { fa: 'سازمانی پریمیوم', en: 'Enterprise' }, base: 4500, desc: { fa: 'پروژه‌های متوسط و بزرگ', en: 'Medium to large projects' }, timeline: '۱-۲ هفته' },
  { id: 'cinematic', label: { fa: 'کمپین سینمایی کامل', en: 'Cinematic Campaign' }, base: 12000, desc: { fa: 'تولید‌های سینمایی حرفه‌ای', en: 'Professional cinematic' }, timeline: '۳-۴ هفته' },
];

const QUALITY_OPTIONS = [
  { id: 'hd', label: { fa: '1080p HD استاندارد', en: '1080p HD Standard' }, multiplier: 1.0 },
  { id: '4k', label: { fa: '4K سینمایی AI', en: '4K Cinematic AI' }, multiplier: 1.3 },
  { id: '8k', label: { fa: '8K Ultra Render', en: '8K Ultra Render' }, multiplier: 1.8 },
];

const HUB_OPTIONS = [
  { id: 'X_PRODUCTION', label: { fa: 'تولید ویدیو AI', en: 'AI Video Production' } },
  { id: 'X_CREATIVE', label: { fa: 'استراتژی خلاق', en: 'Creative Strategy' } },
  { id: 'X_DIGITAL', label: { fa: 'محصولات دیجیتال', en: 'Digital Products' } },
  { id: 'X_ADVERTISING', label: { fa: 'کمپین‌های تبلیغاتی', en: 'Ad Campaigns' } },
  { id: 'X_ARCHITECTURY', label: { fa: 'معماری برند', en: 'Brand Architecture' } },
  { id: 'X_AI_LAB', label: { fa: 'آزمایشگاه AI', en: 'AI Lab' } },
];

const SLA_TIERS = [
  { id: 'essential', name: { fa: 'اسنشیال', en: 'Essential' }, response: '۲۴ ساعت', resolution: '۵ روز', price: 'شامل', features: ['پشتیبانی ایمیل', 'SLA ۵ روزه', 'بازبینی ۲ بار'] },
  { id: 'professional', name: { fa: 'حرفه‌ای', en: 'Professional' }, response: '۸ ساعت', resolution: '۳ روز', price: '+%۱۵', popular: true, features: ['پشتیبانی اولویت‌دار', 'SLA ۳ روزه', 'بازبینی ۵ بار', 'مدیر پروژه'] },
  { id: 'retainer', name: { fa: 'ریتیینر', en: 'Retainer' }, response: '۴ ساعت', resolution: '۲ روز', price: '+%۳۰', features: ['پشتیبانی ۲۴/۷', 'SLA ۲ روزه', 'بازبینی نامحدود', 'تیم اختصاصی', 'گزارش ماهانه'] },
  { id: 'enterprise', name: { fa: 'انترپرایز', en: 'Enterprise' }, response: '۲ ساعت', resolution: '۱ روز', price: 'توافقی', features: ['تیم کامل اختصاصی', 'SLA ۱ روزه', 'استراتژی ۳۶۰', 'دسترسی API', 'حضور در محل'] },
];

export function NexusPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();
  const [selectedScale, setSelectedScale] = useState('enterprise');
  const [selectedQuality, setSelectedQuality] = useState('4k');
  const [selectedHub, setSelectedHub] = useState('X_PRODUCTION');
  const [briefText, setBriefText] = useState('');
  const [selectedSla, setSelectedSla] = useState('professional');
  const [showResults, setShowResults] = useState(false);

  const baseCost = SCALE_OPTIONS.find(o => o.id === selectedScale)?.base || 4500;
  const qualityMult = QUALITY_OPTIONS.find(o => o.id === selectedQuality)?.multiplier || 1.3;
  const slaMult = SLA_TIERS.find(o => o.id === selectedSla)?.price === 'شامل' ? 1 : SLA_TIERS.find(o => o.id === selectedSla)?.price === '+%۱۵' ? 1.15 : 1.3;
  const totalCost = Math.round(baseCost * qualityMult * slaMult);

  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[50vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-bl from-turquoise/20 to-transparent" />
        </div>
        <div className="relative container-main py-16">
          <header className="text-center max-w-3xl mx-auto">
            <Badge variant="primary" className="mb-4" dot>{tr('سامانه X Nexus')}</Badge>
            <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
              محاسبه‌گر هوشمند <span className="gradient-text">{tr('سرمایه‌گذاری پروژه')}</span>
            </h1>
            <p className="text-lg text-text-secondary">
              بریف ثبت کنید، هزینه و زمان تحویل را لحظه‌ای محاسبه کنید
            </p>
          </header>
        </div>
      </section>

      {/* Main Calculator */}
      <section className="container-main">
        <div className="grid lg:grid-cols-2 gap-8 max-w-5xl mx-auto">
          {/* Input Form */}
          <Card className="p-6 lg:p-8 space-y-6 sticky top-24">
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
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                {HUB_OPTIONS.map((hub) => (
                  <button
                    key={hub.id}
                    onClick={() => setSelectedHub(hub.id)}
                    className={clsx(
                      'p-3 rounded-[var(--radius-md)] border-2 transition-all text-right text-sm',
                      selectedHub === hub.id
                        ? 'border-turquoise bg-turquoise/10 text-turquoise'
                        : 'border-border hover:border-border-light hover:bg-surface'
                    )}
                  >
                    {L(hub.label)}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('مقیاس و حجم پروژه')}</label>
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
                    <p className="text-xs text-text-muted mt-1">{L(opt.desc)} • {opt.timeline}</p>
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('کیفیت و رزولوشن خروجی')}</label>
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

            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('سطح خدمات SLA')}</label>
              <div className="space-y-2">
                {SLA_TIERS.map((tier) => (
                  <button
                    key={tier.id}
                    onClick={() => setSelectedSla(tier.id)}
                    className={clsx(
                      'w-full p-4 rounded-[var(--radius-md)] border-2 transition-all text-right',
                      selectedSla === tier.id
                        ? 'border-turquoise bg-turquoise/10 text-turquoise'
                        : 'border-border hover:border-border-light hover:bg-surface'
                    )}
                  >
                    <div className="flex items-center justify-between">
                      <div>
                        <span className="font-medium">{L(tier.name)}</span>
                        {tier.popular && <Badge variant="primary" className="ml-2 text-xs">{tr('محبوب')}</Badge>}
                      </div>
                      <div className="text-left">
                        <span className="font-bold text-turquoise">{tier.price}</span>
                        <span className="text-xs text-text-muted ml-2">{tier.response} / {tier.resolution}</span>
                      </div>
                    </div>
                    <div className="flex flex-wrap gap-1 mt-2">
                      {tier.features.map((f, i) => <Badge key={i} variant="outline" className="text-[10px]">{f}</Badge>)}
                    </div>
                  </button>
                ))}
              </div>
            </div>

            <Button
              size="lg"
              fullWidth
              leftIcon={<ArrowRight className="w-5 h-5" />}
              onClick={() => setShowResults(true)}
              className="pt-4 border-t border-border"
            >
              محاسبه و مشاهده جزئیات
            </Button>
          </Card>

          {/* Results Panel */}
          <div className="space-y-6">
            <Card className="p-6 lg:p-8 space-y-6">
              <h3 className="text-lg font-bold text-text-primary flex items-center gap-2">
                <Calculator className="w-5 h-5 text-copper" />
                تخمین هزینه و جزئیات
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
                <div className="flex items-center justify-between text-lg">
                  <span className="text-text-secondary">SLA: {SLA_TIERS.find(o => o.id === selectedSla)?.name.fa}</span>
                  <Badge variant="outline">{SLA_TIERS.find(o => o.id === selectedSla)?.price}</Badge>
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
                  <div className="text-xs text-text-secondary">{tr('تحویل و SLA (۱۵٪)')}</div>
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

              <Button variant="outline" fullWidth onClick={() => navigateToWebsiteSection('CONTACT')}>
                درخواست پروپوزال رسمی
                <ArrowRight className="w-5 h-5" />
              </Button>
            </Card>

          </div>
        </div>
      </section>

      {/* HeyGen Hyperframes — AI Video Frames */}
      <HyperframesSection />

      {/* Package Comparator — full-width row below the calculator */}
      <div className="mt-10">
        <PackageComparator />
      </div>

      {/* Features */}
      <section className="container-main">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <h2 className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            مزایای <span className="gradient-text">X Nexus</span>
          </h2>
        </header>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 max-w-4xl mx-auto">
          {[
            { icon: Zap, title: 'محاسبه لحظه‌ای', desc: 'بدون انتظار، قیمت دقیق بر اساس پارامترها' },
            { icon: Target, title: 'شفافیت کامل', desc: 'تفکیک هزینه: استراتژی، تولید، QA، تحویل' },
            { icon: Shield, title: 'SLA گارانتی', desc: 'زمان‌بندی تضمینی، پشتیبانی سطح‌بندی' },
            { icon: Users, title: 'تیم مناسب', desc: 'اختصاص تیم تخصصی بر اساس هاب و مقیاس' },
            { icon: BarChart, title: 'آنالیتیکس زنده', desc: 'پایش KPI، ROI، و پیشرفت در داشبورد' },
            { icon: TrendingUp, title: 'مقیاس‌پذیر', desc: 'از استارتاپ تا انترپرایز، با نیاز شما رشد می‌کند' },
          ].map((item, i) => (
            <Card key={i} className="p-6 text-center glass-card hover:border-turquoise/30 transition-all">
              <item.icon className="w-12 h-12 mx-auto mb-4 text-turquoise" />
              <h3 className="font-bold text-text-primary mb-2">{item.title}</h3>
              <p className="text-text-secondary text-sm">{item.desc}</p>
            </Card>
          ))}
        </div>
      </section>
    </div>
  );
}
