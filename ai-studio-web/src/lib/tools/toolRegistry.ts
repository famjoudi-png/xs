/**
 * X Studio AI — Tool Registry (Phase 9)
 *
 * Central, extensible registry. Enforcement happens HERE:
 *   - unknown tool        → TOOL_NOT_FOUND
 *   - permission mismatch → PERMISSION_DENIED (really enforced, not typed-only)
 *   - timeout             → Promise-race REJECT (real termination for the caller)
 *   - any failure         → executeSafe returns { ok:false, errorCode, error }
 *
 * Deterministic: no LLM involved in selection (see toolSelector.ts).
 */
import {
  Tool,
  ToolContext,
  ToolError,
  ToolPermissionError,
  ToolResult,
  ToolTimeoutError,
  ToolPermission,
  ToolMetadata,
} from './types';
import { calculatorTool } from './calculator';
import { webSearchTool } from './webSearchTool';

const registry = new Map<string, Tool<unknown, { value: unknown; display: string }>>();

function register(tool: Tool<unknown, { value: unknown; display: string }>): void {
  if (registry.has(tool.id)) {
    throw new ToolError('EXECUTION_ERROR', `Tool id already registered: ${tool.id}`);
  }
  registry.set(tool.id, tool);
}

/** Register the built-in Phase 9 tools. Idempotent-safe for tests (set overwrite). */
export function registerBuiltinTools(): void {
  registry.set(calculatorTool.id, calculatorTool as Tool<unknown, { value: unknown; display: string }>);
  registry.set(webSearchTool.id, webSearchTool as Tool<unknown, { value: unknown; display: string }>);
}

registerBuiltinTools();

export function listTools(): ToolMetadata[] {
  return [...registry.values()].map((t) => ({
    id: t.id,
    nameEn: t.nameEn,
    nameFa: t.nameFa,
    description: t.description,
    permission: t.permission,
    timeoutMs: t.timeoutMs,
  }));
}

export function getTool(id: string): Tool | undefined {
  return registry.get(id);
}

/** Promise-race timeout — the awaiting caller ALWAYS proceeds (real termination). */
function withTimeout<T>(promise: Promise<T>, timeoutMs: number, toolId: string): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const timer = setTimeout(() => {
      reject(new ToolTimeoutError(`Tool '${toolId}' timed out after ${timeoutMs}ms.`));
    }, timeoutMs);
    promise.then(
      (v) => { clearTimeout(timer); resolve(v); },
      (e) => { clearTimeout(timer); reject(e); },
    );
  });
}

const DEFAULT_ALLOWED: ToolPermission[] = ['READ_ONLY'];

/** Execute with permission + timeout enforcement. Throws typed ToolError on violation. */
export async function executeTool(
  toolId: string,
  input: unknown,
  ctx: Partial<ToolContext> = {},
): Promise<{ value: unknown; display: string }> {
  const tool = registry.get(toolId);
  if (!tool) throw new ToolError('TOOL_NOT_FOUND', `Unknown tool: ${toolId}`);
  const allowed = ctx.allowedPermissions ?? DEFAULT_ALLOWED;
  if (!allowed.includes(tool.permission)) {
    throw new ToolPermissionError(
      `Tool '${toolId}' requires ${tool.permission}; caller allows: ${allowed.join(', ')}`,
    );
  }
  const timeoutMs = Math.min(ctx.timeoutMs ?? tool.timeoutMs, tool.timeoutMs);
  const out = await withTimeout(
    tool.execute(input, { allowedPermissions: allowed, signal: ctx.signal }),
    timeoutMs,
    toolId,
  );
  return out;
}

/** Graceful execution — NEVER throws. Always returns a ToolResult. */
export async function executeToolSafe(
  toolId: string,
  input: unknown,
  ctx: Partial<ToolContext> = {},
): Promise<ToolResult> {
  const started = Date.now();
  try {
    const out = await executeTool(toolId, input, ctx);
    return {
      ok: true,
      toolId,
      value: out.value,
      display: out.display,
      durationMs: Date.now() - started,
    };
  } catch (err) {
    if (err instanceof ToolError) {
      return {
        ok: false,
        toolId,
        errorCode: err.code,
        error: err.message,
        durationMs: Date.now() - started,
      };
    }
    return {
      ok: false,
      toolId,
      errorCode: 'EXECUTION_ERROR',
      error: err instanceof Error ? err.message : String(err),
      durationMs: Date.now() - started,
    };
  }
}

/** Test hook: register a custom tool (e.g. slow/failing dummies). */
export function __registerTestTool(tool: Tool<unknown, { value: unknown; display: string }>): void {
  registry.set(tool.id, tool);
}
