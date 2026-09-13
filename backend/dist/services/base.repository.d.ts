/**
 * Base Firestore Repository
 * Implements standard CRUD, querying, pagination, batching, and transactions
 * with strong TypeScript typing and Zod schema validation.
 */
import type { Firestore, DocumentData, Transaction } from 'firebase-admin/firestore';
import type { ZodType } from 'zod';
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
export declare class BaseRepository<T extends {
    id: string;
}> {
    protected collectionName: string;
    protected schema?: ZodType<T, any, any>;
    constructor(collectionName: string, schema?: ZodType<T, any, any>);
    protected get db(): Firestore;
    protected get collectionRef(): FirebaseFirestore.CollectionReference<DocumentData, DocumentData>;
    /**
     * Create a new document with an optional custom ID
     */
    create(data: Omit<T, 'id' | 'createdAt' | 'updatedAt'> & {
        id?: string;
    }): Promise<T>;
    /**
     * Find document by ID
     */
    findById(id: string): Promise<T | null>;
    /**
     * Find document by ID or throw 404
     */
    findByIdOrThrow(id: string): Promise<T>;
    /**
     * Query multiple documents with filtering, ordering, and pagination
     */
    findMany(options?: QueryOptions): Promise<PaginatedResult<T>>;
    /**
     * Update document by ID
     */
    update(id: string, partialData: Partial<Omit<T, 'id' | 'createdAt'>>): Promise<T>;
    /**
     * Delete document by ID
     */
    delete(id: string): Promise<boolean>;
    /**
     * Execute in a Firestore transaction
     */
    runTransaction<R>(updateFunction: (transaction: Transaction) => Promise<R>): Promise<R>;
}
//# sourceMappingURL=base.repository.d.ts.map