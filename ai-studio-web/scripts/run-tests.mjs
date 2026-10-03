#!/usr/bin/env node
/**
 * X Studio AI — unified test runner for ai-studio-web
 * ---------------------------------------------------------------------------
 * WHY THIS EXISTS
 * The 16 suites under `tests/` are standalone scripts with hand-rolled
 * pass/fail counters (`console.log('[PASS] ...')`), not framework specs.
 * `package.json` therefore had no `test` script and `vitest` is not installed,
 * so nothing ran these suites automatically — they were invisible to CI.
 * See PROJECT_DEVELOPMENT_REPORT.md §5 (P0-4) and §3-2.
 *
 * WHAT IT DOES
 *   - discovers every `tests/**\/*.test.ts`
 *   - runs each in its own process via `node --import tsx <file>`
 *     (cross-platform: no .cmd shim, no npx, no network)
 *   - gives each suite a FRESH temp AI memory file so runs are hermetic
 *     (the persistent memory store would otherwise accumulate memories on
 *     disk and make phase14/phase16 fail on the 2nd run)
 *   - reports a compact per-suite summary plus the captured detail line
 *   - exits 1 if ANY suite fails
 *
 * USAGE
 *   npm test                     # the 14 *.test.ts suites
 *   npm run test:extras          # + phase10/evaluationSuite + performance.bench
 *   node scripts/run-tests.mjs --include-extras
 */
