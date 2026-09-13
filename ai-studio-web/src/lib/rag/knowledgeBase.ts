/**
 * X Studio Local RAG — Knowledge Base Singleton
 *
 * Orchestrates loading document cards and files, chunking, and indexing
 * into a single fast, memory-efficient search structure. Cached so it
 * only builds once per process, but provides reloadKnowledgeBase()
 * for on-demand invalidation.
 */
import { loadRealSources } from './documentLoader';
import { chunkDocument } from './chunker';
import { buildSearchIndex, type SearchIndex } from './textSearch';
import type { RagChunk, KnowledgeBaseStats } from './types';

export interface KnowledgeBase {
  chunks: RagChunk[];
  index: SearchIndex;
  stats: KnowledgeBaseStats;
}

let cachedKB: Promise<KnowledgeBase> | null = null;

async function buildKB(): Promise<KnowledgeBase> {
  const started = Date.now();
  const warnings: string[] = [];

  const { docs, warnings: loaderWarnings } = await loadRealSources();
  warnings.push(...loaderWarnings);

  const chunks = docs.flatMap((doc) => {
    try {
      return chunkDocument(doc);
    } catch (err) {
      warnings.push(`Failed to chunk document ${doc.source}: ${err instanceof Error ? err.message : String(err)}`);
      return [];
    }
  });

  const index = buildSearchIndex(chunks);
  const uniqueSources = [...new Set(docs.map((d) => d.source))];

  const stats: KnowledgeBaseStats = {
    documents: docs.length,
    chunks: chunks.length,
    sources: uniqueSources,
    warnings,
    builtAt: new Date().toISOString(),
  };

  const elapsed = Date.now() - started;
  console.log(`[XStudio RAG] Local KB built in ${elapsed}ms. (${docs.length} docs, ${chunks.length} chunks, ${uniqueSources.length} sources, ${warnings.length} warnings)`);

  return { chunks, index, stats };
}

/** Get (and lazily build) the singleton local Knowledge Base. */
export function getKnowledgeBase(): Promise<KnowledgeBase> {
  if (!cachedKB) {
    cachedKB = buildKB();
  }
  return cachedKB;
}

/** Invalidate cache and force a rebuild of the KB index on the next call. */
export function reloadKnowledgeBase(): void {
  cachedKB = null;
  console.log('[XStudio RAG] Local KB cache invalidated.');
}
