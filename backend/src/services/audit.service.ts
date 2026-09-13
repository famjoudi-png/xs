/**
 * Audit Logging Service
 * Records all significant platform mutations with actor information, IP, and changes.
 */

import { BaseRepository } from './base.repository.js';
import { auditLogSchema, type AuditLog } from '../models/schemas.js';
import { Collections } from '../utils/constants.js';
import { logger } from '../config/logger.js';

export interface RecordAuditParams {
  userId: string;
  userEmail?: string;
  action: AuditLog['action'];
  entity: string;
  entityId: string;
  changes?: Record<string, unknown>;
  ipAddress?: string;
}

export class AuditService extends BaseRepository<AuditLog> {
  constructor() {
    super(Collections.AUDIT_LOGS, auditLogSchema);
  }

  /**
   * Record an audit event asynchronously without blocking caller
   */
  async log(params: RecordAuditParams): Promise<AuditLog> {
    try {
      const entry = await this.create({
        ...params,
        timestamp: new Date(),
      });
      logger.info(`📝 AuditLog: [${params.action}] on ${params.entity} (${params.entityId}) by ${params.userEmail || params.userId}`);
      return entry;
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : String(err);
      logger.error(`Failed to record audit log: ${message}`, { params });
      throw err;
    }
  }

  /**
   * Query recent audit logs for an entity
   */
  async getEntityLogs(entity: string, entityId: string, limit = 50) {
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
