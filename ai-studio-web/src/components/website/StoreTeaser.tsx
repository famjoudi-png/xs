'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useNavigationStore } from '@/stores/navigationStore';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { ArrowRight, ShoppingBag, Tag, Download, Star, Lock } from 'lucide-react';
import { clsx } from 'clsx';

const products = [
  { id: 'prod-1', title: { fa: 'پکیج پرامپت Higgsfield', en: 'Higgsfield Prompt Pack' }, price: '$49', type: 'Digital', rating: 4.9, featured: true },
  { id: 'prod-2', title: { fa: 'قالب موشن‌گرافیک پریمیوم', en: 'Premium Motion Template' }, price: '$79', type: 'Template', rating: 4.8 },
  { id: 'prod-3', title: { fa: 'کتابچه معماری برند', en: 'Brand Architecture Guide' }, price: '$29', type: 'E-book', rating: 4.7 },
  { id: 'prod-4', title: { fa: 'اسکت UI داشبورد', en: 'Dashboard UI Kit' }, price: '$59', type: 'UI Kit', rating: 4.9 },
];

export function StoreTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();

  return (
    <section id="store-teaser" aria-labelledby="store-teaser-title">
      <div className="container-main">
        <header className="flex items-center justify-between mb-10">
          <div>
            <Badge variant="secondary" className="mb-2" dot>
              فروشگاه
            </Badge>
            <h2 id="store-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary">
              <span className="gradient-text">X Store</span> دارایی‌های دیجیتال
            </h2>
          </div>
          <Button variant="outline" onClick={() => navigateToWebsiteSection('STORE')}>
            ورود به استور
            <ArrowRight className="w-5 h-5" />
          </Button>
        </header>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          {products.map((product) => (
            <article key={product.id} className="group">
              <Card className="h-full p-6 flex flex-col group-hover:border-turquoise/30 transition-all">
                <div className="flex items-center justify-between mb-4">
                  <Badge variant="neutral">{product.type}</Badge>
                  {product.featured && <Badge variant="secondary">{tr('پیشنهاد ویژه')}</Badge>}
                </div>

                <h3 className="font-bold text-text-primary mb-2 group-hover:text-turquoise transition-colors">{L(product.title)}</h3>
                <p className="text-sm text-text-secondary mb-6 flex-1">{tr('دستیابی فوری، لایسنس تجاری، آپدیت‌های رایگان')}</p>

                <div className="flex items-center justify-between pt-4 border-t border-border">
                  <div className="flex items-center gap-1 text-warning">
                    <Star className="w-4 h-4 fill-current" />
                    <span className="font-bold">{product.rating}</span>
                  </div>
                  <div className="text-2xl font-black gradient-text">${product.price}</div>
                </div>
              </Card>
            </article>
          ))}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-10">
          <Card className="p-6 glass-card">
            <div className="flex items-center gap-3 mb-4">
              <div className="w-10 h-10 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center">
                <Download className="w-5 h-5 text-turquoise" />
              </div>
              <div>
                <h3 className="font-bold text-text-primary">{tr('دانلود فوری')}</h3>
                <p className="text-sm text-text-secondary">{tr('دسترسی بلافاصله پس از خرید')}</p>
              </div>
            </div>
          </Card>
          <Card className="p-6 glass-card">
            <div className="flex items-center gap-3 mb-4">
              <div className="w-10 h-10 rounded-[var(--radius-lg)] bg-copper/15 flex items-center justify-center">
                <Tag className="w-5 h-5 text-copper" />
              </div>
              <div>
                <h3 className="font-bold text-text-primary">{tr('لایسنس تجاری')}</h3>
                <p className="text-sm text-text-secondary">{tr('استفاده در پروژه‌های تجاری')}</p>
              </div>
            </div>
          </Card>
          <Card className="p-6 glass-card">
            <div className="flex items-center gap-3 mb-4">
              <div className="w-10 h-10 rounded-[var(--radius-lg)] bg-success/15 flex items-center justify-center">
                <Lock className="w-5 h-5 text-success" />
              </div>
              <div>
                <h3 className="font-bold text-text-primary">{tr('پشتیبانی اختصاصی')}</h3>
                <p className="text-sm text-text-secondary">{tr('تیم پشتیبانی ۷/۲۴')}</p>
              </div>
            </div>
          </Card>
        </div>

        <div className="text-center mt-8">
          <Button size="lg" onClick={() => navigateToWebsiteSection('STORE')}>
            مشاهده تمام محصولات
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </div>
    </section>
  );
}