'use client';

import { clsx } from 'clsx';

export interface AvatarProps extends React.HTMLAttributes<HTMLDivElement> {
  src?: string | null;
  alt?: string;
  name?: string;
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl';
  shape?: 'circle' | 'square';
  status?: 'online' | 'offline' | 'busy' | 'away';
  color?: number;
}

const COLORS = [
  0xFF00E5FF, 0xFFF06B00, 0xFF10B981, 0xFF8B5CF6, 0xFFEC4899,
  0xFFF97316, 0xFFEF4444, 0xFF00C8FF, 0xFF6366F1, 0xFF14B8A6,
];

function getColorFromName(name: string): string {
  let hash = 0;
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash);
  }
  return `#${COLORS[Math.abs(hash) % COLORS.length].toString(16).padStart(6, '0')}`;
}

function getInitials(name: string): string {
  return name
    .split(' ')
    .map((part) => part[0])
    .join('')
    .toUpperCase()
    .slice(0, 2);
}

const sizes = {
  xs: 'w-6 h-6 text-[10px]',
  sm: 'w-8 h-8 text-[11px]',
  md: 'w-10 h-10 text-sm',
  lg: 'w-12 h-12 text-base',
  xl: 'w-16 h-16 text-lg',
};

export function Avatar({ src, alt, name, size = 'md', shape = 'circle', status, color, className, ...props }: AvatarProps) {
  const bgColor = color ? `#${color.toString(16).padStart(6, '0')}` : name ? getColorFromName(name) : '#3D4858';
  const initials = name ? getInitials(name) : '?';

  return (
    <div className={clsx('relative inline-flex shrink-0', className)} {...props}>
      <div
        className={clsx(
          'overflow-hidden bg-center bg-cover transition-all duration-200',
          sizes[size],
          shape === 'circle' ? 'rounded-full' : 'rounded-[var(--radius-md)]'
        )}
        style={{ backgroundColor: bgColor }}
      >
        {src ? (
          <img
            src={src}
            alt={alt || name || 'Avatar'}
            className="w-full h-full object-cover"
            loading="lazy"
          />
        ) : (
          <span className="flex items-center justify-center w-full h-full text-white font-medium select-none">
            {initials}
          </span>
        )}
      </div>
      {status && (
        <span
          className={clsx(
            'absolute bottom-0 left-0 border-2 border-midnight rounded-full',
            size === 'xs' && 'w-2 h-2',
            size === 'sm' && 'w-2.5 h-2.5',
            size === 'md' && 'w-3 h-3',
            size === 'lg' && 'w-3.5 h-3.5',
            size === 'xl' && 'w-4 h-4',
            status === 'online' && 'bg-success',
            status === 'offline' && 'bg-text-muted',
            status === 'busy' && 'bg-error',
            status === 'away' && 'bg-warning'
          )}
        />
      )}
    </div>
  );
}

export interface AvatarGroupProps extends React.HTMLAttributes<HTMLDivElement> {
  avatars: Array<{ src?: string; name: string; color?: number }>;
  max?: number;
  size?: AvatarProps['size'];
  overlap?: number;
}

export function AvatarGroup({ avatars, max = 5, size = 'md', overlap = 8, className, ...props }: AvatarGroupProps) {
  const visibleAvatars = avatars.slice(0, max);
  const remaining = avatars.length - max;

  return (
    <div className={clsx('flex -space-x-2', className)} {...props}>
      {visibleAvatars.map((avatar, index) => (
        <Avatar
          key={index}
          {...avatar}
          size={size}
          className={index === 0 ? '' : `-ml-${overlap / 4}`}
        />
      ))}
      {remaining > 0 && (
        <div
          className={clsx(
            'flex items-center justify-center bg-surface border-2 border-midnight font-medium text-text-secondary',
            sizes[size]
          )}
          style={{ marginLeft: `-${overlap / 4}rem` }}
        >
          +{remaining}
        </div>
      )}
    </div>
  );
}