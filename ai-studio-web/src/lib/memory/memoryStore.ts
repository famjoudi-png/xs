/**
 * X Studio AI — Memory Store Abstraction (Phase 8)
 *
 * Storage-agnostic interface. Implementations may use in-memory, filesystem,
 * or any durable backend. Application layer depends ONLY on this interface.
 */
import type { Memory, MemorySearchOptions, MemoryWritePolicy } from './types';
import { DEFAULT_MEMORY_POLICY } from './types';

export interface MemoryStore {
  save(memory: Memory): Promise<void>;
  get(id: string): Promise<Memory | null>;
  search(query: string, options?: MemorySearchOptions): Promise<Memory[]>;
  delete(id: string): Promise<boolean>;
  list(options?: MemorySearchOptions): Promise<Memory[]>;
  clear(): Promise<void>;
  count(): Promise<number>;
  getPolicy(): MemoryWritePolicy;
}

export interface MemoryStoreOptions {
  policy?: Partial<MemoryWritePolicy>;
  initialMemories?: Memory[];
}