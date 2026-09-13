'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { Mail, Phone, MapPin, Clock, Send, Calendar, CheckCircle, ArrowRight, MessageCircle, Globe, Shield, Users, Zap, Loader2 } from 'lucide-react';

const timeSlots = [
  { id: 'slot-1', label: 'فردا ۱۰:۰۰ - ۱۱:۰۰', available: true },
  { id: 'slot-2', label: 'فردا ۱۴:۰۰ - ۱۵:۰۰', available: true },
  { id: 'slot-3', label: 'پریروز ۱۰:۰۰ - ۱۱:۰۰', available: true },
  { id: 'slot-4', label: 'پریروز ۱۵:۰۰ - ۱۶:۰۰', available: false },
  { id: 'slot-5', label: 'شنبه ۱۱:۰۰ - ۱۲:۰۰', available: true },
  { id: 'slot-6', label: 'شنبه ۱۶:۰۰ - ۱۷:۰۰', available: true },
];

const contactMethods = [
  { icon: Mail, label: 'ایمیل', value: 'hello@xstudio.xs', action: 'mailto:hello@xstudio.xs', color: '#00E5FF', desc: 'پاسخ در کمتر از ۲۴ ساعت' },
  { icon: Phone, label: 'تلفن', value: '+۹۸ ۲۱ ۱۲۳۴ ۵۶۷۸', action: 'tel:+982112345678', color: '#FF6B00', desc: 'شنبه تا چهارشنبه ۹-۱۷' },
  { icon: MapPin, label: 'آدرس', value: 'تهران، بلوار ونک، پلاک ۱۲', action: 'https://maps.google.com', color: '#10B981', desc: 'دفتر مرکزی X Studio' },
  { icon: Clock, label: 'ساعات کاری', value: 'شنبه-چهارشنبه ۹:۰۰-۱۷:۰۰', action: '#', color: '#8B5CF6', desc: 'پنج‌شنبه و جمعه تعطیل' },
];

const faqs = [
  { q: 'چگونه می‌توانم یک پروژه جدید آغاز کنم؟', a: 'از طریق سامانه X Nexus بریف پروژه خود را ثبت کنید. هوش مصنوعی ما هزینه، زمان و منابع را محاسبه می‌کند و بهترین تیم را به پروژه شما اختصاص می‌دهد.' },
  { q: 'هزینه پروژه‌ها چگونه محاسبه می‌شود؟', a: 'بر اساس هاب تخصصی، مقیاس پروژه، کیفیت خروجی، و زمان‌بندی. فرمول: هزینه پایه × ضریب کیفیت × ضریب SLA. تفکیک: ۲۰٪ استراتژی، ۵۰٪ تولید AI، ۱۵٪ QA، ۱۵٪ تحویل.' },
  { q: 'آیا مشاوره رایگان دارید؟', a: 'بله، جلسه اول مشاوره ۳۰ دقیقه‌ای رایگان است. در این جلسه چالش‌ها، اهداف و راهکارها بررسی می‌شود.' },
  { q: 'زمان تحویل پروژه چقدر است؟', a: 'استارتاپی: ۳-۵ روز، سازمانی: ۱-۲ هفته، سینمایی: ۳-۴ هفته. شامل تمام مراحل از استراتژی تا تحویل نهایی.' },
];

