/** X Studio AI — Intelligent Query Router (Phase 2) */
import { normalizeText } from '../rag/textSearch';
export type QueryRoute = 'X_STUDIO_KNOWLEDGE' | 'GENERAL_KNOWLEDGE' | 'WEB_REQUIRED' | 'HYBRID' | 'NO_SEARCH';
export interface RouteDecision { route: QueryRoute; tokens: string[]; matchedFlags: string[]; }

const X_STUDIO_PATTERNS = ['x studio','studio x','ایکس استودیو','استودیو ایکس','اکس استودیو','استودیو اکس','هاب','hub','hubs','service','services','سرویس','خدمات','محصولات','پکیج','package','معماری','architecture','x architecture','enterprise architecture','x creative','x media','x architectury','brand agent','research agent','proposal agent','ceo agent','coo agent','ai agent','ایجنت','agent','master blueprint','enterprise manual','sop','sops','اس او پی','standard operating','brand book','brand guidelines','okr','roadmap','نقشه راه','اکوسیستم','ecosystem','value network','nexus','نکسوس','tier','تعرفه','pricing','پلن','plan','چرخه فازی','چرخه','فرایند','workflow','تیم','team','ساختار سازمانی','org structure','higssfield','هیگزفیلد','ai lab','ai video','media os','prompt','پرامپت','governance','حاکمیت'] as const;
const WEB_TEMPORAL_PATTERNS = ['امروز','الان','امسال','امروزی','this week','this month','this year','latest','recent','current','newest','جدیدترین','آخرین','اخیر','now','today','دیروز','yesterday','خبر','اخبار','news','قیمت','نرخ','exchange rate','ارز','دلار','bitcoin','stock','بازار','market','آخرین نسخه','latest version','recent version','update','به روز','version','ورژن','وضعیت فعلی','current status','now status','2026','2025','2027','2024'] as const;
const NO_SEARCH_PATTERNS = ['سلام','سلامی','hi','hey','های','خوبی','حالت','چطوری','how are you','ممنون','ممنونم','سپاس','thank you','thanks','باشه','ok','okay','بله','yes','no','ادامه بده','continue','go on','توضیح بده','explain','برام توضیح بده','کمک','help'] as const;

const normXStudio = X_STUDIO_PATTERNS.map(normalizeText);
const normWeb = WEB_TEMPORAL_PATTERNS.map(normalizeText);
const normNoSearch = NO_SEARCH_PATTERNS.map(normalizeText);

function tokenize(text: string): string[] { const norm = normalizeText(text); const m = norm.match(/[a-z0-9\u0600-\u06FF]+/g); return m ? m.filter((t: string) => t.length >= 2) : []; }
function tokensMatchAny(tokens: string[], patterns: readonly string[]): boolean { for (const t of tokens) { for (const p of patterns) { if (t === p || t.includes(p) || p.includes(t)) return true; } } return false; }
function fullQueryContains(queries: string[], patterns: readonly string[]): boolean { const text = queries.join(' '); for (const p of patterns) { if (text.includes(p)) return true; } return false; }

export function routeQuery(query: string): RouteDecision {
  const raw = typeof query === 'string' ? query.trim() : '';
  const tokens = tokenize(raw);
  const matchedFlags: string[] = [];
  const normQuery = normalizeText(raw);
  let isNoSearch = false;
  for (const p of normNoSearch) {
    if (normQuery === p || (raw.length <= 6 && normQuery.includes(p))) { isNoSearch = true; break; }
  }
  if (isNoSearch) { matchedFlags.push('NO_SEARCH'); return { route: 'NO_SEARCH', tokens, matchedFlags }; }
  const hasXStudio = tokensMatchAny(tokens, normXStudio) || fullQueryContains(tokens, normXStudio);
  if (hasXStudio) matchedFlags.push('X_STUDIO');
  const hasWeb = tokensMatchAny(tokens, normWeb) || fullQueryContains(tokens, normWeb);
  if (hasWeb) matchedFlags.push('WEB_TEMPORAL');
  if (hasXStudio && hasWeb) {
    // X Studio internal pricing/tariff questions are internal-fact questions:
    // a generic price word alone ('قیمت'/'نرخ') does not imply market data.
    // Real temporal/market triggers (news, years, 'الان', bitcoin, ...) keep HYBRID.
    const webTokens = tokens.filter((t: string) => tokensMatchAny([t], normWeb));
    const pricingOnly = webTokens.length > 0 && webTokens.every((t: string) => (
      t === 'قیمت' || t === 'نرخ' || t.includes('قیمت') || t.includes('نرخ') || 'قیمت'.includes(t) || 'نرخ'.includes(t)
    ));
    if (!pricingOnly) { matchedFlags.push('HYBRID'); return { route: 'HYBRID', tokens, matchedFlags }; }
    matchedFlags.push('INTERNAL_PRICING');
  }
  if (hasXStudio) { matchedFlags.push('X_STUDIO_KNOWLEDGE'); return { route: 'X_STUDIO_KNOWLEDGE', tokens, matchedFlags }; }
  if (hasWeb) { matchedFlags.push('WEB_REQUIRED'); return { route: 'WEB_REQUIRED', tokens, matchedFlags }; }
  matchedFlags.push('GENERAL_KNOWLEDGE');
  return { route: 'GENERAL_KNOWLEDGE', tokens, matchedFlags };
}
export function routeTag(route: QueryRoute): string { return `[XStudio Router] ${route}`; }
export function routeLabel(route: QueryRoute): string {
  return {
    X_STUDIO_KNOWLEDGE: 'X Studio Knowledge (RAG + Qwen3)',
    GENERAL_KNOWLEDGE: 'General Knowledge (Qwen3 only)',
    WEB_REQUIRED: 'Web Search Required (Qwen3 fallback)',
    HYBRID: 'Hybrid (RAG + Web Search + Qwen3)',
    NO_SEARCH: 'No Search (simple response)',
  }[route] ?? route;
}
