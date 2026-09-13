'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { Button } from '@/components/ui/Button';
import { useNavigationStore } from '@/stores/navigationStore';
import { ArrowRight, Zap, Brain, Target, Users, BarChart } from 'lucide-react';
import { clsx } from 'clsx';

const features = [
  { icon: Brain, title: { fa: 'هوش مصنوعی پیشرفته', en: 'Advanced AI' }, desc: { fa: 'Gemini 1.5 Flash و Vertex AI', en: 'Gemini 1.5 Flash & Vertex AI' } },
  { icon: Target, title: { fa: 'مدیریت پروژه کامل', en: 'Full Project Mgmt' }, desc: { fa: 'از ایده تا تحویل', en: 'From idea to delivery' } },
  { icon: Users, title: { fa: 'تیم‌های تخصصی', en: 'Specialized Teams' }, desc: { fa: '۸ هاب تخصصی', en: '8 specialized hubs' } },
  { icon: BarChart, title: { fa: 'آنالیتیکس زنده', en: 'Live Analytics' }, desc: { fa: 'KPI و SLA در لحظه', en: 'Real-time KPI & SLA' } },
];

export function HeroSection() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateTo } = useNavigationStore();

  return (
    <section className="relative min-h-[90vh] flex items-center justify-center overflow-hidden">
      {/* Background Animation */}
      <div className="absolute inset-0" aria-hidden="true">
        <div className="absolute top-1/4 left-1/4 w-96 h-96 bg-turquoise/10 rounded-full blur-3xl animate-pulse" />
        <div className="absolute bottom-1/4 right-1/4 w-96 h-96 bg-copper/10 rounded-full blur-3xl animate-pulse" style={{ animationDelay: '1s' }} />
        <div className="absolute top-1/2 left-1/2 w-72 h-72 bg-turquoise/5 rounded-full blur-3xl animate-pulse" style={{ animationDelay: '2s' }} />
      </div>

      {/* Grid Pattern */}
      <div className="absolute inset-0 opacity-5" aria-hidden="true">
        <svg className="w-full h-full" viewBox="0 0 100 100" preserveAspectRatio="none">
          <defs>
            <pattern id="grid" width="10" height="10" patternUnits="userSpaceOnUse">
              <path d="M 10 0 L 0 0 0 10" fill="none" stroke="currentColor" strokeWidth="0.5" />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#grid)" />
        </svg>
      </div>

      <div className="relative container-main py-20">
        <div className="max-w-5xl mx-auto text-center space-y-8 animate-slide-up">
          {/* Badge */}
          <div className="inline-flex items-center gap-2 px-4 py-2 rounded-full bg-turquoise/10 border border-turquoise/30 text-turquoise text-sm font-medium">
            <span className="w-2 h-2 rounded-full bg-turquoise animate-pulse" />
            نسخه ۲.۰ • سیستم عامل محتوای جامع
          </div>

          {/* Main Headline */}
          <h1 className="text-5xl sm:text-6xl lg:text-7xl font-black leading-tight tracking-tight">
            <span className="text-text-primary">{tr('سیستم عامل')}</span>
            <br />
            <span className="gradient-text">{tr('تولید محتوای جامع')}</span>
          </h1>

          {/* Subtitle */}
          <p className="text-lg sm:text-xl text-text-secondary max-w-3xl mx-auto leading-relaxed">
            پلتفرم یکپارچه مدیریت پروژه، تولید محتوا با هوش مصنوعی، استراتژی برند و اکوسیستم خلاقیت
            برای استودیوهای مدرن و برندهای پیشرو
          </p>

          {/* CTA Buttons */}
          <div className="flex flex-col sm:flex-row items-center justify-center gap-4 pt-4">
            <Button
              size="lg"
              leftIcon={<ArrowRight className="w-5 h-5" />}
              onClick={() => navigateTo('HOME')}
              className="gap-3 px-8 py-4 text-base"
            >
              ورود به داشبورد
            </Button>
            <Button
              variant="outline"
              size="lg"
              leftIcon={<Brain className="w-5 h-5" />}
              onClick={() => navigateTo('CHAT')}
              className="gap-3 px-8 py-4 text-base"
            >
              چت هوش مصنوعی
            </Button>
            <Button
              variant="outline"
              size="lg"
              onClick={() => navigateTo('MAIN_WEBSITE')}
              className="px-8 py-4 text-base"
            >
              مشاهده وب‌سایت
              <ArrowRight className="w-5 h-5" />
            </Button>
          </div>

          {/* Trust Indicators */}
          <div className="flex flex-wrap items-center justify-center gap-8 pt-8 text-text-muted text-sm">
            <div className="flex items-center gap-2">
              <Zap className="w-4 h-4 text-turquoise" />
              <span>{tr('۱۵۰۰+ درخواست روزانه AI')}</span>
            </div>
            <div className="flex items-center gap-2">
              <Target className="w-4 h-4 text-copper" />
              <span>{tr('۸ هاب تخصصی')}</span>
            </div>
            <div className="flex items-center gap-2">
              <Brain className="w-4 h-4 text-success" />
              <span>Gemini 1.5 Flash</span>
            </div>
            <div className="flex items-center gap-2">
              <Users className="w-4 h-4 text-info" />
              <span>{tr('تیم‌های همکار')}</span>
            </div>
          </div>

          {/* Feature Highlights */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-6 pt-12 max-w-4xl mx-auto">
            {features.map((feature, index) => {
              const Icon = feature.icon;
              return (
                <div
                  key={index}
                  className={clsx(
                    'glass-card p-6 text-right group',
                    'hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)] transition-all duration-300'
                  )}
                >
                  <div className="w-12 h-12 rounded-[var(--radius-lg)] bg-turquoise/10 flex items-center justify-center mb-4 group-hover:bg-turquoise/20 transition-colors">
                    <Icon className="w-6 h-6 text-turquoise" />
                  </div>
                  <h3 className="font-semibold text-text-primary mb-1">{L(feature.title)}</h3>
                  <p className="text-sm text-text-secondary">{L(feature.desc)}</p>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* Scroll Indicator */}
      <div className="absolute bottom-8 left-1/2 -translate-x-1/2 animate-bounce" aria-hidden="true">
        <svg className="w-6 h-6 text-text-muted" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 14l-7 7m0 0l-7-7m7 7V3" />
        </svg>
      </div>
    </section>
  );
}