import { spawnSync } from 'node:child_process';
import { mkdtempSync, readdirSync, rmSync, statSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, relative, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const APP_ROOT = resolve(fileURLToPath(new URL('..', import.meta.url)));
const TESTS_DIR = join(APP_ROOT, 'tests');

/** Optional suites that are not named `*.test.ts`. */
const EXTRA_SUITES = [
  'phase10/evaluationSuite.ts',
  'phase10/performance.bench.ts',
];

/**
 * Suites that need a LIVE LLM (a local Ollama server with the model pulled).
 * They issue real generation calls, so their runtime is bound by the GPU:
 *   measured on this workstation (GTX 1060 6GB, i7-7700)
 *     hermes3:3b  ~27s / trivial request   (4.37 GB resident in VRAM)
 *     qwen3:8b    ~46-99s / trivial request (exceeds 6 GB → CPU offload)
 * With 7 real calls in the suite it cannot live in the deterministic gate.
 */
const LLM_SUITES = ['tests/orchestrator.test.ts'];

/**
 * Suites that reach the PUBLIC INTERNET. They failed intermittently in this
 * environment (`bing-rss` returned 0 results) — an external condition, not a
 * code defect — so they belong in the integration gate, not the CI gate.
 */
const NETWORK_SUITES = ['tests/routes.test.ts'];

const includeExtras = process.argv.includes('--include-extras');
const setArg = process.argv.find((a) => a === '--deterministic' || a === '--integration' || a === '--all');
const MODE = setArg?.slice(2) ?? 'deterministic';
/** `--only=<substring>` runs just the suites whose path contains the substring. */
const ONLY = process.argv.find((a) => a.startsWith('--only='))?.slice('--only='.length);

/** Recursively collect every `*.test.ts` under `dir`. */
function discover(dir) {
  const found = [];
  for (const entry of readdirSync(dir)) {
    const full = join(dir, entry);
    if (statSync(full).isDirectory()) found.push(...discover(full));
    else if (entry.endsWith('.test.ts')) found.push(full);
  }
  return found.sort();
}

/**
 * Normalise to POSIX separators so suite classification and `--only=` matching
 * behave identically on Windows and Linux (CI).
 */
function toPosix(p) {
  return p.split('\\').join('/');
}

const all = discover(TESTS_DIR).map((f) => toPosix(relative(APP_ROOT, f)));
const slow = new Set([...LLM_SUITES, ...NETWORK_SUITES]);

let suites;
if (MODE === 'all') suites = [...all];
else if (MODE === 'integration') suites = all.filter((s) => slow.has(s));
else suites = all.filter((s) => !slow.has(s));
if (ONLY) suites = suites.filter((s) => s.includes(ONLY));
if (includeExtras) suites.push(...EXTRA_SUITES);

if (suites.length === 0) {
  console.error('No test suites selected.');
  process.exit(1);
}

/** Pull the most informative summary/detail line out of captured output. */
function detailFrom(output) {
  const lines = output
    .split(/\r?\n/)
    .map((l) => l.trim())
    .filter(Boolean);
  const interesting = lines.filter((l) =>
    /Passed|Failed|PASSED|ALL .*PASS|\[FAIL\]|Error:|AssertionError/.test(l),
  );
  const last = interesting[interesting.length - 1] ?? lines[lines.length - 1] ?? '';
  return last.slice(0, 160);
}

console.log(`\n=== X Studio AI — ai-studio-web test runner ===`);
console.log(`Root   : ${APP_ROOT}`);
console.log(`Mode   : ${MODE}`);
console.log(`Suites : ${suites.length}${includeExtras ? ' (including extras)' : ''}\n`);

// Hermetic AI memory: every suite gets its own empty temp file, so persisted
// memories from one run/suite can never leak into the next one.
// The AI audit trail is isolated the same way — before R1 it rewrote
// `web/data/store.json` (the Express platform's live database) on every audit
// event several suites emit. See PROJECT_DEVELOPMENT_REPORT.md §5 (R1-2).
const memRoot = mkdtempSync(join(tmpdir(), 'xstudio-ai-tests-'));
console.log(`AI memory isolation: ${memRoot}`);

// Integration suites drive a real model. On a 6 GB GPU `qwen3:8b` spills to CPU
// and takes 46-99s per call, so default the integration gate to the light model
// that actually fits in VRAM. Override explicitly to test the production model:
//   $env:AI_MODEL='qwen3:8b'; npm run test:integration
const env = { ...process.env };
if (MODE === 'integration' || MODE === 'all') {
  env.AI_MODEL = process.env.AI_MODEL || 'hermes3:3b';
  console.log(`AI_MODEL (integration): ${env.AI_MODEL}`);
}
console.log('');

const results = [];

try {
  for (const suite of suites) {
    const started = Date.now();
    const memFile = join(memRoot, `${suite.replace(/[\\/.]/g, '_')}.json`);
    const auditFile = join(memRoot, `${suite.replace(/[\\/.]/g, '_')}.audit.json`);
    const run = spawnSync(process.execPath, ['--import', 'tsx', suite], {
      cwd: APP_ROOT,
      encoding: 'utf8',
      shell: false,
      env: { ...env, AI_MEMORY_STORE_PATH: memFile, AI_AUDIT_STORE_PATH: auditFile },
    });
    const ms = Date.now() - started;
    const output = `${run.stdout ?? ''}\n${run.stderr ?? ''}`;
    const ok = run.status === 0;

    results.push({ suite, ok, ms, detail: detailFrom(output) });
    console.log(`${ok ? '✅' : '❌'} ${suite}  (${ms}ms)`);
    if (!ok) console.log(`     → ${results[results.length - 1].detail}`);
  }
} finally {
  rmSync(memRoot, { recursive: true, force: true });
}

const passed = results.filter((r) => r.ok);
const failed = results.filter((r) => !r.ok);

console.log(`\n--- Summary (${MODE}) ---`);
console.log(`Passed : ${passed.length}/${results.length}`);
if (failed.length > 0) {
  console.log(`Failed : ${failed.length}`);
  for (const f of failed) console.log(`   ❌ ${f.suite} → ${f.detail}`);
  console.log('');
  process.exit(1);
}
console.log(`✅ All ${MODE} suites passed.`);
if (MODE === 'deterministic') {
  console.log('ℹ  LLM + network suites are excluded — run `npm run test:integration` for those.');
}
console.log('');
