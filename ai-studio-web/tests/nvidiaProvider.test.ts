// Phase 22 — NVIDIA Build Provider unit + isolation tests
// Run with: npx tsx tests/nvidiaProvider.test.ts
import {
  AIProvider,
  AIRequest,
  AIResponse,
  AICapability,
  AIProviderError,
} from '../src/lib/ai/providerTypes';
import {
  getAIProvider,
  setAIProvider,
  getActiveProviderId,
  listProviders,
  registerProvider,
  ChainedProvider,
} from '../src/lib/ai/providerRegistry';
import { NvidiaBuildProvider } from '../src/lib/ai/nvidiaProvider';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

/** Deterministic test-only provider that mimics NVIDIA Build behavior. */
class MockNvidiaProvider implements AIProvider {
  readonly id = 'mock-nvidia-build';
  readonly name = 'Mock NVIDIA Build (test only)';
  readonly capabilities: AICapability[] = ['text', 'reasoning', 'long-context'];

  async generate(request: AIRequest): Promise<AIResponse> {
    const last = request.messages[request.messages.length - 1];
    return {
      content: `NVIDIA-MOCK(${(last?.content ?? '').slice(0, 40)})`,
      provider: this.id,
      model: 'mock-nvidia-1',
      finishReason: 'stop',
    };
  }
}

/** Provider that always fails — proves typed error mapping. */
class FailingNvidiaProvider implements AIProvider {
  readonly id = 'failing-nvidia-build';
  readonly name = 'Failing NVIDIA Build (test only)';
  readonly capabilities: AICapability[] = ['text'];
  async generate(): Promise<AIResponse> {
    throw new AIProviderError('NVIDIA Build API unavailable', 503);
  }
}

