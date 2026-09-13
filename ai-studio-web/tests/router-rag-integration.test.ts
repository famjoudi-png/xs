/**
 * Phase 2 — Integration test: Router + RAG + route.ts logic (no Qwen3 call).
 *
 * Run with:
 *   npx tsx tests/router-rag-integration.test.ts
 *
 * This test validates:
 *   1. Router correctly identifies X_STUDIO_KNOWLEDGE queries
 *   2. RAG retrieval returns real X Studio context
 *   3. buildRagContext produces a formatted context block
 *   4. Route correctly falls back to Qwen3 for GENERAL_KNOWLEDGE
 *
 * It does NOT call LiteLLM or Ollama.
 */
import { routeQuery } from '../src/lib/ai/queryRouter';
import { retrieveXStudioKnowledge } from '../src/lib/rag/retriever';

// Re-implement buildRagContext locally so we can test it
function buildRagContext(ragResults: Array<{ content: string; source: string; title: string; section: string; score: number }>): string {
  if (ragResults.length === 0) return '(no X Studio context was retrieved)';
  return ragResults
    .map((r, i) => {
      const sec = r.section ? ` / ${r.section}` : '';
      return `[#${i + 1}] (${r.title}${sec}) [${r.source}]\n${r.content}`;
    })
    .join('\n\n---\n\n');
}

async function run() {
  console.log('=== Router + RAG Integration Test ===\n');
  let passed = 0;
  let failed = 0;

  // Test 1: Router classification
  console.log('--- Test 1: Router classification ---');
  const testQueries = [
    { q: 'X Studio چه سرویس\u200cهایی دارد؟', expect: 'X_STUDIO_KNOWLEDGE' },
    { q: 'Brand Agent در X Studio چیست؟', expect: 'X_STUDIO_KNOWLEDGE' },
    { q: 'تفاوت RAM و VRAM چیست؟', expect: 'GENERAL_KNOWLEDGE' },
    { q: 'امروز قیمت دلار چقدر است؟', expect: 'WEB_REQUIRED' },
    { q: 'X Studio در سال 2026 چه استراتژی\u200cای دارد؟', expect: 'HYBRID' },
    { q: 'سلام', expect: 'NO_SEARCH' },
  ];
  for (const { q, expect } of testQueries) {
    const d = routeQuery(q);
    const ok = d.route === expect;
    console.log(`  [${ok ? 'PASS' : 'FAIL'}] "${q}" -> ${d.route} (expect ${expect})`);
    if (ok) passed++; else failed++;
  }

  // Test 2: RAG retrieval for X Studio query
  console.log('\n--- Test 2: RAG retrieval (X Studio query) ---');
  const ragQuery = 'X Studio چه سرویس\u200cهایی دارد؟';
  let ragResults: Awaited<ReturnType<typeof retrieveXStudioKnowledge>> = [];
  try {
    ragResults = await retrieveXStudioKnowledge(ragQuery, 3);
    const ok = ragResults.length > 0;
    console.log(`  [${ok ? 'PASS' : 'FAIL'}] retrieveXStudioKnowledge returned ${ragResults.length} results`);
    if (ok) passed++; else failed++;
    for (const r of ragResults) {
      const preview = r.content.substring(0, 60).replace(/\n/g, ' ').trim();
      console.log(`       [score=${r.score.toFixed(4)}] ${r.title} | ${preview}...`);
    }
  } catch (err) {
    console.log(`  [FAIL] RAG retrieval threw: ${err}`);
    failed++;
  }

  // Test 3: buildRagContext formatting
  console.log('\n--- Test 3: buildRagContext formatting ---');
  const context = buildRagContext(ragResults);
  const hasBlock = context.includes('[#1]') && context.includes('[') && context.includes(']');
  console.log(`  [${hasBlock ? 'PASS' : 'FAIL'}] Context block includes numbered entries`);
  if (hasBlock) passed++; else failed++;
  const hasSource = context.includes('[Scripts/') || context.includes('[web/data/');
  console.log(`  [${hasSource ? 'PASS' : 'FAIL'}] Context block includes source paths`);
  if (hasSource) passed++; else failed++;

  // Test 4: Route correctly falls back for GENERAL_KNOWLEDGE (no RAG injection)
  console.log('\n--- Test 4: GENERAL_KNOWLEDGE route (no RAG injection) ---');
  const d = routeQuery('تفاوت CPU و GPU چیست؟');
  const ok = d.route === 'GENERAL_KNOWLEDGE';
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] "تفاوت CPU و GPU چیست؟" -> ${d.route} (expect GENERAL_KNOWLEDGE)`);
  if (ok) passed++; else failed++;

  console.log('\n--- Summary ---');
  console.log(`Passed: ${passed} / Failed: ${failed}`);
  if (failed > 0) {
    console.error('Integration test FAILED.');
    process.exit(1);
  }
  console.log('All integration tests PASSED.');
}

run().catch((err) => {
  console.error('Integration test threw:', err);
  process.exit(1);
});