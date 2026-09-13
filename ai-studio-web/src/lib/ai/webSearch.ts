/**
 * X Studio AI — Web Search Provider (Phase 2)
 *
 * Server-only interface. The default implementation is a real, free,
 * no-API-key Bing RSS provider (see ./bingRssProvider). Can be globally
 * disabled with WEB_SEARCH_DISABLED=1 for offline development / tests.
 *
 * IMPORTANT: Do NOT add a paid provider or new API keys here.
 */

export interface WebSearchResult {
  /** Stable id, e.g. "web-0" */
  id: string;
  /** Source URL (may be empty when provider is unavailable) */
  url: string;
  /** Short human-readable title */
  title: string;
  /** Brief snippet / excerpt */
  snippet: string;
}

export interface WebSearchResponse {
  /** True when a real provider actually fetched results */
  available: boolean;
  /** Provider identifier (e.g. "unavailable", "searxng") */
  provider: string;
  /** Results — empty when unavailable */
  results: WebSearchResult[];
  /** Human-readable note when not available (helps debugging) */
  note?: string;
}

export interface WebSearchProvider {
  readonly name: string;
  search(query: string, limit?: number): Promise<WebSearchResponse>;
}

/**
 * Default provider: always reports "unavailable" and returns no results.
 * This is the safe, paid-API-free default for Phase 2.
 */
export class UnavailableWebSearchProvider implements WebSearchProvider {
  readonly name = 'unavailable';

  async search(_query: string, _limit = 5): Promise<WebSearchResponse> {
    return {
      available: false,
      provider: this.name,
      results: [],
      note:
        'Web search is not enabled in this phase. No paid API or API key has been configured. ' +
        'Using X Studio RAG + local Qwen3 only.',
    };
  }
}

let singleton: WebSearchProvider | null = null;

/**
 * Returns the active web search provider. Default is the real, free
 * Bing RSS provider (no API key). Set `WEB_SEARCH_DISABLED=1` to force
 * the always-unavailable fallback (useful for offline dev / tests).
 */
export function getWebSearchProvider(): WebSearchProvider {
  if (!singleton) {
    if (process.env.WEB_SEARCH_DISABLED === '1') {
      singleton = new UnavailableWebSearchProvider();
    } else {
      // Lazy require to keep this module cheap to import in any context.
      // eslint-disable-next-line @typescript-eslint/no-require-imports
      const { BingRssWebSearchProvider } = require('./bingRssProvider') as typeof import('./bingRssProvider');
      singleton = new BingRssWebSearchProvider();
    }
  }
  return singleton;
}

/** Override the provider (used by tests and future custom implementations). */
export function setWebSearchProvider(provider: WebSearchProvider | null): void {
  singleton = provider;
}