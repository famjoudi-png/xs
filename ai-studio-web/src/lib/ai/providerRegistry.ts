/**
 * X Studio AI — Provider Registry / Factory (Phase 6 + Phase 22)
 *
 * Central place for provider selection. The active provider is chosen by the
 * single env var `AI_PROVIDER` (default: "qwen-local"). The registry is
 * extensible: future providers register their constructor here and become
 * selectable — the application/route layer never changes.
 *
 * Fallback is layered (Phase 22, §8-3 — "never depend on a single provider"):
 *   1. Model-level chain inside each provider (e.g. NVIDIA GEN_FALLBACKS).
 *   2. Provider-level chain via `AI_FALLBACK_PROVIDER` (e.g. "qwen-local") —
 *      a typed AIProviderError from the primary moves to the fallback
 *      provider; the last typed error is re-thrown when every layer fails.
 */
import { AIProvider, AIProviderError, AIRequest, AIResponse, AICapability } from './providerTypes';
import { QwenLocalProvider } from './qwenLocalProvider';
import { NvidiaBuildProvider } from './nvidiaProvider';
import { PersianRagProvider } from './persianRagProvider';

type AIProviderConstructor = new () => AIProvider;

const registry: Record<string, AIProviderConstructor> = {
  'qwen-local': QwenLocalProvider,
  'nvidia-build': NvidiaBuildProvider,
  'persian-rag': PersianRagProvider,
};

/**
 * Provider-level failover chain (Phase 22, §8-3): primary → fallback.
 * Tries each provider in order; typed AIProviderError failures move to the
 * next provider, and the LAST typed error is re-thrown when every provider
 * fails. Non-typed errors are surfaced immediately.
 */
export class ChainedProvider implements AIProvider {
  readonly id: string;
  readonly name: string;
  readonly capabilities: AICapability[];

  constructor(private readonly providers: AIProvider[]) {
    if (providers.length === 0) {
      throw new Error('ChainedProvider needs at least one provider.');
    }
    this.id = providers.map((p) => p.id).join('+');
    this.name = `Failover chain (${this.id})`;
    this.capabilities = providers[0].capabilities;
  }

  async generate(request: AIRequest): Promise<AIResponse> {
    let lastError: AIProviderError | null = null;
    for (const provider of this.providers) {
      try {
        return await provider.generate(request);
      } catch (err) {
        if (err instanceof AIProviderError) {
          lastError = err;
          continue;
        }
        throw err;
      }
    }
    throw lastError ?? new AIProviderError('Every provider in the failover chain failed.', 502);
  }
}

let singleton: AIProvider | null = null;

/** Returns the active provider (lazy singleton). */
export function getAIProvider(): AIProvider {
  if (!singleton) {
    const id = getActiveProviderId();
    const Ctor = registry[id];
    if (!Ctor) {
      throw new Error(`Unknown AI provider '${id}'. Available: ${listProviders().join(', ')}`);
    }
    const primary = new Ctor();
    // Phase 22 (§8-3): chain a fallback provider when AI_FALLBACK_PROVIDER
    // names a DIFFERENT registered provider (e.g. nvidia-build → qwen-local).
    const fallbackId = process.env.AI_FALLBACK_PROVIDER;
    const FallbackCtor = fallbackId && fallbackId !== id ? registry[fallbackId] : undefined;
    singleton = FallbackCtor ? new ChainedProvider([primary, new FallbackCtor()]) : primary;
  }
  return singleton;
}

/** Active provider id from the single central env var. */
export function getActiveProviderId(): string {
  return process.env.AI_PROVIDER ?? 'qwen-local';
}

/** Registered provider ids (for discovery / diagnostics). */
export function listProviders(): string[] {
  return Object.keys(registry);
}

/** Register an additional provider implementation (future providers / tests). */
export function registerProvider(id: string, Ctor: AIProviderConstructor): void {
  registry[id] = Ctor;
}

/** Override the active provider (used by isolation tests). Pass null to reset. */
export function setAIProvider(provider: AIProvider | null): void {
  singleton = provider;
}