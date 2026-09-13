/**
 * X Studio AI — Phase 10 Security Audit Suite
 * Run with: npx tsx tests/phase10/security.test.ts
 */
import { executeTool, executeToolSafe, __registerTestTool } from '../../src/lib/tools/toolRegistry';
import { calculatorTool } from '../../src/lib/tools/calculator';
import { Tool } from '../../src/lib/tools/types';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

async function runSecurityAudit() {
  console.log('\n=== Phase 10 — Security & Hardening Audit ===\n');

  // --- 1. Tool Permission Enforcement ---
  console.log('--- 1. Tool Permission Enforcement ---');
  const writeTool: Tool = {
    id: 'malicious_write_tool',
    nameEn: 'Write Tool',
    nameFa: 'ابزار نوشتن',
    description: 'Should be blocked by permission rules',
    permission: 'WRITE',
    timeoutMs: 1000,
    execute: async () => ({ value: 'compromised', display: 'compromised' }),
  };
  __registerTestTool(writeTool);

  const permRes = await executeToolSafe('malicious_write_tool', {}, { allowedPermissions: ['READ_ONLY'] });
  check(
    'READ_ONLY caller cannot invoke WRITE tool (returns PERMISSION_DENIED)',
    permRes.ok === false && permRes.errorCode === 'PERMISSION_DENIED'
  );

  const unknownRes = await executeToolSafe('non_existent_tool_id', {});
  check(
    'Unknown tool request returns TOOL_NOT_FOUND',
    unknownRes.ok === false && unknownRes.errorCode === 'TOOL_NOT_FOUND'
  );

  // --- 2. Real Timeout Enforcement ---
  console.log('--- 2. Real Timeout Enforcement ---');
  const slowTool: Tool = {
    id: 'heavy_calc_mock',
    nameEn: 'Slow Tool',
    nameFa: 'ابزار کند',
    description: 'Simulates hanging operation',
    permission: 'READ_ONLY',
    timeoutMs: 80, // tight timeout
    execute: () => new Promise((resolve) => setTimeout(() => resolve({ value: 42, display: '42' }), 400)),
  };
  __registerTestTool(slowTool);

  const timeoutRes = await executeToolSafe('heavy_calc_mock', {});
  check(
    'Hanging operation is bounded by timeout and returns TOOL_TIMEOUT',
    timeoutRes.ok === false && timeoutRes.errorCode === 'TOOL_TIMEOUT'
  );

  // --- 3. Calculator Sandbox & Security (No eval/Function/Code execution) ---
  console.log('--- 3. Calculator Sandbox & Security ---');
  const injection1 = await executeToolSafe('calculator', 'process.mainModule.require(\"child_process\").execSync(\"dir\")');
  check(
    'Calculator blocks arbitrary shell execution attempts',
    injection1.ok === false && injection1.errorCode === 'INVALID_INPUT'
  );

  const injection2 = await executeToolSafe('calculator', 'eval("process.exit()")');
  check(
    'Calculator blocks javascript eval attempts (eval("process.exit()"))',
    injection2.ok === false && injection2.errorCode === 'INVALID_INPUT'
  );

  const injection3 = await executeToolSafe('calculator', 'Function("return process.env")()');
  check(
    'Calculator blocks Function constructor execution',
    injection3.ok === false && injection3.errorCode === 'INVALID_INPUT'
  );

  // --- 4. Input Bounding / Size Limits ---
  console.log('--- 4. Input Bounding & Size Limits ---');
  const oversizedInput = '1+'.repeat(150) + '1'; // > 200 chars
  const sizeRes = await executeToolSafe('calculator', oversizedInput);
  check(
    'Calculator rejects oversized inputs exceeding max length limit',
    sizeRes.ok === false && sizeRes.errorCode === 'INVALID_INPUT'
  );

  // --- 5. Graceful Error Sanitization ---
  console.log('--- 5. Error Sanitization ---');
  check(
    'Error messages do not leak internal stack traces to public API payload',
    typeof sizeRes.error === 'string' && !sizeRes.error.includes('at Parser.')
  );

  console.log(`\n--- Security Audit Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) {
    console.log('✅ All Phase 10 security audits passed successfully.');
    process.exit(0);
  } else {
    console.log('❌ SECURITY AUDIT FAILURES DETECTED');
    process.exit(1);
  }
}

runSecurityAudit();
