/**
 * X Studio Local RAG — Retriever Interface
 *
 * Exposes reusable retrieval library functions.
 * Compatible with future agent meshes and custom orchestrators.
 */
import { getKnowledgeBase } from './knowledgeBase';
import { searchIndex } from './textSearch';
import type { KnowledgeHit, KnowledgeBaseStats } from './types';

/**
 * Retrieve relevant X Studio knowledge chunks using fully local TF-IDF keyword scoring.
 *
 * @param query - Human Persian/English query, e.g. "چرخه ۱۵ فازی"
 * @param topK - Maximum results to return (1 to 20, default 5)
 * @returns Array of sorted hits { content, source, title, section, score }
 */
export async function retrieveXStudioKnowledge(query: string, topK = 5): Promise<KnowledgeHit[]> {
  const q = typeof query === 'string' ? query.trim() : '';
  if (!q) return [];

  const k = Math.min(20, Math.max(1, Math.floor(topK) || 5));
  const kb = await getKnowledgeBase();

  const results = searchIndex(kb.index, q, k);

  return results.map((hit) => ({
    content: hit.chunk.content,
    source: hit.chunk.source,
    title: hit.chunk.title,
    section: hit.chunk.section,
    score: hit.score,
  }));
}

/** Diagnostics helper to get current KB indexing metrics. */
export async function getKnowledgeStats(): Promise<KnowledgeBaseStats> {
  const kb = await getKnowledgeBase();
  return kb.stats;
}