export function ContactPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [selectedSlot, setSelectedSlot] = useState<string | null>(null);
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    company: '',
    phone: '',
    projectType: '',
    budget: '',
    message: '',
  });
  const [submitted, setSubmitted] = useState(false);
  const [loading, setLoading] = useState(false);
  const [activeFaq, setActiveFaq] = useState<number | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    await new Promise(resolve => setTimeout(resolve, 1500));
    setSubmitted(true);
    setLoading(false);
  };

  if (submitted) {
    return (
      <div className="min-h-screen bg-midnight flex items-center justify-center px-4 py-12">
        <div className="w-full max-w-md text-center">
          <div className="w-20 h-20 rounded-full bg-success/15 flex items-center justify-center mx-auto mb-6">
            <CheckCircle className="w-10 h-10 text-success" />
          </div>
          <h1 className="text-2xl font-bold text-text-primary mb-3">{tr('درخواست شما ثبت شد!')}</h1>
          <p className="text-text-secondary mb-8">{tr('تیم ما در کمتر از ۲۴ ساعت با شما تماس می‌گیرد.')}</p>
          <Button variant="primary" onClick={() => setSubmitted(false)}>
            بازگشت به صفحه اصلی
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[40vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-turquoise/20 via-transparent to-copper/20" />
        </div>
        <div className="relative container-main py-16 text-center">
          <Badge variant="secondary" className="mb-4" dot>{tr('ارتباط با ما')}</Badge>
          <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
            شروع <span className="gradient-text">{tr('همکاری')}</span>
          </h1>
          <p className="text-xl text-text-secondary max-w-2xl mx-auto">
            تیم ما در کمتر از ۲۴ ساعت با شما تماس می‌گیرد. جلسه مشاوره رایگان رزرو کنید.
          </p>
        </div>
      </section>

      {/* Contact Form + Info */}
      <section className="container-main">
        <div className="grid lg:grid-cols-2 gap-8 max-w-5xl mx-auto">
          {/* Form */}
          <form onSubmit={handleSubmit} className="space-y-6">
            <Card className="p-6 lg:p-8">
              <h3 className="text-lg font-bold text-text-primary mb-6 flex items-center gap-2">
                <MessageCircle className="w-5 h-5 text-turquoise" />
                فرم درخواست مشاوره
              </h3>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input
                  label="نام کامل"
                  placeholder={tr('نام و نام خانوادگی')}
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  required
                />
                <Input
                  label="ایمیل"
                  type="email"
                  placeholder="email@company.com"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  required
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <Input
                  label="نام شرکت/برند"
                  placeholder={tr('نام سازمان')}
                  value={formData.company}
                  onChange={(e) => setFormData({ ...formData, company: e.target.value })}
                />
                <Input
                  label="تلفن"
                  type="tel"
                  placeholder={tr('+۹۸ ۹۱۲ ۳۴۵ ۶۷۸۹')}
                  value={formData.phone}
                  onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                />
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <select value={formData.projectType} onChange={(e) => setFormData({ ...formData, projectType: e.target.value })} className="input appearance-none">
                  <option value="">{tr('نوع پروژه')}</option>
                  <option value="brand">{tr('استراتژی و معماری برند')}</option>
                  <option value="content">{tr('تولید محتوا و AI')}</option>
                  <option value="video">{tr('تولید ویدیو و موشن')}</option>
                  <option value="digital">{tr('وب، اپ، UI/UX')}</option>
                  <option value="advertising">{tr('تبلیغات و مدیا بایینگ')}</option>
                  <option value="event">{tr('رویداد و تجربه')}</option>
                  <option value="ai">{tr('مشاوره و آموزش AI')}</option>
                  <option value="other">{tr('سایر')}</option>
                </select>
                <select value={formData.budget} onChange={(e) => setFormData({ ...formData, budget: e.target.value })} className="input appearance-none">
                  <option value="">{tr('محدود بودجه')}</option>
                  <option value="starter">{tr('استارتاپی ($1.5K-$5K)')}</option>
                  <option value="professional">{tr('حرفه‌ای ($5K-$20K)')}</option>
                  <option value="enterprise">{tr('سازمانی ($20K+)')}</option>
                  <option value="custom">{tr('سفارشی /ריتينر')}</option>
                </select>
              </div>

              <Input
                as="textarea"
                label="توضیحات پروژه"
                rows={4}
                placeholder={tr('مختصراً درباره پروژه، چالش‌ها، اهداف، مخاطبان هدف و هر اطلاعات دیگری بنویسید...')}
                value={formData.message}
                onChange={(e) => setFormData({ ...formData, message: e.target.value })}
              />

              <div>
                <label className="block text-sm font-medium text-text-secondary mb-2">{tr('زمان مناسب برای تماس (اختیاری)')}</label>
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 max-h-60 overflow-y-auto">
                  {timeSlots.map((slot) => (
                    <button
                      key={slot.id}
                      type="button"
                      onClick={() => slot.available && setSelectedSlot(slot.id)}
                      disabled={!slot.available}
                      className={clsx(
                        'p-3 rounded-[var(--radius-md)] border-2 transition-all text-right text-sm',
                        'whitespace-nowrap',
                        selectedSlot === slot.id
                          ? 'border-turquoise bg-turquoise/10 text-turquoise font-medium'
                          : slot.available
                          ? 'border-border hover:border-border-light hover:bg-surface'
                          : 'border-border/50 bg-surface/50 text-text-muted line-through cursor-not-allowed'
                      )}
                    >
                      {slot.label}
                    </button>
                  ))}
                </div>
                {selectedSlot && (
                  <div className="mt-3 p-3 bg-turquoise/10 rounded-[var(--radius-md)] flex items-center gap-2 text-sm text-turquoise">
                    <CheckCircle className="w-4 h-4" />
                    <span>زمان انتخاب شده: {timeSlots.find(s => s.id === selectedSlot)?.label}</span>
                  </div>
                )}
              </div>

              <Button type="submit" size="lg" fullWidth loading={loading} className="pt-4 border-t border-border">
                {loading ? (
                  <>
                    <Loader2 className="w-5 h-5 animate-spin mr-2" />
                    ارسال در حال انجام...
                  </>
                ) : (
                  <>
                    ارسال درخواست
                    <ArrowRight className="w-5 h-5" />
                  </>
                )}
              </Button>
            </Card>
          </form>

          {/* Contact Info */}
          <div className="space-y-6">
            <Card className="p-6 lg:p-8">
              <h3 className="text-lg font-bold text-text-primary mb-6 flex items-center gap-2">
                <Mail className="w-5 h-5 text-copper" />
                راه‌های ارتباطی
              </h3>

              <div className="space-y-4">
                {contactMethods.map((method) => (
                  <a
                    key={method.label}
                    href={method.action}
                    target={method.action.startsWith('http') ? '_blank' : undefined}
                    rel={method.action.startsWith('http') ? 'noopener noreferrer' : undefined}
                    className={clsx(
                      'flex items-center gap-4 p-4 rounded-[var(--radius-lg)] transition-all',
                      'hover:bg-surface-hover group'
                    )}
                  >
                    <div
                      className="w-12 h-12 rounded-[var(--radius-lg)] flex items-center justify-center flex-shrink-0 group-hover:scale-110 transition-transform"
                      style={{ backgroundColor: `${method.color}15` }}
                    >
                      <method.icon className="w-6 h-6" style={{ color: method.color }} />
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="text-xs text-text-muted uppercase tracking-wider">{method.label}</p>
                      <p className="font-medium text-text-primary truncate">{method.value}</p>
                      <p className="text-xs text-text-muted">{method.desc}</p>
                    </div>
                  </a>
                ))}
              </div>

              <div className="pt-4 border-t border-border">
                <p className="text-sm text-text-secondary mb-3">{tr('یا مستقیماً جلسه بگذارید:')}</p>
                <Button variant="outline" fullWidth onClick={() => setSelectedSlot('slot-1')}>
                  <Calendar className="w-5 h-5 mr-2" />
                  رزرو جلسه در تقویم
                </Button>
              </div>
            </Card>

            {/* Quick Stats */}
            <div className="grid grid-cols-2 gap-4">
              <Card className="p-4 text-center glass-card">
                <CheckCircle className="w-8 h-8 mx-auto mb-2 text-success" />
                <div className="font-bold text-text-primary">{'پاسخ < 24 ساعت'}</div>
                <div className="text-xs text-text-muted">{tr('گارانتی')}</div>
              </Card>
              <Card className="p-4 text-center glass-card">
                <CheckCircle className="w-8 h-8 mx-auto mb-2 text-success" />
                <div className="font-bold text-text-primary">{tr('مشاوره رایگان')}</div>
                <div className="text-xs text-text-muted">{tr('اولین جلسه')}</div>
              </Card>
            </div>

            {/* FAQ */}
            <Card className="p-6">
              <h3 className="font-bold text-text-primary mb-6 flex items-center gap-2">
                <Zap className="w-5 h-5 text-turquoise" />
                پرسش‌های متداول
              </h3>
              <div className="space-y-3">
                {faqs.map((faq, i) => (
                  <details key={i} className="glass-card group">
                    <summary className={clsx(
                      'flex items-center justify-between p-4 cursor-pointer list-none',
                      'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-turquoise focus-visible:ring-offset-2 focus-visible:ring-offset-midnight',
                      activeFaq === i && 'bg-turquoise/10'
                    )}>
                      <span className="font-medium text-text-primary pr-8">{faq.q}</span>
                      <ArrowRight className={clsx('w-5 h-5 text-text-muted transition-transform', activeFaq === i && 'rotate-180')} />
                    </summary>
                    <div className="px-4 pb-4 border-t border-border animate-slide-down text-text-secondary">
                      {faq.a}
                    </div>
                  </details>
                ))}
              </div>
            </Card>
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="container-main text-center">
        <Card className="p-8 lg:p-12 max-w-2xl mx-auto glass-strong border-2 border-turquoise/30">
          <h2 className="text-3xl font-black text-text-primary mb-4">
            هنوز سوالی دارید؟
          </h2>
          <p className="text-lg text-text-secondary mb-8">
            مستقیماً با تیم ما چت کنید، ایمیل بزنید، یا تماس بگیرید
          </p>
          <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
            <a href="https://t.me/xstudio_support" target="_blank" rel="noopener noreferrer" className="btn-primary">
              <MessageCircle className="w-5 h-5 mr-2" />
              پشتیبانی تلگرام
            </a>
            <a href="https://wa.me/989123456789" target="_blank" rel="noopener noreferrer" className="btn-success">
              واتساپ
              <Phone className="w-5 h-5 mr-2" />
            </a>
            <a href="mailto:hello@xstudio.xs" className="btn-outline">
              ایمیل
              <Mail className="w-5 h-5 mr-2" />
            </a>
          </div>
        </Card>
      </section>
    </div>
  );
}