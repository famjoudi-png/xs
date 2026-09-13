'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useNavigationStore } from '@/stores/navigationStore';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { ArrowRight, TrendingUp, Lightbulb, Target, Users, Shield } from 'lucide-react';
import { clsx } from 'clsx';

const programs = [
  { id: 'incubator', label: { fa: 'شتاب‌دهنده استارتاپ', en: 'Startup Incubator' }, duration: '۶ ماه', equity: '۵-۱۰٪', support: 'منتورینگ، سرمایه، شبکه' },
  { id: 'accelerator', label: { fa: 'برنامه تسریع', en: 'Acceleration Program' }, duration: '۳ ماه', equity: '۳-۷٪', support: 'تولید MVP،/go-to-market' },
  { id: 'venture-studio', label: { fa: 'ونچر استودیو', en: 'Venture Studio' }, duration: '۱۲ ماه', equity: '۱۵-۲۵٪', support: 'سازماندهی کامل، تیم، سرمایه' },
];

export function VentureTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();

  return (
    <section id="venture-teaser" aria-labelledby="venture-teaser-title">
      <div className="container-main">
        <header className="flex items-center justify-between mb-10">
          <div>
            <Badge variant="primary" className="mb-2" dot>
              سرمایه‌گذاری
            </Badge>
            <h2 id="venture-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary">
              <span className="gradient-text">X Venture</span> و شتاب‌دهی
            </h2>
          </div>
          <Button variant="outline" onClick={() => navigateToWebsiteSection('VENTURE')}>
            مشاهده برنامه‌ها
            <ArrowRight className="w-5 h-5" />
          </Button>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {programs.map((program) => (
            <article key={program.id} className="group">
              <Card className="h-full p-6 flex flex-col group-hover:border-turquoise/30 transition-all">
                <div className="flex items-center gap-3 mb-4">
                  <div className="w-12 h-12 rounded-[var(--radius-lg)] bg-copper/15 flex items-center justify-center">
                    <TrendingUp className="w-6 h-6 text-copper" />
                  </div>
                  <div>
                    <h3 className="font-bold text-text-primary">{L(program.label)}</h3>
                    <p className="text-sm text-text-muted">{program.duration}</p>
                  </div>
                </div>

                <div className="space-y-3 mb-6 flex-1">
                  <div className="flex items-center justify-between p-3 bg-surface rounded-[var(--radius-md)]">
                    <span className="text-text-secondary">{tr('سهام')}</span>
                    <span className="font-bold text-copper">{program.equity}</span>
                  </div>
                  <div className="flex items-center justify-between p-3 bg-surface rounded-[var(--radius-md)]">
                    <span className="text-text-secondary">{tr('حمایت')}</span>
                    <span className="font-medium text-text-primary text-sm">{program.support}</span>
                  </div>
                </div>

                <div className="flex flex-wrap gap-2 mb-4">
                  <Badge variant="primary">{tr('منتورینگ')}</Badge>
                  <Badge variant="neutral">{tr('سرمایه')}</Badge>
                  <Badge variant="neutral">{tr('شبکه')}</Badge>
                </div>

                <Button variant="outline" fullWidth className="mt-auto">
                  درخواست مشارکت
                  <ArrowRight className="w-4 h-4" />
                </Button>
              </Card>
            </article>
          ))}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-10">
          <Card className="p-6 glass-card text-center">
            <Lightbulb className="w-12 h-12 mx-auto mb-4 text-turquoise" />
            <h3 className="font-bold text-text-primary mb-2">{tr('ایده‌پردازی')}</h3>
            <p className="text-text-secondary text-sm mb-4">{tr('تبدیل ایده به مدل کسب‌وکار')}</p>
            <Badge variant="primary">{tr('شروع کنید')}</Badge>
          </Card>
          <Card className="p-6 glass-card text-center">
            <Target className="w-12 h-12 mx-auto mb-4 text-copper" />
            <h3 className="font-bold text-text-primary mb-2">Go-to-Market</h3>
            <p className="text-text-secondary text-sm mb-4">{tr('استراتژی ورود به بازار')}</p>
            <Badge variant="secondary">{tr('مشاهده')}</Badge>
          </Card>
          <Card className="p-6 glass-card text-center">
            <Shield className="w-12 h-12 mx-auto mb-4 text-success" />
            <h3 className="font-bold text-text-primary mb-2">{tr('حمايت قانونى')}</h3>
            <p className="text-text-secondary text-sm mb-4">{tr('ثبت برند، قرارداد، IP')}</p>
            <Badge variant="success">{tr('مشاوره')}</Badge>
          </Card>
        </div>

        <div className="text-center mt-8">
          <Button size="lg" onClick={() => navigateToWebsiteSection('VENTURE')}>
            کاوش X Venture
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </div>
    </section>
  );
}