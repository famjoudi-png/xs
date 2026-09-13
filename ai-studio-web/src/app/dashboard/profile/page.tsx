'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Avatar } from '@/components/ui/Avatar';
import { useAuthStore } from '@/stores/authStore';
import { clsx } from 'clsx';
import { User, Mail, Lock, Camera, Save, AlertCircle, CheckCircle2 } from 'lucide-react';

export default function DashboardProfilePage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { user, updateProfile, logout } = useAuthStore();
  const [formData, setFormData] = useState({
    displayName: user?.displayName || '',
    email: user?.email || '',
    hubRole: user?.hubRole || '',
  });
  const [avatar, setAvatar] = useState(user?.photoURL || null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await updateProfile(formData.displayName, formData.hubRole);
      setSuccess(true);
    } catch (err: any) {
      setError(err.message || 'خطا در بروزرسانی');
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout>
      <div className="max-w-2xl mx-auto space-y-6">
        <header className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-black text-text-primary">{tr('پروفایل کاربری')}</h1>
            <p className="text-text-secondary">{tr('مدیریت اطلاعات حساب کاربری')}</p>
          </div>
        </header>

        {error && (
          <Card className="p-4 bg-error/10 border-error/30 flex items-center gap-3 text-error">
            <AlertCircle className="w-5 h-5" />
            <span>{error}</span>
          </Card>
        )}

        {success && (
          <Card className="p-4 bg-success/10 border-success/30 flex items-center gap-3 text-success">
            <CheckCircle2 className="w-5 h-5" />
            <span>{tr('اطلاعات با موفقیت بروزرسانی شد')}</span>
          </Card>
        )}

        <Card className="p-6">
          <h3 className="font-semibold text-text-primary mb-6 flex items-center gap-2">
            <User className="w-5 h-5 text-turquoise" />
            اطلاعات حساب
          </h3>
          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="flex items-center gap-6 mb-6">
              <Avatar src={avatar} name={formData.displayName || 'کاربر'} size="xl" />
              <div>
                <Button variant="outline" size="sm" onClick={() => { /* upload avatar */ }}>
                  <Camera className="w-4 h-4 mr-2" />
                  تغییر آواتار
                </Button>
              </div>
            </div>

            <Input
              label="نام نمایشی"
              placeholder={tr('نام و نام خانوادگی')}
              value={formData.displayName}
              onChange={(e) => setFormData({ ...formData, displayName: e.target.value })}
              leftIcon={<User className="w-5 h-5" />}
              required
            />

            <Input
              label="ایمیل"
              type="email"
              placeholder="email@company.com"
              value={formData.email}
              onChange={(e) => setFormData({ ...formData, email: e.target.value })}
              leftIcon={<Mail className="w-5 h-5" />}
              disabled
            />

            <Input
              label="نقش در هاب"
              placeholder={tr('مثال: Creative Director')}
              value={formData.hubRole}
              onChange={(e) => setFormData({ ...formData, hubRole: e.target.value })}
              leftIcon={<Lock className="w-5 h-5" />}
            />

            <Button type="submit" variant="primary" loading={loading} className="w-full sm:w-auto">
              <Save className="w-4 h-4 mr-2" />
              ذخیره تغییرات
            </Button>
          </form>
        </Card>

        <Card className="p-6 bg-error/10 border-error/30">
          <h3 className="font-semibold text-error mb-3 flex items-center gap-2">
            <AlertCircle className="w-5 h-5" />
            منطقه خطر
          </h3>
          <p className="text-text-secondary mb-4">{tr('عملیات زیر غیرقابل بازگشت هستند')}</p>
          <Button variant="danger" onClick={logout} className="w-full sm:w-auto">
            خروج از حساب
          </Button>
        </Card>
      </div>
    </DashboardLayout>
  );
}