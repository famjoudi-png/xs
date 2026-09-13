'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { ShoppingBag, Tag, Download, Star, Lock, ArrowRight, CheckCircle, FileText, Image, Video, Code, Zap, Search, Filter, ChevronLeft, ChevronRight, Shield } from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';

const products = [
  {
    id: 'prod-1',
    title: { fa: 'پکیج پرامپت Higgsfield کامل', en: 'Complete Higgsfield Prompt Pack' },
    description: { fa: '۵۰+ پرامپت بهینه برای ویدیو سینمایی، موشن، استایل‌های مختلف', en: '50+ optimized prompts for cinematic video, motion, various styles' },
    price: 49,
    originalPrice: 79,
    type: 'Prompt Pack',
    rating: 4.9,
    reviews: 127,
    tags: ['Higgsfield', 'Video', 'Cinematic'],
    featured: true,
    license: 'Commercial',
    files: ['PDF Guide', 'Notion Template', 'Prompt Library'],
  },
  {
    id: 'prod-2',
    title: { fa: 'قالب موشن‌گرافیک پریمیوم برند', en: 'Premium Brand Motion Template' },
    description: { fa: 'فایل After Effects کامل با ۲۰+ انیمیشن لوگو، ترنزیشن، تایپوگرافی', en: 'Complete After Effects file with 20+ logo animations, transitions, typography' },
    price: 79,
    originalPrice: 129,
    type: 'Template',
    rating: 4.8,
    reviews: 89,
    tags: ['After Effects', 'Motion', 'Brand'],
    featured: true,
    license: 'Commercial',
    files: ['.aep Project', 'Font Links', 'Video Tutorial'],
  },
  {
    id: 'prod-3',
    title: { fa: 'کتابچه معماری برند: از صفر تا صد', en: 'Brand Architecture Guide: Zero to Hero' },
    description: { fa: 'راهنمای ۸۰ صفحه‌ای: استراتژی، پورتفولیو، زیربرندها، امتدادها، 케이س استدی', en: '80-page guide: strategy, portfolio, sub-brands, extensions, case studies' },
    price: 29,
    originalPrice: 49,
    type: 'E-book',
    rating: 4.7,
    reviews: 203,
    tags: ['Brand Architecture', 'Strategy', 'Guide'],
    featured: false,
    license: 'Personal + Commercial',
    files: ['PDF', 'ePub', 'Notion Workspace'],
  },
  {
    id: 'prod-4',
    title: { fa: 'کیت UI داشبورد تحلیلی (React + Tailwind)', en: 'Analytics Dashboard UI Kit (React + Tailwind)' },
    description: { fa: '۴۰+ کامپوننت، ۱۰ صفحه دمو، دارك/لایت، RTL، تایپ‌اسکریپت', en: '40+ components, 10 demo pages, dark/light, RTL, TypeScript' },
    price: 59,
    originalPrice: 99,
    type: 'UI Kit',
    rating: 4.9,
    reviews: 156,
    tags: ['React', 'Tailwind', 'Dashboard', 'TypeScript'],
    featured: true,
    license: 'Commercial',
    files: ['Source Code', 'Storybook', 'Figma File'],
  },
  {
    id: 'prod-5',
    title: { fa: 'پکیج پرامپت Midjourney v6 برای برند', en: 'Midjourney v6 Brand Prompt Pack' },
    description: { fa: '۱۰۰ پرامپت برای هویت بصری، عکس محصول، کانسپت آرت، موکاپ', en: '100 prompts for visual identity, product photography, concept art, mockups' },
    price: 39,
    originalPrice: 59,
    type: 'Prompt Pack',
    rating: 4.8,
    reviews: 74,
    tags: ['Midjourney', 'Brand', 'Photography'],
    featured: false,
    license: 'Commercial',
    files: ['PDF', 'Notion', 'CSV Export'],
  },
  {
    id: 'prod-6',
    title: { fa: 'سوپر پکیج استارتاپ: برند + وب + محتوا', en: 'Startup Super Pack: Brand + Web + Content' },
    description: { fa: 'برندبوک، لندینگ پیج، ۳۰ محتوای AI، قالب ایمیل، کیت شبکه اجتماعی', en: 'Brand book, landing page, 30 AI content, email templates, social kit' },
    price: 299,
    originalPrice: 499,
    type: 'Bundle',
    rating: 5.0,
    reviews: 23,
    tags: ['Bundle', 'Startup', 'Complete'],
    featured: true,
    license: 'Commercial',
    files: ['All Source Files', 'Notion Workspace', 'Video Walkthrough'],
  },
];

