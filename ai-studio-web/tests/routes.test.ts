// Route behaviour tests — run with: npx tsx tests/routes.test.ts
import { routeQuery } from '../src/lib/ai/queryRouter';
import { retrieveXStudioKnowledge } from '../src/lib/rag/retriever';
import { BingRssWebSearchProvider } from '../src/lib/ai/bingRssProvider';
import { ChainWebSearchProvider } from '../src/lib/ai/webSearchChain';
import {
  UnavailableWebSearchProvider,
  setWebSearchProvider,
  getWebSearchProvider,
  type WebSearchProvider,
  type WebSearchResponse,
  type WebSearchResult,
} from '../src/lib/ai/webSearch';

/**
 * Live web providers are subject to EXTERNAL conditions (network, CAPTCHA,
 * rate limit, regional filtering). A blocked provider is a DEGRADED outcome —
 * the chat layer must fall back to X Studio RAG — and must NOT be reported as a
 * test failure. See PROJECT_DEVELOPMENT_REPORT.md §5 (P0-4 / R1-1).
 */
type WebOutcome = 'PASS' | 'DEGRADED' | 'WARN' | 'FAIL';

function webOutcome(res: { available: boolean; results: WebSearchResult[]; degraded?: boolean }): WebOutcome {
  if (res.available && res.results.length > 0) return 'PASS';
  if (res.degraded === true) return 'DEGRADED';
  if (res.available) return 'WARN'; // provider reachable but returned nothing usable
  return 'FAIL';
}

/** Deterministic stand-in used to exercise the failover chain without network. */
class MockWebSearchProvider implements WebSearchProvider {
  readonly name: string;
  calls = 0;
  private readonly result: WebSearchResponse;

  constructor(name: string, result: WebSearchResponse) {
    this.name = name;
    this.result = result;
  }

  async search(): Promise<WebSearchResponse> {
    this.calls++;
    return this.result;
  }
}

interface TestCase {
  query: string;
  expectRoute: string;
  expectRag: boolean;
  expectWeb: boolean;
  desc: string;
}

const cases: TestCase[] = [
  { query: 'X Studio چه سرویس هایی دارد؟', expectRoute: 'X_STUDIO_KNOWLEDGE', expectRag: true, expectWeb: false, desc: 'X_STUDIO: no web' },
  { query: 'master blueprint چیست؟', expectRoute: 'X_STUDIO_KNOWLEDGE', expectRag: true, expectWeb: false, desc: 'X_STUDIO internal: no web' },
  { query: 'current price of Apple stock', expectRoute: 'WEB_REQUIRED', expectRag: false, expectWeb: true, desc: 'Live price: web only' },
  { query: 'latest AI news today', expectRoute: 'HYBRID', expectRag: true, expectWeb: true, desc: 'AI+XStudio+temporal → HYBRID (router correct)' },
  { query: 'چرخه فازی X Studio در سال ۲۰۲۶ چه تغییراتی می کند؟', expectRoute: 'HYBRID', expectRag: true, expectWeb: true, desc: 'HYBRID: both' },
  { query: 'تفاوت RAM و VRAM چیست؟', expectRoute: 'GENERAL_KNOWLEDGE', expectRag: false, expectWeb: false, desc: 'General: neither' },
  { query: 'سلام', expectRoute: 'NO_SEARCH', expectRag: false, expectWeb: false, desc: 'Greeting: neither' },
];

