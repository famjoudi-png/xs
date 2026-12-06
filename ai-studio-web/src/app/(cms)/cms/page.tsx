'use client';

/**
 * X Studio — CMS Page (Phase 19 / P1-1)
 *
 * Three tabs:
 *   1. رکوردها  — list, create (passkey-gated), delete
 *   2. طرح‌واره‌ها — schema cards from /api/cms/schemas
 *   3. Content OS — AI copy generator backed by /api/ai + X Studio RAG
 *
 * Data: useCms hook → apiClient → Express /api/cms/* (Next.js rewrite)
 */

import React, { useState, useCallback } from 'react';
import { ContentFactory } from '@/components/cms/ContentFactory';
import { useCms } from '@/hooks/useCms';
import { apiClient } from '@/lib/apiClient';
import {
  runContentPipeline,
  type ContentBrief,
  type ContentHub,
  type ContentChannel,
  type ContentTone,
  type PipelineOutcome,
  type PipelineResult,
  type PipelineStage,
  CHANNEL_WORD_LIMITS,
} from '@/lib/content';

/* ── types ── */
interface CmsSchema {
  id?: string;
  slug: string;
  name: string;
  description?: string;
  fields?: Array<{ name: string; type: string; required?: boolean }>;
}
interface CmsRecord {
  id?: string;
  schema?: string;
  title?: string;
  status?: string;
  createdAt?: string;
}

