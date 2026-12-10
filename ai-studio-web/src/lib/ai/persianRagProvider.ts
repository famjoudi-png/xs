
/**
 * X Studio — Persian RAG Agent (هِژی)
 *
 * Wrapper around the standalone Python LangGraph/RAG agent (agent.py).
 * Exposes a simple POST /api/ai/generate-style endpoint that forwards
 * the request to the local Gradio UI (python app.py) and returns the generated
 * Persian answer.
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
  /** HTTP endpoint for the Python agent (default = localhost:5000). */
  endpoint?: string;
  /** Model sent to the agent (default = env PERSIAN_AGENT_MODEL). */
  model?: string;
  /** Request timeout in ms (default = env AI_TIMEOUT_MS). */
  timeoutMs?: number;
}

export class PersianRagProvider implements AIProvider {
  readonly id = 'persian-rag';
  readonly name = 'Persian RAG (هِژی)';
  readonly capabilities: AICapability[] = ['text'];

  constructor(opts: PersianRagProviderOptions = {}) {
    this.endpoint =
      opts.endpoint ??
      process.env.PERSIAN_AGENT_ENDPOINT ??
      'http://localhost:5000';
    this.model =
      opts.model ??
      process.env.PERSIAN_AGENT_MODEL ??
      'qwen3:8b';
    this.timeoutMs = opts.timeoutMs ?? (Number(process.env.AI_TIMEOUT_MS || 180_000));
  }

  /**
   * Generate a response for the given request.
   * Sends a POST to the chosen endpoint with the request payload.
   */
  async generate(request: AIRequest): Promise<AIResponse> {
    const timeoutMs = request.timeoutMs ?? this.timeoutMs;
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), timeoutMs);

    try {
      const response = await fetch(this.endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          model: request.model ?? this.model,
          messages: request.messages,
          temperature: request.temperature ?? 0.7,
          stream: false,
        }),
        signal: request.signal ?? controller.signal,
      });

      if (!response.ok) {
        const errText = await response.text().catch(() => '');
        throw new AIProviderError(
          `Persian RAG provider error (${response.status}): ${errText || response.statusText}`,
          response.status >= 400 && response.status < 600 ? response.status : 502,
        );
      }

      const data = (await response.json()) as { choices?: any[]; usage?: any };
      const content = data?.choices?.[0]?.message?.content;

      if (typeof content !== 'string') {
        throw new AIProviderError('Unexpected response shape from Persian RAG provider.', 502);
      }

      return {
        content,
        provider: this.id,
        model: request.model ?? this.model,
        finishReason: data?.choices?.[0]?.finish_reason,
        usage: data?.usage
          ? { promptTokens: data.usage.prompt_tokens, completionTokens: data.usage.completion_tokens, totalTokens: data.usage.total_tokens }
          : undefined,
      };
    } catch (err) {
      if (err instanceof AIProviderError) throw err;

      const e = err as Error;
      if (e && e.name === 'AbortError') {
        throw new AIProviderTimeoutError(
          `Request to Persian RAG provider timed out after ${Math.round(timeoutMs / 1000)} seconds.`,
        );
      }
      throw new AIProviderError(`Failed to reach Persian RAG provider: ${e ? e.message : String(err)}`, 502);
    } finally {
      clearTimeout(timeoutId);
    }
  }
}