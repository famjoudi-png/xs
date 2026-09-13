'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { Input } from '@/components/ui/Input';
import { clsx } from 'clsx';
import { Image as ImageIcon, Video, FileText, Play, ArrowRight, Tag, Star, Search, Filter } from 'lucide-react';

const caseStudies = [
  {
    id: 'cs-1',
    title: { fa: 'راه‌اندازی برند بانک آینده', en: 'Bank Ayandeh Brand Launch' },
    client: 'بانک آینده',
    industry: 'فین‌تک / بانکداری',
    category: 'Brand Strategy',
    metric: '۳۰۰٪ رشد آگاهی برند',
    description: { fa: 'بازآرایی کامل برند، استراتژی دیجیتال، و کمپین لانچ', en: 'Complete rebrand, digital strategy, launch campaign' },
    image: '/placeholder-case-1.jpg',
    type: 'case',
    tags: ['Brand Strategy', 'Digital', 'Campaign'],
    results: ['۳۰۰٪ افزایش آگاهی', '۱۵۰٪ رشد کاربران اپ', '۸۵٪ رضایت مشتری'],
  },
  {
    id: 'cs-2',
    title: { fa: 'کمپین ویدیویی AI برای تک‌نولوژی', en: 'AI Video Campaign for Teknologi' },
    client: 'استارتاپ تک‌نولوژی',
    industry: 'AI / تکنولوژی',
    category: 'AI Production',
    metric: '۲.۵M بازدید ارگانیک',
    description: { fa: 'تولید ۱۰ ویدیو با Higgsfield، موشن‌گرافیک، تبلیغات', en: '10 videos with Higgsfield, motion graphics, ads' },
    image: '/placeholder-case-2.jpg',
    type: 'video',
    tags: ['AI Video', 'Motion', 'Social Ads'],
    results: ['۲.۵M بازدید', '۴.۲٪ نرخ کلیک', '۱۲K لید جدید'],
  },
  {
    id: 'cs-3',
    title: { fa: 'تجربه دیجیتال شرکت فرآورده‌ها', en: 'Digital Transformation for Food Co' },
    client: 'شرکت فرآورده‌های غذایی پارس',
    industry: 'FMCG / مواد غذایی',
    category: 'Digital Experience',
    metric: '۴۰٪ افزایش تبدیل آنلاین',
    description: { fa: 'طراحی وب‌سایت، اپلیکیشن، سئو، و تجربه خرید', en: 'Website, app, SEO, purchase experience' },
    image: '/placeholder-case-3.jpg',
    type: 'case',
    tags: ['Web', 'App', 'SEO', 'E-commerce'],
    results: ['۴۰٪ افزایش تبدیل', '۲۵٪ کاهش بانس', '۳x درآمد آنلاین'],
  },
  {
    id: 'cs-4',
    title: { fa: 'برندینگ و کمپین برند مد', en: 'Fashion Brand Campaign' },
    client: 'برند مد و زندگی مشکی',
    industry: 'فشن / ریتیل',
    category: 'Creative Campaign',
    metric: '۵۰۰K فالوور جدید',
    description: { fa: 'هویت بصری، کمپین اینستاگرام، اینفلوئنسر، رویداد', en: 'Visual identity, IG campaign, influencers, event' },
    image: '/placeholder-case-4.jpg',
    type: 'case',
    tags: ['Branding', 'Social', 'Influencer', 'Event'],
    results: ['۵۰۰K فالوور', '۲۰۰٪’engagement', '۳x فروش'],
  },
  {
    id: 'cs-5',
    title: { fa: 'تولید محتوای AI برای آکادمی', en: 'AI Content for Academy' },
    client: 'آکادمی مهارت‌های دیجیتال',
    industry: 'آموزش / ادوتک',
    category: 'AI Production',
    metric: '۱۰۰+ محتوای ماهانه',
    description: { fa: 'تولید مقاله، ویدیو، پست، با پرامپت‌های بهینه', en: 'Articles, videos, posts with optimized prompts' },
    image: '/placeholder-case-5.jpg',
    type: 'video',
    tags: ['AI Content', 'Education', 'Scale'],
    results: ['۱۰۰+ محتوا/ماه', '۷۰٪ کاهش هزینه', '۳x سرعت تولید'],
  },
  {
    id: 'cs-6',
    title: { fa: 'کمپین تبلیغاتی ۳۶۰ رویداد تکنولوژی', en: '360 Tech Event Campaign' },
    client: 'نمایشگاه بین‌المللی تکنولوژی',
    industry: 'رویداد / تکنولوژی',
    category: 'Advertising',
    metric: '۵۰K ثبت‌نام آنلاین',
    description: { fa: 'مدیا بایینگ، پرفورمنس، اینفلوئنسر، OOH', en: 'Media buying, performance, influencer, OOH' },
    image: '/placeholder-case-6.jpg',
    type: 'case',
    tags: ['Media Buying', 'Performance', 'OOH', 'Event'],
    results: ['۵۰K ثبت‌نام', '۳.۵ ROAS', '۱۰M امپرشن'],
  },
];

