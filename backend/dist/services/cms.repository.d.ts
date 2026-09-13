/**
 * CMS Repository
 * Handles dynamic content schemas, records, validation, and publishing lifecycle.
 */
import { BaseRepository } from './base.repository.js';
import { type CMSSchema, type CMSRecord } from '../models/schemas.js';
export declare class CMSSchemaRepository extends BaseRepository<CMSSchema> {
    constructor();
    findBySlug(slug: string): Promise<CMSSchema | null>;
    findBySlugOrThrow(slug: string): Promise<CMSSchema>;
}
export declare class CMSRecordRepository extends BaseRepository<CMSRecord> {
    constructor();
    findBySchemaSlug(schemaSlug: string, status?: CMSRecord['status'], page?: number, limit?: number): Promise<import("../utils/helpers.js").PaginatedResult<{
        status: "draft" | "archived" | "review" | "published";
        data: Record<string, unknown>;
        id: string;
        createdAt: Date;
        updatedAt: Date;
        version: number;
        schemaSlug: string;
        slug?: string | undefined;
        publishedAt?: Date | undefined;
        authorId?: string | undefined;
    }>>;
    findByRecordSlug(schemaSlug: string, slug: string): Promise<CMSRecord | null>;
    updateStatus(id: string, status: CMSRecord['status']): Promise<CMSRecord>;
    publishRecord(id: string): Promise<CMSRecord>;
    /**
     * Validate content record payload against schema field requirements
     */
    validateAgainstSchema(schema: CMSSchema, data: Record<string, unknown>): string[];
}
export declare const cmsSchemaRepository: CMSSchemaRepository;
export declare const cmsRecordRepository: CMSRecordRepository;
//# sourceMappingURL=cms.repository.d.ts.map