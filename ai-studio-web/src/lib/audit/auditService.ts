/**
 * X Studio — Security & Operations Audit Service (Phase 13.1)
 *
 * Immutable, strongly-typed audit trail persistence and secret sanitization.
 */

import fs from 'fs';
import path from 'path';

export type AuditActionResult = 'SUCCESS' | 'FAILURE' | 'DENIED';

export type AuditActionType =
  | 'USER_CREATED'
  | 'USER_UPDATED'
  | 'ROLE_CHANGED'
  | 'KNOWLEDGE_CREATED'
  | 'KNOWLEDGE_UPDATED'
  | 'KNOWLEDGE_DELETED'
  | 'TOOL_ENABLED'
  | 'TOOL_DISABLED'
  | 'TOOL_CONFIG_CHANGED'
  | 'AI_CONFIG_CHANGED'
  | 'CONVERSATION_DELETED'
  | 'CONVERSATION_RENAMED'
  | 'SETTING_CHANGED'
  | 'FEATURE_FLAG_CHANGED'
  | 'AUTHORIZATION_DENIED'
  | 'SECURITY_EVENT';

export interface AuditEvent {
  id: string;
  timestamp: string;
  userId: string;
  action: AuditActionType;
  resource: string;
  resourceId?: string;
  result: AuditActionResult;
  details?: string;
  metadata?: Record<string, unknown>;
}

const SENSITIVE_KEYS = [
  'password',
  'passkey',
  'secret',
  'token',
  'apiKey',
  'api_key',
  'authorization',
  'cred',
  'credentials',
];

/**
 * Sanitizes metadata to prevent secrets/tokens from being written to audit logs.
 */
export function sanitizeAuditMetadata(
  meta: Record<string, unknown> | undefined,
): Record<string, unknown> | undefined {
  if (!meta || typeof meta !== 'object') return meta;

  const sanitized: Record<string, unknown> = {};

  for (const [key, value] of Object.entries(meta)) {
    const isSensitive = SENSITIVE_KEYS.some((k) =>
      key.toLowerCase().includes(k.toLowerCase()),
    );

    if (isSensitive) {
      sanitized[key] = '[REDACTED]';
    } else if (value && typeof value === 'object' && !Array.isArray(value)) {
      sanitized[key] = sanitizeAuditMetadata(value as Record<string, unknown>);
    } else {
      sanitized[key] = value;
    }
  }

  return sanitized;
}

// Memory fallback store
let memoryLogs: AuditEvent[] = [];

function getStoreFilePath(): string {
  /**
   * Dedicated on-disk location for the AI audit trail.
   *
   * IMPORTANT — this must NOT be `web/data/store.json`. That file is the Express
   * platform's LIVE JSON database (leads, projects, invoices, settings) and this
   * function performs a **read-modify-write of the whole file**, so every audit
   * event raised inside the Next.js app (including by its own test suites) used
   * to rewrite the platform database and leave the repository dirty.
   *
   * Override with AI_AUDIT_STORE_PATH when a custom location is needed.
   * See PROJECT_DEVELOPMENT_REPORT.md §5 (P0-1 class defect, fixed in R1).
   */
  return (
    process.env.AI_AUDIT_STORE_PATH ??
    path.resolve(process.cwd(), '.ai-memory/audit.json')
  );
}

/**
 * Persists an AuditEvent to the AI audit store and memory.
 */
export async function logAuditEvent(params: {
  userId: string;
  action: AuditActionType;
  resource: string;
  resourceId?: string;
  result: AuditActionResult;
  details?: string;
  metadata?: Record<string, unknown>;
}): Promise<AuditEvent> {
  const event: AuditEvent = {
    id: `audit-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
    timestamp: new Date().toISOString(),
    userId: params.userId || 'system',
    action: params.action,
    resource: params.resource,
    resourceId: params.resourceId,
    result: params.result,
    details: params.details || '',
    metadata: sanitizeAuditMetadata(params.metadata),
  };

  memoryLogs.unshift(event);
  if (memoryLogs.length > 200) memoryLogs.pop();

  // Persist to the AI audit store (never the platform database).
  try {
    const filePath = getStoreFilePath();
    fs.mkdirSync(path.dirname(filePath), { recursive: true });
    let store: { audit_logs?: unknown[] } = {};
    if (fs.existsSync(filePath)) {
      store = JSON.parse(fs.readFileSync(filePath, 'utf8')) as { audit_logs?: unknown[] };
    }
    if (!Array.isArray(store.audit_logs)) store.audit_logs = [];
    store.audit_logs.unshift({
      id: event.id,
      timestamp: event.timestamp,
      action: event.action,
      actor: event.userId,
      details: `${event.resource}: ${event.details} [${event.result}]`,
      metadata: event.metadata,
    });
    if (store.audit_logs.length > 200) store.audit_logs.length = 200;
    fs.writeFileSync(filePath, JSON.stringify(store, null, 2), 'utf8');
  } catch (err) {
    // Non-blocking file error fallback
    console.warn('[AuditService] File persistence warning:', err);
  }

  return event;
}

/**
 * Gets recent audit logs.
 */
export function getAuditLogs(limit: number = 50): AuditEvent[] {
  return memoryLogs.slice(0, limit);
}

/**
 * Clears memory logs (for testing purposes).
 */
export function clearAuditLogsForTesting(): void {
  memoryLogs = [];
}
