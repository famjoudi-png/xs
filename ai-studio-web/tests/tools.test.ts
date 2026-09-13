/**
 * X Studio AI — Phase 9 Tools & Agents Tests
 * Run with: npx tsx tests/tools.test.ts
 */
import { executeTool, executeToolSafe, __registerTestTool } from '../src/lib/tools/toolRegistry';
import { selectToolCalls } from '../src/lib/tools/toolSelector';
import { Tool } from '../src/lib/tools/types';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

async function run() {
  console.log('\n=== Phase 9 — Tools & Agents Tests ===\n');

  // --- Test A: Calculator Core ---
  console.log('--- Test A: Calculator Core ---');
  try {
    const r1 = await executeTool('calculator', '2 + 2 * 5');
    check('basic arithmetic (2+2*5=12)', (r1.value as any).result === 12);

    const r2 = await executeTool('calculator', '۲۵٪ از ۸۰ میلیون');
    check('persian digits & units (25% of 80M)', (r2.value as any).result === 20000000);

    const r3 = await executeTool('calculator', '(10 + 5) * 2 / 3');
    check('precedence & parens ((10+5)*2/3=10)', (r3.value as any).result === 10);
    
    const r4 = await executeTool('calculator', '84 * 25%');
    check('postfix percent (84*25%=21)', (r4.value as any).result === 21);
  } catch (e) {
    console.error('Calculator test failed', e);
    fail++;
  }

  // --- Test B: Security & Errors ---
  console.log('--- Test B: Security & Errors ---');
  const resSecurity = await executeToolSafe('calculator', 'process.exit()');
  check('blocks code execution (process.exit)', resSecurity.ok === false && resSecurity.errorCode === 'INVALID_INPUT');

  const resDivZero = await executeToolSafe('calculator', '10 / 0');
  check('handles division by zero', resDivZero.ok === false && resDivZero.errorCode === 'INVALID_INPUT');

  // --- Test C: Registry Enforcement ---
  console.log('--- Test C: Registry Enforcement ---');
  const slowTool: Tool = {
    id: 'slow_tool',
    nameEn: 'Slow Tool',
    nameFa: 'ابزار کند',
    description: 'Test',
    permission: 'READ_ONLY',
    timeoutMs: 100,
    execute: () => new Promise((r) => setTimeout(() => r({ value: 1, display: '1' }), 500)),
  };
  __registerTestTool(slowTool);

  const resTimeout = await executeToolSafe('slow_tool', {});
  check('enforces tool timeout', resTimeout.ok === false && resTimeout.errorCode === 'TOOL_TIMEOUT');

  const writeTool: Tool = {
    id: 'test_write',
    nameEn: 'Write Tool',
    nameFa: 'ابزار نوشتن',
    description: 'Test',
    permission: 'WRITE',
    timeoutMs: 1000,
    execute: async () => ({ value: 'ok', display: 'ok' }),
  };
  __registerTestTool(writeTool);

  const resPerm = await executeToolSafe('test_write', {}, { allowedPermissions: ['READ_ONLY'] });
  check('enforces permission level (READ_ONLY caller vs WRITE tool)', resPerm.ok === false && resPerm.errorCode === 'PERMISSION_DENIED');

  // --- Test D: Deterministic Selector ---
  console.log('--- Test D: Deterministic Selector ---');
  const call1 = selectToolCalls('حساب کن ۲+۲ چند میشود؟');
  check('selects calculator for persian keyword', call1.length === 1 && call1[0].toolId === 'calculator');

  const call2 = selectToolCalls('what is 84 * 25%?');
  check('selects calculator for postfix percent', call2.length === 1 && call2[0].toolId === 'calculator');

  const call3 = selectToolCalls('سلام چطوری؟');
  check('ignores non-math queries', call3.length === 0);

  console.log(`\n--- Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) console.log('✅ All Phase 9 tests passed.');
  else { console.log('❌ FAILURES PRESENT'); process.exit(1); }
}

run();
