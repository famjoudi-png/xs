'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { Calendar, Clock, ArrowRight, Tag, User, MessageCircle, Share2, BookOpen, Search, Filter, ChevronLeft, ChevronRight } from 'lucide-react';

const articles = [
  {
    id: 'art-1',
    title: { fa: 'مستقبل تولید محتوا: وقتی AI خلاقیت را بازتعریف می‌کند', en: 'Future of Content: When AI Redefines Creativity' },
    excerpt: { fa: 'بررسی تأثیر هوش مصنوعی مولد بر صنعت خلاقی و نحوه تطبیق برندها', en: 'Examining generative AI impact on creative industry and brand adaptation' },
    author: 'دکتر علی محمدی',
    role: 'رهبر AI در X Studio',
    date: '۱۴۰۳/۰۸/۲۰',
    readTime: '۸ دقیقه',
    category: 'AI & Creativity',
    tags: ['AI', 'Generative AI', 'Creative Industry'],
    image: '/blog-1.jpg',
    featured: true,
  },
  {
    id: 'art-2',
    title: { fa: 'استراتژی برند در عصر هوش مصنوعی: راهنمای کامل', en: 'Brand Strategy in AI Era: Complete Guide' },
    excerpt: { fa: 'چگونه برندها می‌توانند با استفاده از AI موقعیت‌یابی و پیام‌رسانی خود را پیش ببرند', en: 'How brands can advance positioning and messaging using AI' },
    author: 'رضا کریمی',
    role: 'معمار برند ارشد',
    date: '۱۴۰۳/۰۸/۱۵',
    readTime: '۱۲ دقیقه',
    category: 'Brand Strategy',
    tags: ['Brand Strategy', 'AI', 'Positioning'],
    image: '/blog-2.jpg',
    featured: true,
  },
  {
    id: 'art-3',
    title: { fa: 'تولید ویدیو با AI: از Higgsfield تا Veo ۲', en: 'AI Video Production: From Higgsfield to Veo 2' },
    excerpt: { fa: 'مقایسه ابزارهای پیشرو تولید ویدیو با هوش مصنوعی و راهنمای انتخاب', en: 'Comparing leading AI video tools and selection guide' },
    author: 'سارا احمدی',
    role: 'تولیدکننده ویدیو AI',
    date: '۱۴۰۳/۰۸/۱۰',
    readTime: '۱۰ دقیقه',
    category: 'AI Production',
    tags: ['AI Video', 'Higgsfield', 'Veo', 'Tools'],
    image: '/blog-3.jpg',
    featured: false,
  },
  {
    id: 'art-4',
    title: { fa: '۵ اصل طراحی تجربه دیجیتال برای برندهای مدرن', en: '5 Digital Experience Design Principles for Modern Brands' },
    excerpt: { fa: 'اصول کلیدی UX/UI که برندهای موفق برای ایجاد تجربه‌های مجازی به کار می‌برند', en: 'Key UX/UI principles successful brands use for digital experiences' },
    author: 'فاطمه رضایی',
    role: 'موشن دیزاینر',
    date: '۱۴۰۳/۰۸/۰۵',
    readTime: '۷ دقیقه',
    category: 'Digital Experience',
    tags: ['UX', 'UI', 'Digital Experience', 'Design'],
    image: '/blog-4.jpg',
    featured: false,
  },
  {
    id: 'art-5',
    title: { fa: 'ROI در بازاریابی عملکرد: فرمول‌های محاسبه و بهینه‌سازی', en: 'Performance Marketing ROI: Calculation & Optimization' },
    excerpt: { fa: 'راهنمای کامل محاسبه ROI، CAC، LTV و استراتژی‌های بهینه‌سازی کمپین', en: 'Complete guide to ROI, CAC, LTV calculation and campaign optimization' },
    author: 'محمد حسینی',
    role: 'متخصص بازاریابی عملکرد',
    date: '۱۴۰۳/۰۸/۰۱',
    readTime: '۹ دقیقه',
    category: 'Performance Marketing',
    tags: ['Performance', 'ROI', 'CAC', 'LTV', 'Optimization'],
    image: '/blog-5.jpg',
    featured: false,
  },
  {
    id: 'art-6',
    title: { fa: 'معماری برند: چگونه یک سیستم برند مقیاس‌پذیر بسازیم', en: 'Brand Architecture: Building a Scalable Brand System' },
    excerpt: { fa: 'مراحل طراحی معماری برند، پورتفولیو، زیربرندها و امتدادها', en: 'Steps to design brand architecture, portfolio, sub-brands, extensions' },
    author: 'دکتر علی محمدی',
    role: 'رهبر AI در X Studio',
    date: '۱۴۰۳/۰۷/۲۸',
    readTime: '۱۱ دقیقه',
    category: 'Brand Architecture',
    tags: ['Brand Architecture', 'Portfolio', 'Sub-brands'],
    image: '/blog-6.jpg',
    featured: false,
  },
];

