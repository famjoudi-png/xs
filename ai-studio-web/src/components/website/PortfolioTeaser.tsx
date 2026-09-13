'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useNavigationStore } from '@/stores/navigationStore';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { ArrowRight, Play, Image as ImageIcon, Video, FileText } from 'lucide-react';
import { clsx } from 'clsx';

const caseStudies = [
  {
    id: 'cs-1',
    title: { fa: 'راه‌اندازی برند فین‌تک', en: 'FinTech Brand Launch' },
    client: 'بانک آینده',
    category: 'Brand Strategy',
    metric: '۳۰۰٪ رشد آگاهی برند',
    image: '/placeholder-case-1.jpg',
    type: 'case',
  },
  {
    id: 'cs-2',
    title: { fa: 'کمپین ویدیویی AI', en: 'AI Video Campaign' },
    client: 'استارتاپ تکنولوژی',
    category: 'AI Production',
    metric: '۲.۵M بازدید ارگانیک',
    image: '/placeholder-case-2.jpg',
    type: 'video',
  },
  {
    id: 'cs-3',
    title: { fa: 'بازآرایی دیجیتال', en: 'Digital Transformation' },
    client: 'شرکت پخش فرآورده‌ها',
    category: 'Digital Experience',
    metric: '۴۰٪ افزایش تبدیل',
    image: '/placeholder-case-3.jpg',
    type: 'case',
  },
];

export function PortfolioTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();

  return (
    <section id="portfolio-teaser" aria-labelledby="portfolio-teaser-title">
      <div className="container-main">
        <header className="flex items-center justify-between mb-10">
          <div>
            <Badge variant="primary" className="mb-2" dot>
              نمونه کارها
            </Badge>
            <h2 id="portfolio-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary">
              گالری <span className="gradient-text">{tr('پروژه‌ها')}</span>
            </h2>
          </div>
          <Button variant="outline" onClick={() => navigateToWebsiteSection('PORTFOLIO')}>
            مشاهده همه
            <ArrowRight className="w-5 h-5" />
          </Button>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {caseStudies.map((cs) => (
            <article key={cs.id} className="group">
              <div className={clsx(
                'relative aspect-video rounded-[var(--radius-xl)] overflow-hidden mb-4',
                'bg-surface'
              )}>
                <div className="absolute inset-0 flex items-center justify-center bg-gradient-to-br from-turquoise/10 to-copper/10">
                  {cs.type === 'video' && (
                    <button className="w-16 h-16 rounded-full bg-turquoise/20 backdrop-blur flex items-center justify-center group-hover:bg-turquoise/30 group-hover:scale-110 transition-all">
                      <Play className="w-8 h-8 text-turquoise ml-1" />
                    </button>
                  )}
                </div>
                <Badge variant="outline" className="absolute top-4 right-4">{cs.category}</Badge>
              </div>
              <div className="space-y-2">
                <h3 className="font-bold text-text-primary group-hover:text-turquoise transition-colors">{L(cs.title)}</h3>
                <p className="text-sm text-text-secondary">{cs.client}</p>
                <Badge variant="success" className="text-xs">{cs.metric}</Badge>
              </div>
            </article>
          ))}
        </div>

        <div className="text-center mt-8">
          <Button variant="outline" size="lg" onClick={() => navigateToWebsiteSection('PORTFOLIO')}>
            کاوش گالری کامل
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </div>
    </section>
  );
}