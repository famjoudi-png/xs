/**
 * X Studio AI — Provider Types & AI Interface (Phase 6)
 *
 * The Application Layer depends ONLY on these types. Providers (Qwen local,
 * future Gemini, …) implement `AIProvider` and are selected via the registry —
 * switching providers must NEVER require rewriting the app/route layer.
 *
 * Server-only.
 */

/** Capabilities a provider may declare. Only `text` is required today. */
export type AICapability =
  | 'text'
  | 'streaming'
  | 'tools'
  | 'vision'
  | 'embeddings'
  | 'reasoning'
  | 'long-context'
  | 'audio';

export interface AIMessage {
  role: 'system' | 'user' | 'assistant';
  content: string;
}

export interface AIRequest {
  /** Logical model name override (provider default is used when omitted). */
  model?: string;
  messages: AIMessage[];
  temperature?: number;
  /** Optional external timeout override (overrides provider default). */
  timeoutMs?: number;
  /** Optional external abort (e.g. a per-request deadline from the caller). */
  signal?: AbortSignal;
}

export interface AIUsage {
  promptTokens?: number;
  completionTokens?: number;
  totalTokens?: number;
}

export interface AIResponse {
  content: string;
  /** Provider id, e.g. "qwen-local" */
  provider: string;
  /** Logical model actually used, e.g. "qwen3-local" → qwen2.5:3b-instruct */
  model: string;
  finishReason?: string;
  usage?: AIUsage;
}

export interface AIProvider {
  readonly id: string;
  readonly name: string;
  readonly capabilities: AICapability[];
  generate(request: AIRequest): Promise<AIResponse>;
}

/** Typed provider failure — surfaces a safe message + HTTP status to callers. */
export class AIProviderError extends Error {
  readonly statusCode: number;
  constructor(message: string, statusCode = 502) {
    super(message);
    this.name = 'AIProviderError';
    this.statusCode = statusCode;
  }
}

/** Timeout / connectivity failure (HTTP 504). */
export class AIProviderTimeoutError extends AIProviderError {
  constructor(message: string) {
    super(message, 504);
    this.name = 'AIProviderTimeoutError';
  }
}