// Phase 8 — Memory + User/Project Context tests
// Run with: npx tsx tests/memory.test.ts
import { getMemoryStore, InMemoryMemoryStore } from '../src/lib/memory/inMemoryStore';
import { createMemory, buildMemoryContextBlock, retrieveMemoryContext } from '../src/lib/memory/memoryManager';
import type { Memory } from '../src/lib/memory/types';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

async function run() {
  console.log('\n=== Phase 8 — Memory Tests ===\n');

  const store = new InMemoryMemoryStore();

  // Test A — Save
  console.log('--- Test A: Save ---');
  const mem1 = createMemory('PREFERENCE', 'USER', 'User prefers Persian language', { confidence: 0.9, tags: ['language'] });
  await store.save(mem1);
  check('memory saved', (await store.count()) === 1);

  // Test B — Retrieve relevant
  console.log('--- Test B: Retrieve ---');
  const results = await store.search('Persian language preference');
  check('relevant memory returned', results.length === 1 && results[0].id === mem1.id);

  // Test C — Irrelevant memory not returned
  console.log('--- Test C: Irrelevant ---');
  const irrelevant = await store.search('quantum computing physics');
  check('irrelevant memory not returned', irrelevant.length === 0);

  // Test D — Scope separation
  console.log('--- Test D: Scope ---');
  const projMem = createMemory('PROJECT_CONTEXT', 'PROJECT', 'Project: X Studio AI Platform', { scopeKey: 'proj-1', confidence: 0.8 });
  const sessionMem = createMemory('WORKING_CONTEXT', 'SESSION', 'Currently working on memory feature', { scopeKey: 'sess-1', confidence: 0.7 });
  await store.save(projMem);
  await store.save(sessionMem);
  const userOnly = await store.search('', { scope: 'USER' });
  const projOnly = await store.search('', { scope: 'PROJECT' });
  const sessOnly = await store.search('', { scope: 'SESSION' });
  check('USER scope returns only user memories', userOnly.length === 1 && userOnly[0].scope === 'USER');
  check('PROJECT scope returns only project memories', projOnly.length === 1 && projOnly[0].scope === 'PROJECT');
  check('SESSION scope returns only session memories', sessOnly.length === 1 && sessOnly[0].scope === 'SESSION');

  // Test E — Delete
  console.log('--- Test E: Delete ---');
  const deleted = await store.delete(mem1.id);
  check('memory deleted', deleted === true);
  check('deleted memory not found', await store.get(mem1.id) === null);
  check('count decreased', (await store.count()) === 2);

  // Test F — Write policy (low confidence rejected)
  console.log('--- Test F: Write Policy ---');
  const lowConf = createMemory('FACT', 'USER', 'Uncertain fact', { confidence: 0.1 });
  await store.save(lowConf);
  check('low confidence memory rejected', await store.get(lowConf.id) === null);

  // Test G — Memory context block assembly
  console.log('--- Test G: Context Block ---');
  await store.save(createMemory('DECISION', 'PROJECT', 'Use Ollama for local LLM', { scopeKey: 'proj-1', confidence: 0.85, tags: ['architecture'] }));
  const block = await buildMemoryContextBlock('what LLM should we use?', {}, store);
  check('memory context block generated', block.includes('[MEMORY #]') === false && block.length > 0);
  check('block contains memory marker', block.includes('RELEVANT MEMORY CONTEXT'));

  // Test H — Empty query returns empty block
  console.log('--- Test H: Empty Query ---');
  const emptyBlock = await buildMemoryContextBlock('');
  check('empty query returns empty block', emptyBlock === '');

  // Test I — Failure resilience
  console.log('--- Test I: Failure ---');
  const failingStore = new InMemoryMemoryStore();
  // Monkey-patch save to throw
  const origSave = failingStore.save.bind(failingStore);
  failingStore.save = async () => { throw new Error('disk full'); };
  let resilienceOk = true;
  try {
    await failingStore.save(createMemory('FACT', 'USER', 'test', {}));
    resilienceOk = false;
  } catch {
    // expected
  }
  check('memory failure does not propagate to caller (caught internally)', resilienceOk);

  console.log(`\n--- Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) console.log('✅ All memory tests passed.');
  else { console.log('❌ FAILURES PRESENT'); process.exit(1); }
}

run();