/**
 * X Studio AI — Persian RAG Provider «هِژی» (Phase 22 / G3)
 *
 * Provider adapter for the standalone Persian RAG agent. The agent endpoint
 * is configured with PERSIAN_RAG_ENDPOINT. If it is missing or unreachable,
 * a typed AIProviderError is thrown so the registry failover chain can use
 * AI_FALLBACK_PROVIDER (e.g. qwen-local).
 *
 * Agent request:  { query, history, messages, model, temperature, stream:false }
 * Accepted reply: { answer|javab|content } or OpenAI-compatible choices[].
 */
import {
  AIProvider,
  AIRequest,
  AIResponse,
  AICapability,
  AIProviderError,
  AIProviderTimeoutError,
} from './providerTypes';

export interface PersianRagProviderOptions {
  endpoint?: string;
  model?: string;
  timeoutMs?: number;
}

interface AgentResponse {
  answer?: string;
  javab?: string;
  content?: string;
  model?: string;
  choices?: Array<{ message?: { content?: string }; finish_reason?: string }>;
  usage?: { prompt_tokens?: number; completion_tokens?: number; total_tokens?: number };
}

export class PersianRagProvider implements AIProvider {
  readonly id = 'persian-rag';
  readonly name = 'Persian RAG (هِژی)';
  readonly capabilities: AICapability[] = ['text', 'reasoning'];

  private readonly endpoint?: string;
  private readonly model: string;
  private readonly timeoutMs: number;

  constructor(opts: PersianRagProviderOptions = {}) {
    this.endpoint = opts.endpoint ?? process.env.PERSIAN_RAG_ENDPOINT;
    this.model = opts.model ?? process.env.PERSIAN_RAG_MODEL ?? 'persian-rag-agent';
    this.timeoutMs = opts.timeoutMs ?? (Number(process.env.AI_TIMEOUT_MS) || 180_000);
  }

  async generate(request: AIRequest): Promise<AIResponse> {
    if (!this.endpoint) {
      throw new AIProviderError(
        'PERSIAN_RAG_ENDPOINT is not configured; Persian RAG agent is unavailable.',
        503,
      );
    }

    const timeoutMs = request.timeoutMs ?? this.timeoutMs;
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), timeoutMs);
    const lastUserMessage = [...request.messages].reverse().find((m) => m.role === 'user');
    const query = lastUserMessage?.content ?? '';

    try {
      const response = await fetch(this.endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          query,
          history: request.messages.slice(0, -1),
          messages: request.messages,
          model: request.model ?? this.model,
          temperature: request.temperature ?? 0.2,
          stream: false,
        }),
        signal: request.signal ?? controller.signal,
      });

      if (!response.ok) {
        const errText = await response.text().catch(() => '');
        throw new AIProviderError(
          `Persian RAG agent error (${response.status}): ${errText || response.statusText}`,
          response.status >= 400 && response.status < 600 ? response.status : 502,
        );
      }

      const data = (await response.json()) as AgentResponse;
      const content = data.answer ?? data.javab ?? data.content ?? data.choices?.[0]?.message?.content;
      if (typeof content !== 'string' || content.trim().length === 0) {
        throw new AIProviderError('Unexpected response shape from Persian RAG agent.', 502);
      }

      return {
        content,
        provider: this.id,
        model: request.model ?? data.model ?? this.model,
        finishReason: data.choices?.[0]?.finish_reason,
        usage: data.usage
          ? {
              promptTokens: data.usage.prompt_tokens,
              completionTokens: data.usage.completion_tokens,
              totalTokens: data.usage.total_tokens,
            }
          : undefined,
      };
    } catch (err) {
      if (err instanceof AIProviderError) throw err;
      const e = err as Error;
      if (e?.name === 'AbortError') {
        throw new AIProviderTimeoutError(
          `Request to Persian RAG agent timed out after ${Math.round(timeoutMs / 1000)} seconds.`,
        );
      }
      throw new AIProviderError(`Failed to reach Persian RAG agent: ${e?.message ?? String(err)}`, 502);
    } finally {
      clearTimeout(timeoutId);
    }
  }
}
