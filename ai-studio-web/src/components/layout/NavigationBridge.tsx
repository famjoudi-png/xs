'use client';

import { useRouter } from 'next/navigation';
import { useEffect } from 'react';
import { setNavigationRouter } from '@/stores/navigationStore';

export function NavigationBridge() {
  const router = useRouter();
  useEffect(() => {
    setNavigationRouter(router);
  }, [router]);
  return null;
}
