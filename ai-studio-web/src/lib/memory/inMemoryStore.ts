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
import fs from 'fs';
import path from 'path';
import type { MemoryStore, MemoryStoreOptions } from './memoryStore';
import type { Memory, MemorySearchOptions, MemoryType, MemoryScope, MemoryWritePolicy } from './types';
import { DEFAULT_MEMORY_POLICY } from './types';

/**
 * Dedicated on-disk location for AI memory.
 *
 * IMPORTANT — must NOT point at `web/data/store.json`. That file is the Express
 * platform's LIVE JSON database (users/password hashes, leads, projects,
 * invoices, settings). Sharing it caused two real defects:
 *   1. every test run appended AI memories into the production platform DB
 *      (which made phase14 T1 / phase16 assertions fail: count() !== 1);
 *   2. saveToDisk() rewrote the entire platform DB, risking data loss.
 * Override with AI_MEMORY_STORE_PATH when a custom location is needed.
 * See PROJECT_DEVELOPMENT_REPORT.md §5 (P0-1).
 */
function getStoreFilePath(): string {
  return (
    process.env.AI_MEMORY_STORE_PATH ??
    path.resolve(process.cwd(), '.ai-memory/memories.json')
  );
}

export interface PersistentMemory extends Memory {
  userId?: string;
  workspaceId?: string;
  projectId?: string;
  active?: boolean;
  version?: number;
}

function genId(): string {
  return `mem_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 8)}`;
}

function matchesScope(memory: PersistentMemory, options: MemorySearchOptions & { userId?: string; workspaceId?: string; projectId?: string; activeOnly?: boolean }): boolean {
  if (options.activeOnly !== false && memory.active === false) return false;
  if (options.scope && memory.scope !== options.scope) return false;
  if (options.scopeKey && memory.scopeKey !== options.scopeKey) return false;
  if (options.userId && memory.userId && memory.userId !== options.userId) return false;
  if (options.workspaceId && memory.workspaceId && memory.workspaceId !== options.workspaceId) return false;
  if (options.projectId && memory.projectId && memory.projectId !== options.projectId) return false;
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
function relevanceScore(memory: PersistentMemory, queryTokens: string[]): number {
  if (memory.metadata?.confidence === 0) return 0;
  if (queryTokens.length === 0) return memory.metadata.confidence;
  const content = memory.content.toLowerCase();
  let matches = 0;
  for (const token of queryTokens) {
    if (content.includes(token.toLowerCase())) matches++;
  }
  const keywordScore = matches / queryTokens.length;
  if (keywordScore === 0) return 0;
  const ageMs = Date.now() - new Date(memory.metadata.createdAt).getTime();
  const recencyBoost = Math.max(0, 1 - ageMs / (30 * 24 * 60 * 60 * 1000));
  const versionBoost = Math.min(0.1, ((memory.version ?? 1) - 1) * 0.05);
  return keywordScore * 0.55 + memory.metadata.confidence * 0.25 + recencyBoost * 0.15 + versionBoost;
}

function tokenize(text: string): string[] {
  return text
    .toLowerCase()
    .split(/[\s,،.!?;:'"()[\]{}]+/)
    .filter((t) => t.length >= 2);
}

export class InMemoryMemoryStore implements MemoryStore {
  private memories: Map<string, PersistentMemory> = new Map();
  private policy: MemoryWritePolicy;

  constructor(options: MemoryStoreOptions & { initialMemories?: PersistentMemory[] } = {}) {
    this.policy = { ...DEFAULT_MEMORY_POLICY, ...options.policy };
    this.loadFromDisk();
    if (options.initialMemories) {
      for (const m of options.initialMemories) {
        this.memories.set(m.id, { ...m, active: m.active ?? true, version: m.version ?? 1 });
      }
      this.saveToDisk();
    }
  }

  private loadFromDisk(): void {
    try {
      const filePath = getStoreFilePath();
      if (fs.existsSync(filePath)) {
        const raw = fs.readFileSync(filePath, 'utf8');
        const store = JSON.parse(raw);
        if (Array.isArray(store.memories)) {
          for (const m of store.memories) {
            if (m && m.id) {
              this.memories.set(m.id, {
                ...m,
                active: m.active ?? true,
                version: m.version ?? 1,
              });
            }
          }
        }
      }
    } catch (err) {
      console.warn('[PersistentMemoryStore] Load warning:', err);
    }
  }

  private saveToDisk(): void {
    try {
      const filePath = getStoreFilePath();
      let store: any = {};
      if (fs.existsSync(filePath)) {
        try {
          store = JSON.parse(fs.readFileSync(filePath, 'utf8'));
        } catch {}
      }
      store.memories = [...this.memories.values()];
      fs.mkdirSync(path.dirname(filePath), { recursive: true });
      fs.writeFileSync(filePath, JSON.stringify(store, null, 2), 'utf8');
    } catch (err) {
      console.warn('[PersistentMemoryStore] Save warning:', err);
    }
  }

  getPolicy(): MemoryWritePolicy {
    return { ...this.policy };
  }

  async save(memory: PersistentMemory): Promise<void> {
    if (memory.metadata.confidence < this.policy.minConfidence) return;
    if (memory.content.length > this.policy.maxContentLength) {
      memory.content = memory.content.slice(0, this.policy.maxContentLength);
    }
    const now = new Date().toISOString();
    const existing = this.memories.get(memory.id);

    const updated: PersistentMemory = {
      ...memory,
      active: memory.active ?? (existing ? existing.active : true),
      version: existing ? (existing.version || 1) + 1 : (memory.version || 1),
      metadata: {
        ...memory.metadata,
        updatedAt: now,
      },
    };

    this.memories.set(memory.id, updated);
    await this.enforceScopeLimit(updated.scope, updated.scopeKey);
    this.saveToDisk();
  }

  async get(id: string): Promise<PersistentMemory | null> {
    this.loadFromDisk();
    return this.memories.get(id) ?? null;
  }

  async search(query: string, options: MemorySearchOptions & { userId?: string; workspaceId?: string; projectId?: string; activeOnly?: boolean } = {}): Promise<PersistentMemory[]> {
    this.loadFromDisk();
    const tokens = tokenize(query);
    const candidates: Array<{ memory: PersistentMemory; score: number }> = [];
    for (const memory of this.memories.values()) {
      if (options.activeOnly !== false && memory.active === false) continue;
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

  async list(options: MemorySearchOptions & { userId?: string; workspaceId?: string; projectId?: string; activeOnly?: boolean } = {}): Promise<PersistentMemory[]> {
    return this.search('', options);
  }

  async delete(id: string): Promise<boolean> {
    this.loadFromDisk();
    const existed = this.memories.delete(id);
    if (existed) this.saveToDisk();
    return existed;
  }

  async deactivate(id: string): Promise<boolean> {
    this.loadFromDisk();
    const mem = this.memories.get(id);
    if (!mem) return false;
    mem.active = false;
    mem.metadata.updatedAt = new Date().toISOString();
    this.saveToDisk();
    return true;
  }

  async clear(): Promise<void> {
    this.memories.clear();
    this.saveToDisk();
  }

  async count(): Promise<number> {
    this.loadFromDisk();
    return this.memories.size;
  }

  private async enforceScopeLimit(scope: MemoryScope, scopeKey?: string): Promise<void> {
    const scoped: PersistentMemory[] = [];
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

export function resetPersistentMemoryStoreForTesting(): void {
  storeSingleton = null;
}