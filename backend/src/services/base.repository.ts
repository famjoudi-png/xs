/**
 * Base Firestore Repository
 * Implements standard CRUD, querying, pagination, batching, and transactions
 * with strong TypeScript typing, Zod schema validation, and in-memory fallback for local dev.
 */

import type { Firestore, Query, DocumentData, Transaction } from 'firebase-admin/firestore';
import type { ZodType } from 'zod';
import { getAdminDb } from '../config/firebase.js';
import { Errors } from '../middleware/errorHandler.js';
import type { PaginatedResult } from '../utils/helpers.js';

export interface QueryFilter {
  field: string;
  op: '<' | '<=' | '==' | '!=' | '>=' | '>' | 'array-contains' | 'in' | 'array-contains-any';
  value: unknown;
}

export interface QueryOptions {
  filters?: QueryFilter[];
  orderBy?: {
    field: string;
    direction?: 'asc' | 'desc';
  };
  page?: number;
  limit?: number;
}

// Global in-memory fallback store when GCP Firestore credentials are not configured
const inMemoryCollections = new Map<string, Map<string, any>>();

function getMemStore(collectionName: string): Map<string, any> {
  if (!inMemoryCollections.has(collectionName)) {
    inMemoryCollections.set(collectionName, new Map());
  }
  return inMemoryCollections.get(collectionName)!;
}

export class BaseRepository<T extends { id: string }> {
  protected collectionName: string;
  protected schema?: ZodType<T, any, any>;
  private useMemFallback = false;

  constructor(collectionName: string, schema?: ZodType<T, any, any>) {
    this.collectionName = collectionName;
    this.schema = schema;
  }

  protected get db(): Firestore {
    return getAdminDb();
  }

  protected get collectionRef() {
    return this.db.collection(this.collectionName);
  }

  /**
   * Create a new document with an optional custom ID
   */
  async create(data: Omit<T, 'id' | 'createdAt' | 'updatedAt'> & { id?: string }): Promise<T> {
    const docId = data.id || `doc_${Date.now()}_${Math.random().toString(36).substring(2, 7)}`;
    const now = new Date();

    const record = {
      ...data,
      id: docId,
      createdAt: now,
      updatedAt: now,
    } as unknown as T;

    const validated = this.schema ? this.schema.parse(record) : record;

    if (this.useMemFallback) {
      getMemStore(this.collectionName).set(docId, validated);
      return validated;
    }

    try {
      await this.collectionRef.doc(docId).set(validated);
      return validated;
    } catch (err: any) {
      if (err?.message?.includes('credentials') || err?.message?.includes('NO_ADC_FOUND') || err?.code === 'UNAUTHENTICATED') {
        this.useMemFallback = true;
        getMemStore(this.collectionName).set(docId, validated);
        return validated;
      }
      throw err;
    }
  }

  /**
   * Find document by ID
   */
  async findById(id: string): Promise<T | null> {
    if (this.useMemFallback) {
      const data = getMemStore(this.collectionName).get(id);
      return data ? (this.schema ? this.schema.parse(data) : data) : null;
    }

    try {
      const snapshot = await this.collectionRef.doc(id).get();
      if (!snapshot.exists) {
        return null;
      }
      const data = { id: snapshot.id, ...snapshot.data() } as T;
      return this.schema ? this.schema.parse(data) : data;
    } catch (err: any) {
      if (err?.message?.includes('credentials') || err?.message?.includes('NO_ADC_FOUND') || err?.code === 'UNAUTHENTICATED') {
        this.useMemFallback = true;
        const data = getMemStore(this.collectionName).get(id);
        return data ? (this.schema ? this.schema.parse(data) : data) : null;
      }
      throw err;
    }
  }

  /**
   * Find document by ID or throw 404
   */
  async findByIdOrThrow(id: string): Promise<T> {
    const item = await this.findById(id);
    if (!item) {
      throw Errors.notFound(this.collectionName, id);
    }
    return item;
  }

