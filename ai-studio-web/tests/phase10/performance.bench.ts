/**
 * X Studio AI — Phase 10 Performance Benchmark Suite
 * Run with: npx tsx tests/phase10/performance.bench.ts
 */
import { routeQuery } from '../../src/lib/ai/queryRouter';
import { selectToolCalls } from '../../src/lib/tools/toolSelector';
import { executeToolSafe } from '../../src/lib/tools/toolRegistry';
import { retrieveXStudioKnowledge } from '../../src/lib/rag/retriever';

function benchSync(name: string, iterations: number, fn: () => void) {
  const start = performance.now();
  let min = Infinity;
  let max = 0;
  for (let i = 0; i < iterations; i++) {
    const t0 = performance.now();
    fn();
    const dt = performance.now() - t0;
    if (dt < min) min = dt;
    if (dt > max) max = dt;
  }
  const total = performance.now() - start;
  const avg = total / iterations;
  console.log(`  [BENCH] ${name}`);
  console.log(`          Iterations: ${iterations} | Total: ${total.toFixed(2)}ms | Avg: ${avg.toFixed(3)}ms | Min: ${min.toFixed(3)}ms | Max: ${max.toFixed(3)}ms`);
}

async function benchAsync(name: string, iterations: number, fn: () => Promise<void>) {
  const start = performance.now();
  let min = Infinity;
  let max = 0;
  for (let i = 0; i < iterations; i++) {
    const t0 = performance.now();
    await fn();
    const dt = performance.now() - t0;
    if (dt < min) min = dt;
    if (dt > max) max = dt;
  }
  const total = performance.now() - start;
  const avg = total / iterations;
  console.log(`  [BENCH] ${name}`);
  console.log(`          Iterations: ${iterations} | Total: ${total.toFixed(2)}ms | Avg: ${avg.toFixed(3)}ms | Min: ${min.toFixed(3)}ms | Max: ${max.toFixed(3)}ms`);
}

async function runPerformanceBenchmarks() {
  console.log('\n=== Phase 10 — Local Component Performance Benchmarks ===\n');

  // 1. Query Router Latency
  benchSync('Query Router (Deterministic Classification)', 1000, () => {
    routeQuery('اصول راهبردی و خدمات ایکس استودیو چیست؟');
  });

  // 2. Tool Selector Latency
  benchSync('Tool Selector (Regex & Matching)', 1000, () => {
    selectToolCalls('۲۵٪ از ۸۰ میلیون تومان چقدر می‌شود؟');
  });

  // 3. Calculator Execution Latency
  await benchAsync('Safe Calculator Execution', 500, async () => {
    await executeToolSafe('calculator', '۲۵٪ از ۸۰ میلیون');
  });

  // 4. RAG Retrieval Latency (In-Memory/Local Search)
  await benchAsync('RAG Retrieval Top-5 Chunks', 10, async () => {
    await retrieveXStudioKnowledge('خدمات ایکس استودیو', 5);
  });

  console.log('\n✅ Performance benchmarks completed successfully.\n');
  process.exit(0);
}

runPerformanceBenchmarks();
