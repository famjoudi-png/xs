'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { TrendingUp, Lightbulb, Target, Users, Shield, ArrowRight, Rocket, BarChart, Handshake, Zap, Award, Building2, Globe } from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';

const programs = [
  {
    id: 'incubator',
    label: { fa: 'شتاب‌دهنده استارتاپ', en: 'Startup Incubator' },
    desc: { fa: 'برای ایده‌های اولیه و تیم‌های نوپا', en: 'For early ideas and founding teams' },
    duration: '۶ ماه',
    equity: '۵-۱۰٪',
    investment: 'تا ۵۰ هزار دلار',
    support: ['منتورینگ هفتگی', 'فضای کار', 'شبکه سرمایه‌گذار', 'کارگاه‌های مهارتی', 'خدمات قانونی/مالی'],
    requirements: ['تیم حداقل ۲ نفر', 'MVP یا پروتوتایپ', 'تمکن کامل', 'بازار هدف ایران/خاورمیانه'],
    outcomes: ['Product-Market Fit', 'رشد ۱۰x', 'سرمایه پیش‌بذری', 'روز دمو (Demo Day)'],
  },
  {
    id: 'accelerator',
    label: { fa: 'برنامه تسریع', en: 'Acceleration Program' },
    desc: { fa: 'برای استارتاپ‌های با تراکشن اولیه', en: 'For startups with early traction' },
    duration: '۳ ماه',
    equity: '۳-۷٪',
    investment: 'تا ۱۵۰ هزار دلار',
    support: ['منتورینگ روزانه', 'Go-to-Market استراتژی', 'فندریسینگ', 'تولید مقیاس‌پذیر', 'PR و برندینگ'],
    requirements: ['MRR > ۵ هزار دلار', 'تیم کامل', 'محصول در بازار', 'مقیاس‌پذیری اثبات‌شده'],
    outcomes: ['Series A Ready', 'رشد ۵x', 'شبکه سرمایه‌گذار', 'بازارهای جهانی'],
  },
  {
    id: 'venture-studio',
    label: { fa: 'ونچر استودیو', en: 'Venture Studio' },
    desc: { fa: 'سازماندهی کامل از ایده تا خروج', en: 'Full company building from idea to exit' },
    duration: '۱۲-۱۸ ماه',
    equity: '۱۵-۲۵٪',
    investment: 'تا ۵۰۰ هزار دلار + Folge',
    support: ['تیم بنیان‌گذار', 'تولید محصول', 'استراتژی بازاریابی', 'فندریسینگ کامل', 'بورد و Gobernance', 'استراتژی خروج'],
    requirements: ['ایده با پتانسیل بالا', 'پذیرش ریسک بالا', 'تعهد पूर्णوقت', 'اختصاصی بودن'],
    outcomes: ['شرکت مستقل', 'Exit / IPO', 'ارزش میلیاردی', 'رهبری بازار'],
  },
];

const portfolio = [
  { name: 'فین‌تک پی', sector: 'FinTech', stage: 'Series A', valuation: '$۱۲M', status: 'Active' },
  { name: 'هلث‌تک مد', sector: 'HealthTech', stage: 'Seed', valuation: '$۳.۵M', status: 'Active' },
  { name: 'ادو-تک لرن', sector: 'EdTech', stage: 'Pre-Seed', valuation: '$۱.۲M', status: 'Active' },
  { name: 'لاجستیکس آی', sector: 'Logistics', stage: 'Exit', valuation: '$۴۵M', status: 'Exited' },
];