const categories = ['همه', 'AI & Creativity', 'Brand Strategy', 'AI Production', 'Digital Experience', 'Performance Marketing', 'Brand Architecture'];

export function BlogPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [filter, setFilter] = useState('همه');
  const [page, setPage] = useState(1);
  const itemsPerPage = 6;

  const filteredArticles = articles.filter(a => filter === 'همه' || a.category === filter);
  const paginatedArticles = filteredArticles.slice((page - 1) * itemsPerPage, page * itemsPerPage);
  const totalPages = Math.ceil(filteredArticles.length / itemsPerPage);

  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[40vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-turquoise/20 via-transparent to-copper/20" />
        </div>
        <div className="relative container-main py-16 text-center">
          <Badge variant="primary" className="mb-4" dot>X Blog</Badge>
          <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
            <span className="gradient-text">{tr('بینش‌ها')}</span> و مقالات
          </h1>
          <p className="text-xl text-text-secondary max-w-2xl mx-auto">
            تحلیل‌های عمیق، راهنماهای عملی، و روندهای صنعت از نگاه تیم X Studio
          </p>
        </div>
      </section>

      {/* Featured Articles */}
      <section className="container-main" aria-labelledby="featured-title">
        <header className="flex items-center justify-between mb-10">
          <h2 id="featured-title" className="text-2xl font-bold text-text-primary">{tr('مقالات ویژه')}</h2>
          <Badge variant="primary" dot>{tr('انتخاب संपादك')}</Badge>
        </header>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-16">
          {articles.filter(a => a.featured).map((article) => (
            <article key={article.id} className="group">
              <Card className="h-full flex flex-col overflow-hidden group-hover:border-turquoise/30 transition-all">
                <div className="relative aspect-video overflow-hidden">
                  <div className="absolute inset-0 bg-gradient-to-br from-turquoise/10 to-copper/10" />
                  <Badge variant="primary" className="absolute top-4 right-4">{article.category}</Badge>
                </div>
                <div className="p-6 flex-1 flex flex-col">
                  <div className="flex items-center gap-2 mb-3">
                    <Badge variant="outline" className="text-xs">{article.category}</Badge>
                  </div>
                  <h3 className="text-xl font-bold text-text-primary mb-3 group-hover:text-turquoise transition-colors">{L(article.title)}</h3>
                  <p className="text-text-secondary mb-4 flex-1">{L(article.excerpt)}</p>
                  <div className="flex items-center justify-between pt-4 border-t border-border mt-auto">
                    <div className="flex items-center gap-3 text-sm text-text-muted">
                      <User className="w-4 h-4" />
                      <span>{article.author}</span>
                      <Clock className="w-4 h-4" />
                      <span>{article.readTime}</span>
                    </div>
                    <Button variant="ghost" size="sm" onClick={() => alert('مقاله کامل')}>
                      مطالعه
                      <ArrowRight className="w-4 h-4" />
                    </Button>
                  </div>
                </div>
              </Card>
            </article>
          ))}
        </div>
      </section>

      {/* All Articles */}
      <section aria-labelledby="all-articles-title">
        <div className="container-main">
          <header className="flex items-center justify-between mb-8">
            <h2 id="all-articles-title" className="text-2xl font-bold text-text-primary">{tr('همه مقالات')}</h2>
            <Badge variant="outline">{articles.length} مقاله</Badge>
          </header>

          {/* Filters */}
          <div className="flex flex-wrap gap-3 mb-8" role="group">
            {categories.map((cat) => (
              <button
                key={cat}
                onClick={() => { setFilter(cat); setPage(1); }}
                className={clsx(
                  'px-4 py-2 rounded-full text-sm font-medium transition-all',
                  filter === cat
                    ? 'bg-turquoise text-midnight font-semibold shadow-[var(--shadow-glow-turquoise)]'
                    : 'bg-surface border border-border text-text-secondary hover:bg-surface-hover'
                )}
              >
                {cat}
              </button>
            ))}
          </div>

          {/* Articles Grid */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {paginatedArticles.map((article) => (
              <article key={article.id} className="group">
                <Card className="h-full flex flex-col group-hover:border-turquoise/30 transition-all">
                  <div className="relative aspect-video overflow-hidden">
                    <div className="absolute inset-0 bg-gradient-to-br from-turquoise/10 to-copper/10" />
                    <Badge variant="outline" className="absolute top-4 right-4">{article.category}</Badge>
                  </div>
                  <div className="p-5 flex-1 flex flex-col">
                    <div className="flex items-center gap-2 mb-3">
                      <Badge variant="outline" className="text-xs">{article.category}</Badge>
                    </div>
                    <h3 className="font-bold text-text-primary mb-3 group-hover:text-turquoise transition-colors line-clamp-2">{L(article.title)}</h3>
                    <p className="text-text-secondary mb-4 flex-1 line-clamp-2">{L(article.excerpt)}</p>
                    <div className="flex items-center justify-between pt-4 border-t border-border mt-auto">
                      <div className="flex items-center gap-3 text-sm text-text-muted">
                        <User className="w-4 h-4" />
                        <span className="truncate max-w-[150px]">{article.author}</span>
                        <Clock className="w-4 h-4" />
                        <span>{article.readTime}</span>
                      </div>
                      <Button variant="ghost" size="sm" onClick={() => alert(`مقاله: ${L(article.title)}`)}>
                        مطالعه
                        <ArrowRight className="w-4 h-4" />
                      </Button>
                    </div>
                  </div>
                </Card>
              </article>
            ))}
          </div>

          {paginatedArticles.length === 0 && (
            <div className="text-center py-12 glass-card">
              <p className="text-text-secondary">{tr('مقاله‌ای با این فیلتر یافت نشد')}</p>
            </div>
          )}

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="flex items-center justify-center gap-2 mt-10" role="navigation" aria-label={tr('صفحه‌بندی')}>
              <Button variant="outline" size="sm" onClick={() => setPage(p => Math.max(1, p - 1))} disabled={page === 1}>
                <ChevronLeft className="w-4 h-4" />
              </Button>
              {[...Array(totalPages)].map((_, i) => (
                <button
                  key={i}
                  onClick={() => setPage(i + 1)}
                  className={clsx(
                    'w-10 h-10 rounded-[var(--radius-md)] font-medium transition-all',
                    page === i + 1
                      ? 'bg-turquoise text-midnight font-semibold shadow-[var(--shadow-glow-turquoise)]'
                      : 'bg-surface border border-border text-text-secondary hover:bg-surface-hover'
                  )}
                >
                  {i + 1}
                </button>
              ))}
              <Button variant="outline" size="sm" onClick={() => setPage(p => Math.min(totalPages, p + 1))} disabled={page === totalPages}>
                <ChevronRight className="w-4 h-4" />
              </Button>
            </div>
          )}

          {/* Newsletter */}
          <div className="mt-16 glass-strong p-8 rounded-[var(--radius-xl)] border border-turquoise/30 max-w-2xl mx-auto text-center">
            <BookOpen className="w-12 h-12 mx-auto mb-4 text-turquoise" />
            <h3 className="text-xl font-bold text-text-primary mb-2">{tr('عضویت در خبرنامه X Blog')}</h3>
            <p className="text-text-secondary mb-6">{tr('جدیدترین مقالات، تحلیل‌ها و راهنماها را در ایمیل خود دریافت کنید')}</p>
            <form className="flex flex-col sm:flex-row gap-3 max-w-md mx-auto" onSubmit={(e) => { e.preventDefault(); alert('عضویت شما ثبت شد!'); }}>
              <input type="email" placeholder={tr('ایمیل خود را وارد کنید')} className="flex-1 input" required />
              <Button type="submit" variant="primary">{tr('اشتراک')}</Button>
            </form>
            <p className="text-center text-xs text-text-muted mt-4">{tr('هفته‌ای یک بار، بدون اسپم، لغو اشتراک آسان')}</p>
          </div>
        </div>
      </section>
    </div>
  );
}