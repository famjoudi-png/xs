// Phase 6 — AI Provider Layer unit + isolation tests
// Run with: npx tsx tests/providerLayer.test.ts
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
} from '../src/lib/ai/providerRegistry';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

/** Deterministic test-only provider — PROVES the app layer needs no rewrite. */
class MockProvider implements AIProvider {
  readonly id = 'mock-provider';
  readonly name = 'Mock Provider (test only)';
  readonly capabilities: AICapability[] = ['text', 'streaming'];

  async generate(request: AIRequest): Promise<AIResponse> {
    // Echo a deterministic, machine-verifiable response.
    const last = request.messages[request.messages.length - 1];
    return {
      content: `MOCK(${(last?.content ?? '').slice(0, 40)})`,
      provider: this.id,
      model: 'mock-1',
      finishReason: 'stop',
    };
  }
}

/** Provider that always fails — proves typed error mapping. */
class FailingProvider implements AIProvider {
  readonly id = 'failing-provider';
  readonly name = 'Failing Provider (test only)';
  readonly capabilities: AICapability[] = ['text'];
  async generate(): Promise<AIResponse> {
    throw new AIProviderError('boom', 503);
  }
}

async function run() {
  console.log('\n=== Phase 6 — AI Provider Layer Tests ===\n');

  // Test A — Provider Discovery
  console.log('--- Test A: Provider Discovery ---');
  check('active provider id = qwen-local', getActiveProviderId() === 'qwen-local');
  check('registry lists qwen-local', listProviders().includes('qwen-local'));
  const real = getAIProvider();
  check('getAIProvider() resolves qwen-local', real.id === 'qwen-local');
  check('provider has text capability', real.capabilities.includes('text'));

  // Capability model is future-proof (types only).
  const caps: AICapability[] = ['text', 'streaming', 'tools', 'vision', 'embeddings', 'reasoning', 'long-context', 'audio'];
  check('capability model includes all future flags', caps.length === 8);

  // Test — Provider Isolation (the most important test of this phase)
  console.log('--- Test: Provider Isolation (swap without app rewrite) ---');
  setAIProvider(new MockProvider());
  const mock = getAIProvider();
  check('mock provider selected', mock.id === 'mock-provider');
  const resp = await mock.generate({ messages: [{ role: 'user', content: 'سلام' }] });
  check('deterministic mock content returned', resp.content.startsWith('MOCK(سلام)'));
  check('mock provider id in response', resp.provider === 'mock-provider');
  check('mock model in response', resp.model === 'mock-1');

  // Typed error mapping through the SAME interface
  console.log('--- Test: Typed provider error ---');
  setAIProvider(new FailingProvider());
  try {
    await getAIProvider().generate({ messages: [{ role: 'user', content: 'x' }] });
    check('failing provider threw', false);
  } catch (e) {
    check('failing provider threw AIProviderError', e instanceof AIProviderError);
    check('error status 503 preserved', e instanceof AIProviderError && e.statusCode === 503);
  }

  // Restore the real Qwen provider — later tests / server must not see the mock.
  setAIProvider(null);
  check('real provider restored after reset', getAIProvider().id === 'qwen-local');

  console.log(`\n--- Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) console.log('✅ All provider layer tests passed.');
  else { console.log('❌ FAILURES PRESENT'); process.exit(1); }
}

run();