'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Badge } from '@/components/ui/Badge';
import { useProjectStore } from '@/stores/projectStore';
import { useNavigationStore } from '@/stores/navigationStore';
import { clsx } from 'clsx';
import { Zap, User, Building, Mail, Phone, Target, DollarSign, Calendar, ArrowRight, Plus, CheckCircle2 } from 'lucide-react';

const LEAD_SOURCES = [
  { value: 'WEBSITE', label: { fa: 'وب‌سایت', en: 'Website' } },
  { value: 'REFERRAL', label: { fa: 'معرفی', en: 'Referral' } },
  { value: 'SOCIAL_MEDIA', label: { fa: 'شبکه‌های اجتماعی', en: 'Social Media' } },
  { value: 'EMAIL_CAMPAIGN', label: { fa: 'کمپین ایمیلی', en: 'Email Campaign' } },
  { value: 'COLD_OUTREACH', label: { fa: 'تماس سرد', en: 'Cold Outreach' } },
  { value: 'EVENT', label: { fa: 'رویداد', en: 'Event' } },
  { value: 'PARTNER', label: { fa: 'همکار', en: 'Partner' } },
];

const SERVICE_TYPES = [
  { value: 'BRAND_STRATEGY', label: { fa: 'استراتژی برند', en: 'Brand Strategy' } },
  { value: 'CONTENT_PRODUCTION', label: { fa: 'تولید محتوا', en: 'Content Production' } },
  { value: 'AI_VIDEO', label: { fa: 'ویدیو AI', en: 'AI Video' } },
  { value: 'DIGITAL_PRODUCT', label: { fa: 'محصول دیجیتال', en: 'Digital Product' } },
  { value: 'EVENT_MANAGEMENT', label: { fa: 'مدیریت رویداد', en: 'Event Management' } },
  { value: 'MEDIA_BUYING', label: { fa: 'خرید مدیا', en: 'Media Buying' } },
];

const BUDGET_TIERS = [
  { value: 'starter', label: { fa: 'استارتاپی ($1.5K-$5K)', en: 'Startup ($1.5K-$5K)' } },
  { value: 'professional', label: { fa: 'حرفه‌ای ($5K-$20K)', en: 'Professional ($5K-$20K)' } },
  { value: 'enterprise', label: { fa: 'سازمانی ($20K+)', en: 'Enterprise ($20K+)' } },
];

