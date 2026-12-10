// G3 — Persian RAG provider adapter tests (deterministic, no network)
import { PersianRagProvider } from '../src/lib/ai/persianRagProvider';
import { AIProviderError } from '../src/lib/ai/providerTypes';
import { listProviders } from '../src/lib/ai/providerRegistry';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

async function run() {
  console.log('\n=== G3 — Persian RAG Provider Tests ===\n');
  check('registry exposes persian-rag', listProviders().includes('persian-rag'));

  // Missing endpoint must fail with a typed error (failover-friendly).
  delete process.env.PERSIAN_RAG_ENDPOINT;
  const unconfigured = new PersianRagProvider();
  try {
    await unconfigured.generate({ messages: [{ role: 'user', content: 'سلام' }] });
    check('missing endpoint throws', false);
  } catch (e) {
    check('missing endpoint throws AIProviderError', e instanceof AIProviderError);
    check('missing endpoint status = 503', e instanceof AIProviderError && e.statusCode === 503);
  }

  // Mocked agent endpoint: verify payload + response normalization.
  const originalFetch = globalThis.fetch;
  let capturedBody = '';
  globalThis.fetch = (async (_url: any, init?: any) => {
    capturedBody = init?.body ?? '';
    return new Response(JSON.stringify({ answer: 'پاسخ آزمایشی هِژی' }), {
      status: 200,
      headers: { 'Content-Type': 'application/json' },
    });
  }) as any;

  try {
    const provider = new PersianRagProvider({ endpoint: 'http://agent.local/ask' });
    const result = await provider.generate({
      messages: [
        { role: 'user', content: 'سؤال اول' },
        { role: 'assistant', content: 'جواب اول' },
        { role: 'user', content: 'چانکینگ چیه؟' },
      ],
    });
    check('agent answer returned', result.content === 'پاسخ آزمایشی هِژی');
    check('provider id preserved', result.provider === 'persian-rag');
    const payload = JSON.parse(capturedBody);
    check('last user message becomes query', payload.query === 'چانکینگ چیه؟');
    check('history excludes current turn', Array.isArray(payload.history) && payload.history.length === 2);
  } finally {
    globalThis.fetch = originalFetch;
  }

  console.log(`\n--- Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) console.log('✅ All Persian RAG provider tests passed.');
  else { console.log('❌ FAILURES PRESENT'); process.exit(1); }
}

run();