export function PortfolioPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [filter, setFilter] = useState('all');
  const [searchQuery, setSearchQuery] = useState('');

  const categories = ['all', 'Brand Strategy', 'AI Production', 'Digital Experience', 'Creative Campaign', 'Advertising'];

  const filteredCases = caseStudies.filter(cs => {
    const matchFilter = filter === 'all' || cs.category === filter;
    const matchSearch = !searchQuery || cs.title.fa.includes(searchQuery) || cs.client.includes(searchQuery);
    return matchFilter && matchSearch;
  });

  return (
    <div className="space-y-12 pb-20">
      {/* Hero */}
      <section className="relative min-h-[50vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-turquoise/20 via-transparent to-copper/20" />
        </div>
        <div className="relative container-main py-16 text-center">
          <Badge variant="primary" className="mb-4" dot>{tr('نمونه کارها')}</Badge>
          <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
            گالری <span className="gradient-text">{tr('پروژه‌ها')}</span>
          </h1>
          <p className="text-xl text-text-secondary max-w-2xl mx-auto">
            مطالعه مواردی: چالش → استراتژی → اجرا → تأثیر تجاری
          </p>
        </div>
      </section>

      {/* Filters */}
      <section className="container-main">
        <div className="flex flex-col sm:flex-row gap-6 items-start sm:items-center justify-between mb-10">
          <div>
            <h2 className="text-2xl font-bold text-text-primary">{tr('کاوش پروژه‌ها')}</h2>
            <p className="text-text-secondary">{tr('فیلتر بر اساس دسته‌بندی یا جستجوی مستقیم')}</p>
          </div>
          <div className="flex flex-wrap gap-3">
            <Input
              placeholder={tr('جستجوی پروژه، مشتری یا برچسب...')}
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              leftIcon={<Search className="w-5 h-5" />}
              className="w-64"
            />
            <div className="flex gap-2" role="group">
              {categories.map(cat => (
                <button
                  key={cat}
                  onClick={() => setFilter(cat)}
                  className={clsx(
                    'px-4 py-2 rounded-full text-sm font-medium transition-all',
                    filter === cat
                      ? 'bg-turquoise text-midnight font-semibold shadow-[var(--shadow-glow-turquoise)]'
                      : 'bg-surface border border-border text-text-secondary hover:bg-surface-hover'
                  )}
                >
                  {cat === 'all' ? 'همه' : cat}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Case Studies Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredCases.map((cs) => (
            <article key={cs.id} className="group">
              <div className={clsx(
                'relative aspect-video rounded-[var(--radius-xl)] overflow-hidden mb-4',
                'bg-surface'
              )}>
                <div className="absolute inset-0 flex items-center justify-center bg-gradient-to-br from-turquoise/10 to-copper/10">
                  {cs.type === 'video' && (
                    <Button variant="primary" size="lg" className="group-hover:scale-110 transition-transform">
                      <Play className="w-6 h-6 mr-2" />
                      تماشا
                    </Button>
                  )}
                </div>
                <Badge variant="outline" className="absolute top-4 right-4">{cs.category}</Badge>
              </div>
              <div className="space-y-3">
                <h3 className="font-bold text-text-primary group-hover:text-turquoise transition-colors">{L(cs.title)}</h3>
                <p className="text-sm text-text-secondary">{cs.client} • {cs.industry}</p>
                <div className="flex flex-wrap gap-2">
                  {cs.tags.slice(0, 3).map(tag => (
                    <Badge key={tag} variant="outline" className="text-xs">{tag}</Badge>
                  ))}
                </div>
                <Badge variant="success" className="text-xs mt-2 inline-block">{cs.metric}</Badge>
              </div>
            </article>
          ))}
        </div>

        {filteredCases.length === 0 && (
          <div className="text-center py-12 glass-card">
            <p className="text-text-secondary">{tr('پروژه‌ای با این معیارها یافت نشد')}</p>
          </div>
        )}

        <div className="text-center mt-10">
          <Button variant="outline" size="lg">
            بارگذاری پروژه‌های بیشتر
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </section>

      {/* Case Study Detail Modal would go here */}
    </div>
  );
}