/**
 * X Studio — Phase 18 API Client Contract (deterministic, no network)
 *
 * Verifies the Phase 18 DoD from PROJECT_DEVELOPMENT_REPORT.md §6:
 *   1. `src/lib/api.ts` and `src/lib/apiBridge.ts` are GONE — the unified
 *      `apiClient.ts` is the single source of truth for API access.
 *   2. No page/component under `src/app/**` calls fetch('/api/...') directly
 *      (the grep gate) — every page must go through hooks/apiClient.
 *   3. `apiClient.ts` exposes the unified surface: auto Firebase auth,
 *      both response shapes (raw + wrapper), and typed domain methods.
 *   4. The auth chain is mounted at the app root (AuthStateBridge) and the
 *      login page performs a real Firebase sign-in.
 */
import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs';
import { join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const APP_ROOT = resolve(fileURLToPath(new URL('..', import.meta.url)));
const SRC = join(APP_ROOT, 'src');

let passed = 0;
let failed = 0;

function check(name: string, ok: boolean, detail = ''): void {
  if (ok) {
    passed++;
    console.log(`[PASS] ${name}`);
  } else {
    failed++;
    console.log(`[FAIL] ${name}${detail ? ` — ${detail}` : ''}`);
  }
}

// 1) Legacy dual clients removed
check('src/lib/api.ts removed', !existsSync(join(SRC, 'lib', 'api.ts')));
check('src/lib/apiBridge.ts removed', !existsSync(join(SRC, 'lib', 'apiBridge.ts')));

// 2) No direct fetch('/api/...') under src/app/** (grep gate)
function collect(dir: string, out: string[] = []): string[] {
  for (const entry of readdirSync(dir)) {
    const full = join(dir, entry);
    if (statSync(full).isDirectory()) collect(full, out);
    else if (/\.(ts|tsx)$/.test(entry)) out.push(full);
  }
  return out;
}

const offenders: string[] = [];
for (const file of collect(join(SRC, 'app'))) {
  const text = readFileSync(file, 'utf8');
  if (/\bfetch\(\s*(['"`])\/?api\//.test(text)) offenders.push(file);
}
check(
  'no direct fetch("/api/...") under src/app/**',
  offenders.length === 0,
  offenders.map((f) => f.slice(APP_ROOT.length + 1)).join(', '),
);

// 3) Unified client surface present
const clientPath = join(SRC, 'lib', 'apiClient.ts');
const hasClient = existsSync(clientPath);
check('src/lib/apiClient.ts exists', hasClient);
if (hasClient) {
  const client = readFileSync(clientPath, 'utf8');
  check('apiClient auto-injects Firebase token', /getIdToken\(\)/.test(client) && /Authorization/.test(client));
  check('apiClient normalizes both response shapes', /'success' in json/.test(client));
  for (const method of [
    'getProjects',
    'getLeads',
    'getHubs',
    'getERPFinance',
    'getCmsRecords',
    'createCmsRecord',
    'deleteCmsRecord',
    'request',
  ]) {
    check(`apiClient.${method} exported`, new RegExp(`${method}\\s*:`).test(client));
  }
}

// 4) Auth chain mounted at the app root (authStore sync)
const bridgePath = join(SRC, 'components', 'layout', 'AuthStateBridge.tsx');
check('AuthStateBridge exists (authStore sync at root)', existsSync(bridgePath));
const layoutPath = join(SRC, 'app', 'layout.tsx');
if (existsSync(layoutPath)) {
  const layout = readFileSync(layoutPath, 'utf8');
  check('AuthStateBridge mounted in root layout', /AuthStateBridge/.test(layout));
}

// 5) Real email login (Firebase → token → protected API)
const loginPath = join(SRC, 'app', '(auth)', 'login', 'page.tsx');
if (existsSync(loginPath)) {
  const login = readFileSync(loginPath, 'utf8');
  check('login uses signInWithEmailAndPassword', /signInWithEmailAndPassword/.test(login));
  check('login verifies session via apiClient', /apiClient/.test(login));
}

console.log('');
console.log(`Passed: ${passed}, Failed: ${failed}`);
if (failed > 0) {
  process.exit(1);
}
console.log('ALL PHASE 18 CONTRACT CHECKS PASS');
