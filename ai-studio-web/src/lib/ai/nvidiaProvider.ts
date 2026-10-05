/**
 * X Studio AI — NVIDIA Build Provider (Phase 22)
 *
 *   NvidiaBuildProvider ──► NVIDIA Build API (OpenAI-compatible)
 *
 * Free tier with API key from NVIDIA Build (https://build.nvidia.com).
 * Follows the exact same pattern as QwenLocalProvider for consistency.
 *
 * Environment variables (from .env):
 *   NVIDIA_API_KEY        — API key from NVIDIA Build
 *   NVIDIA_BASE_URL       — Default: https://integrate.api.nvidia.com/v1
 *   GEN_MODEL             — Primary model (default: moonshotai/kimi-k3)
 *   GEN_FALLBACKS         — Comma-separated fallback models
 *   AI_TIMEOUT_MS         — Request timeout (default: 180000ms)
 */

import {
  AIProvider,
  AIRequest,
  AIResponse,
  AICapability,
  AIProviderError,
  AIProviderTimeoutError,
} from './providerTypes';

interface NvidiaChoice {
  message?: { content?: string };
  finish_reason?: string;
}

interface NvidiaResponse {
  choices?: NvidiaChoice[];
  usage?: { prompt_tokens?: number; completion_tokens?: number; total_tokens?: number };
}

export interface NvidiaBuildProviderOptions {
  /** NVIDIA Build API endpoint (default = env NVIDIA_BASE_URL or https://integrate.api.nvidia.com/v1). */
  endpoint?: string;
  /** Model name sent to the provider (default = env GEN_MODEL or "moonshotai/kimi-k3"). */
  model?: string;
  /**
   * Ordered fallback models tried when the primary model is rate-limited (429)
   * or the server errors (5xx). Default = env GEN_FALLBACKS (comma-separated).
   */
  fallbackModels?: string[];
  /** Request timeout in ms (default 180_000). */
  timeoutMs?: number;
}

export class NvidiaBuildProvider implements AIProvider {
  readonly id = 'nvidia-build';
  readonly name = 'NVIDIA Build (free tier, OpenAI-compatible)';
  readonly capabilities: AICapability[] = ['text', 'reasoning', 'long-context'];

  private readonly endpoint: string;
  private readonly model: string;
  private readonly fallbackModels: string[];
  private readonly timeoutMs: number;

  constructor(opts: NvidiaBuildProviderOptions = {}) {
    this.endpoint =
      opts.endpoint ??
      process.env.NVIDIA_BASE_URL ??
      'https://integrate.api.nvidia.com/v1/chat/completions';
    this.model =
      opts.model ?? process.env.GEN_MODEL ?? 'moonshotai/kimi-k3';
    this.fallbackModels =
      opts.fallbackModels ??
      (process.env.GEN_FALLBACKS ?? '')
        .split(',')
        .map((m) => m.trim())
        .filter(Boolean);
    this.timeoutMs = opts.timeoutMs ?? (Number(process.env.AI_TIMEOUT_MS) || 180_000);
  }

  /**
   * §8-3 (Phase 22): model-level failover. 429 rate limits and 5xx server
   * errors move to the next model in the chain; auth / bad-request failures
   * are model-independent and fail fast.
   */
  private static isRetryableModelError(status: number): boolean {
    return status === 429 || status === 500 || status === 502 || status === 503 || status === 504;
  }

  async generate(request: AIRequest): Promise<AIResponse> {
    const primaryModel = request.model ?? this.model;
    const models = [primaryModel, ...this.fallbackModels.filter((m) => m !== primaryModel)];

    let lastError: AIProviderError | null = null;
    for (const model of models) {
      try {
        return await this.generateWithModel(model, request);
      } catch (err) {
        if (err instanceof AIProviderError && NvidiaBuildProvider.isRetryableModelError(err.statusCode)) {
          lastError = err;
          continue;
        }
        throw err;
      }
    }
    throw lastError ?? new AIProviderError('NVIDIA Build provider: every model in the chain failed.', 502);
  }

  private async generateWithModel(model: string, request: AIRequest): Promise<AIResponse> {
    const timeoutMs = request.timeoutMs ?? this.timeoutMs;
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), timeoutMs);

    const apiKey = process.env.NVIDIA_API_KEY;
    if (!apiKey) {
      throw new AIProviderError('NVIDIA_API_KEY not set in environment', 500);
    }

    try {
      const response = await fetch(this.endpoint, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${apiKey}`,
        },
        body: JSON.stringify({
          model,
          messages: request.messages,
          temperature: request.temperature ?? 0.7,
          stream: false,
        }),
        signal: request.signal ?? controller.signal,
      });

      if (!response.ok) {
        const errText = await response.text().catch(() => '');
        throw new AIProviderError(
          `NVIDIA Build API error (${response.status}) [model=${model}]: ${errText || response.statusText}`,
          response.status >= 400 && response.status < 600 ? response.status : 502,
        );
      }

      const data = (await response.json()) as NvidiaResponse;
      const content = data?.choices?.[0]?.message?.content;

      if (typeof content !== 'string') {
        throw new AIProviderError('Unexpected response shape from NVIDIA Build provider.', 502);
      }

      return {
        content,
        provider: this.id,
        model,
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
          `Request to NVIDIA Build provider (model=${model}) timed out after ${Math.round(timeoutMs / 1000)} seconds.`,
        );
      }
      throw new AIProviderError(`Failed to reach NVIDIA Build provider: ${e ? e.message : String(err)}`, 502);
    } finally {
      clearTimeout(timeoutId);
    }
  }
}