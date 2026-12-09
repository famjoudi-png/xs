'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { signInWithPopup, signInWithEmailAndPassword, GoogleAuthProvider, getAuth } from 'firebase/auth';
import { initializeApp, getApps } from 'firebase/app';
import { apiClient } from '@/lib/apiClient';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Card } from '@/components/ui/Card';
import { clsx } from 'clsx';
import { Mail, Lock, AlertCircle, CheckCircle2 } from 'lucide-react';

const firebaseConfig = {
  apiKey: process.env.NEXT_PUBLIC_FIREBASE_API_KEY,
  authDomain: process.env.NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN,
  projectId: process.env.NEXT_PUBLIC_FIREBASE_PROJECT_ID,
  storageBucket: process.env.NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET,
  messagingSenderId: process.env.NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID,
  appId: process.env.NEXT_PUBLIC_FIREBASE_APP_ID,
};

let auth: ReturnType<typeof getAuth> | null = null;

function getFirebaseAuth() {
  if (auth) return auth;
  if (typeof window === 'undefined') return null;
  
  const app = getApps().length === 0 ? initializeApp(firebaseConfig) : getApps()[0];
  return getAuth(app);
}

export default function LoginPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const router = useRouter();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showEmailLogin, setShowEmailLogin] = useState(false);

  const handleGoogleSignIn = async () => {
    setLoading(true);
    setError('');
    try {
      const authInstance = getFirebaseAuth();
      if (!authInstance) {
        throw new Error('Firebase Auth not available');
      }
      const googleProvider = new GoogleAuthProvider();
      googleProvider.setCustomParameters({ prompt: 'select_account' });
      const result = await signInWithPopup(authInstance, googleProvider);
      // T-038: trade the Firebase ID token for an Express JWT (best effort —
      // if the exchange is unreachable, the Firebase-token fallback remains).
      const fbToken = await result.user.getIdToken();
      await apiClient.exchangeFirebaseToken(fbToken).catch(() => null);
      // Honor AuthGuard's ?next=/dashboard/... so users land where they intended.
      const next = new URLSearchParams(window.location.search).get('next');
      router.push(next && next.startsWith('/') ? next : '/dashboard');
    } catch (err: any) {
      setError(err.message || 'خطا در ورود با گوگل');
    } finally {
      setLoading(false);
    }
  };

  const handleEmailSignIn = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const authInstance = getFirebaseAuth();
      if (!authInstance) {
        throw new Error('Firebase Auth not available');
      }
      // Real Firebase email/password sign-in → ID token (Phase 18 DoD:
      // PROJECT_DEVELOPMENT_REPORT.md §6 — ورود واقعی).
      const cred = await signInWithEmailAndPassword(authInstance, email, password);
      const fbToken = await cred.user.getIdToken();
      // T-038: exchange for an Express JWT so protected writes work end-to-end.
      await apiClient.exchangeFirebaseToken(fbToken).catch(() => null);
      // Prove the full chain (Firebase → token → protected API) through the
      // unified client. A 401 means the session is invalid; a network failure
      // (Express server offline in dev) does not invalidate the session.
      const protectedCall = await apiClient.getProjects().then(
        () => 'ok' as const,
        (apiErr: any) =>
          apiErr?.name === 'ApiError' && apiErr?.status === 401 ? ('unauthorized' as const) : ('offline' as const),
      );
      if (protectedCall === 'unauthorized') {
        throw new Error('نشست نامعتبر است — دوباره وارد شوید');
      }
      // Continue through the 2FA verification step (existing flow)
      router.push('/auth/2fa');
    } catch (err: any) {
      const code: string = err?.code || '';
      if (
        code.includes('invalid-credential') ||
        code.includes('wrong-password') ||
        code.includes('user-not-found') ||
        code.includes('invalid-email')
      ) {
        setError('ایمیل یا رمز عبور نادرست است');
      } else {
        setError(err.message || 'خطا در ورود');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-midnight flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md">
        <Card className="p-8">
          <div className="text-center mb-8">
            <div className="w-16 h-16 rounded-[var(--radius-lg)] bg-turquoise flex items-center justify-center mx-auto mb-4">
              <span className="text-midnight font-black text-3xl">X</span>
            </div>
            <h1 className="text-2xl font-bold text-text-primary mb-2">{tr('خوش آمدید')}</h1>
            <p className="text-text-secondary">{tr('به X Studio وارد شوید')}</p>
          </div>

          {error && (
            <div className="mb-6 p-4 rounded-[var(--radius-md)] bg-error/10 border border-error/30 flex items-center gap-3 text-error text-sm">
              <AlertCircle className="w-5 h-5 flex-shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {/* Google Sign In */}
          <Button
            variant="outline"
            fullWidth
            size="lg"
            onClick={handleGoogleSignIn}
            disabled={loading}
            className="mb-6 gap-3"
          >
            <svg className="w-5 h-5" viewBox="0 0 24 24">
              <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
              <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
              <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"/>
              <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
            </svg>
            <span>{tr('ادامه با گوگل')}</span>
          </Button>

          {/* Divider */}
          <div className="relative mb-6">
            <div className="absolute inset-0 flex items-center">
              <div className="w-full border-t border-border" />
            </div>
            <div className="relative flex justify-center text-sm">
              <span className="px-4 bg-midnight text-text-muted">{tr('یا با ایمیل')}</span>
            </div>
          </div>

          {/* Email/Password Form */}
          <form onSubmit={handleEmailSignIn} className="space-y-4">
            <Input
              label="ایمیل"
              type="email"
              placeholder="email@company.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              leftIcon={<Mail className="w-5 h-5" />}
              required
              autoComplete="email"
            />
            <Input
              label="رمز عبور"
              type="password"
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              leftIcon={<Lock className="w-5 h-5" />}
              required
              autoComplete="current-password"
            />

            <div className="flex items-center justify-between">
              <label className="flex items-center gap-2 cursor-pointer">
                <input type="checkbox" className="w-4 h-4 rounded border-border text-turquoise focus:ring-turquoise" />
                <span className="text-sm text-text-secondary">{tr('به یاد بسپار')}</span>
              </label>
              <a href="/auth/forgot-password" className="text-sm text-turquoise hover:underline">{tr('فراموشی رمز؟')}</a>
            </div>

            <Button type="submit" fullWidth size="lg" loading={loading}>
              ورود
            </Button>
          </form>

          <p className="text-center text-sm text-text-muted mt-6">
            حساب ندارید؟{' '}
            <a href="/auth/register" className="text-turquoise hover:underline font-medium">{tr('ثبت‌نام')}</a>
          </p>

          {/* Features */}
          <div className="mt-8 grid grid-cols-3 gap-4 text-center">
            <div className="p-3 rounded-[var(--radius-md)] bg-surface">
              <CheckCircle2 className="w-6 h-6 mx-auto mb-2 text-success" />
              <span className="text-xs text-text-secondary">{tr('احراز هویت دو مرحله‌ای')}</span>
            </div>
            <div className="p-3 rounded-[var(--radius-md)] bg-surface">
              <CheckCircle2 className="w-6 h-6 mx-auto mb-2 text-success" />
              <span className="text-xs text-text-secondary">{tr('ورود بدون رمز (Magic Link)')}</span>
            </div>
            <div className="p-3 rounded-[var(--radius-md)] bg-surface">
              <CheckCircle2 className="w-6 h-6 mx-auto mb-2 text-success" />
              <span className="text-xs text-text-secondary">{tr('امنیت سازمانی')}</span>
            </div>
          </div>
        </Card>
      </div>
    </div>
  );
}