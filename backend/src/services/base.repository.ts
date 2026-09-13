/**
 * Base Firestore Repository
 * Implements standard CRUD, querying, pagination, batching, and transactions
 * with strong TypeScript typing and Zod schema validation.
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

export class BaseRepository<T extends { id: string }> {
  protected collectionName: string;
  protected schema?: ZodType<T, any, any>;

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
    const docId = data.id || this.collectionRef.doc().id;
    const now = new Date();

    const record = {
      ...data,
      id: docId,
      createdAt: now,
      updatedAt: now,
    } as unknown as T;

    const validated = this.schema ? this.schema.parse(record) : record;

    await this.collectionRef.doc(docId).set(validated);
    return validated;
  }

  /**
   * Find document by ID
   */
  async findById(id: string): Promise<T | null> {
    const snapshot = await this.collectionRef.doc(id).get();
    if (!snapshot.exists) {
      return null;
    }
    const data = { id: snapshot.id, ...snapshot.data() } as T;
    return this.schema ? this.schema.parse(data) : data;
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

    const page = Math.max(1, options.page || 1);
    const limit = Math.min(100, Math.max(1, options.limit || 20));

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
  }

  /**
   * Update document by ID
   */
  async update(id: string, partialData: Partial<Omit<T, 'id' | 'createdAt'>>): Promise<T> {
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
  }

  /**
   * Delete document by ID
   */
  async delete(id: string): Promise<boolean> {
    const docRef = this.collectionRef.doc(id);
    const existing = await docRef.get();

    if (!existing.exists) {
      throw Errors.notFound(this.collectionName, id);
    }

    await docRef.delete();
    return true;
  }

  /**
   * Execute in a Firestore transaction
   */
  async runTransaction<R>(updateFunction: (transaction: Transaction) => Promise<R>): Promise<R> {
    return this.db.runTransaction(updateFunction);
  }
}
