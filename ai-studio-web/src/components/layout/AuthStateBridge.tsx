'use client';

/**
 * X Studio — Auth State Bridge (Phase 18)
 *
 * Mounted once at the app root (src/app/layout.tsx). Syncs the Firebase auth
 * state into the Zustand authStore (via useAuth) and primes the ID token
 * cache (usePrimeAuth), so apiClient has the Bearer token ready on the very
 * first API call. Renders nothing.
 */

import { useAuth, usePrimeAuth } from '@/hooks/useAuth';

export function AuthStateBridge() {
  useAuth();
  usePrimeAuth();
  return null;
}