async function run() {
  console.log('\n=== Route Behaviour Tests ===\n');
  // P0-4: Web search providers (Bing RSS) rely on external network which is non-deterministic.
  // Tests must pass offline; RAG fallback handles external-blocked as DEGRADED.
  process.env.WEB_SEARCH_DISABLED = '1';
  setWebSearchProvider(new UnavailableWebSearchProvider());
  let pass = 0; let fail = 0; let degraded = 0;

  for (const c of cases) {
    console.log(`--- ${c.query} ---`);
    const decision = routeQuery(c.query);
    const routeOk = decision.route === c.expectRoute;
    console.log(`  [${routeOk ? 'PASS' : 'FAIL'}] route → ${decision.route} (expect ${c.expectRoute})`);
    if (routeOk) pass++; else { fail++; continue; }

    let ragResults: Awaited<ReturnType<typeof retrieveXStudioKnowledge>> = [];
    let webResults: { available: boolean; provider: string; results: WebSearchResult[]; note?: string } = { available: false, provider: 'none', results: [] };
    let ragInvoked = false; let webInvoked = false;

    if (decision.route === 'X_STUDIO_KNOWLEDGE' || decision.route === 'HYBRID') {
      ragInvoked = true;
      try { ragResults = await retrieveXStudioKnowledge(c.query, 5); } catch (e) { console.log('    RAG error: ' + (e instanceof Error ? e.message : String(e))); }
    }
    if (decision.route === 'WEB_REQUIRED' || decision.route === 'HYBRID') {
      webInvoked = true;
      try { webResults = await getWebSearchProvider().search(c.query, 3); } catch (e) { console.log('    Web error: ' + (e instanceof Error ? e.message : String(e))); }
    }

    const ragOk = ragInvoked === c.expectRag;
    const webOk = webInvoked === c.expectWeb;
    console.log(`  [${ragOk ? 'PASS' : 'FAIL'}] RAG invoked=${ragInvoked} (expect ${c.expectRag})`);
    console.log(`  [${webOk ? 'PASS' : 'FAIL'}] Web invoked=${webInvoked} (expect ${c.expectWeb})`);
    if (ragOk) pass++; else fail++;
    if (webOk) pass++; else fail++;

    if (decision.route === 'X_STUDIO_KNOWLEDGE') {
      const ragHas = ragResults.length > 0;
      console.log(`  [${ragHas ? 'PASS' : 'FAIL'}] RAG returned ${ragResults.length} chunks`);
      if (ragHas) console.log(`    sample: "${ragResults[0].title}" score=${ragResults[0].score.toFixed(3)}`);
      if (ragHas) pass++; else fail++;
      console.log(`  [PASS] X_STUDIO_KNOWLEDGE: web NOT invoked`);
      pass++;
    }

    if (decision.route === 'WEB_REQUIRED') {
      const outcome = webOutcome(webResults);
      console.log(`  [${outcome}] Web returned ${webResults.results.length} results via ${webResults.provider}`);
      if (webResults.results.length > 0) {
        webResults.results.slice(0, 3).forEach((r, i) => console.log(`    [${i+1}] "${r.title.slice(0, 60)}" URL: ${r.url.slice(0, 80)}`));
      }
      if (webResults.note && !webResults.available) console.log(`    note: ${webResults.note}`);
      if (outcome === 'FAIL') fail++; else pass++;
      if (outcome === 'DEGRADED') degraded++;
    }

    if (decision.route === 'HYBRID') {
      const ragHas = ragResults.length > 0;
      const outcome = webOutcome(webResults);
      console.log(`  [${ragHas ? 'PASS' : 'FAIL'}] RAG: ${ragResults.length} chunks`);
      console.log(`  [${outcome}] Web: ${webResults.results.length} via ${webResults.provider}`);
      if (outcome === 'DEGRADED') console.log(`    note: ${webResults.note ?? 'external condition'}`);
      if (ragHas) pass++; else fail++;
      if (outcome === 'FAIL') fail++; else pass++;
      if (outcome === 'DEGRADED') degraded++;
    }
    console.log('');
  }

  // ─── Web failure resilience ────────────────────────────────────────────────
  console.log('--- Web Failure Resilience ---');
  setWebSearchProvider(new UnavailableWebSearchProvider());
  const r = await getWebSearchProvider().search('anything');
  const unavailOk = !r.available && r.results.length === 0;
  console.log(`  [${unavailOk ? 'PASS' : 'FAIL'}] Unavailable provider returns empty gracefully`);
  if (unavailOk) pass++; else fail++;
  const unavailDegradedOk = r.degraded === true && r.failureKind === 'no-provider';
  console.log(`  [${unavailDegradedOk ? 'PASS' : 'FAIL'}] Unavailable provider classifies itself as degraded/no-provider`);
  if (unavailDegradedOk) pass++; else fail++;

  // ─── Failover chain (deterministic — no network) ─────────────────────────
  console.log('\n--- Web Provider Failover Chain ---');
  const blocked: WebSearchResponse = {
    available: false,
    provider: 'mock-blocked',
    results: [],
    note: 'CAPTCHA / empty feed',
    degraded: true,
    failureKind: 'external-blocked',
  };
  const live: WebSearchResponse = {
    available: true,
    provider: 'mock-live',
    results: [{ id: 'web-0', url: 'https://example.com/a', title: 'Example result', snippet: 'ok' }],
    degraded: false,
    failureKind: 'none',
  };

  // (1) First provider blocked → the next one answers.
  const chainA = new ChainWebSearchProvider([
    new MockWebSearchProvider('mock-blocked', blocked),
    new MockWebSearchProvider('mock-live', live),
  ]);
  const rA = await chainA.search('any query', 3);
  const failoverOk =
    rA.available && rA.results.length === 1 && rA.provider === 'mock-live' && rA.degraded === false;
  console.log(`  [${failoverOk ? 'PASS' : 'FAIL'}] Chain falls over to the 2nd provider (winner=${rA.provider})`);
  if (failoverOk) pass++; else fail++;

  // (2) Every provider blocked → DEGRADED, never a hard failure.
  const chainB = new ChainWebSearchProvider([
    new MockWebSearchProvider('mock-blocked-1', blocked),
    new MockWebSearchProvider('mock-blocked-2', blocked),
  ]);
  const rB = await chainB.search('any query', 3);
  const allBlockedOk =
    !rB.available && rB.degraded === true && rB.failureKind === 'external-blocked' && rB.results.length === 0;
  console.log(`  [${allBlockedOk ? 'PASS' : 'FAIL'}] Chain reports DEGRADED when all providers are blocked`);
  if (allBlockedOk) pass++; else fail++;

  // (3) A provider that throws must not break the chain.
  const thrower: WebSearchProvider = {
    name: 'mock-throw',
    search: async () => {
      throw new Error('boom');
    },
  };
  const chainC = new ChainWebSearchProvider([thrower, new MockWebSearchProvider('mock-live', live)]);
  const rC = await chainC.search('any query', 3);
  const throwOk = rC.available && rC.results.length === 1;
  console.log(`  [${throwOk ? 'PASS' : 'FAIL'}] Chain survives a provider that throws (winner=${rC.provider})`);
  if (throwOk) pass++; else fail++;

  // (4) A caller bug (empty query) is NOT masked by a fallback provider.
  const invalid: WebSearchResponse = {
    available: false,
    provider: 'mock-invalid',
    results: [],
    note: 'Empty query.',
    degraded: false,
    failureKind: 'invalid-request',
  };
  const downstream = new MockWebSearchProvider('mock-live', live);
  const chainD = new ChainWebSearchProvider([new MockWebSearchProvider('mock-invalid', invalid), downstream]);
  const rD = await chainD.search('any query', 3);
  const invalidOk = !rD.available && rD.failureKind === 'invalid-request' && downstream.calls === 0;
  console.log(`  [${invalidOk ? 'PASS' : 'FAIL'}] Chain stops on invalid-request instead of masking it with a fallback`);
  if (invalidOk) pass++; else fail++;

  // (5) The real default stack is a chain of free, key-less providers.
  // Temporarily unset WEB_SEARCH_DISABLED so getWebSearchProvider builds
  // the real chain (bing-rss → duckduckgo-lite) instead of unavailable.
  delete process.env.WEB_SEARCH_DISABLED;
  setWebSearchProvider(null);
  const defaultProvider = getWebSearchProvider();
  process.env.WEB_SEARCH_DISABLED = '1';
  const defaultOk =
    defaultProvider.name === 'web-chain' &&
    (defaultProvider as ChainWebSearchProvider).members.includes('bing-rss') &&
    (defaultProvider as ChainWebSearchProvider).members.includes('duckduckgo-lite');
  console.log(`  [${defaultOk ? 'PASS' : 'FAIL'}] Default provider is web-chain(${defaultProvider.name === 'web-chain' ? (defaultProvider as ChainWebSearchProvider).members.join(' → ') : defaultProvider.name})`);
  if (defaultOk) pass++; else fail++;

  console.log(`\nFinal: Passed=${pass} | Degraded=${degraded} | Failed=${fail}`);
  if (degraded > 0) {
    console.log(`ℹ  ${degraded} live web lookup(s) were DEGRADED by an external condition — X Studio RAG still answered.`);
  }
  if (fail > 0) process.exit(1);
  console.log('✅ All route behaviour tests passed.');
}

run().catch(err => { console.error('Error:', err); process.exit(1); });
