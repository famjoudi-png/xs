/**
 * X Studio AI — Phase 10 Deterministic Evaluation Suite
 * Run with: npx tsx tests/phase10/evaluationSuite.ts
 */
import { routeQuery } from '../../src/lib/ai/queryRouter';
import { selectToolCalls } from '../../src/lib/tools/toolSelector';
import { executeToolSafe } from '../../src/lib/tools/toolRegistry';
import { retrieveXStudioKnowledge } from '../../src/lib/rag/retriever';
import { XStudioOrchestrator } from '../../src/lib/ai/orchestrator';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

async function runEvaluationSuite() {
  console.log('\n=== Phase 10 — Deterministic Evaluation Suite ===\n');

  // --- 1. Query Router Verification ---
  console.log('--- 1. Query Router Evaluation ---');
  const r1 = routeQuery('X Studio چه سرویس‌هایی ارائه می‌دهد؟');
  check('X Studio query routed to X_STUDIO_KNOWLEDGE', r1.route === 'X_STUDIO_KNOWLEDGE');

  const r2 = routeQuery('امروز قیمت دلار و بیت‌کوین چند است؟');
  check('Temporal/Web query routed to WEB_REQUIRED', r2.route === 'WEB_REQUIRED');

  const r3 = routeQuery('تفاوت RAM و VRAM چیست؟');
  check('General tech query routed to GENERAL_KNOWLEDGE', r3.route === 'GENERAL_KNOWLEDGE');

  const r4 = routeQuery('سلام');
  check('Casual greeting routed to NO_SEARCH', r4.route === 'NO_SEARCH');

  // --- 2. Deterministic Tool Selector ---
  console.log('--- 2. Tool Selector Evaluation ---');
  const t1 = selectToolCalls('۲۵٪ از ۸۰ میلیون چقدر می‌شود؟');
  check('Percent-of query selects calculator tool', t1.length === 1 && t1[0].toolId === 'calculator');

  const t2 = selectToolCalls('(12 * 5) / 3');
  check('Math expression query selects calculator tool', t2.length === 1 && t2[0].toolId === 'calculator');

  const t3 = selectToolCalls('X Studio چیست؟');
  check('Non-math query selects no tools', t3.length === 0);

  // --- 3. Calculator Ground Truth Execution ---
  console.log('--- 3. Calculator Tool Execution ---');
  const calcRes = await executeToolSafe('calculator', '۲۵٪ از ۸۰ میلیون');
  check('Calculator computes correct value (20,000,000)', (calcRes.value as any)?.result === 20000000);
  check('Calculator execution marked as successful', calcRes.ok === true);

  // --- 4. RAG Retrieval Verification ---
  console.log('--- 4. RAG Retrieval Evaluation ---');
  try {
    const ragHits = await retrieveXStudioKnowledge('استراتژی ایکس استودیو', 3);
    check('RAG retrieval returns relevant documents', ragHits.length > 0);
    check('RAG chunks contain valid source paths', ragHits.every((h) => h.source.length > 0));
  } catch (err) {
    check('RAG retrieval threw error', false);
  }

  // --- 5. Orchestrator Plan & Fallback Verification ---
  console.log('--- 5. Orchestrator Plan Evaluation ---');
  const orchestrator = new XStudioOrchestrator();
  const plan = await orchestrator.plan({ query: 'محاسبه 2+2 و خدمات X Studio', messages: [] });
  check('Orchestrator generates valid execution plan route', typeof plan.route === 'string');
  check('Orchestrator plan assigns active local provider', plan.provider === 'qwen-local');

  console.log(`\n--- Evaluation Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) {
    console.log('✅ All Phase 10 evaluations passed successfully.');
    process.exit(0);
  } else {
    console.log('❌ EVALUATION FAILURES DETECTED');
    process.exit(1);
  }
}

runEvaluationSuite();
