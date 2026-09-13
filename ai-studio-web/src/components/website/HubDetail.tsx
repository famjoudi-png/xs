'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useParams } from 'next/navigation';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { useNavigationStore } from '@/stores/navigationStore';
import { STUDIO_HUB_LABELS, type StudioHub } from '@/types';
import { clsx } from 'clsx';
import { ArrowRight, ArrowLeft, Palette, Mic, Clapperboard, Monitor, MousePointer, Megaphone, Brain, LayoutDashboard, Users, Target, Zap, FileText, ShoppingBag, TrendingUp, Award, CheckCircle2, Search, Calendar, Settings, Building, Smartphone, Sparkles, Bot, GraduationCap, Tv, Box, Radio, MapPin, ArrowUpRight, Layout, Video, Image, Layers } from 'lucide-react';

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

const HUB_SERVICES: Record<StudioHub, Array<{ title: { fa: string; en: string }; desc: { fa: string; en: string }; icon: React.ComponentType<{ className?: string }> }>> = {
  X_ARCHITECTURY: [
    { title: { fa: 'استراتژی برند', en: 'Brand Strategy' }, desc: { fa: 'تعیین جایگاه، تفاوت‌انگیزسازی، پیام‌رسانی', en: 'Positioning, differentiation, messaging' }, icon: Target },
    { title: { fa: 'معماری برند', en: 'Brand Architecture' }, desc: { fa: 'سازماندهی پورتفولیو، زیربرندها، امتدادها', en: 'Portfolio structure, sub-brands, extensions' }, icon: LayoutDashboard },
    { title: { fa: 'نام‌گذاری', en: 'Naming' }, desc: { fa: 'نام برند، محصول، سلاگ، تگ‌لاین', en: 'Brand, product names, taglines' }, icon: FileText },
    { title: { fa: 'هویت بصری', en: 'Visual Identity' }, desc: { fa: 'لوگو، سیستم رنگ، تایپوگرافی، آیکون', en: 'Logo, color system, typography, icons' }, icon: Palette },
    { title: { fa: 'استراتژی محتوا', en: 'Content Strategy' }, desc: { fa: 'ستون‌های محتوا، تقویم، حکایت‌سازی', en: 'Content pillars, calendar, storytelling' }, icon: FileText },
    { title: { fa: 'استراتژی بازاریابی', en: 'Marketing Strategy' }, desc: { fa: 'برنامه ۳۶۰ درجه، قیف، KPI', en: '360° plan, funnel, KPIs' }, icon: Target },
  ],
  X_CREATIVE: [
    { title: { fa: 'استراتژی خلاق', en: 'Creative Strategy' }, desc: { fa: 'کانسپت اصلی، ایده Большой، منیفست', en: 'Big idea, manifesto, core concept' }, icon: Sparkles },
    { title: { fa: 'طراحی کمپین', en: 'Campaign Design' }, desc: { fa: 'کمپین‌های همگام چندکاناله', en: 'Integrated multi-channel campaigns' }, icon: Target },
    { title: { fa: 'آرت دایرکشن', en: 'Art Direction' }, desc: { fa: 'رهبری بصری، استایل‌گاید، موشن', en: 'Visual leadership, style guide, motion' }, icon: Palette },
    { title: { fa: 'کپی‌رایتینگ', en: 'Copywriting' }, desc: { fa: 'متون تبلیغاتی، اسکریپت، اسلاگ', en: 'Ad copy, scripts, slogans' }, icon: FileText },
    { title: { fa: 'استوری‌تلینگ', en: 'Storytelling' }, desc: { fa: 'روایت برند، روایت کانسپت، ویدیو', en: 'Brand narrative, concept story, video' }, icon: FileText },
  ],
  X_MEDIA: [
    { title: { fa: 'استراتژی محتوا', en: 'Content Strategy' }, desc: { fa: 'برنامه‌ریزی، ستون‌ها، persona', en: 'Planning, pillars, personas' }, icon: Target },
    { title: { fa: 'مدیریت شبکه اجتماعی', en: 'Social Media Mgmt' }, desc: { fa: 'اینستاگرام، لینکدین، توییتر، یوتیوب', en: 'Instagram, LinkedIn, Twitter, YouTube' }, icon: Mic },
    { title: { fa: 'پادکست', en: 'Podcast Production' }, desc: { fa: 'مفهومی، تولید، توزیع، تبلیغ', en: 'Concept, production, distribution, ads' }, icon: Mic },
    { title: { fa: 'یوتیوب و ویدیو', en: 'YouTube & Video' }, desc: { fa: 'کانال، سریال، شورتز، سئو', en: 'Channel, series, shorts, SEO' }, icon: Video },
    { title: { fa: 'توزیع محتوا', en: 'Content Distribution' }, desc: { fa: 'استراتژی انتشار، syndication، amplification', en: 'Publishing strategy, amplification' }, icon: ArrowRight },
  ],
  X_PRODUCTION: [
    { title: { fa: 'ویدیو AI (Higgsfield/Veo)', en: 'AI Video Generation' }, desc: { fa: 'تولید سینمایی، موشن، افتر افکت', en: 'Cinematic, motion, after effects' }, icon: Video },
    { title: { fa: 'عکاسی و عکس AI', en: 'Photography & AI Images' }, desc: { fa: 'استودیو، لوکیشن، میدجردنی، ریتاچ', en: 'Studio, location, midjourney, retouch' }, icon: Image },
    { title: { fa: 'موشن‌گرافیک', en: 'Motion Graphics' }, desc: { fa: 'انیمیشن ۲D/۳D، اکسپلیнер، لوگو', en: '2D/3D animation, explainer, logo' }, icon: Layers },
    { title: { fa: 'تدوین و پست‌پродаکشن', en: 'Editing & Post' }, desc: { fa: 'برش، کالر گریڈینگ، صدا، زیرنویس', en: 'Cut, color grading, sound, subs' }, icon: Clapperboard },
    { title: { fa: 'CGI و ۳D', en: 'CGI & 3D' }, desc: { fa: 'مدل‌سازی، رندر، مجسمه‌سازی', en: 'Modeling, render, visualization' }, icon: Box },
    { title: { fa: 'لایو استریم', en: 'Live Streaming' }, desc: { fa: 'رویداد زنده، مولتی‌کام، سوییچر', en: 'Live events, multi-cam, switcher' }, icon: Radio },
  ],
  X_DIGITAL: [
    { title: { fa: 'وب‌سایت و لندینگ', en: 'Website & Landing' }, desc: { fa: 'Next.js، React، بهینه، دسترس‌پذیر', en: 'Next.js, React, performant, accessible' }, icon: Monitor },
    { title: { fa: 'UI/UX و محصول دیجیتال', en: 'UI/UX & Digital Product' }, desc: { fa: 'تحقیق کاربر، وایرفریم، پروتوتایپ، تست', en: 'User research, wireframe, prototype, test' }, icon: MousePointer },
    { title: { fa: 'سئو و سئو تکنیکال', en: 'SEO & Technical SEO' }, desc: { fa: 'کلمه‌کلید، تکنیکال، محتوا، بک‌لینک', en: 'Keywords, technical, content, backlinks' }, icon: Search },
    { title: { fa: 'اپلیکیشن موبایل', en: 'Mobile App' }, desc: { fa: 'React Native، Flutter، iOS/Android', en: 'React Native, Flutter, iOS/Android' }, icon: Smartphone },
    { title: { fa: 'تجربه دیجیتال', en: 'Digital Experience' }, desc: { fa: 'میکرواینترکشن، پर्शनالیزیشن، A/B', en: 'Microinteractions, personalization, A/B' }, icon: MousePointer },
  ],
X_EXPERIENCE: [
    { title: { fa: 'تولید رویداد', en: 'Event Production' }, desc: { fa: 'کنفرانس، لانچ، نشست، نمایشگاه', en: 'Conference, launch, meetup, expo' }, icon: Calendar },
    { title: { fa: 'نمایشگاه و باث', en: 'Exhibition & Booth' }, desc: { fa: 'طراحی، ساخت، نصب، مدیریت', en: 'Design, build, install, manage' }, icon: Building },
    { title: { fa: 'استیج و تکنیکال', en: 'Stage & Technical' }, desc: { fa: 'نور، صدا، LED، رگر، پایرو', en: 'Lighting, sound, LED, rigging, pyro' }, icon: Settings },
    { title: { fa: 'فضاسازی و برندینگ فضا', en: 'Spatial Branding' }, desc: { fa: 'ساین، وای‌فایندینگ، تجربه برند', en: 'Signage, wayfinding, brand experience' }, icon: MapPin },
    { title: { fa: 'پخش زنده و هایبریدی', en: 'Live & Hybrid Streaming' }, desc: { fa: 'رویداد مجازی، هایبریدی، تعاملی', en: 'Virtual, hybrid, interactive events' }, icon: Radio },
  ],
  X_ADVERTISING: [
    { title: { fa: 'خرید مدیا', en: 'Media Buying' }, desc: { fa: 'TV، رادیو، OOH، دیجیتال، برنامه‌ریزی', en: 'TV, radio, OOH, digital, planning' }, icon: Megaphone },
    { title: { fa: 'بازاریابی عملکرد', en: 'Performance Marketing' }, desc: { fa: 'گوگل ادز، متا، تیک‌تاک، CRO', en: 'Google Ads, Meta, TikTok, CRO' }, icon: TrendingUp },
    { title: { fa: 'اینفلوئنسر مارکتینگ', en: 'Influencer Marketing' }, desc: { fa: 'شناسایی، مذاکره، کمپین، گزارش', en: 'Discovery, negotiation, campaign, report' }, icon: Users },
    { title: { fa: 'اجرای کمپین ۳۶۰', en: '360 Campaign Execution' }, desc: { fa: 'یکپارچه‌سازی همه کانال‌ها', en: 'Integration of all channels' }, icon: Target },
    { title: { fa: 'OOH و تلویزیون', en: 'OOH & TV' }, desc: { fa: 'بیل‌بورد، مترو، تلویزیون، سینما', en: 'Billboard, metro, TV, cinema' }, icon: Tv },
  ],
X_AI_LAB: [
    { title: { fa: 'تولید تصویر AI', en: 'AI Image Generation' }, desc: { fa: 'Midjourney، Flux، Imagen 3، استیبل دیفیوژن', en: 'Midjourney, Flux, Imagen 3, Stable Diffusion' }, icon: Image },
    { title: { fa: 'تولید ویدیو AI', en: 'AI Video Generation' }, desc: { fa: 'Veo، Higgsfield، Runway، Sora', en: 'Veo, Higgsfield, Runway, Sora' }, icon: Video },
    { title: { fa: 'صوت و آواتار AI', en: 'AI Voice & Avatar' }, desc: { fa: 'ElevenLabs، HeyGen، آواتار سخن‌گو', en: 'ElevenLabs, HeyGen, talking avatars' }, icon: Mic },
    { title: { fa: 'اتوماسیون و ایجنت‌ها', en: 'Automation & Agents' }, desc: { fa: 'n8n، Zapier، LangChain، ربات‌ها', en: 'n8n, Zapier, LangChain, bots' }, icon: Bot },
    { title: { fa: 'مشاوره و آموزش AI', en: 'AI Consulting & Training' }, desc: { fa: 'استراتژی AI، پرامپت، ورك‌فلاو', en: 'AI strategy, prompting, workflows' }, icon: GraduationCap },
  ],
};