export function Phase0LeadIntake() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { createLead, navigateTo } = useProjectStore();
  const [formData, setFormData] = useState({
    contactName: '',
    companyName: '',
    contactEmail: '',
    contactPhone: '',
    source: 'WEBSITE' as const,
    serviceType: 'BRAND_STRATEGY',
    budgetEstimateUsd: 5000,
    notes: '',
  });
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await createLead(
        formData.contactName,
        formData.companyName,
        formData.contactEmail,
        formData.contactPhone,
        formData.source,
        formData.serviceType,
        formData.budgetEstimateUsd,
        formData.notes
      );
      setSuccess(true);
      setTimeout(() => navigateTo('HOME'), 2000);
    } catch (err: any) {
      setError(err.message || 'خطا در ثبت لید');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6 max-w-4xl mx-auto">
      <header className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-[var(--radius-lg)] bg-copper/15 flex items-center justify-center">
            <Zap className="w-6 h-6 text-copper" />
          </div>
          <div>
            <h1 className="text-2xl font-black text-text-primary">{tr('فاز ۰: پذیرش سرنخ')}</h1>
            <p className="text-text-secondary">{tr('ثبت بریف اولیه و محاسبه پیش‌فرض پروژه')}</p>
          </div>
        </div>
        <Badge variant="primary" dot>{tr('پیش‌فرض')}</Badge>
      </header>

      {success && (
        <Card className="p-4 bg-success/10 border-success/30 flex items-center gap-3 animate-slide-up">
          <CheckCircle2 className="w-6 h-6 text-success" />
          <div>
            <p className="font-medium text-success">{tr('لید با موفقیت ثبت شد')}</p>
            <p className="text-sm text-text-secondary">{tr('در حال انتقال به داشبورد...')}</p>
          </div>
        </Card>
      )}

      {error && (
        <Card className="p-4 bg-error/10 border-error/30 flex items-center gap-3 text-error animate-slide-up">
          {error}
        </Card>
      )}

      <Card className="p-6">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              label="نام و نام خانوادگی"
              placeholder={tr('مثال: علی محمدی')}
              value={formData.contactName}
              onChange={(e) => setFormData({ ...formData, contactName: e.target.value })}
              leftIcon={<User className="w-5 h-5" />}
              required
            />
            <Input
              label="نام شرکت/برند"
              placeholder={tr('نام سازمان')}
              value={formData.companyName}
              onChange={(e) => setFormData({ ...formData, companyName: e.target.value })}
              leftIcon={<Building className="w-5 h-5" />}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <Input
              label="ایمیل"
              type="email"
              placeholder="email@company.com"
              value={formData.contactEmail}
              onChange={(e) => setFormData({ ...formData, contactEmail: e.target.value })}
              leftIcon={<Mail className="w-5 h-5" />}
              required
            />
            <Input
              label="تلفن"
              type="tel"
              placeholder={tr('+۹۸ ۹۱۲ ۳۴۵ ۶۷۸۹')}
              value={formData.contactPhone}
              onChange={(e) => setFormData({ ...formData, contactPhone: e.target.value })}
              leftIcon={<Phone className="w-5 h-5" />}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('منبع لید')}</label>
              <select
                value={formData.source}
                onChange={(e) => setFormData({ ...formData, source: e.target.value as any })}
                className="input appearance-none"
              >
                {LEAD_SOURCES.map(s => <option key={s.value} value={s.value}>{L(s.label)}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('نوع خدمت')}</label>
              <select
                value={formData.serviceType}
                onChange={(e) => setFormData({ ...formData, serviceType: e.target.value })}
                className="input appearance-none"
              >
                {SERVICE_TYPES.map(s => <option key={s.value} value={s.value}>{L(s.label)}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-text-secondary mb-2">{tr('محدوده بودجه')}</label>
              <select
                value={formData.budgetEstimateUsd}
                onChange={(e) => setFormData({ ...formData, budgetEstimateUsd: parseInt(e.target.value) })}
                className="input appearance-none"
              >
                {BUDGET_TIERS.map(b => <option key={b.value} value={b.value === 'starter' ? 3000 : b.value === 'professional' ? 10000 : 50000}>{L(b.label)}</option>)}
              </select>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-text-secondary mb-2">{tr('یادداشت‌ها و توضیحات پروژه')}</label>
            <textarea
              value={formData.notes}
              onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
              rows={4}
              className="input resize-none"
              placeholder={tr('چالش‌ها، اهداف، مخاطبان هدف، و هر اطلاعات دیگری که مفید باشد...')}
            />
          </div>

          <div className="flex flex-col sm:flex-row gap-4 pt-4 border-t border-border">
            <Button variant="outline" onClick={() => navigateTo('HOME')}>
              <ArrowRight className="w-4 h-4" />
              بازگشت
            </Button>
            <Button type="submit" variant="primary" size="lg" loading={loading} className="flex-1">
              {loading ? 'در حال ثبت...' : 'ثبت لید و محاسبه پیش‌فرض'}
              <ArrowRight className="w-5 h-5" />
            </Button>
          </div>
        </form>
      </Card>

      {/* Quick Actions */}
      <Card className="p-6">
        <h3 className="font-semibold text-text-primary mb-4 flex items-center gap-2">
          <Zap className="w-5 h-5 text-turquoise" />
          محاسبه‌گر سریع پیش‌فرض
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <Card className="p-4 glass-card text-center cursor-pointer hover:border-turquoise/30 transition-all">
            <DollarSign className="w-10 h-10 mx-auto mb-3 text-copper" />
            <h4 className="font-bold text-text-primary mb-1">{tr('محاسبه هزینه')}</h4>
            <p className="text-sm text-text-secondary">{tr('بر اساس مقیاس و کیفیت')}</p>
            <Button variant="outline" size="sm" className="mt-3 w-full" onClick={() => navigateTo('NEXUS')}>
              محاسبه
            </Button>
          </Card>
          <Card className="p-4 glass-card text-center cursor-pointer hover:border-turquoise/30 transition-all">
            <Target className="w-10 h-10 mx-auto mb-3 text-turquoise" />
            <h4 className="font-bold text-text-primary mb-1">{tr('مقایسه پکیج‌ها')}</h4>
            <p className="text-sm text-text-secondary">{tr('استارتاپی، سازمانی، سینمایی')}</p>
            <Button variant="outline" size="sm" className="mt-3 w-full" onClick={() => navigateTo('NEXUS')}>
              مشاهده
            </Button>
          </Card>
          <Card className="p-4 glass-card text-center cursor-pointer hover:border-turquoise/30 transition-all">
            <Calendar className="w-10 h-10 mx-auto mb-3 text-success" />
            <h4 className="font-bold text-text-primary mb-1">{tr('زمان‌بندی SLA')}</h4>
            <p className="text-sm text-text-secondary">{tr('۳ روز تا ۴ هفته')}</p>
            <Button variant="outline" size="sm" className="mt-3 w-full" onClick={() => navigateTo('NEXUS')}>
              بررسی
            </Button>
          </Card>
        </div>
      </Card>
    </div>
  );
}