'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import Link from 'next/link';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { ArrowLeft, Users, Search, MessageCircle, MapPin, Award, Zap, Star } from 'lucide-react';
import { clsx } from 'clsx';

const specialists = [
  { name: 'دکتر علی محمدی', role: 'استراتژیست برند', hub: 'X_ARCHITECTURY', projects: 24, rating: 4.9, avatar: 'AM' },
  { name: 'سارا احمدی', role: 'تولیدکننده ویدیو AI', hub: 'X_PRODUCTION', projects: 18, rating: 4.8, avatar: 'SA' },
  { name: 'رضا کریمی', role: 'معمار دیجیتال', hub: 'X_DIGITAL', projects: 31, rating: 4.7, avatar: 'RK' },
  { name: 'فاطمه رضایی', role: 'موشن دیزاینر', hub: 'X_CREATIVE', projects: 15, rating: 4.9, avatar: 'FR' },
  { name: 'محمد حسینی', role: 'خریدار مدیا', hub: 'X_ADVERTISING', projects: 22, rating: 4.6, avatar: 'MH' },
  { name: 'زهرا نعمتی', role: 'معمار تجربه', hub: 'X_EXPERIENCE', projects: 12, rating: 4.8, avatar: 'ZN' },
];

const HUB_LABELS: Record<string, string> = {
  X_ARCHITECTURY: 'معماری برند',
  X_CREATIVE: 'استراتژی خلاق',
  X_MEDIA: 'شبکه رسانه',
  X_PRODUCTION: 'تولید AI',
  X_DIGITAL: 'دیجیتال',
  X_EXPERIENCE: 'تجربه',
  X_ADVERTISING: 'تبلیغات',
  X_AI_LAB: 'آزمایشگاه AI',
};

const FILTERS = ['همه', 'معماری برند', 'استراتژی خلاق', 'تولید AI', 'دیجیتال', 'تجربه', 'تبلیغات'];

