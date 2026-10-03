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

/**
 * Why a search did not return live results.
 *   - `none`             — results were returned (or the caller asked for none)
 *   - `external-blocked` — provider is healthy but an EXTERNAL condition stopped
 *                          it: network down, HTTP error, anti-bot CAPTCHA,
 *                          rate limit, empty feed. NOT a code defect.
 *   - `invalid-request`  — the caller sent an unusable query (a real bug).
 *   - `no-provider`      — search is disabled by configuration.
 */
export type WebSearchFailureKind = 'none' | 'external-blocked' | 'invalid-request' | 'no-provider';

export interface WebSearchResponse {
  /** True when a real provider actually fetched results */
  available: boolean;
  /** Provider identifier (e.g. "unavailable", "web-chain") */
  provider: string;
  /** Results — empty when unavailable */
  results: WebSearchResult[];
  /** Human-readable note when not available (helps debugging) */
  note?: string;
  /**
   * True when the provider layer is functioning but the LIVE lookup could not
   * be completed for an external reason (`external-blocked`). Callers should
   * treat this as DEGRADED (fall back to X Studio RAG) rather than as a failure.
   * See PROJECT_DEVELOPMENT_REPORT.md §5 (P0-4 / R1-1).
   */
  degraded?: boolean;
  /** Machine-readable reason classification. */
  failureKind?: WebSearchFailureKind;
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
      degraded: true,
      failureKind: 'no-provider',
    };
  }
}

let singleton: WebSearchProvider | null = null;

/**
 * Build the default provider stack: a **failover chain** of free, key-less
 * providers (Bing RSS → DuckDuckGo Lite). If the first one is blocked by an
 * external condition (CAPTCHA / rate limit / regional filtering) the next one is
 * tried, which is exactly the resilience pattern used by the Python side
 * (`config.py` model fallbacks). See PROJECT_DEVELOPMENT_REPORT.md §8-3.
 */
export function buildDefaultWebSearchProvider(): WebSearchProvider {
  // Lazy requires keep this module cheap to import in any context.
  /* eslint-disable @typescript-eslint/no-require-imports */
  const { BingRssWebSearchProvider } = require('./bingRssProvider') as typeof import('./bingRssProvider');
  const { DuckDuckGoLiteWebSearchProvider } = require('./duckDuckGoProvider') as typeof import('./duckDuckGoProvider');
  const { ChainWebSearchProvider } = require('./webSearchChain') as typeof import('./webSearchChain');
  /* eslint-enable @typescript-eslint/no-require-imports */
  return new ChainWebSearchProvider([
    new BingRssWebSearchProvider(),
    new DuckDuckGoLiteWebSearchProvider(),
  ]);
}

/**
 * Returns the active web search provider. Default is the free provider
 * **failover chain** (no API key). Set `WEB_SEARCH_DISABLED=1` to force
 * the always-unavailable fallback (useful for offline dev / tests).
 */
export function getWebSearchProvider(): WebSearchProvider {
  if (!singleton) {
    singleton =
      process.env.WEB_SEARCH_DISABLED === '1'
        ? new UnavailableWebSearchProvider()
        : buildDefaultWebSearchProvider();
  }
  return singleton;
}

/** Override the provider (used by tests and future custom implementations). */
export function setWebSearchProvider(provider: WebSearchProvider | null): void {
  singleton = provider;
}