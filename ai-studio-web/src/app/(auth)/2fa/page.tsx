'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Card } from '@/components/ui/Card';
import { clsx } from 'clsx';
import { Smartphone, Shield, ArrowLeft, CheckCircle2, Loader2 } from 'lucide-react';

export default function TwoFAPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const router = useRouter();
  const [code, setCode] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [step, setStep] = useState<'verify' | 'setup'>('verify');
  const [qrCode, setQrCode] = useState('');
  const [secret, setSecret] = useState('');

  useEffect(() => {
    // Check if user needs to setup 2FA or verify
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.get('setup') === 'true') {
      setStep('setup');
      // Generate QR code for TOTP setup
      // This would come from Firebase Functions
    }
  }, []);

  const handleVerify = async () => {
    if (code.length !== 6) {
      setError('کد باید ۶ رقم باشد');
      return;
    }
    setLoading(true);
    setError('');
    try {
      // Verify TOTP code with Firebase
      // await multiFactor(user).signIn(TotpMultiFactorGenerator.assertionForSignIn(code));
      router.push('/dashboard');
    } catch (err: any) {
      setError(err.message || 'کد نادرست است');
    } finally {
      setLoading(false);
    }
  };

  const handleSetup = async () => {
    if (code.length !== 6) {
      setError('کد باید ۶ رقم باشد');
      return;
    }
    setLoading(true);
    setError('');
    try {
      // Enroll TOTP with Firebase
      // await multiFactor(user).enroll(TotpMultiFactorGenerator.assertionForEnrollment(secret, code));
      router.push('/dashboard');
    } catch (err: any) {
      setError(err.message || 'خطا در فعال‌سازی');
    } finally {
      setLoading(false);
    }
  };

  const handleResend = () => {
    // Resend QR code or magic link
  };

  if (step === 'setup') {
    return (
      <div className="min-h-screen bg-midnight flex items-center justify-center px-4 py-12">
        <div className="w-full max-w-md">
          <Card className="p-8">
            <div className="text-center mb-8">
              <Button variant="ghost" size="sm" onClick={() => router.back()} className="mb-4">
                <ArrowLeft className="w-5 h-5" />
              </Button>
              <div className="w-16 h-16 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center mx-auto mb-4">
                <Shield className="w-8 h-8 text-turquoise" />
              </div>
              <h1 className="text-2xl font-bold text-text-primary mb-2">{tr('فعال‌سازی احراز هویت دو مرحله‌ای')}</h1>
              <p className="text-text-secondary">{tr('برای امنیت بیشتر، تایید دو مرحله‌ای (TOTP) را راه‌اندازی کنید')}</p>
            </div>

            {error && (
              <div className="mb-6 p-4 rounded-[var(--radius-md)] bg-error/10 border border-error/30 flex items-center gap-3 text-error text-sm">
                {error}
              </div>
            )}

            <div className="space-y-6">
              <div className="text-center">
                <p className="text-sm text-text-secondary mb-4">{tr('اپلیکیشن Google Authenticator یا Authy را باز کنید و کد QR را اسکن کنید')}</p>
                <div className="w-48 h-48 mx-auto rounded-[var(--radius-lg)] bg-surface border border-border flex items-center justify-center relative overflow-hidden">
                  {qrCode ? (
                    <img src={qrCode} alt="QR Code" className="w-full h-full object-cover p-4" />
                  ) : (
                    <div className="text-text-muted">{tr('QR Code اینجا نمایش داده می‌شود')}</div>
                  )}
                </div>
                <p className="mt-4 text-sm text-text-muted">{tr('یا کلید مخفی را دستی وارد کنید:')}</p>
                <code className="block bg-midnight px-3 py-2 rounded text-sm text-text-secondary font-mono break-all">{secret || 'JBSWY3DPEHPK3PXP'}</code>
              </div>

              <Input
                label="کد ۶ رقمی از اپلیکیشن"
                placeholder={tr('۱۲۳۴۵۶')}
                value={code}
                onChange={(e) => setCode(e.target.value)}
                maxLength={6}
                autoFocus
                leftIcon={<Smartphone className="w-5 h-5" />}
              />

              <Button fullWidth size="lg" loading={loading} onClick={handleSetup} disabled={code.length !== 6}>
                {loading ? <Loader2 className="w-5 h-5 animate-spin" /> : <>{tr('تایید و فعال‌سازی')}</>}
              </Button>
            </div>

            <p className="text-center text-sm text-text-muted mt-6">
              کدهای پشتیبان را در مكان امن ذخیره کنید
            </p>
          </Card>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-midnight flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md">
        <Card className="p-8">
          <div className="text-center mb-8">
            <Button variant="ghost" size="sm" onClick={() => router.push('/auth/login')} className="mb-4">
              <ArrowLeft className="w-5 h-5" />
            </Button>
            <div className="w-16 h-16 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center mx-auto mb-4">
              <Shield className="w-8 h-8 text-turquoise" />
            </div>
            <h1 className="text-2xl font-bold text-text-primary mb-2">{tr('تایید دو مرحله‌ای')}</h1>
            <p className="text-text-secondary">{tr('کد ۶ رقمی از اپلیکیشن Google Authenticator یا Authy را وارد کنید')}</p>
          </div>

          {error && (
            <div className="mb-6 p-4 rounded-[var(--radius-md)] bg-error/10 border border-error/30 flex items-center gap-3 text-error text-sm">
              {error}
            </div>
          )}

          <div className="text-center mb-6">
            <p className="text-sm text-text-secondary mb-4">{tr('کد تایید را از اپلیکیشن Authenticator خود دریافت کنید')}</p>
            <div className="w-32 h-32 mx-auto rounded-[var(--radius-lg)] bg-surface border border-border flex items-center justify-center">
              <Smartphone className="w-12 h-12 text-text-muted" />
            </div>
          </div>

          <Input
            label="کد ۶ رقمی"
            placeholder={tr('۱۲۳۴۵۶')}
            value={code}
            onChange={(e) => setCode(e.target.value)}
            maxLength={6}
            autoFocus
            leftIcon={<Shield className="w-5 h-5" />}
            error={error}
          />

          <Button fullWidth size="lg" loading={loading} onClick={handleVerify} disabled={code.length !== 6}>
            {loading ? <Loader2 className="w-5 h-5 animate-spin" /> : <>{tr('تایید و ورود')}</>}
          </Button>

          <div className="mt-4 text-center text-sm text-text-secondary">
            <p>{tr('کد را دریافت نکردید؟')}</p>
            <button onClick={handleResend} className="text-turquoise hover:underline mt-1 block">{tr('ارسال مجدد')}</button>
          </div>

          <div className="mt-6 grid grid-cols-3 gap-4 text-center">
            <div className="p-3 rounded-[var(--radius-md)] bg-surface">
              <CheckCircle2 className="w-6 h-6 mx-auto mb-2 text-success" />
              <span className="text-xs text-text-secondary">{tr('امنیت بالا')}</span>
            </div>
            <div className="p-3 rounded-[var(--radius-md)] bg-surface">
              <CheckCircle2 className="w-6 h-6 mx-auto mb-2 text-success" />
              <span className="text-xs text-text-secondary">{tr('بدون نیاز به SMS')}</span>
            </div>
            <div className="p-3 rounded-[var(--radius-md)] bg-surface">
              <CheckCircle2 className="w-6 h-6 mx-auto mb-2 text-success" />
              <span className="text-xs text-text-secondary">{tr('کارکرد آفلاین')}</span>
            </div>
          </div>
        </Card>
      </div>
    </div>
  );
}