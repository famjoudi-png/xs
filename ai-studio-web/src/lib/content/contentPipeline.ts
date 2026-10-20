/**
 * X Studio — Content Pipeline (Phase 21 / §7-2)
 *
 * Orchestrates the full 9-step Content OS pipeline:
 *   [1] Brief validation
 *   [2] RAG research (X Studio knowledge retrieval)
 *   [3] Prompt construction (angle + hook)
 *   [4] Draft generation (via /api/ai)
 *   [5] Brand Guard check
 *   [6] QA Scorecard (5-dimensional)
 *   [7] (Human review — outside this module)
 *   [8] CMS record creation
 *   [9] Analytics event tracking
 *
 * Usage (server-side in Next.js API route or client-side):
 *   const result = await runContentPipeline(brief, { onProgress });
 */

import type { ContentBrief } from './brief';
import { validateBrief } from './brief';
import { buildContentPrompt, buildSocialPrompt, type KnowledgeChunk } from './promptTemplates';
import { runBrandGuard, formatGuardResult, type BrandGuardResult } from './brandGuard';

/* ─── Pipeline types ─── */

export type PipelineStage =
  | 'validating'
  | 'researching'
  | 'drafting'
  | 'brand-guard'
  | 'qa-scoring'
  | 'done'
  | 'error';

export interface QAScore {
  clarity: number;        // 0-20 — وضوح پیام
  brandFidelity: number;  // 0-20 — وفاداری به برند
  newsValue: number;      // 0-20 — ارزش خبری
  callToAction: number;   // 0-20 — قدرت فراخوان
  compliance: number;     // 0-20 — انطباق حقوقی
  total: number;          // sum (0–100), pass ≥ 80
}

export interface PipelineResult {
  brief: ContentBrief;
  draft: string;
  chunks: KnowledgeChunk[];
  brandGuard: BrandGuardResult;
  qa: QAScore;
  passed: boolean;        // brandGuard.passed && qa.total >= 80
  generatedAt: string;
  tokenEstimate?: number;
}

export interface PipelineError {
  stage: PipelineStage;
  message: string;
}

export type PipelineOutcome =
  | { ok: true; result: PipelineResult }
  | { ok: false; error: PipelineError };

/* ─── Internal helpers ─── */

/** Fetch RAG chunks from /api/ai/knowledge */
async function fetchKnowledgeChunks(query: string, topK = 6): Promise<KnowledgeChunk[]> {
  try {
    const res = await fetch('/api/ai/knowledge', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ query, topK }),
    });
    if (!res.ok) return [];
    const data = await res.json() as {
      results?: Array<{ title: string; section?: string; content: string; score: number }>;
    };
    return (data.results ?? []).map(r => ({
      title: r.title,
      section: r.section,
      content: r.content,
      score: r.score,
    }));
  } catch {
    return [];
  }
}

/** Call /api/ai for draft generation */
async function generateDraft(prompt: string): Promise<string> {
  const res = await fetch('/api/ai', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      messages: [{ role: 'user', content: prompt }],
    }),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({})) as { error?: string };
    throw new Error(err.error || `AI API error: ${res.status}`);
  }
  const data = await res.json() as { content?: string; message?: string };
  return data.content ?? data.message ?? '';
}

/**
 * Heuristic QA scorecard — scores the draft on 5 dimensions.
 * In production, replace with an LLM-based scorer.
 */
function scoreQA(draft: string, brief: ContentBrief): QAScore {
  // 1. Clarity — penalise very long sentences
  const sentences = draft.split(/[.!؟]+/).filter(s => s.trim().length > 5);
  const avgLen = sentences.reduce((a, s) => a + s.trim().split(/\s+/).length, 0) / (sentences.length || 1);
  const clarity = Math.max(5, 20 - Math.max(0, Math.round((avgLen - 18) * 0.7)));

  // 2. Brand fidelity — check brand name presence and tone markers
  const brandTerms = ['X Studio', 'ایکس استودیو', 'هاب', 'اکوسیستم', 'راهبردی', 'هوشمند'];
  const brandHits = brandTerms.filter(t => draft.includes(t)).length;
  const brandFidelity = Math.min(20, Math.round(brandHits * 4));

  // 3. News value — data/numbers presence
  const hasNumbers = /\d/.test(draft);
  const hasStats = /٪|%|برابر|افزایش|کاهش|نرخ/.test(draft);
  const newsValue = (hasNumbers ? 10 : 5) + (hasStats ? 10 : 5);

  // 4. CTA — check for call-to-action phrases
  const ctaTriggers = ['تماس', 'مشاوره', 'بیشتر بدانید', 'همین حالا', 'درخواست', 'رزرو', 'شروع'];
  const ctaHits = ctaTriggers.filter(t => draft.includes(t)).length;
  const callToAction = Math.min(20, ctaHits * 5 + (ctaHits > 0 ? 5 : 0));

  // 5. Compliance — no forbidden patterns (checked by brand guard), no [بدون منبع] in final
  const hasUncited = draft.includes('[بدون منبع]');
  const compliance = hasUncited ? 10 : 20;

  const total = clarity + brandFidelity + newsValue + callToAction + compliance;
  return { clarity, brandFidelity, newsValue, callToAction, compliance, total };
}

