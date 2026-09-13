'use client';

import { Button } from '@/components/ui/Button';
import { clsx } from 'clsx';
import { Check, X, Zap, Shield, Award, Users, Code, Globe, Lock, ArrowRight, ArrowLeft } from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';
import { useT, useLang } from '@/lib/i18n';

const packages = [
  {
    id: 'starter',
    name: { fa: 'استارتاپی', en: 'Starter' },
    tagline: { fa: 'برای ایده‌های نوپا', en: 'For early ideas' },
    price: 1500,
    period: '/project',
    features: [
      { key: 'strategy', label: { fa: 'استراتژی برند پایه', en: 'Basic Brand Strategy' }, included: true },
      { key: 'content', label: { fa: '۵ محتوای AI', en: '5 AI Content Pieces' }, included: true },
      { key: 'video', label: { fa: '۱ ویدیو 1080p', en: '1 1080p Video' }, included: true },
      { key: 'design', label: { fa: 'طراحی لندینگ', en: 'Landing Page Design' }, included: true },
      { key: 'seo', label: { fa: 'سئو پایه', en: 'Basic SEO' }, included: true },
      { key: 'revisions', label: { fa: '۲ بازبینی', en: '2 Revisions' }, included: true },
      { key: 'support', label: { fa: 'پشتیبانی ایمیل', en: 'Email Support' }, included: true },
      { key: 'sla', label: { fa: 'SLA ۵ روزه', en: '5-day SLA' }, included: true },
      { key: 'analytics', label: { fa: 'داشبورد آنالیتیکس', en: 'Analytics Dashboard' }, included: false },
      { key: 'source', label: { fa: 'فایل‌های منبع', en: 'Source Files' }, included: false },
      { key: 'dedicated', label: { fa: 'مدیر پروژه اختصاصی', en: 'Dedicated PM' }, included: false },
      { key: 'unlimited', label: { fa: 'بازبینی نامحدود', en: 'Unlimited Revisions' }, included: false },
    ],
    cta: { fa: 'شروع پروژه', en: 'Start Project' },
    popular: false,
  },
  {
    id: 'enterprise',
    name: { fa: 'سازمانی', en: 'Enterprise' },
    tagline: { fa: 'برای برندهای در حال رشد', en: 'For growing brands' },
    price: 4500,
    period: '/project',
    features: [
      { key: 'strategy', label: { fa: 'استراتژی برند کامل', en: 'Full Brand Strategy' }, included: true },
      { key: 'content', label: { fa: '۲۰ محتوای AI', en: '20 AI Content Pieces' }, included: true },
      { key: 'video', label: { fa: '۳ ویدیو 4K', en: '3 4K Videos' }, included: true },
      { key: 'design', label: { fa: 'طراحی وب‌سایت کامل', en: 'Full Website Design' }, included: true },
      { key: 'seo', label: { fa: 'سئو پیشرفته + تکنیکال', en: 'Advanced SEO' }, included: true },
      { key: 'revisions', label: { fa: '۵ بازبینی', en: '5 Revisions' }, included: true },
      { key: 'support', label: { fa: 'پشتیبانی اولویت‌دار', en: 'Priority Support' }, included: true },
      { key: 'sla', label: { fa: 'SLA ۳ روزه', en: '3-day SLA' }, included: true },
      { key: 'analytics', label: { fa: 'داشبورد آنالیتیکس پیشرفته', en: 'Advanced Analytics' }, included: true },
      { key: 'source', label: { fa: 'فایل‌های منبع کامل', en: 'Full Source Files' }, included: true },
      { key: 'dedicated', label: { fa: 'مدیر پروژه اختصاصی', en: 'Dedicated PM' }, included: true },
      { key: 'unlimited', label: { fa: 'بازبینی نامحدود', en: 'Unlimited Revisions' }, included: false },
    ],
    cta: { fa: 'شروع پروژه', en: 'Start Project' },
    popular: true,
  },
  {
    id: 'cinematic',
    name: { fa: 'سینمایی', en: 'Cinematic' },
    tagline: { fa: 'برای کمپین‌های بزرگ', en: 'For major campaigns' },
    price: 12000,
    period: '/campaign',
    features: [
      { key: 'strategy', label: { fa: 'استراتژی ۳۶۰ درجه', en: '360° Strategy' }, included: true },
      { key: 'content', label: { fa: 'محتوای نامحدود', en: 'Unlimited Content' }, included: true },
      { key: 'video', label: { fa: 'ویدیو 8K سینمایی', en: '8K Cinematic Video' }, included: true },
      { key: 'design', label: { fa: 'اکوسیستم دیجیتال کامل', en: 'Full Digital Ecosystem' }, included: true },
      { key: 'seo', label: { fa: 'سئو سازمانی + بین‌الملل', en: 'Enterprise SEO' }, included: true },
      { key: 'revisions', label: { fa: 'بازبینی نامحدود', en: 'Unlimited Revisions' }, included: true },
      { key: 'support', label: { fa: 'پشتیبانی ۲۴/۷ اختصاصی', en: '24/7 Dedicated Support' }, included: true },
      { key: 'sla', label: { fa: 'SLA ۲ روزه', en: '2-day SLA' }, included: true },
      { key: 'analytics', label: { fa: 'آنالیتیکس بی‌درنگ + AI', en: 'Real-time AI Analytics' }, included: true },
      { key: 'source', label: { fa: 'فایل‌های منبع + IP Rights', en: 'Source Files + IP Rights' }, included: true },
      { key: 'dedicated', label: { fa: 'تیم اختصاصی کامل', en: 'Full Dedicated Team' }, included: true },
      { key: 'unlimited', label: { fa: 'بازبینی نامحدود', en: 'Unlimited Revisions' }, included: true },
    ],
    cta: { fa: 'مذاکره اختصاصی', en: 'Custom Quote' },
    popular: false,
  },
];