export function NetworkTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [activeFilter, setActiveFilter] = useState('همه');
  const visible = activeFilter === 'همه' ? specialists : specialists.filter((s) => HUB_LABELS[s.hub] === activeFilter);

  return (
    <section id="network-teaser" aria-labelledby="network-teaser-title">
      <div className="container-main">
        <header className="flex items-center justify-between mb-10">
          <div>
            <Badge variant="primary" className="mb-2" dot>
              شبکه
            </Badge>
            <h2 id="network-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary">
              <span className="gradient-text">X Network</span> متخصصان
            </h2>
          </div>
          <Link href="/network/">
            <Button variant="outline">
              کاوش شبکه
              <ArrowLeft className="w-5 h-5" />
            </Button>
          </Link>
        </header>

        {/* Filter Tabs */}
        <div className="flex flex-wrap gap-3 mb-8" role="tablist" aria-label={tr('فیلتر تخصص')}>
          {FILTERS.map((filter) => (
            <button
              key={filter}
              role="tab"
              aria-selected={activeFilter === filter}
              onClick={() => setActiveFilter(filter)}
              className={clsx(
                'px-4 py-2 rounded-full text-sm font-medium transition-all cursor-pointer',
                activeFilter === filter
                  ? 'bg-turquoise text-midnight font-semibold shadow-[var(--shadow-glow-turquoise)] scale-105'
                  : 'bg-surface border border-border text-text-secondary hover:bg-surface-hover hover:text-text-primary hover:border-turquoise/40'
              )}
            >
              {filter}
            </button>
          ))}
        </div>

        {/* Specialists Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6 mb-10">
          {visible.map((specialist) => (
            <article key={specialist.name} className="group">
              <Card className="h-full p-6 flex flex-col group-hover:border-turquoise/30 transition-all">
                <div className="flex items-start gap-4 mb-4">
                  <div className="w-14 h-14 rounded-full bg-turquoise/15 flex items-center justify-center flex-shrink-0 text-turquoise font-bold text-lg">
                    {specialist.avatar}
                  </div>
                  <div className="flex-1 min-w-0">
                    <h3 className="font-bold text-text-primary">{specialist.name}</h3>
                    <p className="text-sm text-text-secondary">{specialist.role}</p>
                    <Link href={`/hubs/${specialist.hub}/`} className="mt-1 inline-block" title={`مشاهده هاب ${HUB_LABELS[specialist.hub] || specialist.hub}`}>
                      <Badge variant="neutral" className="cursor-pointer hover:bg-turquoise/20 hover:text-turquoise transition-colors">{HUB_LABELS[specialist.hub] || specialist.hub}</Badge>
                    </Link>
                  </div>
                </div>

                <div className="grid grid-cols-3 gap-4 mb-4 text-center">
                  <div className="p-3 bg-surface rounded-[var(--radius-md)]">
                    <div className="text-2xl font-black gradient-text">{specialist.projects}</div>
                    <div className="text-xs text-text-muted">{tr('پروژه')}</div>
                  </div>
                  <div className="p-3 bg-surface rounded-[var(--radius-md)]">
                    <div className="flex items-center justify-center gap-1 text-warning">
                      <Star className="w-4 h-4 fill-current" />
                      <span className="font-bold">{specialist.rating}</span>
                    </div>
                    <div className="text-xs text-text-muted">{tr('امتیاز')}</div>
                  </div>
                  <div className="p-3 bg-surface rounded-[var(--radius-md)]">
                    <div className="text-2xl font-black text-turquoise">{specialist.projects * 2}+</div>
                    <div className="text-xs text-text-muted">{tr('ساعت کار')}</div>
                  </div>
                </div>

                <div className="flex flex-wrap gap-2 mb-4">
                  <Badge variant="primary">{tr('مدرک X Studio')}</Badge>
                  <Badge variant="neutral">{tr('منتور')}</Badge>
                  <Badge variant="neutral">{tr('ارشد')}</Badge>
                </div>

                <div className="flex gap-2 mt-auto">
                  <Link href="/chat/" className="flex-1">
                    <Button variant="outline" fullWidth>
                      <MessageCircle className="w-4 h-4 mr-1" />
                      پیام
                    </Button>
                  </Link>
                  <Link href={`/hubs/${specialist.hub}/`} className="flex-1">
                    <Button variant="primary" fullWidth>
                      <Search className="w-4 h-4 mr-1" />
                      پروفایل
                    </Button>
                  </Link>
                </div>
              </Card>
            </article>
          ))}
        </div>
        {visible.length === 0 && (
          <p className="text-center text-text-muted mb-10">{tr('متخصصی در این دسته یافت نشد.')}</p>
        )}

        {/* Network Stats */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-6 mb-10">
          <Card className="p-6 text-center glass-card">
            <Users className="w-12 h-12 mx-auto mb-3 text-turquoise" />
            <div className="text-3xl font-black gradient-text">{tr('۱۲۰+')}</div>
            <div className="text-text-secondary text-sm">{tr('متخصص فعال')}</div>
          </Card>
          <Card className="p-6 text-center glass-card">
            <MapPin className="w-12 h-12 mx-auto mb-3 text-copper" />
            <div className="text-3xl font-black gradient-text">{tr('۱۵+')}</div>
            <div className="text-text-secondary text-sm">{tr('کشور')}</div>
          </Card>
          <Card className="p-6 text-center glass-card">
            <Award className="w-12 h-12 mx-auto mb-3 text-success" />
            <div className="text-3xl font-black gradient-text">۸</div>
            <div className="text-text-secondary text-sm">{tr('هاب تخصصی')}</div>
          </Card>
          <Card className="p-6 text-center glass-card">
            <Zap className="w-12 h-12 mx-auto mb-3 text-info" />
            <div className="text-3xl font-black gradient-text">{tr('۵۰۰+')}</div>
            <div className="text-text-secondary text-sm">{tr('پروژه مشترک')}</div>
          </Card>
        </div>

        <div className="text-center">
          <Link href="/network/">
            <Button size="lg">
              پیوستن به X Network
              <ArrowLeft className="w-5 h-5" />
            </Button>
          </Link>
        </div>
      </div>
    </section>
  );
}