'use client';

import { useEffect, useMemo, useState, type ReactNode } from 'react';
import {
  Check,
  CheckCircle2,
  ChevronLeft,
  Circle,
  Clapperboard,
  Clock3,
  Cpu,
  Database,
  Download,
  Factory,
  FileJson,
  FileText,
  Film,
  Image,
  Loader2,
  Music2,
  PackageCheck,
  Play,
  Plus,
  Search,
  Send,
  Server,
  Sparkles,
  XCircle,
} from 'lucide-react';
import {
  DEMO_ASSET_BASE,
  DEMO_CONTENT_ID,
  DEMO_RUN_ID,
  FACTORY_STAGES,
  buildStageViewModel,
  formatDuration,
  parseKeywords,
  type FactoryHealth,
  type FactoryRun,
  type FactoryStageKey,
  type FactoryStageStatus,
  type FactoryStageView,
} from '@/lib/content/contentFactory';
import { MetadataOptions } from '@/components/cms/MetadataOptions';
import {
  METADATA_CONTRACT,
  buildPrefillPayload,
  defaultTags,
  fetchPrefill,
  fetchValidation,
  type MetadataValidation,
  type MetadataValues,
} from '@/lib/content/metadataSchema';
import demoRunJson from '../../../public/demo/content-factory/run.json';
import demoMetadataJson from '../../../public/demo/content-factory/youtube_metadata.json';

const demoRun = demoRunJson as unknown as FactoryRun;
const demoMetadata = demoMetadataJson as {
  title: string;
  description: string;
  tags: string[];
  verse_reference: string;
};

interface DemoScript {
  hook?: string;
  body?: string;
  cta?: string;
  title_suggested?: string;
  tags?: string[];
  verse?: string[];
  verse_reference?: string;
  verse_source_url?: string;
}

function parseDemoScript(): DemoScript {
  try {
    return JSON.parse(demoRun.stages[1]?.output.script ?? '{}') as DemoScript;
  } catch {
    return {};
  }
}

const demoScript = parseDemoScript();

const STAGE_ICONS: Record<FactoryStageKey, ReactNode> = {
  discovery: <Search className="h-5 w-5" />,
  content: <FileText className="h-5 w-5" />,
  audio: <Music2 className="h-5 w-5" />,
  video: <Clapperboard className="h-5 w-5" />,
  assembly: <Film className="h-5 w-5" />,
  publish: <Send className="h-5 w-5" />,
};

const RUN_STATUS_LABELS: Record<FactoryRun['status'], string> = {
  running: 'در حال تولید',
  succeeded: 'تکمیل موفق',
  failed: 'ناموفق',
  partial: 'توقف در یک مرحله',
};

function StatusIcon({ status }: { status: FactoryStageStatus }) {
  if (status === 'succeeded') return <CheckCircle2 className="h-4 w-4 text-emerald-400" />;
  if (status === 'failed') return <XCircle className="h-4 w-4 text-rose-400" />;
  if (status === 'running') return <Loader2 className="h-4 w-4 animate-spin text-cyan-300" />;
  if (status === 'skipped') return <ChevronLeft className="h-4 w-4 text-slate-500" />;
  return <Circle className="h-4 w-4 text-slate-600" />;
}

function Metric({ icon, label, value }: { icon: ReactNode; label: string; value: string }) {
  return (
    <div className="flex items-center gap-3 rounded-2xl border border-white/[0.07] bg-white/[0.025] px-4 py-3">
      <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-cyan-400/10 text-cyan-300">{icon}</span>
      <div className="min-w-0">
        <p className="text-[11px] text-slate-500">{label}</p>
        <p className="mt-0.5 truncate text-sm font-semibold text-slate-100">{value}</p>
      </div>
    </div>
  );
}

function AssetLink({ href, icon, children }: { href: string; icon: ReactNode; children: ReactNode }) {
  return (
    <a
      href={href}
      download
      className="inline-flex items-center justify-center gap-2 rounded-xl border border-white/10 bg-white/[0.04] px-3 py-2.5 text-xs font-medium text-slate-300 transition hover:border-cyan-400/30 hover:bg-cyan-400/[0.07] hover:text-cyan-200"
    >
      {icon}
      {children}
      <Download className="h-3.5 w-3.5 text-slate-500" />
    </a>
  );
}

