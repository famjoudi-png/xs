/**
 * X Studio AI — Web Search Tool (Phase 9)
 *
 * Wraps the existing free Bing RSS provider as a first-class READ_ONLY tool.
 * Reuses its built-in AbortController timeout (real fetch termination) and
 * degrades gracefully: any failure becomes available=false, never a throw.
 */
import { getWebSearchProvider } from '../ai/webSearch';
import { Tool, ToolContext, ToolOutput } from './types';

export interface WebSearchInput {
  query: string;
  limit?: number;
}

export interface WebSearchToolValue {
  available: boolean;
  results: Array<{ title: string; url: string; snippet: string }>;
  note?: string;
}

export const webSearchTool: Tool<WebSearchInput, ToolOutput> = {
  id: 'web_search',
  nameEn: 'Web Search',
  nameFa: 'جستجوی وب',
  description: 'Free web search via Bing RSS (no API key). READ_ONLY, graceful on failure.',
  permission: 'READ_ONLY',
  timeoutMs: 10_000,

  async execute(input: WebSearchInput, ctx: ToolContext): Promise<ToolOutput> {
    const query = typeof input?.query === 'string' ? input.query.trim() : '';
    if (!query) {
      return { value: { available: false, results: [] }, display: '(web search: empty query)' };
    }
    const limit = Math.min(5, Math.max(1, Number(input?.limit) || 3));
    const response = await getWebSearchProvider().search(query, limit);
    if (!ctx.signal?.aborted && !response.available) {
      return {
        value: {
          available: false,
          results: [],
          note: response.note || 'Web search unavailable.',
        },
        display: '(web search unavailable — no results to cite)',
      };
    }
    const value: WebSearchToolValue = {
      available: response.available,
      results: response.results.slice(0, limit).map((r) => ({
        title: r.title,
        url: r.url,
        snippet: r.snippet,
      })),
    };
    const display = value.results.length
      ? value.results.map((r, i) => `[WEB #${i + 1}] ${r.title} (${r.url})`).join('\n')
      : '(no usable web results)';
    return { value, display };
  },
};
