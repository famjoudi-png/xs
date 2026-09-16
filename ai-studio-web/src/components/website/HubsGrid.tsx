'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useNavigationStore } from '@/stores/navigationStore';
import { STUDIO_HUB_LABELS, type StudioHub } from '@/types';
import { clsx } from 'clsx';
import { ArrowRight, Layout, Palette, Mic, Clapperboard, Monitor, MousePointer, Megaphone, Brain, type LucideIcon } from 'lucide-react';
import { Reveal } from '@/components/motion/Reveal';

const hubIcons: Record<string, LucideIcon> = {
  Layout: Layout,
  Palette: Palette,
  Mic: Mic,
  Clapperboard: Clapperboard,
  Monitor: Monitor,
  MousePointer: MousePointer,
  Megaphone: Megaphone,
  Brain: Brain,
};

const HUB_ORDER: StudioHub[] = [
  'X_ARCHITECTURY',
  'X_CREATIVE',
  'X_MEDIA',
  'X_PRODUCTION',
  'X_DIGITAL',
  'X_EXPERIENCE',
  'X_ADVERTISING',
  'X_AI_LAB',
];

const hubDescriptions: Record<StudioHub, { fa: string; en: string }> = {
  X_ARCHITECTURY: { fa: 'معماری برند، استراتژی، نام‌گذاری، هویت بصری', en: 'Brand Architecture, Strategy, Naming, Visual Identity' },
  X_CREATIVE: { fa: 'استراتژی خلاق، کانسپت، کمپین، آرشیتکتوری', en: 'Creative Strategy, Concept, Campaign, Art Direction' },
  X_MEDIA: { fa: 'استراتژی محتوا، شبکه‌های اجتماعی، پادکست، یوتیوب', en: 'Content Strategy, Social Media, Podcast, YouTube' },
  X_PRODUCTION: { fa: 'تولید ویدیو AI، عکس، موشن، CGI، استریم', en: 'AI Video Production, Photo, Motion, CGI, Livestream' },
  X_DIGITAL: { fa: 'وب‌سایت، لندینگ، سئو، UI/UX، تجربه دیجیتال', en: 'Website, Landing, SEO, UI/UX, Digital Experience' },
  X_EXPERIENCE: { fa: 'رویداد، نمایشگاه، استیج، فضاسازی، پروموشن', en: 'Events, Exhibitions, Stage, Spacial Design, Promotion' },
  X_ADVERTISING: { fa: 'خرید مدیا، بازاریابی عملکرد، اینفلوئنسر، کمپین', en: 'Media Buying, Performance Marketing, Influencer, Campaign' },
  X_AI_LAB: { fa: 'تصویر/ویدیو AI، آواتار، اتوماسیون، ایجنت‌ها', en: 'AI Image/Video, Avatar, Automation, Agents' },
};

export function HubsGrid() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();

  return (
    <section id="hubs" aria-labelledby="hubs-title">
      <div className="container-main">
        <header className="text-center max-w-3xl mx-auto mb-16">
          <h2 id="hubs-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            هاب‌های تخصصی <span className="gradient-text">X Studio</span>
          </h2>
          <p className="text-lg text-text-secondary">
            ۸ استودیو متخصص تحت یک سقف واحد برای پوشش کامل نیازهای برندها
          </p>
        </header>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          {HUB_ORDER.map((hub, index) => {
            const info = STUDIO_HUB_LABELS[hub];
            const desc = hubDescriptions[hub];
            const Icon = hubIcons[info.icon];

            return (
              <Reveal key={hub} delay={index * 100} y={28}>
                <article
                  className={clsx(
                    'glass-card p-6 relative overflow-hidden group h-full',
                    'hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)] transition-all duration-300',
                    'hover:scale-[1.01] cursor-pointer'
                  )}
                  onClick={() => navigateToWebsiteSection('HUBS', hub)}
                >
                {/* Color accent bar */}
                <div
                  className="absolute top-0 right-0 left-0 h-1 bg-gradient-to-l"
                  style={{ background: `linear-gradient(90deg, ${info.color}, ${info.color}80)` }}
                />

                {/* Icon */}
                <div className="w-14 h-14 rounded-[var(--radius-lg)] flex items-center justify-center mb-4" style={{ backgroundColor: `${info.color}15` }}>
                  <Icon className="w-7 h-7" style={{ color: info.color }} />
                </div>

                {/* Content */}
                <h3 className="text-xl font-bold text-text-primary mb-2">{L(info)}</h3>
                <p className="text-sm text-text-secondary mb-6 line-clamp-2">{L(desc)}</p>

                  {/* CTA */}
                  <div className="flex items-center justify-between pt-4 border-t border-border">
                    <span className="text-sm font-medium text-turquoise flex items-center gap-1 group-hover:gap-2 transition-all">
                      مشاهده جزئیات
                      <ArrowRight className="w-4 h-4" />
                    </span>
                  </div>
                </article>
              </Reveal>
            );
          })}
        </div>

        {/* View All Button */}
        <div className="text-center mt-10">
          <button
            onClick={() => navigateToWebsiteSection('HUBS')}
            className="btn-outline px-8 py-3 text-base"
          >
            مشاهده تمام هاب‌ها و خدمات
            <ArrowRight className="w-5 h-5" />
          </button>
        </div>
      </div>
    </section>
  );
}