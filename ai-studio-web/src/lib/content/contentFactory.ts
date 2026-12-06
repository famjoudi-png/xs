export const DEMO_CONTENT_ID = '670ec0dc313b46aaa8841e86a07bfeb0';
export const DEMO_RUN_ID = 'run_20261204_162259_ac2c48';
export const DEMO_ASSET_BASE = '/demo/content-factory';

export type FactoryStageKey =
  | 'discovery'
  | 'content'
  | 'audio'
  | 'video'
  | 'assembly'
  | 'publish';

export type FactoryStageStatus =
  | 'pending'
  | 'running'
  | 'succeeded'
  | 'failed'
  | 'skipped';

export interface FactoryStageResult {
  key: FactoryStageKey;
  status: FactoryStageStatus;
  duration_ms: number;
  output: Record<string, any>;
  error?: string | null;
  record_id?: string | null;
}

export interface FactoryRun {
  id: string;
  status: 'running' | 'succeeded' | 'failed' | 'partial';
  keywords: string[];
  style: string;
  source: string;
  stages: FactoryStageResult[];
  started_at: string;
  finished_at?: string | null;
  duration_ms?: number | null;
  error?: string | null;
}

export interface FactoryHealth {
  status: 'ready' | 'degraded';
  apify_token: boolean;
  crawlee: boolean;
  playwright: boolean;
  ollama: boolean;
  ffmpeg: boolean;
  youtube_api: boolean;
  details?: Record<string, any>;
}

export const FACTORY_STAGES: Array<{
  key: FactoryStageKey;
  nameFa: string;
  nameEn: string;
  description: string;
}> = [
  { key: 'discovery', nameFa: 'کشف ایده', nameEn: 'Discovery', description: 'یافتن موضوع و ثبت ایده در Knowledge Store' },
  { key: 'content', nameFa: 'تولید اسکریپت', nameEn: 'Content', description: 'ساخت قلاب، متن، CTA و برچسب‌ها' },
  { key: 'audio', nameFa: 'تولید صدا', nameEn: 'Audio', description: 'ساخت موسیقی متناسب با لحن محتوا' },
  { key: 'video', nameFa: 'تولید بصری', nameEn: 'Video', description: 'طراحی صحنه‌ها و ساخت ویدیوی پایه' },
  { key: 'assembly', nameFa: 'مونتاژ نهایی', nameEn: 'Assembly', description: 'ترکیب تصویر، صدا و خروجی H.264' },
  { key: 'publish', nameFa: 'بستهٔ انتشار', nameEn: 'Publish', description: 'متادیتا، توضیحات و کاور یوتیوب' },
];

export type FactoryStageView = (typeof FACTORY_STAGES)[number] & {
  status: FactoryStageStatus;
  duration_ms: number | null;
  output: Record<string, any>;
  error: string | null;
  record_id: string | null;
};

/** Merge an API run into the stable six-step manifest used by the UI. */
export function buildStageViewModel(run: FactoryRun | null): FactoryStageView[] {
  return FACTORY_STAGES.map((manifest) => {
    const result = run?.stages.find((stage) => stage.key === manifest.key);
    return {
      ...manifest,
      status: result?.status ?? 'pending',
      duration_ms: result?.duration_ms ?? null,
      output: result?.output ?? {},
      error: result?.error ?? null,
      record_id: result?.record_id ?? null,
    };
  });
}

export function parseKeywords(value: string): string[] {
  const keywords = value
    .split(/[,،]+/)
    .map((keyword) => keyword.trim())
    .filter(Boolean);
  return keywords.length > 0 ? keywords : ['مولانا غزل'];
}

const PERSIAN_DIGITS = '۰۱۲۳۴۵۶۷۸۹';
function toPersianDigits(value: string): string {
  return value
    .replace(/\d/g, (digit) => PERSIAN_DIGITS[Number(digit)])
    .replace('.', '٫');
}

export function formatDuration(durationMs: number | null | undefined): string {
  if (durationMs === null || durationMs === undefined) return '—';
  const totalSeconds = durationMs / 1000;
  if (totalSeconds < 60) {
    return `${toPersianDigits(totalSeconds.toFixed(1))} ثانیه`;
  }
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = Math.round(totalSeconds % 60);
  return `${toPersianDigits(String(minutes))} دقیقه و ${toPersianDigits(String(seconds))} ثانیه`;
}
