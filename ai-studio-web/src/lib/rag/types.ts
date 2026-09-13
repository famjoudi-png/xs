/**
 * X Studio Local RAG — Shared Types
 *
 * SERVER-ONLY layer. All documents come from the REAL X Studio knowledge
 * sources that live OUTSIDE this app (nothing is copied into ai-studio-web):
 *   - ../Scripts/*.md          → full governance documents (folder renamed MD → Scripts)
 *   - ../web/data/store.json   → metadata + structured cards (hubs, services, sops, agents, prompts)
 *   - ../web/server/db.js      → the generator of store.json (not imported; see documentLoader.ts)
 */

/** A top-level document loaded from a real X Studio source. */
export interface RagDocument {
  /** Stable id, e.g. "md-0" or "store-hubs-hub-architectury" */
  id: string;
  /** Origin, e.g. "MD/AI Lab.md" or "web/data/store.json#hubs" */
  source: string;
  /** Human title (first markdown heading, or real field values) */
  title: string;
  /** Category (reused from store.json documents metadata when available) */
  category: string;
  /** Full text content — real content only, never fabricated */
  content: string;
  /** ISO date, when the real source provides one */
  updatedAt?: string;
}

/** A searchable piece of a document. */
export interface RagChunk {
  id: string; // `${documentId}#${chunkIndex}`
  documentId: string;
  source: string;
  title: string;
  category: string;
  /** Heading/section name inside the document ('' for the intro part) */
  section: string;
  content: string;
}

/** One retrieval result — the shape returned by POST /api/ai/knowledge. */
export interface KnowledgeHit {
  content: string;
  source: string;
  title: string;
  section: string;
  score: number;
}

export interface KnowledgeBaseStats {
  documents: number;
  chunks: number;
  /** Unique sources actually loaded (e.g. "MD/AI Lab.md") */
  sources: string[];
  /** Non-fatal problems (missing paths, unreadable files…) for diagnostics */
  warnings: string[];
  /** ISO timestamp of when the index was built */
  builtAt: string;
}