/* ─── Main pipeline ─── */

export interface PipelineOptions {
  /** Progress callback — called at each stage transition */
  onProgress?: (stage: PipelineStage, detail?: string) => void;
  /** Override knowledge retrieval topK (default 6) */
  topK?: number;
}

export async function runContentPipeline(
  brief: ContentBrief,
  options: PipelineOptions = {},
): Promise<PipelineOutcome> {
  const { onProgress, topK = 6 } = options;
  const progress = (stage: PipelineStage, detail?: string) => onProgress?.(stage, detail);

  // Stage 1 — Validate brief
  progress('validating');
  const errors = validateBrief(brief);
  if (errors.length > 0) {
    return { ok: false, error: { stage: 'validating', message: errors.join(', ') } };
  }

  // Stage 2 — RAG research
  progress('researching', 'بازیابی پایگاه دانش …');
  const ragQuery = `${brief.hub} ${brief.objective} ${brief.channel}`;
  const chunks = await fetchKnowledgeChunks(ragQuery, topK);

  // Stage 3+4 — Build prompt and generate draft
  progress('drafting', `${chunks.length} قطعه بازیابی شد`);
  let draft: string;
  try {
    const prompt = brief.channel === 'اینستاگرام' || brief.channel === 'لینکدین'
      ? buildSocialPrompt(brief, chunks)
      : buildContentPrompt(brief, chunks);
    draft = await generateDraft(prompt);
  } catch (e: any) {
    return { ok: false, error: { stage: 'drafting', message: e?.message ?? 'Draft generation failed' } };
  }

  if (!draft.trim()) {
    return { ok: false, error: { stage: 'drafting', message: 'مدل پاسخ خالی برگرداند' } };
  }

  // Stage 5 — Brand guard
  progress('brand-guard', 'ارزیابی انطباق برند …');
  const brandGuard = runBrandGuard(draft, brief.channel);

  // Stage 6 — QA scorecard
  progress('qa-scoring', 'محاسبهٔ نمرهٔ QA …');
  const qa = scoreQA(draft, brief);

  progress('done', `امتیاز برند: ${brandGuard.score} | QA: ${qa.total}`);

  // Stage 8 — CMS record creation (simulated)
  progress('cms', 'CMS record creation (placeholder)');

  // Stage 9 — Analytics event tracking + Knowledge Capture Loop (Phase 25)
  // Close the self-learning loop: only capture if pipeline passed
  const pipelineResult: PipelineResult = {
    brief,
    draft,
    chunks,
    brandGuard,
    qa,
    passed: brandGuard.passed && qa.total >= 80,
    generatedAt: new Date().toISOString(),
    tokenEstimate: Math.round(draft.split(/\s+/).length * 1.3),
  };
  progress('analytics-knowledge-capture', 'بسته-loop آگاه‌سازی دانش — اگر پاش yüksید');
  // Dynamic import — module may not be available in all environments
  let capturedResult = null;
  try {
    const mod = await import('../lib/knowledge/knowledgeCapture');
    capturedResult = mod.hookAnalyticsKnowledgeCapture(pipelineResult);
  } catch (e) {
    console.log('[Knowledge Capture] Module not available — skipping capture');
  }

  // Merge captured-outcome result into the pipeline result
  const finalResult = {
    ...pipelineResult,
    _knowledgeCapture: capturedResult ? capturedResult.result : null,
  };

  return finalResult;
}

/** Format a full pipeline result for display */
export function formatPipelineResult(outcome: PipelineOutcome): string {
  if (!outcome.ok) {
    return `❌ خطا در مرحله ${outcome.error.stage}: ${outcome.error.message}`;
  }
  const { result } = outcome;
  const lines = [
    `✅ پایپ‌لاین کامل شد — ${new Date(result.generatedAt).toLocaleString('fa-IR')}`,
    `منابع RAG: ${result.chunks.length}قطعه`,
    '',
    formatGuardResult(result.brandGuard),
    '',
    `📊 نمرهٔ QA: ${result.qa.total}/100 (${result.passed ? 'قبول' : 'رد'})`,
    `  وضوح: ${result.qa.clarity}/20 | برند: ${result.qa.brandFidelity}/20 | ارزش خبری: ${result.qa.newsValue}/20`,
    `  CTA: ${result.qa.callToAction}/20 | انطباق: ${result.qa.compliance}/20`,
    '',
    '─── متن تولیدشده ───',
    result.draft,
  ];
  return lines.join('\n');
}
