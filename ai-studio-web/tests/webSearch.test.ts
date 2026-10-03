// Web Search integration tests — run with: npx tsx tests/webSearch.test.ts
// These tests hit the real Bing RSS endpoint, so they require internet access.
// Set WEB_SEARCH_DISABLED=1 to skip and use the unavailable provider instead.

process.env.WEB_SEARCH_DISABLED = '0';

import { BingRssWebSearchProvider } from '../src/lib/ai/bingRssProvider';
import { getWebSearchProvider, setWebSearchProvider, UnavailableWebSearchProvider, type WebSearchResult } from '../src/lib/ai/webSearch';

function log(label: string, msg: string) { console.log(`  [${label}] ${msg}`); }

// ─── Test 1: BingRssWebSearchProvider unit ───────────────────────────────
async function testBingProviderReal() {
  const provider = new BingRssWebSearchProvider();
  log('TEST', 'BingRssWebSearchProvider real search for "OpenAI latest news"…');

  const res = await provider.search('OpenAI latest news', 5);

  console.log(`    provider = ${res.provider}`);
  console.log(`    available = ${res.available}`);
  console.log(`    results count = ${res.results.length}`);
  if (res.results.length > 0) {
    res.results.forEach((r, i) => {
      console.log(`    [${i + 1}] "${r.title.slice(0, 80)}"`);
      console.log(`        URL: ${r.url}`);
      console.log(`        snippet: ${r.snippet.slice(0, 120)}…`);
    });
  }
  if (res.note) console.log(`    note: ${res.note}`);

  if (!res.available) {
    console.log('    ⚠️  Bing returned unavailable — this may be a network/CAPTCHA issue.');
    console.log(`    ⚠️  Note: ${res.note}`);
    return false;
  }

  const pass = res.results.length > 0 &&
    res.results.every(r => r.url.startsWith('http') && r.title.length > 0);
  console.log(`  [${pass ? 'PASS' : 'FAIL'}] Bing returned ${res.results.length} real results`);
  return pass;
}

// ─── Test 2: Empty query returns unavailable gracefully ─────────────────
async function testEmptyQuery() {
  const provider = new BingRssWebSearchProvider();
  const res = await provider.search('', 5);
  const pass = !res.available && res.results.length === 0;
  console.log(`  [${pass ? 'PASS' : 'FAIL'}] Empty query → available=false`);
  return pass;
}

// ─── Test 3: Provider singleton + setWebSearchProvider ─────────────────
async function testSingletonOverride() {
  // Save original
  const orig = getWebSearchProvider();

  // Override with unavailable
  setWebSearchProvider(new UnavailableWebSearchProvider());
  const unavailable = getWebSearchProvider();
  const unavailPass = unavailable.name === 'unavailable';
  console.log(`  [${unavailPass ? 'PASS' : 'FAIL'}] setWebSearchProvider → name=unavailable`);

  // Override with real Bing
  setWebSearchProvider(new BingRssWebSearchProvider());
  const real = getWebSearchProvider();
  const realPass = real.name === 'bing-rss';
  console.log(`  [${realPass ? 'PASS' : 'FAIL'}] setWebSearchProvider → name=bing-rss`);

  // Restore
  setWebSearchProvider(orig);
  const restored = getWebSearchProvider();
  // The default stack is now a failover CHAIN (bing-rss → duckduckgo-lite),
  // so any of these are valid restored values.
  // See PROJECT_DEVELOPMENT_REPORT.md §5 (R1-1).
  const validDefaults = ['bing-rss', 'unavailable', 'web-chain'];
  const restPass = validDefaults.includes(restored.name);
  console.log(`  [${restPass ? 'PASS' : 'FAIL'}] restored original provider (${restored.name})`);

  return unavailPass && realPass && restPass;
}

// ─── Test 4: URL sanitisation ─────────────────────────────────────────
async function testUrlSanitisation() {
  const provider = new BingRssWebSearchProvider();
  const res = await provider.search('test', 1);
  if (!res.available || res.results.length === 0) {
    console.log('  [SKIP] Bing unavailable — cannot test URL sanitisation');
    return true;
  }
  const allSafe = res.results.every(r => {
    try {
      const u = new URL(r.url);
      return u.protocol === 'http:' || u.protocol === 'https:';
    } catch {
      return false;
    }
  });
  console.log(`  [${allSafe ? 'PASS' : 'FAIL'}] All ${res.results.length} URLs are valid http/https`);
  return allSafe;
}

// ─── Test 5: No HTML tags in snippets ─────────────────────────────────
async function testSnippetClean() {
  const provider = new BingRssWebSearchProvider();
  const res = await provider.search('bitcoin price today', 3);
  if (!res.available || res.results.length === 0) {
    console.log('  [SKIP] Bing unavailable — cannot test snippet cleaning');
    return true;
  }
  const clean = res.results.every(r => !/<[a-z]/i.test(r.snippet));
  console.log(`  [${clean ? 'PASS' : 'FAIL'}] All ${res.results.length} snippets are HTML-free`);
  if (!clean) {
    const bad = res.results.filter(r => /<[a-z]/i.test(r.snippet));
    bad.forEach(r => console.log(`    BAD snippet: ${r.snippet.slice(0, 100)}`));
  }
  return clean;
}

// ─── Run all ───────────────────────────────────────────────────────────
async function main() {
  console.log('\n=== Web Search Provider Tests ===\n');

  const results: boolean[] = [];

  results.push(await testBingProviderReal());
  console.log('');
  results.push(await testEmptyQuery());
  console.log('');
  results.push(await testSingletonOverride());
  console.log('');
  results.push(await testUrlSanitisation());
  console.log('');
  results.push(await testSnippetClean());

  console.log('\n--- Summary ---');
  const pass = results.filter(Boolean).length;
  const total = results.length;
  console.log(`Passed: ${pass} / ${total}`);
  if (pass === total) {
    console.log('✅ All web search tests passed.');
  } else {
    console.log('⚠️  Some tests skipped or failed (check network / CAPTCHA issues).');
  }
}

main().catch(err => {
  console.error('Test runner error:', err);
  process.exit(1);
});
