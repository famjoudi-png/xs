/**
 * X Studio — Brand Guard (Phase 21 / §7-2 step 5)
 *
 * Validates generated copy against X Studio brand rules:
 *   1. Forbidden words / competitor mentions
 *   2. Required tone markers
 *   3. Citation completeness (every claim must have a source)
 *   4. Length compliance per channel
 *   5. RTL / Persian integrity checks
 *
 * Returns a BrandGuardResult with score (0–100) and violations.
 * Pass threshold: score ≥ 80.
 */

import type { ContentChannel } from './brief';
import { CHANNEL_WORD_LIMITS } from './brief';

export interface BrandViolation {
  rule: string;
  severity: 'warning' | 'error';
  detail: string;
}

export interface BrandGuardResult {
  passed: boolean;   // score >= 80
  score: number;     // 0–100
  violations: BrandViolation[];
  wordCount: number;
  citedClaimsCount: number;
  uncitedClaimsCount: number;
}

/* ─── Configurable rules ─── */

/** Phrases that must NEVER appear in published copy */
const FORBIDDEN_PHRASES = [
  'رقیب',       // competitor references
  'ارزان‌تر',   // price comparison without data
  'تضمین‌شده', // unverified guarantee
  'بهترین در جهان',
  'بی‌نظیر',   // unsupported superlative
  '[بدون منبع]', // AI flag — must be removed before publishing
];

/** Tone markers that should appear in every X Studio copy */
const REQUIRED_TONE_MARKERS = [
  // At least one of these professional markers
  ['هوشمند', 'راهبردی', 'حرفه‌ای', 'ایکس استودیو', 'X Studio'],
];

/**
 * Count words in a Persian/Arabic/Latin mixed string.
 * Splits on whitespace, then filters empty tokens.
 */
function countWords(text: string): number {
  return text.trim().split(/\s+/).filter(Boolean).length;
}

/**
 * Count citations like [سند: …] or [Source: …] in text.
 */
function countCitations(text: string): number {
  const matches = text.match(/\[(?:سند|Source|منبع)[:\s][^\]]+\]/g);
  return matches ? matches.length : 0;
}

/**
 * Heuristic: count "claim sentences" — those ending with a period/! that
 * contain factual triggers (numbers, %, "است که", "داده", ...).
 */
function countClaims(text: string): number {
  const sentences = text.split(/[.!؟]+/).filter(s => s.trim().length > 15);
  const claimTriggers = /\d|٪|%|است که|نشان می|طبق|بر اساس|مطالعه|گزارش|تحقیق/;
  return sentences.filter(s => claimTriggers.test(s)).length;
}

/**
 * Main brand guard function.
 */
export function runBrandGuard(
  copy: string,
  channel: ContentChannel,
): BrandGuardResult {
  const violations: BrandViolation[] = [];
  let deductions = 0;

  // 1) Forbidden phrases
  for (const phrase of FORBIDDEN_PHRASES) {
    if (copy.includes(phrase)) {
      violations.push({
        rule: 'forbidden-phrase',
        severity: 'error',
        detail: `عبارت ممنوعه: «${phrase}»`,
      });
      deductions += 15;
    }
  }

  // 2) Required tone markers
  for (const group of REQUIRED_TONE_MARKERS) {
    const found = group.some(marker => copy.includes(marker));
    if (!found) {
      violations.push({
        rule: 'missing-tone-marker',
        severity: 'warning',
        detail: `حداقل یکی از عبارات لحن برند یافت نشد: ${group.join(' / ')}`,
      });
      deductions += 10;
    }
  }

  // 3) Length compliance
  const wordCount = countWords(copy);
  const [minWords, maxWords] = CHANNEL_WORD_LIMITS[channel];
  if (wordCount < minWords) {
    violations.push({
      rule: 'too-short',
      severity: 'warning',
      detail: `محتوا خیلی کوتاه است: ${wordCount} کلمه (حداقل ${minWords})`,
    });
    deductions += 8;
  } else if (wordCount > maxWords) {
    violations.push({
      rule: 'too-long',
      severity: 'warning',
      detail: `محتوا خیلی طولانی است: ${wordCount} کلمه (حداکثر ${maxWords})`,
    });
    deductions += 5;
  }

  // 4) Citation completeness
  const totalClaims = countClaims(copy);
  const citations = countCitations(copy);
  const uncited = Math.max(0, totalClaims - citations);
  if (uncited > 0) {
    violations.push({
      rule: 'uncited-claims',
      severity: 'warning',
      detail: `${uncited} ادعای احتمالی بدون منبع یافت شد`,
    });
    deductions += uncited * 5;
  }

  // 5) Persian integrity (no mixed RTL/LTR in headings)
  if (/[\u0600-\u06FF]/.test(copy) && copy.includes('\n') === false) {
    // Single-line Persian — fine
  } else if (!/[\u0600-\u06FF]/.test(copy) && channel !== 'پلی‌بوک داخلی') {
    violations.push({
      rule: 'non-persian',
      severity: 'warning',
      detail: 'متن فارسی در خروجی یافت نشد',
    });
    deductions += 10;
  }

  const score = Math.max(0, Math.min(100, 100 - deductions));

  return {
    passed: score >= 80,
    score,
    violations,
    wordCount,
    citedClaimsCount: citations,
    uncitedClaimsCount: uncited,
  };
}

/**
 * Format a BrandGuardResult for display or logging.
 */
export function formatGuardResult(result: BrandGuardResult): string {
  const lines: string[] = [
    `امتیاز برند گارد: ${result.score}/100 (${result.passed ? '✅ قبول' : '❌ ردشده'})`,
    `کلمات: ${result.wordCount} | ادعاهای مستند: ${result.citedClaimsCount} | بدون منبع: ${result.uncitedClaimsCount}`,
  ];
  if (result.violations.length > 0) {
    lines.push('\nتخلفات:');
    for (const v of result.violations) {
      lines.push(`  ${v.severity === 'error' ? '🔴' : '🟡'} [${v.rule}] ${v.detail}`);
    }
  }
  return lines.join('\n');
}
