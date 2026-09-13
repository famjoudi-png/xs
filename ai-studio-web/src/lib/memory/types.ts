/**
 * X Studio AI — Memory Types (Phase 8)
 *
 * Memory is distinct from:
 *   - RAG          → external/organizational knowledge (X Studio docs, web)
 *   - Conversation History → raw message log
 *
 * Memory captures durable interaction-derived context:
 *   user preferences, decisions, project context, working state.
 *
 * Server- and client-safe types (no runtime dependencies).
 */

export type MemoryType = 'PREFERENCE' | 'FACT' | 'DECISION' | 'PROJECT_CONTEXT' | 'WORKING_CONTEXT';

export type MemoryScope = 'USER' | 'PROJECT' | 'SESSION';

export type MemorySource = 'explicit' | 'system' | 'conversation';

export interface MemoryMetadata {
  source: MemorySource;
  createdAt: string;
  updatedAt: string;
  confidence: number; // 0..1, how trustworthy this memory is
  tags: string[];
}

export interface Memory {
  id: string;
  type: MemoryType;
  scope: MemoryScope;
  /** Optional scope key (e.g. projectId for PROJECT scope, sessionId for SESSION). */
  scopeKey?: string;
  content: string;
  metadata: MemoryMetadata;
}

export interface MemorySearchOptions {
  scope?: MemoryScope;
  scopeKey?: string;
  type?: MemoryType;
  limit?: number;
  minConfidence?: number;
  since?: string; // ISO date
}

export interface MemoryWritePolicy {
  /** Only persist memories whose confidence meets this threshold. */
  minConfidence: number;
  /** Max memories to retain per scope. */
  maxPerScope: number;
  /** Max characters per memory content. */
  maxContentLength: number;
}

export const DEFAULT_MEMORY_POLICY: MemoryWritePolicy = {
  minConfidence: 0.5,
  maxPerScope: 50,
  maxContentLength: 500,
};