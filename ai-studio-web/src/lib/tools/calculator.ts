/**
 * X Studio AI — Safe Calculator Tool (Phase 9)
 *
 * Deterministic arithmetic WITHOUT eval / new Function / any code execution.
 * Pure recursive-descent parser over a strict whitelist of characters.
 *
 * Supported (from the Phase 9 audit checklist):
 *   - "2+2" → 4
 *   - "25% of 84" / "۲۵٪ از ۸۴ میلیون تومان" → percent-of with fa units
 *   - "(12*5)/3" → 20, parentheses, × ÷ − aliases
 *   - "84 * 25%" → postfix percent (n% → n/100)
 *   - Division by zero → structured error (never crash)
 *   - Malformed decimals / letters / code-like input → structured error
 */
import { Tool, ToolContext, ToolError, ToolOutput } from './types';

const MAX_INPUT_LENGTH = 200;

/** fa/ar digits → ascii, ZWNJ → space (mirrors rag/textSearch.normalizeText). */
function normaliseDigits(raw: string): string {
  return raw
    .replace(/\u200C/g, ' ')
    .replace(/[\u06F0-\u06F9]/g, (d) => String(d.charCodeAt(0) - 0x06f0))
    .replace(/[\u0660-\u0669]/g, (d) => String(d.charCodeAt(0) - 0x0660));
}

const UNIT_MULTIPLIERS: Record<string, number> = {
  'میلیارد': 1e9,
  'میلیون': 1e6,
  'هزار': 1e3,
};

/** Percent-of shortcut: "N% of M" | "N% از M" | "N درصد از M" (+ optional unit). */
const PERCENT_OF_RE =
  /(\d+(?:\.\d+)?)\s*(?:%|٪|درصد)\s*(?:of|از)\s*(\d+(?:\.\d+)?)\s*(میلیارد|میلیون|هزار)?/i;

function round(v: number): number {
  if (!Number.isFinite(v)) return v;
  return Number(v.toFixed(10));
}

function formatNumber(v: number): string {
  if (!Number.isFinite(v)) return String(v);
  const r = round(v);
  return Number.isInteger(r) ? r.toLocaleString('en-US') : String(r);
}

interface Token {
  kind: 'num' | 'op' | 'lparen' | 'rparen';
  text: string;
}

/** Tokenise — letters and unknown symbols are REJECTED (no identifiers ever). */
function tokenize(expr: string): Token[] {
  const tokens: Token[] = [];
  let i = 0;
  while (i < expr.length) {
    const ch = expr[i];
    if (/\s/.test(ch)) { i += 1; continue; }
    if (/[0-9]/.test(ch)) {
      let j = i + 1;
      while (j < expr.length && /[0-9.]/.test(expr[j])) j += 1;
      const numText = expr.slice(i, j);
      if ((numText.match(/\./g) || []).length > 1) {
        throw new ToolError('INVALID_INPUT', `Malformed decimal: "${numText}"`);
      }
      tokens.push({ kind: 'num', text: numText });
      i = j;
      continue;
    }
    if ('+-*/'.includes(ch)) { tokens.push({ kind: 'op', text: ch }); i += 1; continue; }
    if (ch === '×' || ch === 'x' || ch === 'X') { tokens.push({ kind: 'op', text: '*' }); i += 1; continue; }
    if (ch === '÷') { tokens.push({ kind: 'op', text: '/' }); i += 1; continue; }
    if (ch === '−' || ch === '–') { tokens.push({ kind: 'op', text: '-' }); i += 1; continue; }
    if (ch === '(') { tokens.push({ kind: 'lparen', text: ch }); i += 1; continue; }
    if (ch === ')') { tokens.push({ kind: 'rparen', text: ch }); i += 1; continue; }
    if (ch === '%' || ch === '٪') {
      // Postfix percent: NUM% → (NUM / 100). The 'of/از' shortcut is handled earlier.
      const last = tokens[tokens.length - 1];
      if (!last || last.kind !== 'num') {
        throw new ToolError('INVALID_INPUT', '"%" must directly follow a number.');
      }
      tokens.push({ kind: 'op', text: '/' });
      tokens.push({ kind: 'num', text: '100' });
      i += 1;
      continue;
    }
    throw new ToolError('INVALID_INPUT', `Unexpected character: "${ch}"`);
  }
  if (tokens.length === 0) throw new ToolError('INVALID_INPUT', 'Empty expression.');
  return tokens;
}

/** Recursive-descent evaluator (expr → term → factor). No eval, no Function. */
class Parser {
  private pos = 0;
  constructor(private readonly tokens: Token[]) {}

  private peek(): Token | undefined { return this.tokens[this.pos]; }
  private next(): Token { const t = this.tokens[this.pos]; this.pos += 1; return t; }