const FEATURE_ICONS: Record<string, React.ComponentType<{ className?: string }>> = {
  strategy: Award,
  content: Zap,
  video: Code,
  design: Globe,
  seo: Shield,
  revisions: ArrowRight,
  support: Users,
  sla: Award,
  analytics: Code,
  source: Lock,
  dedicated: Users,
  unlimited: ArrowRight,
};

export function PackageComparator() {
  const t = useT();
  const lang = useLang((s) => s.lang);
  const navigateTo = useNavigationStore((s) => s.navigateTo);
  const Arrow = lang === 'fa' ? ArrowLeft : ArrowRight;
  const startProject = () => navigateTo('PROJECTS');
  return (
    <section id="packages" aria-labelledby="packages-title" className="relative">
      <div className="absolute inset-0 opacity-5" aria-hidden="true">
        <div className="absolute inset-0 bg-gradient-to-b from-transparent via-copper/5 to-transparent" />
      </div>

      <div className="relative container-main">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <h2 id="packages-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            {t('common.compare')} <span className="gradient-text">{t('packages.title')}</span>
          </h2>
          <p className="text-lg text-text-secondary">
            {t('packages.subtitle')}
          </p>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 lg:gap-8 max-w-6xl mx-auto items-stretch">
          {packages.map((pkg, index) => (
            <article
              key={pkg.id}
              className={clsx(
                'relative glass-card flex flex-col h-full rounded-2xl transition-transform duration-300 hover:-translate-y-1',
                pkg.popular && 'border-2 border-turquoise shadow-[var(--shadow-glow-turquoise)] lg:scale-[1.03]'
              )}
            >
              {pkg.popular && (
                <div className="absolute -top-3 inset-x-0 flex justify-center pointer-events-none">
                  <span className="px-4 py-1 bg-turquoise text-midnight text-xs font-bold rounded-full shadow-lg whitespace-nowrap">
                    {t('packages.popular')}
                  </span>
                </div>
              )}

              <div className="p-6 lg:p-8 space-y-6">
                <header className="text-center pb-6 border-b border-border">
                  <h3 className="text-2xl font-black text-text-primary mb-2">{pkg.name[lang]}</h3>
                  <p className="text-text-secondary text-sm">{pkg.tagline[lang]}</p>
                </header>

                <div className="text-center">
                  <div className="text-4xl sm:text-5xl font-black gradient-text mb-1">${pkg.price.toLocaleString()}</div>
                  <div className="text-text-muted text-sm">{pkg.period}</div>
                </div>

                <Button
                  variant={pkg.popular ? 'primary' : 'outline'}
                  fullWidth
                  size="lg"
                  onClick={startProject}
                >
                  {pkg.cta[lang]}
                </Button>

                <ul className="space-y-3 pt-6 border-t border-border" role="list">
                  {pkg.features.map((feature) => (
                    <li key={feature.key} className="flex items-center gap-2.5">
                      {feature.included ? (
                        <Check className="w-5 h-5 text-success flex-shrink-0" aria-hidden />
                      ) : (
                        <X className="w-5 h-5 text-text-muted opacity-50 flex-shrink-0" aria-hidden />
                      )}
                      <span className={clsx(
                        'text-sm leading-6',
                        feature.included ? 'text-text-primary' : 'text-text-muted line-through opacity-70'
                      )}>
                        {feature.label[lang]}
                      </span>
                    </li>
                  ))}
                </ul>
              </div>
            </article>
          ))}
        </div>

        <div className="text-center mt-12 glass-card p-8 max-w-2xl mx-auto">
          <h3 className="text-xl font-bold text-text-primary mb-3">{t('packages.custom_title')}</h3>
          <p className="text-text-secondary mb-6">{t('packages.custom_desc')}</p>
          <Button variant="primary" size="lg" onClick={startProject}>
            {t('packages.request_quote')}
            <Arrow className="w-5 h-5" />
          </Button>
        </div>
      </div>
    </section>
  );
}