'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { useNavigationStore } from '@/stores/navigationStore';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { ArrowRight, Mail, Phone, MapPin, Clock, Send, Calendar, CheckCircle } from 'lucide-react';
import { clsx } from 'clsx';

const timeSlots = [
  { id: 'slot-1', label: 'فردا ۱۰:۰۰ - ۱۱:۰۰', available: true },
  { id: 'slot-2', label: 'فردا ۱۴:۰۰ - ۱۵:۰۰', available: true },
  { id: 'slot-3', label: 'پریروز ۱۰:۰۰ - ۱۱:۰۰', available: true },
  { id: 'slot-4', label: 'پریروز ۱۵:۰۰ - ۱۶:۰۰', available: false },
  { id: 'slot-5', label: 'شنبه ۱۱:۰۰ - ۱۲:۰۰', available: true },
  { id: 'slot-6', label: 'شنبه ۱۶:۰۰ - ۱۷:۰۰', available: true },
];

const contactMethods = [
  { icon: Mail, label: 'ایمیل', value: 'hello@xstudio.xs', action: 'mailto:hello@xstudio.xs', color: '#00E5FF' },
  { icon: Phone, label: 'تلفن', value: '+۹۸ ۲۱ ۱۲۳۴ ۵۶۷۸', action: 'tel:+982112345678', color: '#FF6B00' },
  { icon: MapPin, label: 'آدرس', value: 'تهران، بلوار ونک، پلاک ۱۲', action: 'https://maps.google.com', color: '#10B981' },
  { icon: Clock, label: 'ساعات کاری', value: 'شنبه تا چهارشنبه ۹-۱۸', action: '#', color: '#8B5CF6' },
];

export function ContactTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();
  const [selectedSlot, setSelectedSlot] = useState<string | null>(null);
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    company: '',
    message: '',
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    // Submit to backend
    alert('درخواست شما ثبت شد. تیم ما در کمتر از ۲۴ ساعت با شما تماس می‌گیرد.');
  };

  return (
    <section id="contact-teaser" aria-labelledby="contact-teaser-title" className="relative">
      <div className="absolute inset-0 opacity-5" aria-hidden="true">
        <div className="absolute inset-0 bg-gradient-to-tr from-copper/10 to-transparent" />
      </div>

      <div className="relative container-main">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <Badge variant="secondary" className="mb-4" dot>
            ارتباط با ما
          </Badge>
          <h2 id="contact-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            شروع <span className="gradient-text">{tr('همکاری')}</span>
          </h2>
          <p className="text-lg text-text-secondary">
            تیم ما در کمتر از ۲۴ ساعت با شما تماس می‌گیرد
          </p>
        </header>

        <div className="grid lg:grid-cols-2 gap-8 max-w-5xl mx-auto">
          {/* Contact Form */}
          <form onSubmit={handleSubmit} className="glass-card p-6 lg:p-8 space-y-6">
            <h3 className="text-lg font-bold text-text-primary flex items-center gap-2">
              <Mail className="w-5 h-5 text-turquoise" />
              فرم درخواست مشاوره
            </h3>

            <div className="grid sm:grid-cols-2 gap-4">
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

            <Input
              label="نام شرکت/برند"
              placeholder={tr('نام سازمان')}
              value={formData.company}
              onChange={(e) => setFormData({ ...formData, company: e.target.value })}
            />

            <div className="relative">
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('زمان مناسب تماس')}</label>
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

            <Input
              label="توضیحات پروژه"
              as="textarea"
              rows={4}
              placeholder={tr('مختصراً درباره پروژه، چالش‌ها و اهداف خود بنویسید...')}
              value={formData.message}
              onChange={(e) => setFormData({ ...formData, message: e.target.value })}
            />

            <Button type="submit" size="lg" fullWidth leftIcon={<Send className="w-5 h-5" />}>
              ارسال درخواست
            </Button>
          </form>

          {/* Contact Info */}
          <div className="space-y-6">
            <div className="glass-card p-6 lg:p-8 space-y-6">
              <h3 className="text-lg font-bold text-text-primary flex items-center gap-2">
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
                    </div>
                  </a>
                ))}
              </div>

              <div className="pt-4 border-t border-border">
                <p className="text-sm text-text-secondary mb-3">{tr('یا مستقیماً با ما جلسه بگذارید:')}</p>
                <Button variant="outline" fullWidth onClick={() => navigateToWebsiteSection('CONTACT')}>
                  <Calendar className="w-5 h-5 mr-2" />
                  رزرو جلسه در تقویم
                </Button>
              </div>
            </div>

            {/* Quick Stats */}
            <div className="grid grid-cols-2 gap-4">
              <Card className="p-4 text-center glass-card">
                <CheckCircle className="w-8 h-8 mx-auto mb-2 text-success" />
                <div className="font-bold text-text-primary">{tr('پاسخ در کمتر از ۲۴ ساعت')}</div>
                <div className="text-xs text-text-muted">{tr('گارانتی')}</div>
              </Card>
              <Card className="p-4 text-center glass-card">
                <CheckCircle className="w-8 h-8 mx-auto mb-2 text-success" />
                <div className="font-bold text-text-primary">{tr('مشاوره رایگان')}</div>
                <div className="text-xs text-text-muted">{tr('اولین جلسه')}</div>
              </Card>
            </div>
          </div>
        </div>

        <div className="text-center mt-8">
          <Button size="lg" variant="outline" onClick={() => navigateToWebsiteSection('CONTACT')}>
            فرم کامل تماس
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </div>
    </section>
  );
}