/* ── tiny helpers ── */
function Badge({ color, children }: { color: string; children: React.ReactNode }) {
  const p: Record<string, string> = {
    green:  'bg-emerald-500/20 text-emerald-300 border-emerald-500/40',
    yellow: 'bg-amber-500/20  text-amber-300   border-amber-500/40',
    blue:   'bg-blue-500/20   text-blue-300    border-blue-500/40',
    gray:   'bg-slate-500/20  text-slate-300   border-slate-500/40',
  };
  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded-full border text-xs font-medium ${p[color] ?? p.gray}`}>
      {children}
    </span>
  );
}

function sc(s?: string) {
  if (!s) return 'gray';
  const v = s.toLowerCase();
  if (v === 'published') return 'green';
  if (v === 'draft') return 'yellow';
  if (v === 'review') return 'blue';
  return 'gray';
}

function Spinner() {
  return (
    <div className="flex items-center justify-center py-20">
      <div className="w-8 h-8 border-2 border-violet-400 border-t-transparent rounded-full animate-spin" />
    </div>
  );
}

/* ── Passkey modal ── */
function PasskeyModal({ onConfirm, onCancel }: { onConfirm: (k: string) => void; onCancel: () => void }) {
  const [v, setV] = useState('');
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
      <div className="bg-slate-900 border border-slate-700 rounded-2xl p-8 w-full max-w-sm shadow-2xl">
        <h2 className="text-lg font-bold text-white mb-1">تأیید هویت</h2>
        <p className="text-sm text-slate-400 mb-5">برای عملیات نوشتاری، Passkey وارد کنید.</p>
        <input
          type="password"
          autoFocus
          value={v}
          onChange={e => setV(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && onConfirm(v)}
          placeholder="passkey …"
          className="w-full px-4 py-2.5 rounded-xl bg-slate-800 border border-slate-600 text-white placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-violet-500 mb-4 text-sm"
        />
        <div className="flex gap-3">
          <button onClick={() => onConfirm(v)} className="flex-1 py-2 rounded-xl bg-violet-600 hover:bg-violet-500 text-white text-sm font-medium transition-colors">
            تأیید
          </button>
          <button onClick={onCancel} className="flex-1 py-2 rounded-xl border border-slate-600 hover:border-slate-400 text-slate-300 text-sm transition-colors">
            انصراف
          </button>
        </div>
      </div>
    </div>
  );
}

/* ── Create record form ── */
function CreateForm({ schemas, onSave, onClose }: {
  schemas: CmsSchema[];
  onSave: (d: Partial<CmsRecord>) => Promise<void>;
  onClose: () => void;
}) {
  const [title, setTitle] = useState('');
  const [schema, setSchema] = useState(schemas[0]?.slug ?? '');
  const [status, setStatus] = useState('draft');
  const [saving, setSaving] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  const save = async () => {
    if (!title.trim()) { setErr('عنوان الزامی است'); return; }
    setSaving(true); setErr(null);
    try { await onSave({ title: title.trim(), schema, status }); onClose(); }
    catch (e: any) { setErr(e?.message || 'خطا در ذخیره‌سازی'); }
    finally { setSaving(false); }
  };

  return (
    <div className="bg-slate-800/60 border border-slate-700 rounded-2xl p-6 space-y-4">
      <h3 className="text-base font-semibold text-white">رکورد جدید</h3>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="md:col-span-2">
          <label className="block text-xs text-slate-400 mb-1">عنوان *</label>
          <input value={title} onChange={e => setTitle(e.target.value)} placeholder="عنوان …"
            className="w-full px-3 py-2 rounded-xl bg-slate-900 border border-slate-700 text-white placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-violet-500" />
        </div>
        <div>
          <label className="block text-xs text-slate-400 mb-1">طرح‌واره</label>
          <select value={schema} onChange={e => setSchema(e.target.value)}
            className="w-full px-3 py-2 rounded-xl bg-slate-900 border border-slate-700 text-white text-sm focus:outline-none focus:ring-2 focus:ring-violet-500">
            {schemas.map(s => <option key={s.slug} value={s.slug}>{s.name}</option>)}
          </select>
        </div>
      </div>
      <div className="flex gap-3 items-center">
        <span className="text-xs text-slate-400">وضعیت:</span>
        {['draft','review','published'].map(s => (
          <button key={s} onClick={() => setStatus(s)}
            className={`px-3 py-1 rounded-full text-xs border transition-colors ${status===s ? 'border-violet-500 bg-violet-500/20 text-violet-300' : 'border-slate-600 text-slate-400 hover:border-slate-400'}`}>
            {s}
          </button>
        ))}
      </div>
      {err && <p className="text-sm text-red-400">{err}</p>}
      <div className="flex gap-3 justify-end">
        <button onClick={onClose} className="px-4 py-2 text-sm rounded-xl border border-slate-600 text-slate-300 hover:border-slate-400 transition-colors">انصراف</button>
        <button onClick={save} disabled={saving} className="px-5 py-2 text-sm rounded-xl bg-violet-600 hover:bg-violet-500 text-white font-medium disabled:opacity-50 transition-colors">
          {saving ? 'ذخیره…' : 'ذخیره'}
        </button>
      </div>
    </div>
  );
}

/* ── Content OS panel with full pipeline integration ── */
function ContentOS({ onSaveToCms }: { onSaveToCms?: (draft: Partial<CmsRecord>) => Promise<void> }) {
  const [hub, setHub] = useState<ContentHub>('X Media');
  const [channel, setChannel] = useState<ContentChannel>('وب');
  const [tone, setTone] = useState<ContentTone>('آموزشی');
  const [objective, setObjective] = useState('');
  const [audience, setAudience] = useState('');
  const [kpi, setKpi] = useState('تعامل و آگاهی از برند');
  const [keywordsInput, setKeywordsInput] = useState('');
  
  const [stage, setStage] = useState<PipelineStage | null>(null);
  const [stageDetail, setStageDetail] = useState<string>('');
  const [running, setRunning] = useState(false);
  const [outcome, setOutcome] = useState<PipelineOutcome | null>(null);
  const [copied, setCopied] = useState(false);
  const [savingRecord, setSavingRecord] = useState(false);
  const [savedSuccess, setSavedSuccess] = useState(false);

  const hubs: ContentHub[] = [
    'X Media',
    'X Brand',
    'X Academy',
    'X Nexus',
    'X Venture',
    'X Store',
    'X Network',
  ];

  const channels: ContentChannel[] = [
    'وب',
    'اینستاگرام',
    'لینکدین',
    'ایمیل',
    'اسکریپت ویدیو',
    'کیس استادی',
    'پست بلاگ',
    'پلی‌بوک داخلی',
  ];

  const tones: ContentTone[] = ['رسمی', 'محاوره‌ای', 'انگیزشی', 'آموزشی', 'فروشی'];

  const stageLabels: Record<PipelineStage, string> = {
    validating: '۱. بررسی بریف و قواعد',
    researching: '۲. بازیابی از پایگاه دانش RAG',
    drafting: '۳. تولید متن با هوش مصنوعی',
    'brand-guard': '۴. تحلیل انطباق با برند (Brand Guard)',
    'qa-scoring': '۵. امتیازدهی کیفی (QA 5D)',
    done: 'تکمیل شد',
    error: 'خطا در اجرا',
  };

  const wordLimit = CHANNEL_WORD_LIMITS[channel] || [100, 300];

  const handleRun = async () => {
    if (!hub || !objective.trim()) return;
    setRunning(true);
    setOutcome(null);
    setSavedSuccess(false);

    const brief: ContentBrief = {
      hub,
      channel,
      tone,
      objective: objective.trim(),
      audience: audience.trim() || undefined,
      kpi: kpi.trim() || undefined,
      keywords: keywordsInput.split(/[,،]+/).map(s => s.trim()).filter(Boolean),
    };

    try {
      const res = await runContentPipeline(brief, {
        onProgress: (st, detail) => {
          setStage(st);
          setStageDetail(detail || '');
        },
      });
      setOutcome(res);
    } catch (err: any) {
      setOutcome({
        ok: false,
        error: { stage: 'error', message: err?.message || 'خطای ناشناخته رخ داد' },
      });
    } finally {
      setRunning(false);
    }
  };

  const handleCopy = (text: string) => {
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const handleSaveToCms = async (res: PipelineResult) => {
    if (!onSaveToCms) return;
    setSavingRecord(true);
    try {
      await onSaveToCms({
        title: `${res.brief.hub} — ${res.brief.channel}: ${res.brief.objective.slice(0, 40)}`,
        schema: 'content_brief',
        status: res.passed ? 'published' : 'review',
      });
      setSavedSuccess(true);
    } catch (err) {
      console.error('Failed to save to CMS:', err);
    } finally {
      setSavingRecord(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Brief Input Form */}
      <div className="bg-slate-900/70 border border-slate-800 rounded-2xl p-6 shadow-xl space-y-5">
        <h3 className="text-sm font-bold text-violet-300 flex items-center gap-2">
          <span>📝</span> تنظیمات بریف محتوا (Content Brief)
        </h3>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1.5">هاب اکوسیستم *</label>
            <select
              value={hub}
              onChange={e => setHub(e.target.value as ContentHub)}
              className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-white text-sm focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent transition"
            >
              {hubs.map(h => <option key={h} value={h}>{h}</option>)}
            </select>
          </div>

          <div>
            <div className="flex justify-between items-center mb-1.5">
              <label className="block text-xs font-medium text-slate-300">کانال انتشار *</label>
              <span className="text-[11px] text-slate-400 font-mono">
                {wordLimit[0]} تا {wordLimit[1]} کلمه
              </span>
            </div>
            <select
              value={channel}
              onChange={e => setChannel(e.target.value as ContentChannel)}
              className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-white text-sm focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent transition"
            >
              {channels.map(c => <option key={c} value={c}>{c}</option>)}
            </select>
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1.5">لحن محتوا</label>
            <select
              value={tone}
              onChange={e => setTone(e.target.value as ContentTone)}
              className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-white text-sm focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent transition"
            >
              {tones.map(t => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1.5">مخاطب هدف (Audience)</label>
            <input
              value={audience}
              onChange={e => setAudience(e.target.value)}
              placeholder="مثال: مدیران بازاریابی، توسعه‌دهندگان هوش مصنوعی …"
              className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-white placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent transition"
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1.5">شاخص کلیدی موفقیت (KPI)</label>
            <input
              value={kpi}
              onChange={e => setKpi(e.target.value)}
              placeholder="مثال: تعامل، ثبت‌نام، دریافت لید …"
              className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-white placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent transition"
            />
          </div>
        </div>

        <div>
          <label className="block text-xs font-medium text-slate-300 mb-1.5">
            هدف اصلی محتوا (در یک جمله) *
          </label>
          <textarea
            rows={2}
            value={objective}
            onChange={e => setObjective(e.target.value)}
            placeholder="مثال: معرفی امکانات جدید پلتفرم X Studio و نقش آن در اتوماسیون برند با هوش مصنوعی …"
            className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-white placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent transition resize-none"
          />
        </div>

        <div>
          <label className="block text-xs font-medium text-slate-300 mb-1.5">
            کلیدواژه‌ها (با کاما یا ویرگول جدا کنید)
          </label>
          <input
            value={keywordsInput}
            onChange={e => setKeywordsInput(e.target.value)}
            placeholder="هوش مصنوعی، ایکس استودیو، پایپ‌لاین محتوا"
            className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-white placeholder-slate-500 text-sm focus:outline-none focus:ring-2 focus:ring-violet-500 focus:border-transparent transition"
          />
        </div>

        <div className="flex items-center justify-between pt-2">
          <button
            onClick={handleRun}
            disabled={running || !hub || objective.trim().length < 10}
            className="px-6 py-3 rounded-xl bg-gradient-to-r from-violet-600 to-indigo-600 hover:from-violet-500 hover:to-indigo-500 text-white text-sm font-bold transition shadow-lg shadow-violet-600/25 disabled:opacity-40 disabled:cursor-not-allowed flex items-center gap-2"
          >
            {running ? (
              <>
                <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                <span>در حال اجرای پایپ‌لاین Content OS …</span>
              </>
            ) : (
              <>
                <span>✨ اجرای ارکستریتور محتوا (9 مرحله)</span>
              </>
            )}
          </button>

          {running && stage && (
            <div className="text-xs text-violet-300 flex items-center gap-2 animate-pulse bg-violet-950/40 border border-violet-800/50 px-3.5 py-2 rounded-xl">
              <span>🔄</span>
              <span>{stageLabels[stage] || stage}</span>
              {stageDetail && <span className="text-slate-400">({stageDetail})</span>}
            </div>
          )}
        </div>
      </div>

      {/* Pipeline Output & QA Card */}
      {outcome && (
        <div className="space-y-5 animate-in fade-in duration-300">
          {!outcome.ok ? (
            <div className="bg-red-500/10 border border-red-500/40 rounded-2xl p-5 text-red-300 text-sm">
              <div className="font-bold mb-1">❌ خطا در مرحله {outcome.error.stage}:</div>
              <div>{outcome.error.message}</div>
            </div>
          ) : (
            <>
              {/* Top Summary Bar */}
              <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
                <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 flex items-center justify-between">
                  <span className="text-xs text-slate-400">وضعیت کلی:</span>
                  <Badge color={outcome.result.passed ? 'green' : 'yellow'}>
                    {outcome.result.passed ? '✅ تأیید شده' : '⚠️ نیازمند بازبینی'}
                  </Badge>
                </div>

                <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 flex items-center justify-between">
                  <span className="text-xs text-slate-400">امتیاز Brand Guard:</span>
                  <span className={`text-sm font-bold ${outcome.result.brandGuard.score >= 80 ? 'text-emerald-400' : 'text-amber-400'}`}>
                    {outcome.result.brandGuard.score} / ۱۰۰
                  </span>
                </div>

                <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 flex items-center justify-between">
                  <span className="text-xs text-slate-400">امتیاز کیفی QA:</span>
                  <span className={`text-sm font-bold ${outcome.result.qa.total >= 80 ? 'text-violet-400' : 'text-amber-400'}`}>
                    {outcome.result.qa.total} / ۱۰۰
                  </span>
                </div>

                <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 flex items-center justify-between">
                  <span className="text-xs text-slate-400">منابع و اسناد RAG:</span>
                  <span className="text-sm font-mono text-cyan-300">
                    {outcome.result.chunks.length} قطعه مستند
                  </span>
                </div>
              </div>

              {/* QA 5-Dimension Details & Brand Violations */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {/* 5-Dimensional QA */}
                <div className="bg-slate-900/80 border border-slate-800 rounded-2xl p-5 space-y-3">
                  <h4 className="text-xs font-bold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
                    <span>📊</span> ارزیابی ۵ بُعدی کیفیت (QA Scorecard)
                  </h4>
                  <div className="space-y-2 text-xs">
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">وضوح و خوانایی:</span>
                      <span className="font-bold text-white">{outcome.result.qa.clarity} / ۲۰</span>
                    </div>
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">وفاداری به برند:</span>
                      <span className="font-bold text-white">{outcome.result.qa.brandFidelity} / ۲۰</span>
                    </div>
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">ارزش داده و محتوا:</span>
                      <span className="font-bold text-white">{outcome.result.qa.newsValue} / ۲۰</span>
                    </div>
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">قدرت فراخوان (CTA):</span>
                      <span className="font-bold text-white">{outcome.result.qa.callToAction} / ۲۰</span>
                    </div>
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">انطباق حقوقی و اصالت:</span>
                      <span className="font-bold text-white">{outcome.result.qa.compliance} / ۲۰</span>
                    </div>
                  </div>
                </div>

                {/* Brand Guard & Claims */}
                <div className="bg-slate-900/80 border border-slate-800 rounded-2xl p-5 space-y-3">
                  <h4 className="text-xs font-bold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
                    <span>🛡️</span> سلامت برند و استناد ادعاها
                  </h4>
                  <div className="space-y-2 text-xs">
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">کلمات شمارش‌شده:</span>
                      <span className="font-mono text-white">{outcome.result.brandGuard.wordCount} کلمه</span>
                    </div>
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">ادعاهای مستند با منبع:</span>
                      <span className="font-bold text-emerald-400">{outcome.result.brandGuard.citedClaimsCount} مورد</span>
                    </div>
                    <div className="flex justify-between items-center">
                      <span className="text-slate-400">ادعاهای فاقد ارجاع:</span>
                      <span className={`font-bold ${outcome.result.brandGuard.uncitedClaimsCount > 0 ? 'text-amber-400' : 'text-emerald-400'}`}>
                        {outcome.result.brandGuard.uncitedClaimsCount} مورد
                      </span>
                    </div>
                    {outcome.result.brandGuard.violations.length > 0 && (
                      <div className="pt-2 border-t border-slate-800 space-y-1">
                        {outcome.result.brandGuard.violations.map((v, i) => (
                          <div key={i} className="text-[11px] text-amber-300 bg-amber-500/10 px-2 py-1 rounded">
                            ⚠️ [{v.rule}] {v.detail}
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
              </div>

              {/* RAG Knowledge Context Chips */}
              {outcome.result.chunks.length > 0 && (
                <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4">
                  <span className="text-xs font-medium text-slate-400 block mb-2">
                    اسناد استنادشده از پایگاه دانش:
                  </span>
                  <div className="flex flex-wrap gap-2">
                    {outcome.result.chunks.map((c, i) => (
                      <span key={i} className="text-xs bg-cyan-950/60 text-cyan-300 border border-cyan-800/40 px-3 py-1 rounded-lg">
                        📄 {c.title} {c.section ? `› ${c.section}` : ''}
                      </span>
                    ))}
                  </div>
                </div>
              )}

              {/* Generated Output Draft */}
              <div className="bg-slate-900/90 border border-slate-800 rounded-2xl p-6 shadow-2xl space-y-4">
                <div className="flex items-center justify-between border-b border-slate-800 pb-3">
                  <h3 className="text-sm font-bold text-white flex items-center gap-2">
                    <span>📄</span> متن نهایی تولیدشده (Copywriting Output)
                  </h3>
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => handleCopy(outcome.result.draft)}
                      className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs text-slate-200 transition flex items-center gap-1.5"
                    >
                      {copied ? '✅ کپی شد' : '📋 کپی متن'}
                    </button>
                    {onSaveToCms && (
                      <button
                        onClick={() => handleSaveToCms(outcome.result)}
                        disabled={savingRecord || savedSuccess}
                        className="px-3.5 py-1.5 rounded-lg bg-violet-600 hover:bg-violet-500 text-xs font-bold text-white transition disabled:opacity-50 flex items-center gap-1.5"
                      >
                        {savedSuccess ? '✅ در CMS ذخیره شد' : savingRecord ? 'در حال ذخیره…' : '💾 ذخیره به عنوان رکورد CMS'}
                      </button>
                    )}
                  </div>
                </div>

                <div
                  className="p-5 rounded-xl bg-slate-950 border border-slate-800/80 text-sm text-slate-100 whitespace-pre-wrap leading-relaxed font-sans"
                  dir="rtl"
                >
                  {outcome.result.draft}
                </div>
              </div>
            </>
          )}
        </div>
      )}
    </div>
  );
}

/* ── Main page ── */
export default function CmsPage() {
  const { schemas, records, loading, error, refresh } = useCms();

  const [activeTab, setActiveTab] = useState<'records'|'schemas'|'content-os'|'factory'>('records');
  const [activeSchema, setActiveSchema] = useState<CmsSchema|null>(null);
  const [showCreate, setShowCreate] = useState(false);
  const [passkey, setPasskey] = useState<string|null>(null);
  const [showPasskey, setShowPasskey] = useState(false);
  const [pendingFn, setPendingFn] = useState<(() => void)|null>(null);
  const [toast, setToast] = useState<{msg:string;type:'ok'|'err'}|null>(null);

  const notify = (msg: string, type: 'ok'|'err' = 'ok') => {
    setToast({ msg, type });
    setTimeout(() => setToast(null), 3500);
  };

  const requirePasskey = useCallback((fn: () => void) => {
    if (passkey) { fn(); return; }
    setPendingFn(() => fn);
    setShowPasskey(true);
  }, [passkey]);

  const handlePasskeyOk = (k: string) => {
    setPasskey(k);
    setShowPasskey(false);
    if (pendingFn) { pendingFn(); setPendingFn(null); }
  };

  const filtered = activeSchema
    ? records.filter((r: CmsRecord) => r.schema === activeSchema.slug)
    : records;

  const createRecord = async (draft: Partial<CmsRecord>) => {
    await apiClient.createCmsRecord(draft, passkey ?? undefined);
    await refresh();
    notify('رکورد ذخیره شد');
  };

  const deleteRecord = (id: string) => {
    requirePasskey(async () => {
      await apiClient.deleteCmsRecord(id, passkey ?? undefined);
      await refresh();
      notify('رکورد حذف شد');
    });
  };

  const tabs = [
    { id: 'records' as const, label: 'رکوردها', icon: '📄' },
    { id: 'schemas' as const, label: 'طرح‌واره‌ها', icon: '🗂️' },
    { id: 'content-os' as const, label: 'Content OS', icon: '✨' },
    { id: 'factory' as const, label: 'کارخانه محتوا', icon: '🎬' },
  ];

  return (
    <div className="min-h-screen bg-[#0a0a0f] text-white" dir="rtl">
      {showPasskey && <PasskeyModal onConfirm={handlePasskeyOk} onCancel={() => { setShowPasskey(false); setPendingFn(null); }} />}

      {toast && (
        <div className={`fixed bottom-6 left-1/2 -translate-x-1/2 z-50 px-5 py-3 rounded-xl text-sm font-medium shadow-xl ${toast.type==='ok' ? 'bg-emerald-600' : 'bg-red-600'} text-white`}>
          {toast.msg}
        </div>
      )}

      {/* Header */}
      <header className="border-b border-slate-800 bg-slate-900/50 backdrop-blur-sm sticky top-0 z-10">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
          <div>
            <h1 className="text-xl font-bold text-white">سیستم مدیریت محتوا</h1>
            <p className="text-xs text-slate-400 mt-0.5">{schemas.length} طرح‌واره • {records.length} رکورد</p>
          </div>
          <div className="flex items-center gap-3">
            {passkey && (
              <span className="flex items-center gap-1.5 text-xs text-emerald-400 bg-emerald-500/10 border border-emerald-500/30 px-3 py-1.5 rounded-full">
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
                احراز هویت شد
              </span>
            )}
            <button onClick={() => requirePasskey(() => setShowCreate(true))}
              className="px-4 py-2 rounded-xl bg-violet-600 hover:bg-violet-500 text-sm font-medium transition-colors">
              + رکورد جدید
            </button>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-6 py-8">
        {/* Tabs */}
        <div className="flex gap-1 bg-slate-800/50 border border-slate-700 rounded-xl p-1 mb-8 w-fit">
          {tabs.map(t => (
            <button key={t.id} onClick={() => setActiveTab(t.id)}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-all ${activeTab===t.id ? 'bg-violet-600 text-white shadow-lg' : 'text-slate-400 hover:text-slate-200'}`}>
              {t.icon} {t.label}
            </button>
          ))}
        </div>

        {activeTab !== 'factory' && loading && <Spinner />}
        {activeTab !== 'factory' && error && !loading && (
          <div className="bg-red-500/10 border border-red-500/30 rounded-xl p-4 text-red-400 text-sm">
            ⚠️ {error}
            <button onClick={refresh} className="mr-3 underline hover:no-underline">تلاش مجدد</button>
          </div>
        )}

        {activeTab === 'factory' ? <ContentFactory /> : !loading && !error && (
          <>
            {/* ── Records ── */}
            {activeTab === 'records' && (
              <div className="space-y-6">
                {showCreate && (
                  <CreateForm schemas={schemas as CmsSchema[]} onSave={createRecord} onClose={() => setShowCreate(false)} />
                )}
                <div className="flex gap-6">
                  {schemas.length > 0 && (
                    <div className="w-52 shrink-0 space-y-2">
                      <p className="text-xs text-slate-500 uppercase tracking-wider mb-3">فیلتر</p>
                      <button onClick={() => setActiveSchema(null)}
                        className={`w-full text-right px-4 py-3 rounded-xl border text-sm transition-all ${!activeSchema ? 'border-violet-500 bg-violet-500/10 text-violet-300' : 'border-slate-700 text-slate-400 hover:border-slate-500'}`}>
                        همه ({records.length})
                      </button>
                      {(schemas as CmsSchema[]).map(s => (
                        <button key={s.slug} onClick={() => setActiveSchema(s)}
                          className={`w-full text-right p-4 rounded-xl border transition-all ${activeSchema?.slug===s.slug ? 'border-violet-500 bg-violet-500/10' : 'border-slate-700 bg-slate-800/50 hover:border-slate-500'}`}>
                          <p className="font-medium text-white text-sm">{s.name}</p>
                          <p className="text-xs text-slate-400 mt-0.5 truncate">{s.slug}</p>
                        </button>
                      ))}
                    </div>
                  )}
                  <div className="flex-1 min-w-0">
                    {filtered.length === 0 ? (
                      <div className="flex flex-col items-center justify-center py-20 text-center border border-dashed border-slate-700 rounded-2xl">
                        <span className="text-4xl mb-3">📄</span>
                        <p className="text-slate-400 text-sm">هنوز رکوردی وجود ندارد</p>
                        <button onClick={() => requirePasskey(() => setShowCreate(true))}
                          className="mt-4 px-4 py-2 text-sm rounded-xl border border-slate-600 text-slate-300 hover:border-violet-500 hover:text-violet-300 transition-colors">
                          + ایجاد اولین رکورد
                        </button>
                      </div>
                    ) : (
                      <div className="overflow-x-auto rounded-xl border border-slate-800">
                        <table className="w-full text-right">
                          <thead>
                            <tr className="border-b border-slate-800 bg-slate-900/50">
                              {['عنوان','طرح‌واره','وضعیت','تاریخ',''].map((h,i) => (
                                <th key={i} className="px-4 py-3 text-xs text-slate-500 font-medium">{h}</th>
                              ))}
                            </tr>
                          </thead>
                          <tbody>
                            {(filtered as CmsRecord[]).map((r, i) => (
                              <tr key={r.id ?? i} className="border-b border-slate-800 hover:bg-slate-800/50 transition-colors group">
                                <td className="px-4 py-3 text-sm text-white font-medium">{r.title || r.id || '—'}</td>
                                <td className="px-4 py-3 text-sm text-slate-400">{r.schema || '—'}</td>
                                <td className="px-4 py-3"><Badge color={sc(r.status)}>{r.status || 'draft'}</Badge></td>
                                <td className="px-4 py-3 text-xs text-slate-500">
                                  {r.createdAt ? new Date(r.createdAt).toLocaleDateString('fa-IR') : '—'}
                                </td>
                                <td className="px-4 py-3 text-right">
                                  <button onClick={() => r.id && deleteRecord(r.id)}
                                    className="opacity-0 group-hover:opacity-100 text-xs text-red-400 hover:text-red-300 transition-all px-2 py-1 rounded hover:bg-red-500/10">
                                    حذف
                                  </button>
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            )}

            {/* ── Schemas ── */}
            {activeTab === 'schemas' && (
              schemas.length === 0 ? (
                <div className="flex flex-col items-center justify-center py-20 border border-dashed border-slate-700 rounded-2xl">
                  <span className="text-4xl mb-3">🗂️</span>
                  <p className="text-slate-400 text-sm">هنوز طرح‌واره‌ای تعریف نشده</p>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {(schemas as CmsSchema[]).map(s => (
                    <div key={s.slug} className="bg-slate-800/50 border border-slate-700 rounded-2xl p-5 hover:border-slate-500 transition-colors">
                      <div className="flex items-start justify-between mb-3">
                        <h3 className="font-semibold text-white">{s.name}</h3>
                        <Badge color="blue">{s.slug}</Badge>
                      </div>
                      {s.description && <p className="text-sm text-slate-400 mb-3">{s.description}</p>}
                      {s.fields && s.fields.length > 0 && (
                        <div className="space-y-1.5 border-t border-slate-700 pt-3 mt-3">
                          {s.fields.map(f => (
                            <div key={f.name} className="flex items-center justify-between text-xs">
                              <span className="text-slate-300 font-mono">{f.name}</span>
                              <div className="flex items-center gap-1.5">
                                <Badge color="gray">{f.type}</Badge>
                                {f.required && <Badge color="yellow">الزامی</Badge>}
                              </div>
                            </div>
                          ))}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )
            )}

            {/* ── Content OS ── */}
            {activeTab === 'content-os' && (
              <div>
                <div className="flex items-start gap-4 mb-6">
                  <div className="flex-1">
                    <h2 className="text-base font-semibold text-white mb-1">Content OS — تولید هوشمند محتوا</h2>
                    <p className="text-sm text-slate-400">کپی فارسی مستندمحور از پایگاه دانش X Studio. هر ادعا با منبع.</p>
                  </div>
                  <Badge color="green">Phase 21</Badge>
                </div>
                <ContentOS onSaveToCms={createRecord} />
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}
