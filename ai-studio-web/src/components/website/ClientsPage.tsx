'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { Star, MessageCircle, CheckCircle, Users, Building2, ArrowRight, Shield, Award, TrendingUp } from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';

const clients = [
  { name: { fa: 'بانک آینده', en: 'Bank Ayandeh' }, industry: 'فین‌تک / بانکداری', metric: '۳۰۰٪ رشد آگاهی برند', logo: 'BA', color: '#0066CC', testimonial: { text: 'تیم X Studio توانستند برند ما را از صفر تا صد بازسازی کنند و استراتژی محتوایی که طراحی کردند، مستقیماً روی فروش تأثیر گذاشت.', author: 'مدیر بازاریابی', role: 'CMO' } },
  { name: { fa: 'استارتاپ تک‌نولوژی', en: 'Teknologi Startup' }, industry: 'AI / تکنولوژی', metric: '۲.۵M بازدید ارگانیک', logo: 'TK', color: '#8B5CF6', testimonial: { text: 'تولید ویدیو با AI برای کمپین راه‌اندازی محصول، هزینه‌ها را ۷۰٪ کاهش داد و کیفیت سینمایی داشت.', author: 'موسس و CEO', role: 'CEO' } },
  { name: { fa: 'شرکت فرآورده‌ها', en: 'Food Processing Co' }, industry: 'FMCG / مواد غذایی', metric: '۴۰٪ افزایش فروش آنلاین', logo: 'FP', color: '#10B981', testimonial: { text: 'تجربه دیجیتال که برای ما طراحی شد، مسیر خرید را ساده کرد و نرخ تبدیل را به شدت بهبود بخشید.', author: 'مدیر دیجیتال', role: 'CDO' } },
  { name: { fa: 'برند مد و زندگی مشکی', en: 'Lifestyle Brand Meshki' }, industry: 'فشن / ریتیل', metric: '۵۰۰K فالوور جدید', logo: 'LB', color: '#EC4899', testimonial: { text: 'کمپین اینستاگرام و همکاری با اینفلوئنسرها، برند ما را به سطح nasional رساند.', author: 'مدیر برند', role: 'Brand Director' } },
];

const stats = [
  { icon: CheckCircle, value: '۱۲+', label: 'پروژه تحویل‌شده', color: '#10B981' },
  { icon: Star, value: '۹۸٪', label: 'رضایت مشتری', color: '#F59E0B' },
  { icon: Building2, value: '۸', label: 'صنعت مختلف', color: '#00E5FF' },
  { icon: TrendingUp, value: '۳x', label: 'بازگشت مشتری', color: '#FF6B00' },
];

export function ClientsPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();
  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[50vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-turquoise/20 via-transparent to-copper/20" />
        </div>
        <div className="relative container-main py-16 text-center">
          <Badge variant="success" className="mb-4" dot>{tr('اعتماد و مشتریان')}</Badge>
          <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
            دیوار <span className="gradient-text">{tr('اعتماد')}</span>
          </h1>
          <p className="text-xl text-text-secondary max-w-2xl mx-auto">
            برندهای پیشرو که با X Studio مسیر رشد را تجربه کرده‌اند
          </p>
        </div>
      </section>

      {/* Stats */}
      <section className="container-main">
        <div className="grid grid-cols-2 md:grid-cols-4 gap-6 mb-16">
          {stats.map((stat, i) => (
            <Card key={i} className="p-6 text-center glass-card hover:border-turquoise/30 transition-all">
              <stat.icon className="w-12 h-12 mx-auto mb-3" style={{ color: stat.color }} />
              <div className="text-3xl font-black mb-1" style={{ color: stat.color }}>{stat.value}</div>
              <div className="text-text-secondary text-sm">{stat.label}</div>
            </Card>
          ))}
        </div>

        {/* Client Logos Marquee */}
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
                <div className="w-16 h-16 rounded-[var(--radius-lg)] bg-gradient-to-br flex items-center justify-center mx-auto mb-4 group-hover:scale-105 transition-transform" style={{ backgroundColor: `${client.color}20` }}>
                  <span className="text-2xl font-black" style={{ color: client.color }}>{client.logo}</span>
                </div>
                <h3 className="font-bold text-text-primary mb-1">{L(client.name)}</h3>
                <p className="text-sm text-text-muted mb-3">{client.industry}</p>
                <Badge variant="success" className="text-xs">{client.metric}</Badge>
              </Card>
            </article>
          ))}
        </div>

        {/* Testimonials */}
        <section aria-labelledby="testimonials-title">
          <header className="container-main text-center mb-12">
            <h2 id="testimonials-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
              آنچه <span className="gradient-text">{tr('مشتریان')}</span> می‌گویند
            </h2>
          </header>

          <div className="container-main grid grid-cols-1 md:grid-cols-2 gap-6">
            {clients.map((client, i) => (
              <Card key={i} className="p-6 glass-card">
                <div className="flex items-center gap-1 mb-4">
                  {[...Array(5)].map((_, j) => (
                    <Star key={j} className="w-5 h-5 fill-warning text-warning" />
                  ))}
                </div>
                <p className="text-text-secondary mb-6 italic">"{client.testimonial.text}"</p>
                <div className="flex items-center gap-3 pt-4 border-t border-border">
                  <div className="w-10 h-10 rounded-full bg-turquoise/15 flex items-center justify-center text-turquoise font-bold">
                    {client.testimonial.author.charAt(0)}
                  </div>
                  <div>
                    <p className="font-medium text-text-primary">{client.testimonial.author}</p>
                    <p className="text-sm text-text-muted">{client.testimonial.role} • {L(client.name)}</p>
                  </div>
                </div>
              </Card>
            ))}
          </div>
        </section>

        {/* Trust Signals */}
        <section className="container-main" aria-labelledby="trust-title">
          <header className="text-center mb-12">
            <h2 id="trust-title" className="text-3xl font-black text-text-primary mb-4">
              چرا برندها به <span className="gradient-text">X Studio</span> اعتماد می‌کنند؟
            </h2>
          </header>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 max-w-4xl mx-auto">
            {[
              { icon: Shield, title: 'امنیت داده', desc: 'استانداردهای امنیتی سازمانی، رمزنگاری، و گواهی‌های بین‌المللی' },
              { icon: Award, title: 'کیفیت تضمینی', desc: 'QA ۴ لایه‌ای، SLA شفاف، و گارانتی رضایت' },
              { icon: Users, title: 'تیم تخصصی', desc: 'متخصصان برتر در ۸ هاب با تجربه پروژه‌های ملی و بین‌المللی' },
            ].map((item, i) => (
              <Card key={i} className="p-6 text-center glass-card">
                <div className="w-14 h-14 rounded-[var(--radius-xl)] bg-turquoise/15 flex items-center justify-center mx-auto mb-4">
                  <item.icon className="w-7 h-7 text-turquoise" />
                </div>
                <h3 className="font-bold text-text-primary mb-2">{item.title}</h3>
                <p className="text-text-secondary">{item.desc}</p>
              </Card>
            ))}
          </div>
        </section>

        <div className="container-main text-center mt-12">
          <Button size="lg" variant="outline" onClick={() => navigateToWebsiteSection('CONTACT')}>
            شروع همکاری
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </section>
    </div>
  );
}