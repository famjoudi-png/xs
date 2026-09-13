/**
 * X Studio AI — Deterministic Tool Selector (Phase 9)
 *
 * Pure keyword/regex matching (fa + en) — NO LLM, fully deterministic.
 * Returns at most ONE tool call per query with its extracted input.
 */
import { normalizeText } from '../rag/textSearch';

export interface ToolCall {
  toolId: string;
  input: unknown;
  reason: string;
}

const CALC_HINTS = [
  'محاسبه', 'حساب کن', 'حساب كن', 'چند می شود', 'چند میشود', 'چقدر می شود',
  'چقدر میشود', 'درصد', 'جمع کن', 'تفریق', 'ضرب', 'تقسیم',
  'calculate', 'compute', 'how much is', 'percent',
];

const PERCENT_OF_RE =
  /(\d+(?:\.\d+)?)\s*(?:%|٪|درصد)\s*(?:of|از)\s*(\d+(?:\.\d+)?)\s*(میلیارد|میلیون|هزار)?/i;
const MATH_EXPR_RE = /[0-9)]\s*[+\-*/×÷]\s*[(0-9]/;
const POSTFIX_PCT_RE = /\d\s*[%٪]/;

/** Deterministic selection: calculator first, web_search not auto-selected here. */
export function selectToolCalls(query: string): ToolCall[] {
  const q = typeof query === 'string' ? query.trim() : '';
  if (!q || q.length > 300) return [];
  const norm = normalizeText(q);

  const hasHint = CALC_HINTS.some((h) => norm.includes(normalizeText(h)));
  const hasPercentOf = PERCENT_OF_RE.test(norm);
  const hasMathExpr = MATH_EXPR_RE.test(norm);
  const hasPostfixPct = POSTFIX_PCT_RE.test(norm);

  if (hasPercentOf || (hasHint && (hasMathExpr || hasPercentOf)) || (!hasHint && (hasMathExpr || hasPostfixPct))) {
    const reason = hasPercentOf
      ? 'percent-of pattern'
      : hasMathExpr ? 'arithmetic expression' : hasHint ? 'calculation keyword' : 'percent expression';
    return [{ toolId: 'calculator', input: q, reason }];
  }
  return [];
}
