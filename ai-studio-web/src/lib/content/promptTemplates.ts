/**
 * X Studio — Prompt Templates (Phase 21 / §7-4)
 *
 * Ready-to-use prompt builders for every content type.
 * All prompts enforce:
 *   - Knowledge-grounded output (no hallucination)
 *   - Source attribution per claim
 *   - Brand tone compliance
 *   - Persian RTL
 */

import type { ContentBrief } from './brief';
import { CHANNEL_WORD_LIMITS } from './brief';

export interface KnowledgeChunk {
  title: string;
  section?: string;
  content: string;
  score?: number;
}

/**
 * Main content generation prompt (§7-4 of project report — verbatim template).
 * Builds the full prompt string ready for /api/ai.
 */
export function buildContentPrompt(
  brief: ContentBrief,
  chunks: KnowledgeChunk[],
): string {
  const [minW, maxW] = CHANNEL_WORD_LIMITS[brief.channel];
  const wordRange = `${minW}–${maxW}`;

  const contextBlock = chunks.length > 0
    ? chunks.map((c, i) =>
        `[${i + 1}] سند: "${c.title}"${c.section ? ` → بخش: "${c.section}"` : ''}\n${c.content.slice(0, 600).trim()}`
      ).join('\n\n')
    : '(هیچ قطعه‌ای از پایگاه دانش بازیابی نشد)';

  return `نقش: کپیرایتر ارشد X Studio. زبان: فارسی فصیح. لحن: ${brief.tone ?? 'حرفه‌ای'}.

قاعدهٔ مطلق: فقط از «کانتکست» زیر استفاده کن. اگر داده کافی نیست، صریح بنویس «این مورد در پایگاه دانش X Studio موجود نیست» — از خودت نساز.

=== کانتکست (X Studio Knowledge) ===
${contextBlock}

=== BRIEF ===
هاب: ${brief.hub} | هدف: ${brief.objective} | مخاطب: ${brief.audience ?? 'عمومی'}
کانال: ${brief.channel} | KPI: ${brief.kpi ?? 'تعامل'} | محدوده کلمه: ${wordRange}${brief.constraints && brief.constraints.length > 0 ? `
محدودیت‌ها: ${brief.constraints.join('، ')}` : ''}${brief.keywords && brief.keywords.length > 0 ? `
کلیدواژه‌های SEO: ${brief.keywords.join('، ')}` : ''}

=== خروجی مورد نیاز ===
1. سه زاویهٔ متفاوت با ذکر «قلاب» هر کدام
2. متن نهایی (حداکثر ${maxW} کلمه) در ۳ بلوک:
   - قلاب (Hook)
   - بدنه (Body)
   - فراخوان (CTA)
3. برای هر ادعا، منبعش را در قالب [سند: عنوان → بخش] ذکر کن
4. سه عنوان جایگزین (Headline / Subject)
5. هر جمله‌ای که منبع ندارد را با «[بدون منبع]» علامت بزن`;
}

/**
 * Quick brief prompt — single-turn, no RAG context.
 * For fast iterations when context is already in conversation.
 */
export function buildQuickPrompt(
  hub: string,
  channel: string,
  objective: string,
): string {
  return `[Content OS Brief]\nهاب: ${hub}\nکانال: ${channel}\nهدف: ${objective}\n\nیک کپی حرفه‌ای فارسی با ساختار قلاب، بدنه و فراخوان بنویس. برای هر ادعا منبع پایگاه دانش X Studio را ذکر کن.`;
}

/**
 * Social media variant — optimized for short-form.
 */
export function buildSocialPrompt(
  brief: ContentBrief,
  chunks: KnowledgeChunk[],
): string {
  const contextBlock = chunks.slice(0, 3).map((c, i) =>
    `[${i + 1}] ${c.title}: ${c.content.slice(0, 200).trim()}`
  ).join('\n');

  return `کپیرایتر شبکه اجتماعی X Studio.
کانال: ${brief.channel} | هاب: ${brief.hub} | هدف: ${brief.objective}
مخاطب: ${brief.audience ?? 'متخصصان رسانه و کسب‌وکار'}

پایگاه دانش:
${contextBlock || '(بدون کانتکست)'}

خروجی (فقط):
• ۳ نسخهٔ جایگزین (هر کدام حداکثر ۱۸۰ کاراکتر)
• ۵ هشتگ مرتبط
• یک CTA کوتاه

هر ادعا → [سند: …] | بدون منبع → [بدون منبع]`;
}

/**
 * Case study prompt.
 */
export function buildCaseStudyPrompt(
  brief: ContentBrief,
  chunks: KnowledgeChunk[],
  projectTitle: string,
): string {
  const context = chunks.map((c, i) =>
    `[${i + 1}] ${c.title}${c.section ? ` › ${c.section}` : ''}: ${c.content.slice(0, 500)}`
  ).join('\n\n');

  return `کیس استادی X Studio — ${projectTitle}
هاب: ${brief.hub} | مخاطب: ${brief.audience ?? 'کلاینت‌های بالقوه'}

کانتکست:
${context || '(بدون کانتکست)'}

ساختار خروجی:
1. چالش (Challenge) — ۱۵۰–۲۵۰ کلمه
2. رویکرد (Approach) — ۲۵۰–۴۰۰ کلمه
3. نتیجه (Impact) با اعداد — ۱۵۰–۲۵۰ کلمه
4. نقل‌قول کلاینت (اختیاری)
5. فراخوان (CTA)

هر ادعا → [سند: …] | بدون منبع → [بدون منبع]`;
}