export function VenturePage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();
  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[50vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-copper/20 via-transparent to-turquoise/20" />
        </div>
        <div className="relative container-main py-16 text-center">
          <Badge variant="primary" className="mb-4" dot>{tr('سرمایه‌گذاری و رشد')}</Badge>
          <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
            <span className="gradient-text">X Venture</span> و شتاب‌دهی
          </h1>
          <p className="text-xl text-text-secondary max-w-2xl mx-auto">
            از ایده تا خروج: سرمایه، منتورینگ، شبکه، و تیم برای استارتاپ‌های پیشرو
          </p>
        </div>
      </section>

      {/* Programs */}
      <section className="container-main" aria-labelledby="programs-title">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <h2 id="programs-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            برنامه‌های <span className="gradient-text">{tr('سرمایه‌گذاری')}</span>
          </h2>
          <p className="text-lg text-text-secondary">
            سه مسیر مخصوص برای مراحل مختلف رشد استارتاپ
          </p>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {programs.map((program) => (
            <article key={program.id} className="group">
              <Card className="h-full p-6 lg:p-8 flex flex-col group-hover:border-turquoise/30 transition-all">
                <div className="flex items-center gap-3 mb-6">
                  <div className="w-14 h-14 rounded-[var(--radius-xl)] bg-copper/15 flex items-center justify-center group-hover:scale-110 transition-transform">
                    <TrendingUp className="w-7 h-7 text-copper" />
                  </div>
                  <div>
                    <h3 className="text-xl font-bold text-text-primary">{L(program.label)}</h3>
                    <p className="text-sm text-text-secondary">{L(program.desc)}</p>
                  </div>
                </div>

                <div className="grid grid-cols-3 gap-4 mb-6 text-center">
                  <div className="p-3 bg-surface rounded-[var(--radius-lg)]">
                    <div className="text-2xl font-black gradient-text">{program.duration}</div>
                    <div className="text-xs text-text-muted">{tr('مدت برنامه')}</div>
                  </div>
                  <div className="p-3 bg-surface rounded-[var(--radius-lg)]">
                    <div className="text-2xl font-black text-copper">{program.equity}</div>
                    <div className="text-xs text-text-muted">{tr('سهام')}</div>
                  </div>
                  <div className="p-3 bg-surface rounded-[var(--radius-lg)]">
                    <div className="text-2xl font-black text-turquoise">{program.investment}</div>
                    <div className="text-xs text-text-muted">{tr('سرمایه')}</div>
                  </div>
                </div>

                <div className="space-y-4 mb-6 flex-1">
                  <div>
                    <h4 className="font-semibold text-text-primary mb-3 flex items-center gap-2">
                      <Rocket className="w-5 h-5 text-turquoise" />
                      حمایت‌ها
                    </h4>
                    <div className="flex flex-wrap gap-2">
                      {program.support.map((s, i) => (
                        <Badge key={i} variant="outline" className="text-xs">{s}</Badge>
                      ))}
                    </div>
                  </div>

                  <div>
                    <h4 className="font-semibold text-text-primary mb-3 flex items-center gap-2">
                      <Target className="w-5 h-5 text-copper" />
                      پیش‌نیازها
                    </h4>
                    <div className="flex flex-wrap gap-2">
                      {program.requirements.map((r, i) => (
                        <Badge key={i} variant="neutral" className="text-xs">{r}</Badge>
                      ))}
                    </div>
                  </div>

                  <div>
                    <h4 className="font-semibold text-text-primary mb-3 flex items-center gap-2">
                      <Award className="w-5 h-5 text-success" />
                      نتایج مورد انتظار
                    </h4>
                    <div className="flex flex-wrap gap-2">
                      {program.outcomes.map((o, i) => (
                        <Badge key={i} variant="success" className="text-xs">{o}</Badge>
                      ))}
                    </div>
                  </div>
                </div>

                <Button variant="primary" fullWidth className="mt-auto">
                  درخواست مشارکت در {L(program.label)}
                  <ArrowRight className="w-5 h-5" />
                </Button>
              </Card>
            </article>
          ))}
        </div>
      </section>

      {/* Portfolio */}
      <section className="container-main" aria-labelledby="portfolio-title">
        <header className="flex items-center justify-between mb-10">
          <h2 id="portfolio-title" className="text-2xl font-bold text-text-primary">{tr('پرتفوی X Venture')}</h2>
          <Badge variant="primary" dot>{portfolio.length} استارتاپ</Badge>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {portfolio.map((company) => (
            <article key={company.name}>
              <Card className="p-6 glass-card hover:border-turquoise/30 transition-all">
                <div className="flex items-center justify-between mb-4">
                  <div className="w-12 h-12 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center">
                    <span className="font-bold text-turquoise">{company.name.charAt(0)}</span>
                  </div>
                  <Badge variant={company.status === 'Exited' ? 'success' : 'primary'} dot>
                    {company.status}
                  </Badge>
                </div>
                <h3 className="font-bold text-text-primary mb-1">{company.name}</h3>
                <p className="text-sm text-text-secondary mb-3">{company.sector}</p>
                <div className="grid grid-cols-2 gap-4 pt-4 border-t border-border">
                  <div>
                    <p className="text-xs text-text-muted">{tr('مرحله')}</p>
                    <p className="font-bold text-text-primary">{company.stage}</p>
                  </div>
                  <div>
                    <p className="text-xs text-text-muted">{tr('ارزش‌گذاری')}</p>
                    <p className="font-bold text-success">{company.valuation}</p>
                  </div>
                </div>
              </Card>
            </article>
          ))}
        </div>
      </section>

      {/* Why X Venture */}
      <section className="container-main" aria-labelledby="why-title">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <h2 id="why-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            چرا <span className="gradient-text">X Venture</span>؟
          </h2>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 max-w-4xl mx-auto">
          {[
            { icon: Handshake, title: 'شریک واقعی', desc: 'نه تنها سرمایه‌گذار، شریک استراتژیک در تمام مراحل' },
            { icon: Users, title: 'شبکه قدرتمند', desc: 'دسترسی به ۱۰۰+ منتور، سرمایه‌گذار، و شریک استراتژیک' },
            { icon: Zap, title: 'سرعت اجرا', desc: 'فرآیند سریع تصمیم‌گیری، سرمایه‌گذاری در ۴-۶ هفته' },
            { icon: Shield, title: 'حمایت کامل', desc: 'قانونی، مالی، HR، بازاریابی، تکنولوژی - همه در یک جا' },
            { icon: BarChart, title: 'مقیاس‌پذیری', desc: 'از پیش‌بذری تا سری A و выхода، با شما هستیم' },
            { icon: Globe, title: 'بازارهای جهانی', desc: 'راهنمایی برای ورود به بازارهای خاورمیانه، اروپا، آسیا' },
          ].map((item, i) => (
            <Card key={i} className="p-6 text-center glass-card hover:border-turquoise/30 transition-all">
              <item.icon className="w-12 h-12 mx-auto mb-4 text-turquoise" />
              <h3 className="font-bold text-text-primary mb-2">{item.title}</h3>
              <p className="text-text-secondary">{item.desc}</p>
            </Card>
          ))}
        </div>
      </section>

      {/* Application */}
      <section className="container-main text-center">
        <Card className="p-8 lg:p-12 max-w-2xl mx-auto glass-strong border-2 border-copper/30">
          <Rocket className="w-16 h-16 mx-auto mb-4 text-copper" />
          <h2 className="text-3xl font-black text-text-primary mb-4">{tr('استارتاپ شما برای رشد آماده است؟')}</h2>
          <p className="text-lg text-text-secondary mb-8">{tr('فرم درخواست را پر کنید. تیم ما در ۴۸ ساعت با شما تماس می‌گیرد.')}</p>
          <Button size="lg" variant="primary" onClick={() => navigateToWebsiteSection('CONTACT')}>
            ارسال درخواست مشارکت
            <ArrowRight className="w-5 h-5" />
          </Button>
        </Card>
      </section>
    </div>
  );
}