  parse(): number {
    const v = this.expr();
    if (this.pos !== this.tokens.length) {
      throw new ToolError('INVALID_INPUT', 'Unexpected trailing tokens in expression.');
    }
    return round(v);
  }

  private expr(): number {
    let v = this.term();
    for (;;) {
      const t = this.peek();
      if (t && t.kind === 'op' && (t.text === '+' || t.text === '-')) {
        this.next();
        const rhs = this.term();
        v = t.text === '+' ? v + rhs : v - rhs;
      } else return v;
    }
  }

  private term(): number {
    let v = this.factor();
    for (;;) {
      const t = this.peek();
      if (t && t.kind === 'op' && (t.text === '*' || t.text === '/')) {
        this.next();
        const rhs = this.factor();
        if (t.text === '/') {
          if (rhs === 0) throw new ToolError('INVALID_INPUT', 'Division by zero.');
          v = v / rhs;
        } else v = v * rhs;
      } else return v;
    }
  }

  private factor(): number {
    const t = this.peek();
    if (!t) throw new ToolError('INVALID_INPUT', 'Unexpected end of expression.');
    if (t.kind === 'op' && (t.text === '+' || t.text === '-')) {
      this.next();
      const v = this.factor();
      return t.text === '-' ? -v : v;
    }
    if (t.kind === 'lparen') {
      this.next();
      const v = this.expr();
      const close = this.peek();
      if (!close || close.kind !== 'rparen') {
        throw new ToolError('INVALID_INPUT', 'Missing closing parenthesis.');
      }
      this.next();
      return v;
    }
    if (t.kind === 'num') {
      this.next();
      const n = Number(t.text);
      if (!Number.isFinite(n)) throw new ToolError('INVALID_INPUT', `Invalid number: "${t.text}"`);
      return n;
    }
    throw new ToolError('INVALID_INPUT', `Unexpected token: "${t.text}"`);
  }
}

/** Extract the longest arithmetic-looking substring from free text. */
function extractExpression(text: string): string | null {
  const candidates = text.match(/[0-9+\-*/×÷()%\s.]+/g) || [];
  const withOp = candidates.filter((c) => /[0-9]/.test(c) && /[+\-*/×÷%]/.test(c));
  if (withOp.length === 0) return null;
  withOp.sort((a, b) => b.length - a.length);
  return withOp[0].trim();
}

export interface CalculatorValue {
  expression: string;
  result: number;
  formatted: string;
  unit?: string;
}

export const calculatorTool: Tool<string, ToolOutput> = {
  id: 'calculator',
  nameEn: 'Calculator',
  nameFa: 'ماشین‌حساب امن',
  description: 'Deterministic arithmetic evaluation (percent, parentheses, fa/en) — no code execution.',
  permission: 'READ_ONLY',
  timeoutMs: 2_000,

  async execute(input: string, _ctx: ToolContext): Promise<ToolOutput> {
    const raw = typeof input === 'string' ? input : '';
    if (!raw.trim()) throw new ToolError('INVALID_INPUT', 'Empty calculator input.');
    if (raw.length > MAX_INPUT_LENGTH) {
      throw new ToolError('INVALID_INPUT', `Input too long (max ${MAX_INPUT_LENGTH} chars).`);
    }
    const norm = normaliseDigits(raw).replace(/(\d),(\d)/g, '$1$2');

    // 1) Percent-of shortcut with optional unit: "25% of 84" / "۲۵٪ از ۸۴ میلیون تومان"
    const pct = PERCENT_OF_RE.exec(norm);
    if (pct) {
      const percent = Number(pct[1]);
      const base = Number(pct[2]);
      const unit = pct[3];
      const multiplier = unit ? UNIT_MULTIPLIERS[unit] ?? 1 : 1;
      if (!Number.isFinite(percent) || !Number.isFinite(base)) {
        throw new ToolError('INVALID_INPUT', 'Invalid percent-of expression.');
      }
      const result = round((base * multiplier * percent) / 100);
      const value: CalculatorValue = {
        expression: pct[0].trim(),
        result,
        formatted: `${formatNumber(result)}${unit ? ` ${unit}` : ''}`,
        unit,
      };
      return { value, display: `${pct[0].trim()} = ${value.formatted}` };
    }

    // 2) Plain arithmetic extracted from free text: "(12*5)/3", "84 * 25%", "2+2"
    const expr = extractExpression(norm);
    if (!expr) throw new ToolError('INVALID_INPUT', 'No arithmetic expression found in input.');
    const tokens = tokenize(expr);
    const result = new Parser(tokens).parse();
    const value: CalculatorValue = {
      expression: expr,
      result,
      formatted: formatNumber(result),
    };
    return { value, display: `${expr.replace(/\s+/g, ' ').trim()} = ${value.formatted}` };
  },
};