async function run() {
  console.log('\n=== Phase 22 — NVIDIA Build Provider Tests ===\n');

  // Test A — Provider Registration & Discovery
  console.log('--- Test A: Provider Registration & Discovery ---');
  check('nvidia-build registered in registry', listProviders().includes('nvidia-build'));
  const nvidiaProvider = getAIProvider(); // This will fail if AI_PROVIDER=nvidia-build not set
  
  // Test with mock to verify interface compliance
  console.log('--- Test B: Interface Compliance (via mock) ---');
  registerProvider('mock-nvidia-build', MockNvidiaProvider);
  setAIProvider(new MockNvidiaProvider());
  const mock = getAIProvider();
  check('mock NVIDIA provider selected', mock.id === 'mock-nvidia-build');
  check('mock provider has text capability', mock.capabilities.includes('text'));
  check('mock provider has reasoning capability', mock.capabilities.includes('reasoning'));
  check('mock provider has long-context capability', mock.capabilities.includes('long-context'));

  const resp = await mock.generate({ messages: [{ role: 'user', content: 'Test NVIDIA provider' }] });
  check('deterministic mock content returned', resp.content.startsWith('NVIDIA-MOCK(Test NVIDIA provider)'));
  check('mock provider id in response', resp.provider === 'mock-nvidia-build');
  check('mock model in response', resp.model === 'mock-nvidia-1');

  // Test C — Typed error mapping through the SAME interface
  console.log('--- Test C: Typed provider error ---');
  registerProvider('failing-nvidia-build', FailingNvidiaProvider);
  setAIProvider(new FailingNvidiaProvider());
  try {
    await getAIProvider().generate({ messages: [{ role: 'user', content: 'x' }] });
    check('failing provider threw', false);
  } catch (e) {
    check('failing provider threw AIProviderError', e instanceof AIProviderError);
    check('error status 503 preserved', e instanceof AIProviderError && e.statusCode === 503);
  }

  // Restore the real provider (qwen-local by default)
  setAIProvider(null);
  check('real provider restored after reset', getAIProvider().id === 'qwen-local');

  // Test D — Model-level fallback inside NvidiaBuildProvider (GEN_FALLBACKS chain)
  console.log('--- Test D: Model fallback chain (GEN_FALLBACKS) ---');
  const realFetch = globalThis.fetch;
  const savedKey = process.env.NVIDIA_API_KEY;
  process.env.NVIDIA_API_KEY = 'test-key';
  const modelCalls: string[] = [];
  try {
    globalThis.fetch = (async (_url: unknown, init?: RequestInit) => {
      const body = JSON.parse(String(init?.body ?? '{}'));
      modelCalls.push(body.model);
      if (body.model === 'primary-model') {
        return new Response(JSON.stringify({ error: 'rate limited' }), { status: 429 });
      }
      return new Response(
        JSON.stringify({
          choices: [{ message: { content: 'OK from fallback model' }, finish_reason: 'stop' }],
        }),
        { status: 200 },
      );
    }) as typeof fetch;

    const chained = new NvidiaBuildProvider({
      model: 'primary-model',
      fallbackModels: ['fallback-model-a', 'fallback-model-b'],
    });
    const out = await chained.generate({ messages: [{ role: 'user', content: 'hello' }] });
    check('429 on primary falls back to the next model', out.content === 'OK from fallback model');
    check('chain tried exactly primary + first fallback', modelCalls.join(',') === 'primary-model,fallback-model-a');
    check('response reports the model that actually worked', out.model === 'fallback-model-a');

    // Test E — non-retryable errors fail fast (no model retries)
    console.log('--- Test E: Non-retryable auth error fails fast ---');
    modelCalls.length = 0;
    globalThis.fetch = (async (_url: unknown, init?: RequestInit) => {
      const body = JSON.parse(String(init?.body ?? '{}'));
      modelCalls.push(body.model);
      return new Response(JSON.stringify({ error: 'unauthorized' }), { status: 401 });
    }) as typeof fetch;
    try {
      await chained.generate({ messages: [{ role: 'user', content: 'hello' }] });
      check('401 fails fast (throws AIProviderError)', false);
    } catch (e) {
      check(
        '401 fails fast (throws AIProviderError)',
        e instanceof AIProviderError && e.statusCode === 401,
      );
      check('no model retries on auth error', modelCalls.length === 1);
    }
  } finally {
    globalThis.fetch = realFetch;
    if (savedKey === undefined) delete process.env.NVIDIA_API_KEY;
    else process.env.NVIDIA_API_KEY = savedKey;
  }

  // Test F — Provider-level failover chain (AI_FALLBACK_PROVIDER semantics)
  console.log('--- Test F: ChainedProvider (primary -> fallback provider) ---');
  class FailingPrimary implements AIProvider {
    readonly id = 'failing-primary';
    readonly name = 'Failing Primary (test only)';
    readonly capabilities: AICapability[] = ['text'];
    async generate(): Promise<AIResponse> {
      throw new AIProviderError('primary down (429)', 429);
    }
  }
  class BackupProvider implements AIProvider {
    readonly id = 'backup-provider';
    readonly name = 'Backup Provider (test only)';
    readonly capabilities: AICapability[] = ['text'];
    async generate(request: AIRequest): Promise<AIResponse> {
      return {
        content: `BACKUP(${request.messages[0]?.content ?? ''})`,
        provider: this.id,
        model: 'backup-model',
        finishReason: 'stop',
      };
    }
  }
  const chain = new ChainedProvider([new FailingPrimary(), new BackupProvider()]);
  const chainResp = await chain.generate({ messages: [{ role: 'user', content: 'failover' }] });
  check('chain falls back to the backup provider', chainResp.provider === 'backup-provider');
  check('chain returns the backup content', chainResp.content === 'BACKUP(failover)');

  // Test G — the chain surfaces the LAST typed error when every provider fails
  console.log('--- Test G: Chain failure surfaces last AIProviderError ---');
  const allFail = new ChainedProvider([new FailingPrimary(), new FailingNvidiaProvider()]);
  try {
    await allFail.generate({ messages: [{ role: 'user', content: 'x' }] });
    check('all-fail chain throws', false);
  } catch (e) {
    check(
      'all-fail chain throws the last AIProviderError',
      e instanceof AIProviderError && e.statusCode === 503,
    );
  }

  console.log(`\n--- Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) console.log('✅ All NVIDIA Build provider tests passed.');
  else { console.log('❌ FAILURES PRESENT'); process.exit(1); }
}

run();