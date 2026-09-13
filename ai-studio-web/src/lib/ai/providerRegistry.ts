/**
 * X Studio AI — Provider Registry / Factory (Phase 6)
 *
 * Central place for provider selection. The active provider is chosen by the
 * single env var `AI_PROVIDER` (default: "qwen-local"). The registry is
 * extensible: future providers register their constructor here and become
 * selectable — the application/route layer never changes.
 *
 * Fallback is intentionally structural: primary provider failure is surfaced
 * through typed AIProviderError (see route.ts error mapping). A second provider
 * can be added later via `registerProvider` + an env-driven fallback.
 */
import { AIProvider } from './providerTypes';
import { QwenLocalProvider } from './qwenLocalProvider';

type AIProviderConstructor = new () => AIProvider;

const registry: Record<string, AIProviderConstructor> = {
  'qwen-local': QwenLocalProvider,
};

let singleton: AIProvider | null = null;

/** Returns the active provider (lazy singleton). */
export function getAIProvider(): AIProvider {
  if (!singleton) {
    const id = getActiveProviderId();
    const Ctor = registry[id];
    if (!Ctor) {
      throw new Error(`Unknown AI provider '${id}'. Available: ${listProviders().join(', ')}`);
    }
    singleton = new Ctor();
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