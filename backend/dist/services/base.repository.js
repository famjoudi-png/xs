/**
 * Base Firestore Repository
 * Implements standard CRUD, querying, pagination, batching, and transactions
 * with strong TypeScript typing and Zod schema validation.
 */
import { getAdminDb } from '../config/firebase.js';
import { Errors } from '../middleware/errorHandler.js';
export class BaseRepository {
    collectionName;
    schema;
    constructor(collectionName, schema) {
        this.collectionName = collectionName;
        this.schema = schema;
    }
    get db() {
        return getAdminDb();
    }
    get collectionRef() {
        return this.db.collection(this.collectionName);
    }
    /**
     * Create a new document with an optional custom ID
     */
    async create(data) {
        const docId = data.id || this.collectionRef.doc().id;
        const now = new Date();
        const record = {
            ...data,
            id: docId,
            createdAt: now,
            updatedAt: now,
        };
        const validated = this.schema ? this.schema.parse(record) : record;
        await this.collectionRef.doc(docId).set(validated);
        return validated;
    }
    /**
     * Find document by ID
     */
    async findById(id) {
        const snapshot = await this.collectionRef.doc(id).get();
        if (!snapshot.exists) {
            return null;
        }
        const data = { id: snapshot.id, ...snapshot.data() };
        return this.schema ? this.schema.parse(data) : data;
    }
    /**
     * Find document by ID or throw 404
     */
    async findByIdOrThrow(id) {
        const item = await this.findById(id);
        if (!item) {
            throw Errors.notFound(this.collectionName, id);
        }
        return item;
    }
    /**
     * Query multiple documents with filtering, ordering, and pagination
     */
    async findMany(options = {}) {
        let query = this.collectionRef;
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
        const data = snapshot.docs.map((doc) => {
            const docData = { id: doc.id, ...doc.data() };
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
    async update(id, partialData) {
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
        const result = { id: updatedDoc.id, ...updatedDoc.data() };
        return this.schema ? this.schema.parse(result) : result;
    }
    /**
     * Delete document by ID
     */
    async delete(id) {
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
    async runTransaction(updateFunction) {
        return this.db.runTransaction(updateFunction);
    }
}
//# sourceMappingURL=base.repository.js.map