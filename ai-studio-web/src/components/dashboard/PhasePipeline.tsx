'use client';

import { clsx } from 'clsx';

/**
 * PhasePipeline — 8-step visual status display for project cards.
 * Derives the active step from project progress (0-100) or an explicit
 * step index. Zero-dependency, bilingual labels, design-token colors.
 */

export interface PhasePipelineProps {
  /** Project progress 0-100 */
  progress: number;
  /** Optional explicit active step (0-7). Overrides progress calculation. */
  activeStep?: number;
  className?: string;
}

const STEPS = [
  { fa: 'بریف', en: 'Brief' },
  { fa: 'تحقیق', en: 'Research' },
  { fa: 'استراتژی', en: 'Strategy' },
  { fa: 'مودبورد', en: 'Moodboard' },
  { fa: 'تولید', en: 'Production' },
  { fa: 'پست‌تولید', en: 'Post' },
  { fa: 'کیفیت', en: 'QA' },
  { fa: 'انتشار', en: 'Launch' },
];

export function PhasePipeline({ progress, activeStep, className = '' }: PhasePipelineProps) {
  const derived = Math.max(0, Math.min(STEPS.length - 1, Math.floor((Math.min(100, Math.max(0, progress)) / 100) * STEPS.length)));
  const active = activeStep ?? derived;

  return (
    <div className={className} role="progressbar" aria-valuenow={progress} aria-valuemin={0} aria-valuemax={100}>
      <div className="flex items-center gap-1">
        {STEPS.map((step, i) => {
          const done = i < active;
          const current = i === active;
          return (
            <div key={step.en} className="flex flex-col items-center flex-1 min-w-0">
              <div
                className={clsx(
                  'h-1.5 w-full rounded-full transition-all duration-500',
                  done && 'bg-turquoise',
                  current && 'bg-gradient-to-r from-turquoise to-copper shadow-[var(--shadow-glow-turquoise)]',
                  !done && !current && 'bg-surface'
                )}
              />
              <span
                className={clsx(
                  'mt-1 truncate text-[9px] leading-tight',
                  current ? 'text-turquoise font-semibold' : done ? 'text-text-secondary' : 'text-text-muted/60'
                )}
              >
                {step.fa}
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}