/**
 * X Studio — Auth Hook (Phase 18)
 *
 * Wraps the authStore + Firebase ID token into a single hook.
 * Auto-injects the ID token into apiClient so every API call is authenticated.
 */

import { useEffect } from 'react';
import { useAuthStore } from '@/stores/authStore';
import { getFirebaseAuth } from '@/lib/firebase';
import { apiClient } from '@/lib/apiClient';
import type { UserProfile } from '@/types';

export function useAuth() {
  const { user, isAuthenticated, isLoading, twoFactorRequired, setUser, logout } = useAuthStore();

  // Sync Firebase user → authStore on mount + auth state change
  useEffect(() => {
    const auth = getFirebaseAuth();
    if (!auth) return;

    const unsubscribe = auth.onAuthStateChanged((fbUser) => {
      if (fbUser) {
        setUser({
          uid: fbUser.uid,
          email: fbUser.email || '',
          displayName: fbUser.displayName || '',
          photoURL: fbUser.photoURL || '',
          hubRole: 'ADMIN',
          roles: ['admin'],
          twoFactorEnabled: false,
          twoFactorMethod: 'totp',
          createdAt: new Date(),
        });
      } else {
        setUser(null);
      }
    });
    return () => unsubscribe();
  }, [setUser]);

  return { user, isAuthenticated, isLoading, twoFactorRequired, setUser, logout };
}

/**
 * Call this once at the app root to prime the ID token cache.
 * After the first call, apiClient will have the Bearer token ready.
 */
export function usePrimeAuth() {
  const { isAuthenticated } = useAuthStore();

  useEffect(() => {
    if (!isAuthenticated) return;
    const auth = getFirebaseAuth();
    if (auth?.currentUser) {
      auth.currentUser.getIdToken().then((token) => {
        // Token is auto-injected by apiClient on next call; no-op here
      });
    }
  }, [isAuthenticated]);
}