  /**
   * Query multiple documents with filtering, ordering, and pagination
   */
  async findMany(options: QueryOptions = {}): Promise<PaginatedResult<T>> {
    const page = Math.max(1, options.page || 1);
    const limit = Math.min(100, Math.max(1, options.limit || 20));

    if (this.useMemFallback) {
      return this.findManyMem(options, page, limit);
    }

    try {
      let query: Query<DocumentData> = this.collectionRef;

      // Apply filters
      if (options.filters && options.filters.length > 0) {
        for (const filter of options.filters) {
          query = query.where(filter.field, filter.op, filter.value);
        }
      }

      // Apply sorting
      if (options.orderBy) {
        query = query.orderBy(options.orderBy.field, options.orderBy.direction || 'asc');
      }

      // Get total count
      const countSnapshot = await query.count().get();
      const total = countSnapshot.data().count;
      const totalPages = Math.ceil(total / limit) || 1;

      // Apply pagination
      const offset = (page - 1) * limit;
      const snapshot = await query.offset(offset).limit(limit).get();

      const data: T[] = snapshot.docs.map((doc) => {
        const docData = { id: doc.id, ...doc.data() } as T;
        return this.schema ? this.schema.parse(docData) : docData;
      });

      return {
        data,
        pagination: {
          page,
          limit,
          total,
          totalPages,
          hasNext: page < totalPages,
          hasPrev: page > 1,
        },
      };
    } catch (err: any) {
      if (err?.message?.includes('credentials') || err?.message?.includes('NO_ADC_FOUND') || err?.code === 'UNAUTHENTICATED') {
        this.useMemFallback = true;
        return this.findManyMem(options, page, limit);
      }
      throw err;
    }
  }

  private findManyMem(options: QueryOptions, page: number, limit: number): PaginatedResult<T> {
    let items = Array.from(getMemStore(this.collectionName).values()) as T[];

    if (options.filters && options.filters.length > 0) {
      for (const filter of options.filters) {
        items = items.filter(item => {
          const val = (item as any)[filter.field];
          if (filter.op === '==') return val === filter.value;
          if (filter.op === '!=') return val !== filter.value;
          if (filter.op === '>') return val > (filter.value as any);
          if (filter.op === '>=') return val >= (filter.value as any);
          if (filter.op === '<') return val < (filter.value as any);
          if (filter.op === '<=') return val <= (filter.value as any);
          if (filter.op === 'in' && Array.isArray(filter.value)) return filter.value.includes(val);
          return true;
        });
      }
    }

    const total = items.length;
    const totalPages = Math.ceil(total / limit) || 1;
    const offset = (page - 1) * limit;
    const pagedData = items.slice(offset, offset + limit).map(item => this.schema ? this.schema.parse(item) : item);

    return {
      data: pagedData,
      pagination: {
        page,
        limit,
        total,
        totalPages,
        hasNext: page < totalPages,
        hasPrev: page > 1,
      },
    };
  }

  /**
   * Update document by ID
   */
  async update(id: string, partialData: Partial<Omit<T, 'id' | 'createdAt'>>): Promise<T> {
    if (this.useMemFallback) {
      const store = getMemStore(this.collectionName);
      const existing = store.get(id);
      if (!existing) throw Errors.notFound(this.collectionName, id);
      const updated = { ...existing, ...partialData, updatedAt: new Date() };
      store.set(id, updated);
      return this.schema ? this.schema.parse(updated) : updated;
    }

    try {
      const docRef = this.collectionRef.doc(id);
      const existing = await docRef.get();

      if (!existing.exists) {
        throw Errors.notFound(this.collectionName, id);
      }

      const updatedPayload = {
        ...partialData,
        updatedAt: new Date(),
      };

      await docRef.set(updatedPayload, { merge: true });

      const updatedDoc = await docRef.get();
      const result = { id: updatedDoc.id, ...updatedDoc.data() } as T;
      return this.schema ? this.schema.parse(result) : result;
    } catch (err: any) {
      if (err?.message?.includes('credentials') || err?.message?.includes('NO_ADC_FOUND') || err?.code === 'UNAUTHENTICATED') {
        this.useMemFallback = true;
        return this.update(id, partialData);
      }
      throw err;
    }
  }

  /**
   * Delete document by ID
   */
  async delete(id: string): Promise<boolean> {
    if (this.useMemFallback) {
      const store = getMemStore(this.collectionName);
      if (!store.has(id)) throw Errors.notFound(this.collectionName, id);
      store.delete(id);
      return true;
    }

    try {
      const docRef = this.collectionRef.doc(id);
      const existing = await docRef.get();

      if (!existing.exists) {
        throw Errors.notFound(this.collectionName, id);
      }

      await docRef.delete();
      return true;
    } catch (err: any) {
      if (err?.message?.includes('credentials') || err?.message?.includes('NO_ADC_FOUND') || err?.code === 'UNAUTHENTICATED') {
        this.useMemFallback = true;
        return this.delete(id);
      }
      throw err;
    }
  }

  /**
   * Execute in a Firestore transaction
   */
  async runTransaction<R>(updateFunction: (transaction: Transaction) => Promise<R>): Promise<R> {
    return this.db.runTransaction(updateFunction);
  }
}
