/**
 * X Studio AI — Tools Layer Types (Phase 9)
 *
 * Tool abstraction for the Orchestrator. Every tool declares:
 *   - stable id + bilingual metadata (fa/en)
 *   - a permission level (READ_ONLY | SAFE_ACTION | WRITE)
 *   - its own timeout budget
 *
 * Security rules enforced at this layer:
 *   - No eval, no Function constructor, no shell, no fs writes.
 *   - Permission is enforced at execution time (not just typed).
 *   - Timeout REALLY terminates the awaiting caller (Promise race + reject).
 *   - All failures degrade gracefully via ToolResult, never crash the request.
 */

export type ToolPermission = 'READ_ONLY' | 'SAFE_ACTION' | 'WRITE';

export interface ToolMetadata {
  /** Stable unique id, e.g. "calculator". */
  id: string;
  nameEn: string;
  nameFa: string;
  description: string;
  permission: ToolPermission;
  /** Deterministic execution timeout budget in ms. */
  timeoutMs: number;
}

export interface ToolContext {
  /** Permissions the CALLER allows for this execution (enforced, not advisory). */
  allowedPermissions: ToolPermission[];
  /** Optional hard cap override (must not exceed the tool's own budget). */
  timeoutMs?: number;
  /** Optional abort signal propagated to network-backed tools. */
  signal?: AbortSignal;
}

export interface ToolOutput {
  /** Primary value (already structured/validated). */
  value: unknown;
  /** Human-readable rendering for prompt injection. */
  display: string;
}

export interface ToolResult {
  ok: boolean;
  toolId: string;
  /** Present when ok === true. */
  value?: unknown;
  /** Human-readable rendering (safe for prompt injection). */
  display?: string;
  /** Present when ok === false — machine-readable error code. */
  errorCode?:
    | 'TOOL_NOT_FOUND'
    | 'PERMISSION_DENIED'
    | 'TOOL_TIMEOUT'
    | 'INVALID_INPUT'
    | 'EXECUTION_ERROR';
  /** Present when ok === false — human-readable message. */
  error?: string;
  /** Wall-clock execution time in ms. */
  durationMs: number;
}

export interface Tool<In = unknown, Out = ToolOutput> extends ToolMetadata {
  execute(input: In, ctx: ToolContext): Promise<Out>;
}

export class ToolError extends Error {
  readonly code: ToolResult['errorCode'];
  constructor(code: ToolResult['errorCode'], message: string) {
    super(message);
    this.name = 'ToolError';
    this.code = code;
  }
}

export class ToolPermissionError extends ToolError {
  constructor(message: string) {
    super('PERMISSION_DENIED', message);
    this.name = 'ToolPermissionError';
  }
}

export class ToolTimeoutError extends ToolError {
  constructor(message: string) {
    super('TOOL_TIMEOUT', message);
    this.name = 'ToolTimeoutError';
  }
}
