/**
 * X Studio AI — Bing RSS Web Search Provider
 *
 * Free, no-API-key web search backed by the **public Bing Web Search RSS
 * feed**: `https://www.bing.com/search?format=rss&count=N&q=...`
 *
 *   - No authentication
 *   - No paid cloud service
 *   - No Docker / self-hosted server required
 *   - Microsoft's terms permit personal, non-commercial use inside an
 *     RSS aggregator (see the feed's `<copyright>` element).
 *
 * The feed returns standard RSS 2.0 XML with one `<item>` per result.
 * We parse it with a tiny regex-based parser (no new dependency).
 *
 * Any failure (network down, CAPTCHA, malformed XML, invalid URL) is
 * caught and returned as `{ available: false, results: [], note }` —
 * never throw.
 */

import type { WebSearchProvider, WebSearchResponse } from './webSearch';

// ─── Helpers ────────────────────────────────────────────────────────────────

/** Validate and normalise a URL coming from upstream search results. */
function sanitiseUrl(raw: unknown): string | null {
  if (typeof raw !== 'string') return null;
  const trimmed = raw.trim();
  if (!trimmed) return null;
  try {
    const u = new URL(trimmed);
    if (u.protocol !== 'http:' && u.protocol !== 'https:') return null;
    if (!u.hostname) return null;
    return u.toString();
  } catch {
    return null;
  }
}

/** Strip HTML/CDATA/entities from an RSS description → clean snippet. */
function cleanSnippet(raw: unknown): string {
  if (typeof raw !== 'string') return '';
  return raw
    .replace(/<!\[CDATA\[([\s\S]*?)\]\]>/g, '$1')
    .replace(/<[^>]*>/g, ' ')
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/\s+/g, ' ')
    .trim();
}

/** Extract every `<item>...</item>` block (case-insensitive, multiline). */
function extractItems(xml: string): string[] {
  const out: string[] = [];
  const re = /<item\b[^>]*>([\s\S]*?)<\/item>/gi;
  let m: RegExpExecArray | null;
  while ((m = re.exec(xml)) !== null) out.push(m[1]);
  return out;
}

/** Extract a CDATA-aware `<tag>value</tag>` from a block of XML. */
function extractTag(block: string, tag: string): string {
  const re = new RegExp(`<${tag}\\b[^>]*>([\\s\\S]*?)<\\/${tag}>`, 'i');
  const m = re.exec(block);
  return m ? m[1] : '';
}

// ─── Provider ───────────────────────────────────────────────────────────────

export class BingRssWebSearchProvider implements WebSearchProvider {
  readonly name = 'bing-rss';

  private readonly endpoint = 'https://www.bing.com/search';
  private readonly timeoutMs: number;
  private readonly userAgent: string;
  private readonly defaultMarket: string;

  constructor(opts?: { timeoutMs?: number; userAgent?: string; mkt?: string }) {
    this.timeoutMs = opts?.timeoutMs ?? 8_000;
    this.userAgent =
      opts?.userAgent ??
      'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 ' +
        '(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';
    this.defaultMarket = opts?.mkt ?? 'en-US';
  }

  async search(query: string, limit = 5): Promise<WebSearchResponse> {
    const q = (typeof query === 'string' ? query : '').trim();
    if (!q) {
      return { available: false, provider: this.name, results: [], note: 'Empty query.' };
    }
    const cap = Math.min(15, Math.max(1, Math.floor(limit) || 5));

    const url =
      `${this.endpoint}?format=rss` +
      `&count=${cap}` +
      `&mkt=${encodeURIComponent(this.defaultMarket)}` +
      `&q=${encodeURIComponent(q)}`;

    const controller = new AbortController();
    const t = setTimeout(() => controller.abort(), this.timeoutMs);

    let xml = '';
    try {
      const res = await fetch(url, {
        method: 'GET',
        headers: {
          'User-Agent': this.userAgent,
          Accept: 'application/rss+xml, application/xml;q=0.9, */*;q=0.8',
        },
        signal: controller.signal,
      });
      clearTimeout(t);
      if (!res.ok) {
        return {
          available: false,
          provider: this.name,
          results: [],
          note: `Bing RSS returned HTTP ${res.status}.`,
        };
      }
      xml = await res.text();
    } catch (err) {
      clearTimeout(t);
      return {
        available: false,
        provider: this.name,
        results: [],
        note: `Bing RSS fetch failed: ${err instanceof Error ? err.message : String(err)}`,
      };
    }

    if (!xml || !/<item\b/i.test(xml)) {
      return {
        available: false,
        provider: this.name,
        results: [],
        note: 'Bing RSS returned no items (possibly CAPTCHA / empty feed).',
      };
    }

    const raw = extractItems(xml).slice(0, cap);
    const items: WebSearchResponse['results'] = [];
    raw.forEach((block, i) => {
      const title = cleanSnippet(extractTag(block, 'title'));
      const link = sanitiseUrl(extractTag(block, 'link'));
      const snippet = cleanSnippet(extractTag(block, 'description'));
      if (!title || !link) return;
      items.push({
        id: `web-${i}`,
        url: link,
        title: title.slice(0, 300),
        snippet: snippet.slice(0, 500),
      });
    });

    if (items.length === 0) {
      return {
        available: false,
        provider: this.name,
        results: [],
        note: 'Bing RSS feed parsed but no usable items were found.',
      };
    }
    return { available: true, provider: this.name, results: items };
  }
}