const categories = ['همه', 'Prompt Pack', 'Template', 'E-book', 'UI Kit', 'Bundle'];

export function StorePage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();
  const [filter, setFilter] = useState('همه');
  const [sortBy, setSortBy] = useState('featured');
  const [viewMode, setViewMode] = useState('grid');

  const filteredProducts = products.filter(p => filter === 'همه' || p.type === filter);
  const sortedProducts = [...filteredProducts].sort((a, b) => {
    if (sortBy === 'price-asc') return a.price - b.price;
    if (sortBy === 'price-desc') return b.price - a.price;
    if (sortBy === 'rating') return b.rating - a.rating;
    if (sortBy === 'newest') return 0;
    return b.featured === a.featured ? 0 : b.featured ? 1 : -1;
  });

  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[40vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-copper/20 via-transparent to-turquoise/20" />
        </div>
        <div className="relative container-main py-16 text-center">
          <Badge variant="secondary" className="mb-4" dot>{tr('فروشگاه X Studio')}</Badge>
          <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
            <span className="gradient-text">X Store</span> دارایی‌های دیجیتال
          </h1>
          <p className="text-xl text-text-secondary max-w-2xl mx-auto">
            پرامپت‌ها، قالب‌ها، کتابچه‌ها و کیت‌های حرفه‌ای برای تیم‌های خلاق
          </p>
        </div>
      </section>

      {/* Filters & Sort */}
      <section className="container-main">
        <div className="flex flex-col sm:flex-row gap-6 items-start sm:items-center justify-between mb-10">
          <div>
            <h2 className="text-2xl font-bold text-text-primary">{tr('کاوش محصولات')}</h2>
            <p className="text-text-secondary">{products.length} دارایی دیجیتال موجود</p>
          </div>
          <div className="flex flex-wrap gap-3">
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
                  {cat}
                </button>
              ))}
            </div>
            <div className="flex gap-2">
              <select value={sortBy} onChange={(e) => setSortBy(e.target.value)} className="input appearance-none w-auto">
                <option value="featured">{tr('پیشنهادی')}</option>
                <option value="price-asc">{tr('ارزان‌ترین')}</option>
                <option value="price-desc">{tr('گران‌ترین')}</option>
                <option value="rating">{tr('بالاترین امتیاز')}</option>
              </select>
              <div className="flex gap-1 border border-border rounded-[var(--radius-md)] overflow-hidden">
                <button onClick={() => setViewMode('grid')} className={clsx('p-2 transition-colors', viewMode === 'grid' ? 'bg-turquoise text-midnight' : 'bg-surface text-text-secondary')}>
                  <Image className="w-5 h-5" />
                </button>
                <button onClick={() => setViewMode('list')} className={clsx('p-2 transition-colors', viewMode === 'list' ? 'bg-turquoise text-midnight' : 'bg-surface text-text-secondary')}>
                  <FileText className="w-5 h-5" />
                </button>
              </div>
            </div>
          </div>
        </div>

        {/* Products Grid */}
        <div className={clsx('gap-6', viewMode === 'grid' ? 'grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3' : 'space-y-4')}>
          {sortedProducts.map((product) => (
            <article key={product.id} className={clsx('group', viewMode === 'list' ? 'flex' : '')}>
              <Card className={clsx('h-full flex flex-col overflow-hidden group-hover:border-turquoise/30 transition-all', viewMode === 'list' ? 'flex-row' : '')}>
                <div className={clsx('relative aspect-video overflow-hidden', viewMode === 'list' ? 'w-64 h-auto flex-shrink-0' : '')}>
                  <div className="absolute inset-0 bg-gradient-to-br from-copper/10 to-turquoise/10 flex items-center justify-center">
                    {product.type === 'Template' && <Code className="w-12 h-12 text-copper opacity-50" />}
                    {product.type === 'Prompt Pack' && <Zap className="w-12 h-12 text-turquoise opacity-50" />}
                    {product.type === 'E-book' && <FileText className="w-12 h-12 text-warning opacity-50" />}
                    {product.type === 'UI Kit' && <Image className="w-12 h-12 text-info opacity-50" />}
                    {product.type === 'Bundle' && <ShoppingBag className="w-12 h-12 text-success opacity-50" />}
                  </div>
                  <div className="absolute top-3 right-3 flex flex-col gap-1">
                    {product.featured && <Badge variant="primary" className="text-xs">{tr('پیشنهاد ویژه')}</Badge>}
                    <Badge variant="outline" className="text-xs">{product.type}</Badge>
                  </div>
                  {product.originalPrice > product.price && (
                    <Badge variant="success" className="absolute top-3 left-3 text-xs">-{Math.round((1 - product.price / product.originalPrice) * 100)}%</Badge>
                  )}
                </div>

                <div className={clsx('p-5 flex-1 flex flex-col', viewMode === 'list' ? 'flex-1' : '')}>
                  <div className="flex flex-wrap gap-2 mb-3">
                    {product.tags.slice(0, 2).map(tag => (
                      <Badge key={tag} variant="outline" className="text-xs">{tag}</Badge>
                    ))}
                    <Badge variant="neutral" className="text-xs">{product.license}</Badge>
                  </div>

                  <h3 className="font-bold text-text-primary mb-2 group-hover:text-turquoise transition-colors">{L(product.title)}</h3>
                  <p className="text-sm text-text-secondary mb-4 flex-1">{L(product.description)}</p>

                  <div className="flex flex-wrap gap-2 mb-4">
                    {product.files.map(f => (
                      <Badge key={f} variant="outline" className="text-[10px]">{f}</Badge>
                    ))}
                  </div>

                  <div className="flex items-center justify-between pt-4 border-t border-border mt-auto">
                    <div className="flex items-center gap-1 text-warning">
                      <Star className="w-4 h-4 fill-current" />
                      <span className="font-bold">{product.rating}</span>
                      <span className="text-text-muted text-sm">({product.reviews})</span>
                    </div>
                    <div className="text-right">
                      {product.originalPrice > product.price && (
                        <span className="text-sm text-text-muted line-through mr-2">${product.originalPrice}</span>
                      )}
                      <span className="text-xl font-black gradient-text">${product.price}</span>
                    </div>
                  </div>

                  <div className="flex gap-2">
                    <Button variant="primary" fullWidth className="flex-1">
                      خرید و دانلود
                      <ArrowRight className="w-4 h-4" />
                    </Button>
                    <Button variant="outline" size="sm">
                      <FileText className="w-4 h-4" />
                    </Button>
                  </div>
                </div>
              </Card>
            </article>
          ))}
        </div>

        {sortedProducts.length === 0 && (
          <div className="text-center py-12 glass-card">
            <p className="text-text-secondary">{tr('محصولی با این فیلتر یافت نشد')}</p>
          </div>
        )}

        {/* Benefits */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mt-16 max-w-4xl mx-auto">
          {[
            { icon: Download, title: 'دانلود فوری', desc: 'دسترسی بلافاصله پس از خرید' },
            { icon: Lock, title: 'لایسنس تجاری', desc: 'استفاده در پروژه‌های تجاری' },
            { icon: CheckCircle, title: 'آپدیت رایگان', desc: 'دسترسی به آپدیت‌های آینده' },
            { icon: Shield, title: 'پشتیبانی ۷/۲۴', desc: 'تیم پشتیبانی اختصاصی' },
          ].map((item, i) => (
            <Card key={i} className="p-6 text-center glass-card">
              <item.icon className="w-12 h-12 mx-auto mb-4 text-turquoise" />
              <h3 className="font-bold text-text-primary mb-2">{item.title}</h3>
              <p className="text-text-secondary text-sm">{item.desc}</p>
            </Card>
          ))}
        </div>
      </section>

      {/* CTA */}
      <section className="container-main text-center">
        <Card className="p-8 lg:p-12 max-w-2xl mx-auto glass-strong border-2 border-copper/30">
          <ShoppingBag className="w-16 h-16 mx-auto mb-4 text-copper" />
          <h2 className="text-3xl font-black text-text-primary mb-4">{tr('نیاز به دارایی سفارشی دارید؟')}</h2>
          <p className="text-lg text-text-secondary mb-8">{tr('تیم ما می‌تواند پرامپت، قالب، یا کیت اختصاصی برای برند شما بسازد')}</p>
          <Button size="lg" variant="primary" onClick={() => navigateToWebsiteSection('CONTACT')}>
            سفارش ساخت سفارشی
            <ArrowRight className="w-5 h-5" />
          </Button>
        </Card>
      </section>
    </div>
  );
}