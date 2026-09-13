'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useNavigationStore } from '@/stores/navigationStore';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { ArrowRight, Star, MessageCircle, CheckCircle, Users, Building2 } from 'lucide-react';
import { clsx } from 'clsx';

const clients = [
  { name: { fa: 'بانک آینده', en: 'Bank Ayandeh' }, industry: 'فین‌تک', metric: '۳۰۰٪ رشد آگاهی', logo: 'BA' },
  { name: { fa: 'استارتاپ تک‌نولوژی', en: 'Teknologi Startup' }, industry: 'AI/سخت‌افزار', metric: '۲.۵M بازدید', logo: 'TK' },
  { name: { fa: 'شرکت فرآورده‌ها', en: 'Food Processing Co' }, industry: 'FMCG', metric: '۴۰٪ افزایش فروش', logo: 'FP' },
  { name: { fa: 'برند مد و život', en: 'Lifestyle Brand' }, industry: 'فشن/رتل', metric: '۵۰۰K فالوور', logo: 'LB' },
];

const testimonials = [
  { text: 'تیم X Studio توانستند برند ما را از صفر تا صد بازسازی کنند و استراتژی محتوایی که طراحی کردند، مستقیماً روی فروش تأثیر گذاشت.', author: 'مدیر بازاریابی', company: 'بانک آینده', avatar: 'MA' },
  { text: 'تولید ویدیو با AI برای کمپین راه‌اندازی محصول، هزینه‌ها را ۷۰٪ کاهش داد و کیفیت سینمایی داشت.', author: 'CEO', company: 'Teknologi', avatar: 'TK' },
];

export function ClientsTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();

  return (
    <section id="clients-teaser" aria-labelledby="clients-teaser-title">
      <div className="container-main">
        <header className="flex items-center justify-between mb-10">
          <div>
            <Badge variant="success" className="mb-2" dot>
              اعتماد
            </Badge>
            <h2 id="clients-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary">
              مشتریان و <span className="gradient-text">{tr('دیوار اعتماد')}</span>
            </h2>
          </div>
          <Button variant="outline" onClick={() => navigateToWebsiteSection('CLIENTS')}>
            مشاهده همه
            <ArrowRight className="w-5 h-5" />
          </Button>
        </header>

        {/* Logo Marquee */}
        <div className="overflow-hidden mb-16">
          <div className="flex animate-[marquee_30s_linear_infinite] whitespace-nowrap" style={{ width: 'max-content' }}>
            {[...clients, ...clients].map((client, i) => (
              <div key={i} className="flex-shrink-0 w-48 h-24 sm:w-56 sm:h-28 flex items-center justify-center mx-8 glass-card">
                <span className="text-2xl font-black text-text-muted opacity-60 group-hover:opacity-100 transition-opacity">{client.logo}</span>
              </div>
            ))}
          </div>
          <style jsx>{`
            @keyframes marquee {
              0% { transform: translateX(0); }
              100% { transform: translateX(-50%); }
            }
          `}</style>
        </div>

        {/* Client Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-16">
          {clients.map((client) => (
            <article key={L(client.name)} className="group">
              <Card className="p-6 text-center group-hover:border-turquoise/30 transition-all">
                <div className="w-16 h-16 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center mx-auto mb-4 group-hover:bg-turquoise/25 transition-all">
                  <span className="text-2xl font-black text-turquoise">{client.logo}</span>
                </div>
                <h3 className="font-bold text-text-primary mb-1">{L(client.name)}</h3>
                <p className="text-sm text-text-muted mb-3">{client.industry}</p>
                <Badge variant="success" className="text-xs">{client.metric}</Badge>
              </Card>
            </article>
          ))}
        </div>

        {/* Testimonials */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-10">
          {testimonials.map((testimonial, i) => (
            <Card key={i} className="p-6 glass-card">
              <div className="flex items-center gap-1 mb-4">
                {[...Array(5)].map((_, i) => (
                  <Star key={i} className="w-5 h-5 fill-warning text-warning" />
                ))}
              </div>
              <p className="text-text-secondary mb-6 italic">"{testimonial.text}"</p>
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-full bg-turquoise/15 flex items-center justify-center text-turquoise font-bold">
                  {testimonial.avatar}
                </div>
                <div>
                  <p className="font-medium text-text-primary">{testimonial.author}</p>
                  <p className="text-sm text-text-muted">{testimonial.company}</p>
                </div>
              </div>
            </Card>
          ))}
        </div>

        {/* Stats */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-6 mb-10">
          <Card className="p-6 text-center glass-card">
            <CheckCircle className="w-12 h-12 mx-auto mb-3 text-success" />
            <div className="text-3xl font-black gradient-text">{tr('۱۲+')}</div>
            <div className="text-text-secondary text-sm">{tr('پروژه تحویل‌شده')}</div>
          </Card>
          <Card className="p-6 text-center glass-card">
            <Users className="w-12 h-12 mx-auto mb-3 text-turquoise" />
            <div className="text-3xl font-black gradient-text">{tr('۹۸٪')}</div>
            <div className="text-text-secondary text-sm">{tr('رضایت مشتری')}</div>
          </Card>
          <Card className="p-6 text-center glass-card">
            <Building2 className="w-12 h-12 mx-auto mb-3 text-copper" />
            <div className="text-3xl font-black gradient-text">۸</div>
            <div className="text-text-secondary text-sm">{tr('صنعت مختلف')}</div>
          </Card>
          <Card className="p-6 text-center glass-card">
            <ArrowRight className="w-12 h-12 mx-auto mb-3 text-info" />
            <div className="text-3xl font-black gradient-text">{tr('۳x')}</div>
            <div className="text-text-secondary text-sm">{tr('بازگشت مشتری')}</div>
          </Card>
        </div>

        <div className="text-center">
          <Button size="lg" onClick={() => navigateToWebsiteSection('CLIENTS')}>
            دیدن کامل دیوار اعتماد
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </div>
    </section>
  );
}