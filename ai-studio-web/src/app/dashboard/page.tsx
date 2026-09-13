'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { useNavigationStore } from '@/stores/navigationStore';

export default function DashboardPage() {
  const router = useRouter();
  const { setCurrentScreen } = useNavigationStore();

  useEffect(() => {
    setCurrentScreen('HOME');
    router.push('/dashboard/projects');
  }, [router, setCurrentScreen]);

  return null;
}