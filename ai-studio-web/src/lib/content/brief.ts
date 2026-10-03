/**
 * X Studio — Content Brief (Phase 21)
 *
 * Structured input for the content pipeline.
 * Maps to cms_schemas.content_brief in the CMS.
 */

export type ContentChannel =
  | 'وب'
  | 'اینستاگرام'
  | 'لینکدین'
  | 'ایمیل'
  | 'اسکریپت ویدیو'
  | 'کیس استادی'
  | 'پست بلاگ'
  | 'پلی‌بوک داخلی';

export type ContentHub =
  | 'X Media'
  | 'X Brand'
  | 'X Academy'
  | 'X Nexus'
  | 'X Venture'
  | 'X Store'
  | 'X Network';

export type ContentTone = 'رسمی' | 'محاوره‌ای' | 'انگیزشی' | 'آموزشی' | 'فروشی';

export interface ContentBrief {
  /** هاب X Studio که این محتوا برای آن است */
  hub: ContentHub;
  /** کانال انتشار */
  channel: ContentChannel;
  /** هدف اصلی این محتوا (در یک جمله) */
  objective: string;
  /** مخاطب هدف */
  audience?: string;
  /** حداکثر تعداد کلمه */
  wordLimit?: number;
  /** لحن مورد نظر */
  tone?: ContentTone;
  /** KPI اندازه‌گیری موفقیت */
  kpi?: string;
  /** محدودیت‌های خاص (قانونی، برند، ...) */
  constraints?: string[];
  /** کلیدواژه‌های SEO مرتبط */
  keywords?: string[];
}

/**
 * Word limits per channel (§7-3 of project report)
 */
export const CHANNEL_WORD_LIMITS: Record<ContentChannel, [number, number]> = {
  'وب':                [300, 600],
  'اینستاگرام':        [80,  220],
  'لینکدین':           [150, 400],
  'ایمیل':             [150, 300],
  'اسکریپت ویدیو':    [100, 300],
  'کیس استادی':        [800, 1500],
  'پست بلاگ':          [600, 1200],
  'پلی‌بوک داخلی':     [300, 2000],
};

/** Validate brief and return any missing required fields */
export function validateBrief(brief: ContentBrief): string[] {
  const errors: string[] = [];
  if (!brief.hub) errors.push('hub is required');
  if (!brief.channel) errors.push('channel is required');
  if (!brief.objective || brief.objective.trim().length < 10) {
    errors.push('objective must be at least 10 characters');
  }
  return errors;
}
