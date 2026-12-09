'use client';

/**
 * X Studio — Auth Guard (Phase 18 / T-024)
 *
 * Client-side route protection for /dashboard/*.
 *
 * Why client-side (not middleware/proxy.ts): Firebase Auth here uses the
 * client SDK with no session cookie, so the server cannot verify the ID
 * token. The guard waits for onAuthStateChanged, then redirects anonymous
 * visitors to /login (preserving the intended destination via ?next=).
 *
 * If Firebase is not configured (missing NEXT_PUBLIC_FIREBASE_* env), the
 * guard renders children — authentication is impossible in that setup and
 * locking the dashboard would break local preview/build.
 */

import { useEffect, useState } from 'react';
import { usePathname, useRouter } from 'next/navigation';
import { getFirebaseAuth } from '@/lib/firebase';

type GuardState = 'checking' | 'authed' | 'anon' | 'unconfigured';

export function AuthGuard({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const pathname = usePathname();
  const [state, setState] = useState<GuardState>('checking');

  useEffect(() => {
    const auth = getFirebaseAuth();
    if (!auth) {
      setState('unconfigured');
      return;
    }
    const unsubscribe = auth.onAuthStateChanged((fbUser) => {
      setState(fbUser ? 'authed' : 'anon');
    });
    return () => unsubscribe();
  }, []);

  useEffect(() => {
    if (state !== 'anon') return;
    const next = pathname && pathname.startsWith('/dashboard') ? pathname : '/dashboard';
    router.replace(`/login?next=${encodeURIComponent(next)}`);
  }, [state, pathname, router]);

  if (state === 'checking') {
    return (
      <div className="min-h-screen bg-midnight flex items-center justify-center">
        <div className="flex flex-col items-center gap-4" role="status" aria-live="polite">
          <div className="w-10 h-10 rounded-full border-2 border-turquoise border-t-transparent animate-spin" />
          <span className="text-sm text-text-secondary">در حال بررسی نشست…</span>
        </div>
      </div>
    );
  }

  if (state === 'anon') {
    // Redirect in flight — render nothing to avoid flashing protected content.
    return null;
  }

  return <>{children}</>;
}

export default AuthGuard;
