/**
 * X Studio AI — Shared HTML/RSS parsing helpers for web search providers.
 *
 * Extracted so every key-less provider (Bing RSS, DuckDuckGo Lite, …) sanitises
 * URLs and cleans snippets identically — no provider may ever hand an
 * unsanitised URL or raw HTML to the model layer.
 */

/** Validate and normalise a URL coming from upstream search results. */
export function sanitiseUrl(raw: unknown): string | null {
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

/** Strip HTML/CDATA/entities from a snippet → clean plain text. */
export function cleanSnippet(raw: unknown): string {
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