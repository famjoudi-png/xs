/**
 * Audit Logging Service
 * Records all significant platform mutations with actor information, IP, and changes.
 */
import { BaseRepository } from './base.repository.js';
import { auditLogSchema } from '../models/schemas.js';
import { Collections } from '../utils/constants.js';
import { logger } from '../config/logger.js';
export class AuditService extends BaseRepository {
    constructor() {
        super(Collections.AUDIT_LOGS, auditLogSchema);
    }
    /**
     * Record an audit event asynchronously without blocking caller
     */
    async log(params) {
        try {
            const entry = await this.create({
                ...params,
                timestamp: new Date(),
            });
            logger.info(`📝 AuditLog: [${params.action}] on ${params.entity} (${params.entityId}) by ${params.userEmail || params.userId}`);
            return entry;
        }
        catch (err) {
            const message = err instanceof Error ? err.message : String(err);
            logger.error(`Failed to record audit log: ${message}`, { params });
            throw err;
        }
    }
    /**
     * Query recent audit logs for an entity
     */
    async getEntityLogs(entity, entityId, limit = 50) {
        return this.findMany({
            filters: [
                { field: 'entity', op: '==', value: entity },
                { field: 'entityId', op: '==', value: entityId },
            ],
            orderBy: { field: 'timestamp', direction: 'desc' },
            limit,
        });
    }
}
export const auditService = new AuditService();
//# sourceMappingURL=audit.service.js.map