/**
 * X Studio AI — DuckDuckGo Lite Web Search Provider
 *
 * Free, no-API-key web search backed by the **DuckDuckGo Lite HTML endpoint**:
 * `https://lite.duckduckgo.com/lite/?q=...`
 *
 *   - No authentication, no paid cloud service, no API key
 *   - Different network path / different vendor from Bing, so it acts as the
 *     failover partner when Bing answers with a CAPTCHA page or an empty feed
 *     (which is exactly what happens in this environment for some queries).
 *   - Results are parsed with a tiny regex scan (no new dependency) and every
 *     URL is sanitised before it reaches the model layer.
 *
 * Any failure (network down, HTTP status, anti-bot page, malformed HTML) is
 * caught and returned as `{ available: false, degraded: true, … }` — never throw.
 * See PROJECT_DEVELOPMENT_REPORT.md §5 (R1-1) and §8-3 (failover chain).
 */

import type { WebSearchProvider, WebSearchResponse } from './webSearch';
import { cleanSnippet, sanitiseUrl } from './htmlSearchUtils';

// ─── Helpers ────────────────────────────────────────────────────────────────

function externalBlocked(note: string): WebSearchResponse {
  return {
    available: false,
    provider: 'duckduckgo-lite',
    results: [],
    note,
    degraded: true,
    failureKind: 'external-blocked',
  };
}

/**
 * Resolve a DuckDuckGo link. Direct links pass through; the
 * `/l/?uddg=<encoded>` redirect wrapper is unwrapped; internal
 * duckduckgo.com navigation links are rejected.
 */
function resolveDdgUrl(raw: unknown): string | null {
  if (typeof raw !== 'string') return null;
  let candidate = raw.trim();
  if (!candidate) return null;
  if (candidate.startsWith('//')) candidate = `https:${candidate}`;
  try {
    const u = new URL(candidate);
    const isDdgHost = /(^|\.)duckduckgo\.com$/i.test(u.hostname);
    if (isDdgHost) {
      const target = u.searchParams.get('uddg');
      if (!target) return null; // internal nav link — not a search result
      return sanitiseUrl(decodeURIComponent(target));
    }
    return sanitiseUrl(candidate);
  } catch {
    return null;
  }
}

/** Extract `class="result-link"` / `class="result__a"` anchors → {url,title}[]. */
function extractAnchors(html: string): Array<{ url: string; title: string }> {
  const out: Array<{ url: string; title: string }> = [];
  const anchorRe = /<a\b([^>]*)>([\s\S]*?)<\/a>/gi;
  let m: RegExpExecArray | null;
  while ((m = anchorRe.exec(html)) !== null) {
    const attrs = m[1];
    if (!/class=['"][^'"]*(?:result[-_]link|result__a)[^'"]*['"]/i.test(attrs)) continue;
    const hrefMatch = /href=['"]([^'"]+)['"]/i.exec(attrs);
    if (!hrefMatch) continue;
    const url = resolveDdgUrl(hrefMatch[1]);
    const title = cleanSnippet(m[2]);
    if (!url || !title) continue;
    out.push({ url, title });
  }
  return out;
}

/** Extract snippet blocks in document order. */
function extractSnippets(html: string): string[] {
  const out: string[] = [];
  const re = /<(?:td|a|div|span)\b[^>]*class=['"][^'"]*(?:result[-_]snippet)[^'"]*['"][^>]*>([\s\S]*?)<\/(?:td|a|div|span)>/gi;
  let m: RegExpExecArray | null;
  while ((m = re.exec(html)) !== null) out.push(cleanSnippet(m[1]));
  return out;
}

// ─── Provider ───────────────────────────────────────────────────────────────

export class DuckDuckGoLiteWebSearchProvider implements WebSearchProvider {
  readonly name = 'duckduckgo-lite';

  private readonly endpoint = 'https://lite.duckduckgo.com/lite/';
  private readonly timeoutMs: number;
  private readonly userAgent: string;

  constructor(opts?: { timeoutMs?: number; userAgent?: string }) {
    this.timeoutMs = opts?.timeoutMs ?? 8_000;
    this.userAgent =
      opts?.userAgent ??
      'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 ' +
        '(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';
  }

  async search(query: string, limit = 5): Promise<WebSearchResponse> {
    const q = (typeof query === 'string' ? query : '').trim();
    if (!q) {
      // Caller bug, not an external condition → NOT degraded.
      return {
        available: false,
        provider: this.name,
        results: [],
        note: 'Empty query.',
        degraded: false,
        failureKind: 'invalid-request',
      };
    }
    const cap = Math.min(15, Math.max(1, Math.floor(limit) || 5));

    const url = `${this.endpoint}?q=${encodeURIComponent(q)}`;

    const controller = new AbortController();
    const t = setTimeout(() => controller.abort(), this.timeoutMs);

    let html = '';
    try {
      const res = await fetch(url, {
        method: 'GET',
        headers: {
          'User-Agent': this.userAgent,
          Accept: 'text/html,application/xhtml+xml;q=0.9,*/*;q=0.8',
        },
        signal: controller.signal,
      });
      clearTimeout(t);
      if (!res.ok) {
        return externalBlocked(`DuckDuckGo Lite returned HTTP ${res.status}.`);
      }
      html = await res.text();
    } catch (err) {
      clearTimeout(t);
      return externalBlocked(
        `DuckDuckGo Lite fetch failed: ${err instanceof Error ? err.message : String(err)}`,
      );
    }

    if (!html || !/result[-_]link|result__a/i.test(html)) {
      return externalBlocked(
        'DuckDuckGo Lite returned no result markup (possibly anti-bot page).',
      );
    }

    const snippets = extractSnippets(html);
    const items: WebSearchResponse['results'] = [];
    extractAnchors(html)
      .slice(0, cap)
      .forEach(({ url: link, title }, i) => {
        items.push({
          id: `web-${i}`,
          url: link,
          title: title.slice(0, 300),
          snippet: (snippets[i] ?? '').slice(0, 500),
        });
      });

    if (items.length === 0) {
      return externalBlocked('DuckDuckGo Lite markup parsed but no usable items were found.');
    }
    return {
      available: true,
      provider: this.name,
      results: items,
      degraded: false,
      failureKind: 'none',
    };
  }
}