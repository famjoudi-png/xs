/**
 * X Studio AI — In-Memory Memory Store (Phase 8)
 *
 * Fast, deterministic, server-safe. Survives within a process lifetime.
 * Graceful degradation: if this store fails, the orchestrator continues.
 *
 * For Phase 8, in-memory is intentional:
 *   - No cloud dependency
 *   - No new database stack
 *   - Sub-millisecond retrieval
 *   - Deterministic keyword-based relevance (no embeddings needed)
 */
import type { MemoryStore, MemoryStoreOptions } from './memoryStore';
import type { Memory, MemorySearchOptions, MemoryType, MemoryScope, MemoryWritePolicy } from './types';
import { DEFAULT_MEMORY_POLICY } from './types';

function genId(): string {
  return `mem_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 8)}`;
}

function matchesScope(memory: Memory, options: MemorySearchOptions): boolean {
  if (options.scope && memory.scope !== options.scope) return false;
  if (options.scopeKey && memory.scopeKey !== options.scopeKey) return false;
  return true;
}

function matchesType(memory: Memory, options: MemorySearchOptions): boolean {
  if (options.type && memory.type !== options.type) return false;
  return true;
}

function matchesConfidence(memory: Memory, options: MemorySearchOptions): boolean {
  if (options.minConfidence != null && memory.metadata.confidence < options.minConfidence) return false;
  return true;
}

function matchesSince(memory: Memory, options: MemorySearchOptions): boolean {
  if (options.since && memory.metadata.createdAt < options.since) return false;
  return true;
}

/**
 * Deterministic relevance score: keyword overlap + recency + confidence.
 * No embeddings — keeps Phase 8 dependency-free and explainable.
 */
function relevanceScore(memory: Memory, queryTokens: string[]): number {
  if (queryTokens.length === 0) return memory.metadata.confidence;
  const content = memory.content.toLowerCase();
  let matches = 0;
  for (const token of queryTokens) {
    if (content.includes(token.toLowerCase())) matches++;
  }
  const keywordScore = matches / queryTokens.length;
  // Require at least one keyword overlap: otherwise an unrelated memory
  // would still score > 0 via confidence + recency boosts.
  if (keywordScore === 0) return 0;
  // Recency boost: newer memories score slightly higher
  const ageMs = Date.now() - new Date(memory.metadata.createdAt).getTime();
  const recencyBoost = Math.max(0, 1 - ageMs / (30 * 24 * 60 * 60 * 1000)); // 30-day half-life
  return keywordScore * 0.6 + memory.metadata.confidence * 0.25 + recencyBoost * 0.15;
}

function tokenize(text: string): string[] {
  return text
    .toLowerCase()
    .split(/[\s,،.!?;:'"()[\]{}]+/)
    .filter((t) => t.length >= 2);
}

export class InMemoryMemoryStore implements MemoryStore {
  private memories: Map<string, Memory> = new Map();
  private policy: MemoryWritePolicy;

  constructor(options: MemoryStoreOptions = {}) {
    this.policy = { ...DEFAULT_MEMORY_POLICY, ...options.policy };
    if (options.initialMemories) {
      for (const m of options.initialMemories) {
        this.memories.set(m.id, m);
      }
    }
  }

  getPolicy(): MemoryWritePolicy {
    return { ...this.policy };
  }

  async save(memory: Memory): Promise<void> {
    if (memory.metadata.confidence < this.policy.minConfidence) return;
    if (memory.content.length > this.policy.maxContentLength) {
      memory.content = memory.content.slice(0, this.policy.maxContentLength);
    }
    memory.metadata.updatedAt = new Date().toISOString();
    this.memories.set(memory.id, memory);
    await this.enforceScopeLimit(memory.scope, memory.scopeKey);
  }

  async get(id: string): Promise<Memory | null> {
    return this.memories.get(id) ?? null;
  }

  async search(query: string, options: MemorySearchOptions = {}): Promise<Memory[]> {
    const tokens = tokenize(query);
    const candidates: Array<{ memory: Memory; score: number }> = [];
    for (const memory of this.memories.values()) {
      if (!matchesScope(memory, options)) continue;
      if (!matchesType(memory, options)) continue;
      if (!matchesConfidence(memory, options)) continue;
      if (!matchesSince(memory, options)) continue;
      const score = relevanceScore(memory, tokens);
      if (score > 0 || tokens.length === 0) {
        candidates.push({ memory, score });
      }
    }
    candidates.sort((a, b) => b.score - a.score);
    const limit = options.limit ?? 5;
    return candidates.slice(0, limit).map((c) => c.memory);
  }

  async list(options: MemorySearchOptions = {}): Promise<Memory[]> {
    return this.search('', options);
  }

  async delete(id: string): Promise<boolean> {
    return this.memories.delete(id);
  }

  async clear(): Promise<void> {
    this.memories.clear();
  }

  async count(): Promise<number> {
    return this.memories.size;
  }

  private async enforceScopeLimit(scope: MemoryScope, scopeKey?: string): Promise<void> {
    const scoped: Memory[] = [];
    for (const m of this.memories.values()) {
      if (m.scope === scope && m.scopeKey === scopeKey) scoped.push(m);
    }
    if (scoped.length <= this.policy.maxPerScope) return;
    scoped.sort((a, b) => new Date(a.metadata.createdAt).getTime() - new Date(b.metadata.createdAt).getTime());
    const toRemove = scoped.length - this.policy.maxPerScope;
    for (let i = 0; i < toRemove; i++) {
      this.memories.delete(scoped[i].id);
    }
  }
}

let storeSingleton: InMemoryMemoryStore | null = null;

export function getMemoryStore(): InMemoryMemoryStore {
  if (!storeSingleton) storeSingleton = new InMemoryMemoryStore();
  return storeSingleton;
}