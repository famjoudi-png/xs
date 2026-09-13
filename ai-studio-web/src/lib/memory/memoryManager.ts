/**
 * X Studio AI — Memory Manager (Phase 8)
 *
 * High-level memory operations: create helpers, context assembly, retrieval.
 * Bridges the Memory Store with the Orchestrator.
 */
import { getMemoryStore } from './inMemoryStore';
import type { MemoryStore } from './memoryStore';
import type { Memory, MemoryType, MemoryScope, MemorySearchOptions } from './types';

export interface MemoryContextEntry {
  memory: Memory;
  label: string;
}

export function createMemory(
  type: MemoryType,
  scope: MemoryScope,
  content: string,
  options: {
    scopeKey?: string;
    confidence?: number;
    tags?: string[];
    source?: 'explicit' | 'system' | 'conversation';
  } = {},
): Memory {
  const now = new Date().toISOString();
  return {
    id: `mem_${Date.now().toString(36)}_${Math.random().toString(36).slice(2, 8)}`,
    type,
    scope,
    scopeKey: options.scopeKey,
    content,
    metadata: {
      source: options.source ?? 'explicit',
      createdAt: now,
      updatedAt: now,
      confidence: options.confidence ?? 0.7,
      tags: options.tags ?? [],
    },
  };
}

/**
 * Retrieve relevant memories for a query and format them for prompt injection.
 * Returns empty array on any failure (graceful degradation).
 */
export async function retrieveMemoryContext(
  query: string,
  options: MemorySearchOptions = {},
  store?: MemoryStore,
): Promise<MemoryContextEntry[]> {
  try {
    const activeStore = store ?? getMemoryStore();
    const memories = await activeStore.search(query, { limit: 5, minConfidence: 0.3, ...options });
    return memories.map((m) => ({
      memory: m,
      label: formatMemoryLabel(m),
    }));
  } catch {
    return [];
  }
}

function formatMemoryLabel(m: Memory): string {
  const scopeLabel = m.scopeKey ? `${m.scope}:${m.scopeKey}` : m.scope;
  return `[${m.type}] (${scopeLabel}, confidence=${(m.metadata.confidence * 100).toFixed(0)}%) ${m.content}`;
}

/**
 * Assemble a memory block for the system prompt.
 * Returns empty string when no memories are relevant.
 */
export async function buildMemoryContextBlock(query: string, options: MemorySearchOptions = {}, store?: MemoryStore): Promise<string> {
  const q = typeof query === 'string' ? query.trim() : '';
  if (!q) return '';
  const entries = await retrieveMemoryContext(q, options, store);
  if (entries.length === 0) return '';
  const lines = entries.map((e, i) => `[MEMORY #${i + 1}] ${e.label}`);
  return `[RELEVANT MEMORY CONTEXT]\n${lines.join('\n')}\n[/RELEVANT MEMORY CONTEXT]`;
}

export { getMemoryStore } from './inMemoryStore';
export type { Memory, MemoryType, MemoryScope, MemorySearchOptions, MemoryMetadata } from './types';
export { DEFAULT_MEMORY_POLICY } from './types';