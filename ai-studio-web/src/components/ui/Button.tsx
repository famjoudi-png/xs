'use client';

import { cloneElement, forwardRef, isValidElement, type ButtonHTMLAttributes, type ReactElement } from 'react';
import { clsx } from 'clsx';

export interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger';
  size?: 'sm' | 'md' | 'lg';
  loading?: boolean;
  leftIcon?: React.ReactNode;
  rightIcon?: React.ReactNode;
  fullWidth?: boolean;
  /** Render the child element (e.g. <Link>) with button styling instead of a <button>. */
  asChild?: boolean;
}

export const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  (
    {
      variant = 'primary',
      size = 'md',
      loading = false,
      leftIcon,
      rightIcon,
      fullWidth = false,
      asChild = false,
      className,
      disabled,
      children,
      ...props
    },
    ref
  ) => {
    const baseStyles = 'inline-flex items-center justify-center gap-2 font-medium transition-all duration-200 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 focus-visible:ring-offset-midnight disabled:opacity-50 disabled:cursor-not-allowed';

    const variants = {
      primary: 'bg-turquoise text-midnight font-semibold hover:bg-turquoise-dim hover:shadow-[var(--shadow-glow-turquoise)] active:scale-[0.98]',
      secondary: 'bg-copper text-white font-semibold hover:bg-copper-dim hover:shadow-[var(--shadow-glow-copper)] active:scale-[0.98]',
      outline: 'border border-border bg-transparent hover:bg-surface hover:border-border-light active:scale-[0.98]',
      ghost: 'bg-transparent hover:bg-surface active:scale-[0.98]',
      danger: 'bg-error/20 text-error hover:bg-error/30 border border-error/30 active:scale-[0.98]',
    };

    const sizes = {
      sm: 'px-3 py-1.5 text-xs rounded-[var(--radius-sm)]',
      md: 'px-4 py-2.5 text-sm rounded-[var(--radius-md)]',
      lg: 'px-6 py-3 text-base rounded-[var(--radius-lg)]',
    };

    const classes = clsx(baseStyles, variants[variant], sizes[size], fullWidth && 'w-full', className);

    // asChild: merge button styles onto the child element (e.g. next/link)
    // instead of rendering a <button>, so no invalid DOM / prop warnings.
    if (asChild && isValidElement(children)) {
      const child = children as ReactElement<{ className?: string }>;
      return cloneElement(child, {
        className: clsx(classes, child.props.className),
      });
    }

    return (
      <button
        ref={ref}
        className={classes}
        disabled={disabled || loading}
        {...props}
      >
        {loading ? (
          <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24">
            <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="3" fill="none" />
            <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
          </svg>
        ) : leftIcon ? (
          <span className="flex-shrink-0">{leftIcon}</span>
        ) : null}
        {children}
        {!loading && rightIcon && <span className="flex-shrink-0">{rightIcon}</span>}
      </button>
    );
  }
);

Button.displayName = 'Button';