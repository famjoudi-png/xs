'use client';

import { clsx } from 'clsx';

export function AuthLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className={clsx('min-h-screen bg-midnight flex items-center justify-center px-4 py-12')}>
      <div className="w-full max-w-md">{children}</div>
    </div>
  );
}