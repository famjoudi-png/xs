/**
 * X Studio AI — Web Search Failover Chain
 *
 * Runs the configured key-less providers in priority order and returns the FIRST
 * one that produces real results. This is the TypeScript counterpart of the model
 * fallback chain that already exists in the Python service (`config.py`:
 * GEN_MODEL → GEN_FALLBACKS with exponential backoff) — the project must never
 * depend on a single external provider. See PROJECT_DEVELOPMENT_REPORT.md §8-3.
 *
 * Semantics
 *   - first provider with results wins            → available: true,  degraded: false
 *   - every provider blocked externally           → available: false, degraded: true
 *     (failureKind 'external-blocked') — callers fall back to X Studio RAG
 *   - a provider reports 'invalid-request'        → returned immediately, because
 *     an empty/unusable query cannot be fixed by trying another provider
 *   - a provider THROWS                           → recorded, chain continues
 *
 * The chain never throws: one broken provider must not take down chat.
 */

import type { WebSearchProvider, WebSearchResponse } from './webSearch';

export interface ChainProviderTrace {
  provider: string;
  available: boolean;
  resultsCount: number;
  degraded: boolean;
  note?: string;
}

export class ChainWebSearchProvider implements WebSearchProvider {
  readonly name = 'web-chain';
  /** Names of the providers in priority order (diagnostics / logging). */
  readonly members: string[];
  /** Trace of the most recent search — one entry per provider attempted. */
  lastTrace: ChainProviderTrace[] = [];

  private readonly providers: WebSearchProvider[];

  constructor(providers: WebSearchProvider[]) {
    if (!Array.isArray(providers) || providers.length === 0) {
      throw new Error('ChainWebSearchProvider requires at least one provider.');
    }
    this.providers = [...providers];
    this.members = this.providers.map((p) => p.name);
  }

  async search(query: string, limit = 5): Promise<WebSearchResponse> {
    const trace: ChainProviderTrace[] = [];
    const notes: string[] = [];

    for (const provider of this.providers) {
      let response: WebSearchResponse;
      try {
        response = await provider.search(query, limit);
      } catch (err) {
        const note = `${provider.name} threw: ${err instanceof Error ? err.message : String(err)}`;
        trace.push({ provider: provider.name, available: false, resultsCount: 0, degraded: true, note });
        notes.push(note);
        continue; // one broken provider must not break the chain
      }

      trace.push({
        provider: provider.name,
        available: response.available,
        resultsCount: response.results.length,
        degraded: response.degraded === true,
        note: response.note,
      });

      if (response.available && response.results.length > 0) {
        this.lastTrace = [...trace];
        // Keep the winning provider's name so diagnostics show *who* answered.
        return { ...response, degraded: false, failureKind: 'none' };
      }

      if (response.failureKind === 'invalid-request') {
        // Unusable query — a fallback provider cannot fix a caller bug.
        this.lastTrace = [...trace];
        return response;
      }

      notes.push(`${provider.name}: ${response.note ?? 'no results'}`);
    }

    this.lastTrace = [...trace];
    return {
      available: false,
      provider: this.name,
      results: [],
      note: `All ${this.providers.length} web providers unavailable (tried: ${this.members.join(', ')}) — ${notes.join(' | ')}`,
      degraded: true,
      failureKind: 'external-blocked',
    };
  }
}