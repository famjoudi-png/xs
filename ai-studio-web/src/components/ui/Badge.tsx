'use client';

import { clsx } from 'clsx';

export interface BadgeProps extends React.HTMLAttributes<HTMLSpanElement> {
  variant?: 'primary' | 'secondary' | 'success' | 'warning' | 'error' | 'neutral' | 'outline';
  size?: 'sm' | 'md' | 'lg';
  dot?: boolean;
  dotColor?: string;
}

export function Badge({
  variant = 'neutral',
  size = 'md',
  dot = false,
  dotColor,
  className,
  children,
  ...props
}: BadgeProps) {
  const variants = {
    primary: 'bg-turquoise-bg text-turquoise border border-turquoise/30',
    secondary: 'bg-copper-bg text-copper border border-copper/30',
    success: 'bg-green-900/30 text-green-400 border border-green-500/30',
    warning: 'bg-yellow-900/30 text-yellow-400 border border-yellow-500/30',
    error: 'bg-red-900/30 text-red-400 border border-red-500/30',
    neutral: 'bg-surface border border-border text-text-secondary',
    outline: 'bg-transparent border border-border-light text-text-secondary',
  };

  const sizes = {
    sm: 'px-2 py-0.5 text-xs',
    md: 'px-2.5 py-1 text-xs',
    lg: 'px-3 py-1.5 text-sm',
  };

  return (
    <span
      className={clsx(
        'inline-flex items-center gap-1.5 rounded-full font-medium',
        variants[variant],
        sizes[size],
        className
      )}
      {...props}
    >
      {dot && <span className={clsx('w-1.5 h-1.5 rounded-full', dotColor && `[background:${dotColor}]`)} />}
      {children}
    </span>
  );
}

export interface StatusBadgeProps {
  status: string;
  type?: 'project' | 'lead' | 'task' | 'gate';
}

export function StatusBadge({ status, type = 'project' }: StatusBadgeProps) {
  const statusConfig: Record<string, { label: string; variant: BadgeProps['variant']; dot: boolean }> = {
    // Project Status
    DRAFT: { label: 'پیش‌نویس', variant: 'neutral', dot: false },
    IN_PROGRESS: { label: 'در حال اجرا', variant: 'primary', dot: true },
    COMPLETED: { label: 'تکمیل شده', variant: 'success', dot: false },
    REMIXED: { label: 'ریمیکس شده', variant: 'secondary', dot: false },
    PUBLISHED: { label: 'منتشر شده', variant: 'primary', dot: true },
    ARCHIVED: { label: 'آرشیو شده', variant: 'neutral', dot: false },

    // Lead Status
    NEW: { label: 'جدید', variant: 'primary', dot: true },
    CONTACTED: { label: 'تماس گرفته', variant: 'primary', dot: false },
    QUALIFIED: { label: 'مثبت', variant: 'success', dot: true },
    PROPOSAL_SENT: { label: 'پروپوزال ارسال', variant: 'warning', dot: false },
    NEGOTIATION: { label: 'مذاکره', variant: 'secondary', dot: true },
    WON: { label: 'برنده', variant: 'success', dot: true },
    LOST: { label: 'بازنده', variant: 'error', dot: false },

    // Task Status
    TODO: { label: 'در انتظار', variant: 'neutral', dot: false },
    IN_REVIEW: { label: 'در بررسی', variant: 'warning', dot: true },
    DONE: { label: 'انجام شده', variant: 'success', dot: false },

    // Gate Status
    APPROVED: { label: 'تایید شده', variant: 'success', dot: true },
    PENDING: { label: 'در انتظار', variant: 'warning', dot: true },
    REVISION_REQUIRED: { label: 'نیاز به اصلاح', variant: 'error', dot: false },
  };

  const config = statusConfig[status] || { label: status, variant: 'neutral', dot: false };

  return <Badge variant={config.variant} dot={config.dot}>{config.label}</Badge>;
}