/**
 * Audit Logging Service
 * Records all significant platform mutations with actor information, IP, and changes.
 */
import { BaseRepository } from './base.repository.js';
import { type AuditLog } from '../models/schemas.js';
export interface RecordAuditParams {
    userId: string;
    userEmail?: string;
    action: AuditLog['action'];
    entity: string;
    entityId: string;
    changes?: Record<string, unknown>;
    ipAddress?: string;
}
export declare class AuditService extends BaseRepository<AuditLog> {
    constructor();
    /**
     * Record an audit event asynchronously without blocking caller
     */
    log(params: RecordAuditParams): Promise<AuditLog>;
    /**
     * Query recent audit logs for an entity
     */
    getEntityLogs(entity: string, entityId: string, limit?: number): Promise<import("../utils/helpers.js").PaginatedResult<{
        timestamp: Date;
        id: string;
        userId: string;
        action: "create" | "update" | "delete" | "login" | "logout" | "export" | "publish" | "advance_phase" | "role_change";
        entity: string;
        entityId: string;
        userEmail?: string | undefined;
        changes?: Record<string, unknown> | undefined;
        ipAddress?: string | undefined;
    }>>;
}
export declare const auditService: AuditService;
//# sourceMappingURL=audit.service.d.ts.map