function StageDetails({ stage, live }: { stage: FactoryStageView; live: boolean }) {
  const output = stage.output ?? {};
  const isDemo = !live;

  return (
    <div className="rounded-2xl border border-white/[0.07] bg-[#0d111b] p-5">
      <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <span className="text-cyan-300">{STAGE_ICONS[stage.key]}</span>
          <div>
            <h4 className="text-sm font-semibold text-white">خروجی مرحلهٔ {stage.nameFa}</h4>
            <p className="mt-1 text-xs text-slate-500">{stage.description}</p>
          </div>
        </div>
        <span className="font-mono text-[11px] text-slate-500" dir="ltr">{formatDuration(stage.duration_ms)}</span>
      </div>

      {stage.error && (
        <div className="mb-4 rounded-xl border border-rose-500/20 bg-rose-500/[0.07] p-3 text-xs leading-6 text-rose-200" dir="ltr">
          {stage.error}
        </div>
      )}

      {stage.key === 'discovery' && (
        <div className="grid gap-3 sm:grid-cols-3">
          <div className="rounded-xl bg-white/[0.03] p-3"><p className="text-[11px] text-slate-500">ایده‌های کشف‌شده</p><p className="mt-1 text-lg font-bold text-white">{String(output.count ?? 0)}</p></div>
          <div className="rounded-xl bg-white/[0.03] p-3"><p className="text-[11px] text-slate-500">منبع داده</p><p className="mt-1 text-sm font-semibold text-amber-300" dir="ltr">{String(output.source ?? '—')}</p></div>
          <div className="rounded-xl bg-white/[0.03] p-3"><p className="text-[11px] text-slate-500">Knowledge Store</p><p className="mt-1 text-sm font-semibold text-emerald-300">ثبت شد</p></div>
          {isDemo && <p className="text-xs leading-6 text-slate-400 sm:col-span-3">در این اجرا Apify بدون توکن و Crawlee بدون نتیجه بود؛ Discovery با <span dir="ltr" className="font-mono text-amber-300">mock-fallback</span> کامل شده و این وضعیت در لاگ پروژه ثبت است.</p>}
        </div>
      )}

      {stage.key === 'content' && isDemo && (
        <div className="grid gap-4 lg:grid-cols-2">
          <div className="space-y-3">
            <div><p className="mb-1 text-[11px] text-slate-500">قلاب و عنوان</p><p className="text-sm font-semibold leading-7 text-white">{demoScript.hook}</p></div>
            <div><p className="mb-1 text-[11px] text-slate-500">متن تولیدشده</p><p className="whitespace-pre-line text-xs leading-7 text-slate-300">{demoScript.body}</p></div>
            <div><p className="mb-1 text-[11px] text-slate-500">CTA</p><p className="text-xs leading-6 text-cyan-200">{demoScript.cta}</p></div>
          </div>
          <div className="rounded-xl border border-violet-400/15 bg-violet-400/[0.05] p-4">
            <p className="mb-3 text-[11px] text-violet-300">مصرع‌های منتخب از corpus</p>
            <div className="space-y-2 text-sm leading-8 text-violet-50">
              {demoScript.verse?.map((line) => <p key={line}>{line}</p>)}
            </div>
            <p className="mt-4 border-t border-violet-400/10 pt-3 text-[11px] text-violet-300">{demoScript.verse_reference}</p>
          </div>
        </div>
      )}

      {stage.key === 'audio' && isDemo && (
        <div className="space-y-4">
          <audio className="h-10 w-full" controls preload="none" src={`${DEMO_ASSET_BASE}/audio.mp3`}>مرورگر شما از پخش صدا پشتیبانی نمی‌کند.</audio>
          <div className="flex flex-wrap gap-4 text-xs text-slate-400"><span>فرمت: MP3</span><span>مدت: ۳۰٫۱ ثانیه</span><span>حجم: ۷۲۴٬۷۸۴ بایت</span></div>
        </div>
      )}

      {stage.key === 'video' && isDemo && (
        <div className="grid gap-3 sm:grid-cols-3">
          <div className="rounded-xl bg-white/[0.03] p-3 text-xs text-slate-400">۳ صحنهٔ بصری</div>
          <div className="rounded-xl bg-white/[0.03] p-3 text-xs text-slate-400">هماهنگ با مدت صوت</div>
          <div className="rounded-xl bg-white/[0.03] p-3 text-xs text-slate-400">خروجی ۱۲۸۰ × ۷۲۰</div>
        </div>
      )}

      {stage.key === 'assembly' && isDemo && (
        <div className="flex flex-wrap items-center gap-3 text-xs text-slate-300">
          <span className="rounded-lg bg-emerald-400/10 px-3 py-2 text-emerald-300">H.264 + AAC</span>
          <span className="rounded-lg bg-white/[0.04] px-3 py-2">۲۴ فریم بر ثانیه</span>
          <span className="rounded-lg bg-white/[0.04] px-3 py-2">۱٬۴۲۱٬۲۲۶ بایت</span>
          <span className="rounded-lg bg-white/[0.04] px-3 py-2">FFmpeg تأیید شد</span>
        </div>
      )}

      {stage.key === 'publish' && isDemo && (
        <div className="rounded-xl border border-emerald-400/15 bg-emerald-400/[0.05] p-4">
          <div className="flex items-center gap-2 text-sm font-semibold text-emerald-300"><PackageCheck className="h-5 w-5" />بستهٔ انتشار آماده است؛ آپلود نشده است.</div>
          <p className="mt-2 text-xs leading-6 text-slate-400">فایل ویدیو، کاور، توضیحات و متادیتای یوتیوب ساخته شده‌اند. به‌دلیل نبود credential یوتیوب، هیچ انتشار عمومی‌ای انجام نشده است.</p>
        </div>
      )}

      {(live || !['discovery', 'content', 'audio', 'video', 'assembly', 'publish'].includes(stage.key)) && (
        <pre className="max-h-72 overflow-auto rounded-xl bg-black/30 p-4 text-[11px] leading-5 text-slate-400" dir="ltr">{JSON.stringify(output, null, 2)}</pre>
      )}

      {stage.record_id && (
        <p className="mt-4 truncate font-mono text-[10px] text-slate-600" dir="ltr">record_id: {stage.record_id}</p>
      )}
    </div>
  );
}

