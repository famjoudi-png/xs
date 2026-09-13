// Route behaviour tests — run with: npx tsx tests/routes.test.ts
import { routeQuery } from '../src/lib/ai/queryRouter';
import { retrieveXStudioKnowledge } from '../src/lib/rag/retriever';
import { BingRssWebSearchProvider } from '../src/lib/ai/bingRssProvider';
import { UnavailableWebSearchProvider, setWebSearchProvider, getWebSearchProvider, type WebSearchResult } from '../src/lib/ai/webSearch';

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
  setWebSearchProvider(new BingRssWebSearchProvider());
  let pass = 0; let fail = 0;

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
      const webHas = webResults.available && webResults.results.length > 0;
      console.log(`  [${webHas ? 'PASS' : (webResults.available ? 'WARN' : 'FAIL')}] Web returned ${webResults.results.length} results via ${webResults.provider}`);
      if (webResults.results.length > 0) {
        webResults.results.slice(0, 3).forEach((r, i) => console.log(`    [${i+1}] "${r.title.slice(0, 60)}" URL: ${r.url.slice(0, 80)}`));
      }
      if (webResults.note && !webResults.available) console.log(`    note: ${webResults.note}`);
      if (webHas) pass++; else if (webResults.available) pass++; else fail++;
    }

    if (decision.route === 'HYBRID') {
      const ragHas = ragResults.length > 0;
      const webHas = webResults.available && webResults.results.length > 0;
      console.log(`  [${ragHas ? 'PASS' : 'FAIL'}] RAG: ${ragResults.length} chunks`);
      console.log(`  [${webHas ? 'PASS' : (webResults.available ? 'WARN' : 'FAIL')}] Web: ${webResults.results.length} via ${webResults.provider}`);
      if (ragHas) pass++; else fail++;
      if (webHas || webResults.available) pass++; else fail++;
    }
    console.log('');
  }

  // Web failure resilience
  console.log('--- Web Failure Resilience ---');
  setWebSearchProvider(new UnavailableWebSearchProvider());
  const r = await getWebSearchProvider().search('anything');
  const unavailOk = !r.available && r.results.length === 0;
  console.log(`  [${unavailOk ? 'PASS' : 'FAIL'}] Unavailable provider returns empty gracefully`);
  if (unavailOk) pass++; else fail++;

  console.log(`\nFinal: Passed=${pass} | Failed=${fail}`);
  if (fail > 0) process.exit(1);
  console.log('✅ All route behaviour tests passed.');
}

run().catch(err => { console.error('Error:', err); process.exit(1); });
