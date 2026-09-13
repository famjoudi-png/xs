/**
 * X Studio AI — Source Attribution & Trust Layer (Phase 5)
 *
 * Structured, machine-readable provenance for every piece of context that
 * reaches the model. Server-only.
 *
 *   X Studio sources → type: "xstudio"  (title, source path, section, score)
 *   Web sources      → type: "web"      (title, URL, snippet)
 *
 * Rules enforced here:
 *   - Web URLs are validated (only http/https, must parse). Invalid URLs are
 *     DROPPED, never fabricated.
 *   - X Studio source paths are passed through from the real knowledge base
 *     (e.g. "Scripts/Master Blueprint.md") — never invented.
 */
import type { KnowledgeHit } from '../rag/types';
import type { WebSearchResult } from './webSearch';

export type SourceType = 'xstudio' | 'web';

export interface SourceAttribution {
  type: SourceType;
  /** Human-readable title of the document / result */
  title: string;
  /** X Studio only: real knowledge-base path, e.g. "Scripts/Master Blueprint.md" */
  source?: string;
  /** Web only: validated URL (http/https) */
  url?: string;
  /** X Studio only: heading/section inside the document */
  section?: string;
  /** X Studio only: TF-IDF retrieval score */
  score?: number;
  /** Web only: search snippet (proves the claim came from a real result) */
  snippet?: string;
}

/** Only http/https URLs that actually parse are considered valid. */
export function isValidWebUrl(raw: string): boolean {
  if (typeof raw !== 'string') return false;
  const trimmed = raw.trim();
  if (!trimmed) return false;
  try {
    const u = new URL(trimmed);
    return u.protocol === 'http:' || u.protocol === 'https:';
  } catch {
    return false;
  }
}

/** Map X Studio RAG hits → structured attribution (path/section/score preserved). */
export function toXStudioSources(hits: KnowledgeHit[]): SourceAttribution[] {
  return hits
    .filter((h) => h && typeof h.title === 'string' && h.title.length > 0)
    .map((h) => ({
      type: 'xstudio' as const,
      title: h.title,
      source: h.source,
      section: h.section || undefined,
      score: typeof h.score === 'number' ? Number(h.score.toFixed(4)) : undefined,
    }));
}

/** Map web results → structured attribution. Invalid URLs are dropped (never faked). */
export function toWebSources(results: WebSearchResult[]): SourceAttribution[] {
  return results
    .filter((r) => r && isValidWebUrl(r.url))
    .map((r) => ({
      type: 'web' as const,
      title: r.title,
      url: r.url,
      snippet: r.snippet || undefined,
    }));
}
