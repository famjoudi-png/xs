'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { clsx } from 'clsx';
import { Zap, Cpu, ShieldCheck, Truck, BarChart, BookOpen, ArrowRight, Brain, FileText } from 'lucide-react';
import { MEDIA_OS_STAGES, MEDIA_OS_STAGE_LABELS, type MediaOsStage } from '@/types';

const STAGE_ICONS: Record<MediaOsStage, React.ComponentType<{ className?: string }>> = {
  DISCOVERY: Zap,
  BRAND_INTELLIGENCE: Brain,
  CREATIVE_PREPROD: FileText,
  PRODUCTION: Cpu,
  QA_STAGE_GATES: ShieldCheck,
  SLA_DELIVERY: Truck,
  PUBLISHING_ANALYTICS: BarChart,
  KNOWLEDGE_CAPTURE: BookOpen,
};

const STAGE_COLORS: Record<MediaOsStage, string> = {
  DISCOVERY: '#FF6B00',
  BRAND_INTELLIGENCE: '#8B5CF6',
  CREATIVE_PREPROD: '#00E5FF',
  PRODUCTION: '#10B981',
  QA_STAGE_GATES: '#F59E0B',
  SLA_DELIVERY: '#EC4899',
  PUBLISHING_ANALYTICS: '#00C8FF',
  KNOWLEDGE_CAPTURE: '#6366F1',
};

export function PipelineInfographic() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  return (
    <section id="pipeline" aria-labelledby="pipeline-title" className="relative">
      <div className="absolute inset-0 opacity-5" aria-hidden="true">
        <svg className="w-full h-full" viewBox="0 0 100 100" preserveAspectRatio="none">
          <defs>
            <pattern id="dots" width="20" height="20" patternUnits="userSpaceOnUse">
              <circle cx="10" cy="10" r="1" fill="currentColor" />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#dots)" />
        </svg>
      </div>

      <div className="relative container-main py-4">
        <header className="text-center max-w-3xl mx-auto mb-16">
          <h2 id="pipeline-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            خط لوله <span className="gradient-text">Media OS</span>
          </h2>
          <p className="text-lg text-text-secondary">
            ۸ مرحله استاندارد از پذیرش سرنخ تا ثبت دانش و خروجی IP
          </p>
        </header>

        <div className="relative">
          {/* Connecting Line */}
          <div className="hidden lg:block absolute top-16 right-0 left-0 h-0.5 bg-gradient-to-l from-transparent via-border to-transparent z-0" />

          <div className="relative z-10">
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 lg:gap-0">
              {MEDIA_OS_STAGES.map((stage, index) => {
                const label = MEDIA_OS_STAGE_LABELS[stage];
                const Icon = STAGE_ICONS[stage];
                const color = STAGE_COLORS[stage];

                return (
                  <article
                    key={stage}
                    className={clsx(
                      'relative lg:px-4',
                      index % 2 === 0 ? 'lg:pt-8' : 'lg:pt-20'
                    )}
                  >
                    {/* Step Number */}
                    <div className="absolute lg:left-1/2 lg:-translate-x-1/2 top-0 w-10 h-10 rounded-full flex items-center justify-center text-sm font-black text-midnight z-10"
                      style={{ backgroundColor: color }}
                    >
                      {label.number}
                    </div>

                    {/* Card */}
                    <div className={clsx(
                      'glass-card p-6 h-full transition-all duration-300',
                      'hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)]',
                      'hover:scale-[1.02]'
                    )}>
                      {/* Icon */}
                      <div
                        className="w-12 h-12 rounded-[var(--radius-lg)] flex items-center justify-center mb-4 mx-auto"
                        style={{ backgroundColor: `${color}15` }}
                      >
                        <Icon className="w-6 h-6" style={{ color }} />
                      </div>

                      {/* Content */}
                      <div className="text-center">
                        <h3 className="font-semibold text-text-primary mb-2">{L(label)}</h3>
                        <p className="text-sm text-text-secondary mb-4">{label.en}</p>

                        {/* Progress indicator */}
                        <div className="flex items-center justify-center gap-2 text-xs text-text-muted">
                          <span className="flex items-center gap-1">
                            <ArrowRight className="w-3 h-3" />
                            فاز {label.number}
                          </span>
                        </div>
                      </div>
                    </div>
                  </article>
                );
              })}
            </div>
          </div>
        </div>

        {/* Mobile Scroll Hint */}
        <div className="lg:hidden text-center mt-8 text-text-muted text-sm">
          ← اسکرول افقی برای مشاهده تمام مراحل →
        </div>
      </div>
    </section>
  );
}