export function ContentFactory() {
  const [health, setHealth] = useState<FactoryHealth | null>(null);
  const [healthChecked, setHealthChecked] = useState(false);
  const [showRunForm, setShowRunForm] = useState(false);
  const [keywords, setKeywords] = useState('مولانا دیوان شمس غزل');
  const [style, setStyle] = useState('شعر و غزل');
  const [source, setSource] = useState<'auto' | 'apify' | 'crawlee' | 'mock'>('auto');
  const [starting, setStarting] = useState(false);
  const [runError, setRunError] = useState<string | null>(null);
  const [liveRun, setLiveRun] = useState<FactoryRun | null>(null);
  const [viewMode, setViewMode] = useState<'demo' | 'live'>('demo');
  const [selectedStage, setSelectedStage] = useState<FactoryStageKey>('content');
  // MTE v1 — metadata & tags options (schema-driven, prefilled, fillable).
  const [metadataValues, setMetadataValues] = useState<MetadataValues>(() => {
    const initial: MetadataValues = {};
    for (const field of METADATA_CONTRACT.fields) initial[field.key] = field.default;
    return initial;
  });
  const [metadataOverrides, setMetadataOverrides] = useState<MetadataValues>({});
  const [metadataTags, setMetadataTags] = useState<string[]>(() => defaultTags());
  const [metadataValidation, setMetadataValidation] = useState<MetadataValidation | null>(null);
  const [metadataBusy, setMetadataBusy] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    fetch('/api/v1/video-factory/health', { signal: controller.signal })
      .then(async (response) => {
        if (!response.ok) throw new Error(`health ${response.status}`);
        setHealth(await response.json() as FactoryHealth);
      })
      .catch(() => setHealth(null))
      .finally(() => setHealthChecked(true));
    return () => controller.abort();
  }, []);

  useEffect(() => {
    if (!liveRun || liveRun.status !== 'running') return;
    const timer = window.setTimeout(() => {
      fetch(`/api/v1/video-factory/runs/${encodeURIComponent(liveRun.id)}`)
        .then(async (response) => {
          if (!response.ok) throw new Error(`run ${response.status}`);
          setLiveRun(await response.json() as FactoryRun);
        })
        .catch((error: Error) => setRunError(`خواندن پیشرفت اجرا ناموفق بود: ${error.message}`));
    }, 2000);
    return () => window.clearTimeout(timer);
  }, [liveRun]);

  const activeRun = viewMode === 'live' ? liveRun : demoRun;
  const stages = useMemo(() => buildStageViewModel(activeRun), [activeRun]);
  const currentStage = stages.find((stage) => stage.key === selectedStage) ?? stages[0];
  const completed = stages.filter((stage) => stage.status === 'succeeded').length;
  const isLive = viewMode === 'live';

  function updateMetadataValues(next: MetadataValues) {
    setMetadataValues(next);
    setMetadataOverrides((current) => {
      const updated = { ...current };
      for (const field of METADATA_CONTRACT.fields) {
        if (field.editable && !field.locked) updated[field.key] = next[field.key];
      }
      return updated;
    });
  }

  async function applyMetadataPrefill() {
    setMetadataBusy(true);
    try {
      const profile = await fetchPrefill(
        buildPrefillPayload({
          keywords: parseKeywords(keywords),
          style,
          overrides: metadataOverrides,
          tags: metadataTags,
        }),
      );
      if (profile) {
        setMetadataValues(profile.values);
        setMetadataTags(profile.tags);
        setMetadataValidation(profile.validation);
      }
    } finally {
      setMetadataBusy(false);
    }
  }

  async function validateMetadataProfile() {
    setMetadataBusy(true);
    try {
      const report = await fetchValidation(metadataValues, metadataTags);
      if (report) setMetadataValidation(report);
    } finally {
      setMetadataBusy(false);
    }
  }

  async function startRun() {
    setStarting(true);
    setRunError(null);
    try {
      const response = await fetch('/api/v1/video-factory/runs', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          keywords: parseKeywords(keywords),
          style: style.trim() || 'شعر و غزل',
          source,
          max_results: 3,
          async_run: true,
          metadata: metadataOverrides,
          tags: metadataTags,
        }),
      });
      if (!response.ok) {
        const detail = await response.text();
        throw new Error(`HTTP ${response.status}: ${detail.slice(0, 240)}`);
      }
      const run = await response.json() as FactoryRun;
      setLiveRun(run);
      setViewMode('live');
      setSelectedStage('discovery');
      setShowRunForm(false);
    } catch (error) {
      setRunError(`اجرای واقعی انجام نشد. ${error instanceof Error ? error.message : 'خطای ناشناخته'}`);
    } finally {
      setStarting(false);
    }
  }

  return (
    <div className="space-y-6 text-slate-100" dir="rtl">
      <section className="relative overflow-hidden rounded-[28px] border border-white/[0.08] bg-[#0d111b] p-6 shadow-2xl shadow-black/20 sm:p-8">
        <div className="pointer-events-none absolute -left-24 -top-32 h-80 w-80 rounded-full bg-violet-500/10 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-40 right-1/3 h-80 w-80 rounded-full bg-cyan-400/[0.07] blur-3xl" />
        <div className="relative flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div className="max-w-3xl">
            <div className="mb-4 flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-2 rounded-full border border-cyan-400/20 bg-cyan-400/[0.07] px-3 py-1 text-[11px] font-medium text-cyan-200"><Factory className="h-3.5 w-3.5" />افزونهٔ X Media / CMS</span>
              <span className="inline-flex items-center gap-2 rounded-full border border-white/10 bg-white/[0.03] px-3 py-1 text-[11px] text-slate-400"><Sparkles className="h-3.5 w-3.5 text-violet-300" />۶ مرحله، یک خروجی آماده</span>
            </div>
            <h1 className="text-2xl font-black tracking-tight text-white sm:text-3xl">کارخانه محتوای یوتیوب</h1>
            <p className="mt-3 max-w-2xl text-sm leading-7 text-slate-400">از کشف ایده و اسکریپت تا صدا، تصویر، مونتاژ و بستهٔ انتشار؛ با لاگ قابل ردیابی برای هر مرحله و خروجی واقعی قابل دانلود.</p>
          </div>
          <div className="flex flex-wrap items-center gap-3">
            <span className={`inline-flex items-center gap-2 rounded-xl border px-3 py-2 text-xs ${health ? 'border-emerald-400/20 bg-emerald-400/[0.06] text-emerald-300' : 'border-amber-400/20 bg-amber-400/[0.06] text-amber-300'}`}>
              <Server className="h-4 w-4" />
              {!healthChecked ? 'در حال بررسی موتور…' : health ? 'موتور X OS متصل است' : 'حالت پیش‌نمایش؛ X OS آفلاین'}
            </span>
            <button type="button" onClick={() => setShowRunForm((value) => !value)} className="inline-flex items-center gap-2 rounded-xl bg-cyan-300 px-4 py-2.5 text-sm font-bold text-[#071017] transition hover:bg-cyan-200">
              <Plus className="h-4 w-4" />پروژهٔ جدید
            </button>
          </div>
        </div>
      </section>

      {showRunForm && (
        <section className="rounded-2xl border border-cyan-400/20 bg-[#0d111b] p-5">
          <div className="mb-5 flex items-start justify-between gap-4">
            <div><h2 className="font-semibold text-white">اجرای واقعی کارخانه</h2><p className="mt-1 text-xs leading-6 text-slate-500">این دکمه pipeline واقعی را روی X OS اجرا می‌کند؛ دمو دست‌نخورده باقی می‌ماند.</p></div>
            <button type="button" onClick={() => setShowRunForm(false)} className="text-xs text-slate-500 hover:text-white">بستن</button>
          </div>
          <div className="grid gap-4 md:grid-cols-3">
            <label className="text-xs text-slate-400">کلیدواژه‌ها<input value={keywords} onChange={(event) => setKeywords(event.target.value)} className="mt-2 w-full rounded-xl border border-white/10 bg-black/25 px-3 py-2.5 text-sm text-white outline-none focus:border-cyan-400/50" /></label>
            <label className="text-xs text-slate-400">سبک محتوا<input value={style} onChange={(event) => setStyle(event.target.value)} className="mt-2 w-full rounded-xl border border-white/10 bg-black/25 px-3 py-2.5 text-sm text-white outline-none focus:border-cyan-400/50" /></label>
            <label className="text-xs text-slate-400">منبع Discovery<select value={source} onChange={(event) => setSource(event.target.value as typeof source)} className="mt-2 w-full rounded-xl border border-white/10 bg-[#111725] px-3 py-2.5 text-sm text-white outline-none focus:border-cyan-400/50"><option value="auto">Auto</option><option value="apify">Apify</option><option value="crawlee">Crawlee</option><option value="mock">Mock</option></select></label>
          </div>
          <div className="mt-5 rounded-2xl border border-white/[0.07] bg-white/[0.02] p-4">
            <MetadataOptions
              values={metadataValues}
              tags={metadataTags}
              validation={metadataValidation}
              busy={metadataBusy}
              onChangeValues={updateMetadataValues}
              onChangeTags={setMetadataTags}
              onPrefill={applyMetadataPrefill}
              onValidate={validateMetadataProfile}
            />
          </div>
          {runError && <p className="mt-4 rounded-xl border border-rose-500/20 bg-rose-500/[0.06] p-3 text-xs leading-6 text-rose-200" dir="auto">{runError}</p>}
          <div className="mt-5 flex flex-wrap items-center gap-3">
            <button type="button" disabled={starting} onClick={startRun} className="inline-flex items-center gap-2 rounded-xl bg-violet-500 px-5 py-2.5 text-sm font-bold text-white transition hover:bg-violet-400 disabled:opacity-50">
              {starting ? <Loader2 className="h-4 w-4 animate-spin" /> : <Play className="h-4 w-4" />}{starting ? 'در حال ثبت اجرا…' : 'شروع تولید واقعی'}
            </button>
            <span className="text-[11px] text-slate-500">انتشار در یوتیوب بدون credential انجام نمی‌شود.</span>
          </div>
        </section>
      )}

      {isLive && (
        <section className="rounded-2xl border border-violet-400/20 bg-violet-400/[0.05] p-5">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div><p className="text-xs text-violet-300">اجرای واقعی انتخاب‌شده</p><p className="mt-1 font-mono text-sm text-white" dir="ltr">{liveRun?.id}</p></div>
            <div className="flex items-center gap-3"><span className="text-sm font-semibold text-violet-200">{liveRun ? RUN_STATUS_LABELS[liveRun.status] : '—'}</span><button type="button" onClick={() => { setViewMode('demo'); setSelectedStage('content'); }} className="rounded-lg border border-violet-300/20 px-3 py-1.5 text-xs text-violet-200">بازگشت به دمو</button></div>
          </div>
          {liveRun?.error && <p className="mt-3 text-xs leading-6 text-rose-200" dir="auto">{liveRun.error}</p>}
        </section>
      )}

      <section className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
        <Metric icon={<Check className="h-4 w-4" />} label="مراحل موفق" value={`${completed} از ۶`} />
        <Metric icon={<Clock3 className="h-4 w-4" />} label={isLive ? 'زمان اجرای واقعی' : 'زمان اجرای نمونه'} value={formatDuration(activeRun?.duration_ms)} />
        <Metric icon={<Film className="h-4 w-4" />} label="مشخصات ویدیوی دمو" value="۳۰٫۱ ثانیه · 720p" />
        <Metric icon={<Database className="h-4 w-4" />} label="وضعیت بسته" value={isLive ? RUN_STATUS_LABELS[activeRun?.status ?? 'running'] : 'آمادهٔ انتشار'} />
      </section>

      {!isLive && (
        <section className="grid gap-5 xl:grid-cols-[minmax(0,1.5fr)_minmax(300px,0.8fr)]">
          <div className="overflow-hidden rounded-2xl border border-white/[0.08] bg-[#0d111b]">
            <div className="flex items-center justify-between border-b border-white/[0.06] px-5 py-4">
              <div><p className="text-[11px] text-cyan-300">خروجی نهایی پروژهٔ نمونه</p><h2 className="mt-1 text-sm font-semibold text-white">پیش‌نمایش ویدیو</h2></div>
              <span className="rounded-full bg-emerald-400/10 px-3 py-1 text-[11px] text-emerald-300">۶/۶ موفق</span>
            </div>
            <video className="aspect-video w-full bg-black" controls preload="metadata" poster={`${DEMO_ASSET_BASE}/thumbnail.jpg`} src={`${DEMO_ASSET_BASE}/final.mp4`}>مرورگر شما از پخش ویدیو پشتیبانی نمی‌کند.</video>
          </div>

          <article className="rounded-2xl border border-white/[0.08] bg-[#0d111b] p-5">
            <div className="flex items-center gap-2 text-[11px] text-violet-300"><Play className="h-4 w-4" />بستهٔ آمادهٔ یوتیوب · آپلود نشده</div>
            <h2 className="mt-3 text-lg font-bold leading-8 text-white">{demoMetadata.title}</h2>
            <p className="mt-2 text-xs leading-6 text-slate-400">{demoMetadata.verse_reference}</p>
            <div className="mt-4 rounded-xl border border-white/[0.06] bg-black/20 p-3">
              <p className="mb-2 text-[10px] text-slate-500">شناسهٔ محتوا</p>
              <code className="block truncate text-[11px] text-cyan-200" dir="ltr">{DEMO_CONTENT_ID}</code>
              <p className="mb-1 mt-3 text-[10px] text-slate-500">شناسهٔ اجرا</p>
              <code className="block truncate text-[10px] text-slate-400" dir="ltr">{DEMO_RUN_ID}</code>
            </div>
            <div className="mt-4 flex flex-wrap gap-1.5">
              {demoMetadata.tags.slice(0, 5).map((tag) => <span key={tag} className="rounded-md bg-white/[0.04] px-2 py-1 text-[10px] text-slate-400">#{tag}</span>)}
            </div>
            <div className="mt-5 grid grid-cols-2 gap-2">
              <AssetLink href={`${DEMO_ASSET_BASE}/final.mp4`} icon={<Film className="h-4 w-4" />}>ویدیو</AssetLink>
              <AssetLink href={`${DEMO_ASSET_BASE}/audio.mp3`} icon={<Music2 className="h-4 w-4" />}>صوت</AssetLink>
              <AssetLink href={`${DEMO_ASSET_BASE}/youtube_metadata.json`} icon={<FileJson className="h-4 w-4" />}>متادیتا</AssetLink>
              <AssetLink href={`${DEMO_ASSET_BASE}/run.json`} icon={<Cpu className="h-4 w-4" />}>لاگ اجرا</AssetLink>
              <AssetLink href={`${DEMO_ASSET_BASE}/description.txt`} icon={<FileText className="h-4 w-4" />}>توضیحات</AssetLink>
              <AssetLink href={`${DEMO_ASSET_BASE}/thumbnail.jpg`} icon={<Image className="h-4 w-4" />}>کاور</AssetLink>
            </div>
          </article>
        </section>
      )}

      <section className="rounded-2xl border border-white/[0.08] bg-[#0d111b] p-5">
        <div className="mb-5 flex flex-wrap items-end justify-between gap-3">
          <div><p className="text-[11px] text-cyan-300">PIPELINE</p><h2 className="mt-1 text-base font-bold text-white">مسیر تولید و ردیابی مرحله‌ها</h2></div>
          <p className="text-xs text-slate-500">برای دیدن خروجی، هر مرحله را انتخاب کنید.</p>
        </div>
        <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-3 2xl:grid-cols-6">
          {stages.map((stage, index) => {
            const selected = selectedStage === stage.key;
            return (
              <button
                type="button"
                key={stage.key}
                data-stage-key={stage.key}
                aria-pressed={selected}
                onClick={() => setSelectedStage(stage.key)}
                className={`relative rounded-2xl border p-4 text-right transition ${selected ? 'border-cyan-400/35 bg-cyan-400/[0.07]' : 'border-white/[0.07] bg-white/[0.02] hover:border-white/15 hover:bg-white/[0.04]'}`}
              >
                <div className="flex items-center justify-between"><span className={selected ? 'text-cyan-300' : 'text-slate-500'}>{STAGE_ICONS[stage.key]}</span><StatusIcon status={stage.status} /></div>
                <p className="mt-4 text-xs font-semibold text-white"><span className="ml-1 text-slate-600">{index + 1}.</span>{stage.nameFa}</p>
                <p className="mt-1 font-mono text-[10px] text-slate-500" dir="ltr">{stage.nameEn}</p>
                <p className="mt-3 text-[10px] text-slate-500">{formatDuration(stage.duration_ms)}</p>
              </button>
            );
          })}
        </div>
      </section>

      <section className="rounded-2xl border border-white/[0.08] bg-[#0d111b] p-5">
        <div className="mb-5 flex flex-wrap items-end justify-between gap-3">
          <div>
            <p className="text-[11px] text-violet-300">METADATA WORKFLOW</p>
            <h2 className="mt-1 text-base font-bold text-white">ورک‌فلو پیشنهادی بسط متادیتا و تگ</h2>
          </div>
          <p className="text-xs text-slate-500">هفت گام بر پایهٔ سه جریان COS.md: کار، دانش و اطلاعات.</p>
        </div>
        <ol className="grid gap-2 sm:grid-cols-2 lg:grid-cols-4">
          {METADATA_CONTRACT.workflow.map((step) => (
            <li key={step.key} className="rounded-2xl border border-white/[0.07] bg-white/[0.02] p-4">
              <div className="flex items-center justify-between">
                <span className="font-mono text-[10px] text-slate-600">{String(step.order).padStart(2, '0')}</span>
                <span className="rounded-md border border-white/10 bg-white/[0.03] px-2 py-0.5 text-[10px] text-slate-400">{step.engine}</span>
              </div>
              <p className="mt-3 text-xs font-semibold text-white">{step.nameFa}</p>
              <p className="mt-1 text-[10px] leading-5 text-slate-500">{step.descriptionFa}</p>
            </li>
          ))}
        </ol>
      </section>

      <StageDetails stage={currentStage} live={isLive} />
    </div>
  );
}