const HUB_ICONS: Record<StudioHub, React.ComponentType<{ className?: string }>> = {
  X_ARCHITECTURY: LayoutDashboard,
  X_CREATIVE: Palette,
  X_MEDIA: Mic,
  X_PRODUCTION: Clapperboard,
  X_DIGITAL: Monitor,
  X_EXPERIENCE: MousePointer,
  X_ADVERTISING: Megaphone,
  X_AI_LAB: Brain,
};

export function HubDetail({ hubId }: { hubId: string }) {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();
  const hub = hubId as StudioHub;
  const hubInfo = STUDIO_HUB_LABELS[hub];
  const services = HUB_SERVICES[hub] || [];
  const Icon = HUB_ICONS[hub];

  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[60vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-turquoise/20 via-transparent to-copper/20" />
        </div>
        <div className="relative container-main py-16">
          <div className="max-w-4xl mx-auto text-center space-y-6 animate-slide-up">
            <Badge variant="primary" className="mb-4" dot>
              هاب تخصصی
            </Badge>
            <div className="flex items-center justify-center gap-4 mb-4">
              <div className="w-20 h-20 rounded-[var(--radius-xl)] flex items-center justify-center" style={{ backgroundColor: `${hubInfo.color}15` }}>
                <Icon className="w-10 h-10" style={{ color: hubInfo.color }} />
              </div>
            </div>
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-black text-text-primary">
              {L(hubInfo)}
            </h1>
            <p className="text-xl text-text-secondary max-w-2xl mx-auto">
              خدمات تخصصی {L(hubInfo)} برای برندهای پیشرو
            </p>
            <div className="flex flex-col sm:flex-row items-center justify-center gap-4 pt-4">
              <Button size="lg" leftIcon={<ArrowRight className="w-5 h-5" />} onClick={() => navigateToWebsiteSection('NEXUS')}>
                شروع پروژه با {L(hubInfo)}
              </Button>
              <Button variant="outline" size="lg" onClick={() => navigateToWebsiteSection('HUBS')}>
                <ArrowLeft className="w-5 h-5" />
                بازگشت به هاب‌ها
              </Button>
            </div>
          </div>
        </div>
      </section>

      {/* Services Grid */}
      <section aria-labelledby="services-title">
        <div className="container-main">
          <header className="text-center max-w-3xl mx-auto mb-12">
            <h2 id="services-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
              خدمات <span className="gradient-text">{L(hubInfo)}</span>
            </h2>
            <p className="text-lg text-text-secondary">
              طیف کامل خدمات تخصصی برای پاسخگویی به نیازهای برندها
            </p>
          </header>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {services.map((service, index) => (
              <article
                key={index}
                className={clsx(
                  'glass-card p-6 group cursor-pointer',
                  'hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)] transition-all duration-300',
                  'hover:scale-[1.01]'
                )}
                style={{ animationDelay: `${index * 100}ms` }}
              >
                <div className="w-12 h-12 rounded-[var(--radius-lg)] flex items-center justify-center mb-4 group-hover:scale-110 transition-transform" style={{ backgroundColor: `${hubInfo.color}15` }}>
                  <service.icon className="w-6 h-6" style={{ color: hubInfo.color }} />
                </div>
                <h3 className="text-xl font-bold text-text-primary mb-2">{L(service.title)}</h3>
                <p className="text-text-secondary mb-6">{L(service.desc)}</p>
                <div className="pt-4 border-t border-border flex items-center justify-between">
                  <span className="text-sm font-medium text-turquoise flex items-center gap-1 group-hover:gap-2 transition-all">
                   جزئیات و سفارش
                    <ArrowRight className="w-4 h-4" />
                  </span>
                </div>
              </article>
            ))}
          </div>

          <div className="text-center mt-10">
            <Button size="lg" variant="outline" onClick={() => navigateToWebsiteSection('NEXUS')}>
              درخواست پروپوزال اختصاصی
              <ArrowRight className="w-5 h-5" />
            </Button>
          </div>
        </div>
      </section>

      {/* Process */}
      <section aria-labelledby="process-title" className="relative">
        <div className="absolute inset-0 opacity-5" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-t from-turquoise/10 to-transparent" />
        </div>
        <div className="relative container-main">
          <header className="text-center max-w-3xl mx-auto mb-12">
            <h2 id="process-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
              فرآیند <span className="gradient-text">{tr('کار با ما')}</span>
            </h2>
            <p className="text-lg text-text-secondary">
              از ایده تا اجرا در ۴ مرحله ساده
            </p>
          </header>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 max-w-5xl mx-auto">
            {[
              { step: 1, title: { fa: 'کشف و بریف', en: 'Discovery' }, desc: { fa: 'شناخت برند، چالش، هدف، مخاطب', en: 'Understand brand, challenge, goal, audience' }, icon: Search },
              { step: 2, title: { fa: 'استراتژی و کانسپت', en: 'Strategy' }, desc: { fa: 'تحلیل، ایده‌پردازی، تعیین مسیر', en: 'Analysis, ideation, direction setting' }, icon: Target },
              { step: 3, title: { fa: 'تولید و اجرا', en: 'Production' }, desc: { fa: 'تولید محتوا، طراحی، توسعه', en: 'Content creation, design, development' }, icon: Zap },
              { step: 4, title: { fa: 'تحویل و بهینه‌سازی', en: 'Delivery' }, desc: { fa: 'QA، تحویل، آنالیز، بهبود', en: 'QA, handover, analytics, optimization' }, icon: CheckCircle2 },
            ].map((step, index) => (
              <article key={index} className={clsx('glass-card p-6 relative group', 'hover:border-turquoise/30 transition-all')}>
                <div className="absolute top-0 right-0 left-0 h-1" style={{ backgroundColor: hubInfo.color }} />
                <div className="mb-4">
                  <div className="w-14 h-14 rounded-[var(--radius-xl)] flex items-center justify-center mx-auto mb-4 group-hover:scale-110 transition-transform" style={{ backgroundColor: `${hubInfo.color}15` }}>
                    <step.icon className="w-7 h-7" style={{ color: hubInfo.color }} />
                  </div>
                  <div className="text-center mb-4">
                    <Badge variant="primary" className="mb-2">مرحله {step.step}</Badge>
                    <h3 className="text-xl font-bold text-text-primary">{L(step.title)}</h3>
                  </div>
                </div>
                <p className="text-text-secondary text-center">{L(step.desc)}</p>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="relative">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-r from-turquoise/20 to-copper/20" />
        </div>
        <div className="relative container-main">
          <Card className="p-8 lg:p-12 max-w-3xl mx-auto text-center glass-strong border-2 border-turquoise/30">
            <h2 className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
              آماده‌اید پروژه <span className="gradient-text">{L(hubInfo)}</span> خود را آغاز کنید؟
            </h2>
            <p className="text-lg text-text-secondary mb-8">
              تیم متخصص ما برای مشاوره رایگان و محاسبه پیش‌فرض در اختیار شماست
            </p>
            <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
              <Button size="lg" leftIcon={<ArrowRight className="w-5 h-5" />} onClick={() => navigateToWebsiteSection('NEXUS')}>
                محاسبه هزینه و ثبت بریف
              </Button>
              <Button variant="outline" size="lg" onClick={() => navigateToWebsiteSection('CONTACT')}>
                مشاوره رایگان
              </Button>
            </div>
          </Card>
        </div>
      </section>
    </div>
  );
}