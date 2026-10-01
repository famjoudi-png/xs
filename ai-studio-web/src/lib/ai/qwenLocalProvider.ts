/**
 * X Studio AI — Local Qwen Provider (Phase 6)
 *
 *   QwenLocalProvider ──► Ollama OpenAI-compatible API (/v1/chat/completions)
 *
 * Wraps the previous hard-coded fetch behaviour (endpoint, model, timeout,
 * error mapping) so the route layer no longer depends on it directly.
 * Behaviour is identical to Phases 1–5:
 *   - default model : qwen3:8b (overridable via AI_MODEL)
 *   - timeout       : 180s (overridable per request)
 *   - exact same error statuses: 504 on timeout, provider status on HTTP error
 *
 * No paid API, no API key — only a local OpenAI-compatible endpoint is used.
 * Endpoint / model are configurable via env (AI_ENDPOINT, AI_MODEL) or options.
 *
 * NOTE: the endpoint/model defaults here MUST stay in sync with the ones the
 * Express platform uses in `web/server/config.js` (ai.defaultModel) and with
 * `start-all.bat`. A previous drift (this file said qwen2.5:3b-instruct while
 * the installed Ollama only had qwen3:8b) made POST /api/ai fail with HTTP 404.
 * See PROJECT_DEVELOPMENT_REPORT.md §5 (P0-3).
 */
import {
  AIProvider,
  AIRequest,
  AIResponse,
  AICapability,
  AIProviderError,
  AIProviderTimeoutError,
} from './providerTypes';

interface QwenLiteLLMChoice {
  message?: { content?: string };
  finish_reason?: string;
}

interface QwenLiteLLMResponse {
  choices?: QwenLiteLLMChoice[];
  usage?: { prompt_tokens?: number; completion_tokens?: number; total_tokens?: number };
}

export interface QwenLocalProviderOptions {
  /** OpenAI-compatible endpoint (default = env AI_ENDPOINT or Ollama :11434). */
  endpoint?: string;
  /** Model name sent to the provider (default = env AI_MODEL or "qwen3:8b"). */
  model?: string;
  /** Request timeout in ms (default 180_000). */
  timeoutMs?: number;
}

export class QwenLocalProvider implements AIProvider {
  readonly id = 'qwen-local';
  readonly name = 'Local Qwen (Ollama, OpenAI-compatible)';
  readonly capabilities: AICapability[] = ['text', 'reasoning'];

  private readonly endpoint: string;
  private readonly model: string;
  private readonly timeoutMs: number;

  constructor(opts: QwenLocalProviderOptions = {}) {
    this.endpoint =
      opts.endpoint ??
      process.env.AI_ENDPOINT ??
      'http://localhost:11434/v1/chat/completions';
    this.model =
      opts.model ?? process.env.AI_MODEL ?? 'qwen3:8b';
    this.timeoutMs = opts.timeoutMs ?? (Number(process.env.AI_TIMEOUT_MS) || 180_000);
  }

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
          `AI provider error (${response.status}): ${errText || response.statusText}`,
          response.status >= 400 && response.status < 600 ? response.status : 502,
        );
      }

      const data = (await response.json()) as QwenLiteLLMResponse;
      const content = data?.choices?.[0]?.message?.content;

      if (typeof content !== 'string') {
        throw new AIProviderError('Unexpected response shape from provider.', 502);
      }

      return {
        content,
        provider: this.id,
        model: request.model ?? this.model,
        finishReason: data?.choices?.[0]?.finish_reason,
        usage: data?.usage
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
      if (e && e.name === 'AbortError') {
        throw new AIProviderTimeoutError(
          `Request to provider timed out after ${Math.round(timeoutMs / 1000)} seconds.`,
        );
      }
      throw new AIProviderError(`Failed to reach provider: ${e ? e.message : String(err)}`, 502);
    } finally {
      clearTimeout(timeoutId);
    }
  }
}