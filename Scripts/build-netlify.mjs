// ============================================================================
// Studio X — Netlify Static Bundle Builder
// Builds the whole platform as a CDN-ready static bundle in ./deploy:
//   1) Next.js static export (ai-studio-web) with src/app/api moved aside
//   2) X OS / CMS / ERP portals + assets (web/public, index.html excluded)
//   3) JSON dumps of every read-only API + _redirects so the portals & the
//      X OS 5-layer dashboards stay functional without a Node server.
// Usage: node scripts/build-netlify.mjs
// ============================================================================
import { createRequire } from 'node:module';
import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const webDir = path.join(root, 'web');
const nextApp = path.join(root, 'ai-studio-web');
const outDir = path.join(nextApp, 'out');
const deployDir = path.join(root, 'deploy');
const apiBackup = path.join(nextApp, 'src', '.api-static-disabled');

const require = createRequire(import.meta.url);

function rm(p) { fs.rmSync(p, { recursive: true, force: true }); }
function copyDir(src, dest, exclude = []) {
  fs.mkdirSync(dest, { recursive: true });
  for (const entry of fs.readdirSync(src, { withFileTypes: true })) {
    if (exclude.includes(entry.name)) continue;
    const s = path.join(src, entry.name);
    const d = path.join(dest, entry.name);
    if (entry.isDirectory()) copyDir(s, d);
    else fs.copyFileSync(s, d);
  }
}

// ── 1) Fresh static export of the Next.js app ────────────────────────────────
// NOTE: the export build writes to `out/`, while the *server* build for
//       `npm start` (:3000) lives in '.next-server/' — see
//       ai-studio-web/next.config.ts. The two used to share '.next/', so this
//       build used to break `next start` after every static bundle build.
console.log('[1/4] Building ai-studio-web (STATIC_EXPORT=1)…');
const apiExisted = fs.existsSync(path.join(nextApp, 'src', 'app', 'api'));
if (apiExisted) fs.renameSync(path.join(nextApp, 'src', 'app', 'api'), apiBackup);
let buildOk = false;
try {
  // NOTE: spawnSync('npm.cmd', …) without shell fails on Windows (CVE-2024-27980
  // mitigation blocks .cmd exec) — invoke Next's JS bin with node directly.
  const nextBin = path.join(nextApp, 'node_modules', 'next', 'dist', 'bin', 'next');
  if (!fs.existsSync(nextBin)) throw new Error(`next binary not found at ${nextBin}`);
  const res = spawnSync(process.execPath, [nextBin, 'build'], {
    cwd: nextApp,
    env: { ...process.env, STATIC_EXPORT: '1' },
    stdio: 'inherit',
    shell: false
  });
  buildOk = res.status === 0;
} catch (e) {
  console.error('[build-netlify] spawn error:', e.message);
} finally {
  if (fs.existsSync(apiBackup)) fs.renameSync(apiBackup, path.join(nextApp, 'src', 'app', 'api'));
}
if (!buildOk) {
  console.error('[build-netlify] next build failed — falling back to existing out/ if present.');
  if (!fs.existsSync(path.join(outDir, 'index.html'))) process.exit(1);
}
if (!fs.existsSync(path.join(outDir, 'index.html'))) {
  console.error('[build-netlify] No out/index.html produced.'); process.exit(1);
}

// ── 2) Compose deploy/ ───────────────────────────────────────────────────────
console.log('[2/4] Composing deploy bundle…');
rm(deployDir);
copyDir(outDir, deployDir);
copyDir(path.join(webDir, 'public'), deployDir, ['index.html']); // Next.js owns the homepage
// ── 3) Dump read-only APIs from the live Express app (exact shapes) ─────────
console.log('[3/4] Dumping API snapshots from web/server…');
const app = require(path.join(webDir, 'server', 'server.js'));
const server = app.listen(0, '127.0.0.1');
await new Promise(res => server.once('listening', res));
const base = `http://127.0.0.1:${server.address().port}`;

const GETS = [
  ['/api/health', 'health'], ['/api/stats', 'stats'], ['/api/settings', 'settings'],
  ['/api/audit-logs', 'audit-logs'], ['/api/export/cursor', 'export.cursor'],
  ['/api/leads', 'leads'], ['/api/projects', 'projects'],
  ['/api/projects/meta/phases', 'projects.meta.phases'],
  ['/api/hubs', 'hubs'], ['/api/hubs/meta/services', 'hubs.meta.services'],
  ['/api/knowledge/documents', 'knowledge.documents'],
  ['/api/knowledge/sops', 'knowledge.sops'], ['/api/knowledge/prompts', 'knowledge.prompts'],
  ['/api/agents', 'agents'], ['/api/agents/mesh/core', 'agents.mesh.core'],
  ['/api/agents/mesh/all', 'agents.mesh.all'], ['/api/agents/meta/logs', 'agents.meta.logs'],
  ['/api/kpi', 'kpi'], ['/api/kpi/satisfaction', 'kpi.satisfaction'],
  ['/api/erp/finance', 'erp.finance'], ['/api/erp/team', 'erp.team'],
  ['/api/erp/nexus', 'erp.nexus'], ['/api/erp/vendors', 'erp.vendors'],
  ['/api/erp/okrs', 'erp.okrs'], ['/api/erp/contracts', 'erp.contracts'],
  ['/api/cms/schemas', 'cms.schemas'], ['/api/cms/records', 'cms.records'],
  ['/api/cms/media', 'cms.media'], ['/api/cms/settings', 'cms.settings'],
  ['/api/os', 'os'], ['/api/os/workflow', 'os.workflow'], ['/api/os/agents', 'os.agents'],
  ['/api/os/sops', 'os.sops'], ['/api/os/prompt-standard', 'os.prompt-standard'],
  ['/api/os/qa-framework', 'os.qa-framework'], ['/api/os/stage-gates', 'os.stage-gates'],
  ['/api/os/metadata-schema', 'os.metadata-schema'], ['/api/os/id-standards', 'os.id-standards'],
  ['/api/os/kpi-framework', 'os.kpi-framework'], ['/api/os/agentic-analysis', 'os.agentic-analysis'],
  ['/api/os/agent-system-prompts', 'os.agent-system-prompts'],
  ['/api/os/media-architecture-layers', 'os.media-architecture-layers'],
  ['/api/os/proposal-blueprint', 'os.proposal-blueprint'],
  ['/api/os/proposal-pipeline', 'os.proposal-pipeline'],
  ['/api/os/simulation-cases', 'os.simulation-cases'],
  ['/api/os/intelligence-engines', 'os.intelligence-engines'],
  ['/api/os/interaction-architecture', 'os.interaction-architecture'],
  ['/api/os/tech-stack', 'os.tech-stack'], ['/api/os/dashboard-model', 'os.dashboard-model'],
  ['/api/os/db-init', 'os.db-init'], ['/api/os/media-assets-ddl', 'os.media-assets-ddl'],
  ['/api/os/db-triggers', 'os.db-triggers'], ['/api/os/id-generator', 'os.id-generator'],
  ['/api/os/workflow-matrix', 'os.workflow-matrix'],
  ['/api/os/automation-map', 'os.automation-map'],
  ['/api/os/rag-pipeline', 'os.rag-pipeline'],
  ['/api/os/fastapi-orchestrator', 'os.fastapi-orchestrator'],
  ['/api/os/export', 'os.export']
];

fs.mkdirSync(path.join(deployDir, 'api'), { recursive: true });
let dumped = 0;
const failed = [];
for (const [route, name] of GETS) {
  try {
    const res = await fetch(base + route);
    const body = await res.text();
    JSON.parse(body); // validate
    fs.writeFileSync(path.join(deployDir, 'api', `${name}.json`), body);
    dumped++;
  } catch { failed.push(route); }
}
try {
  const run = await fetch(base + '/api/agents/AGT-SALES-001/run', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ prompt: 'گزارش وضعیت لیدها و اولویت‌های عملیاتی هفته را ارائه کن.' })
  });
  fs.writeFileSync(path.join(deployDir, 'api', 'agents.run.json'), await run.text());
  const qa = await fetch(base + '/api/os/qa-framework/score', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ technical: 90, creative: 95, brand: 85, business: 80 })
  });
  fs.writeFileSync(path.join(deployDir, 'api', 'os.qa-score.json'), await qa.text());
  dumped += 2;
} catch { failed.push('POST dumps'); }
server.close();
console.log(`      dumped ${dumped} API snapshots${failed.length ? ' | failed: ' + failed.join(', ') : ''}`);

// Static-mode stubs (writes & auth are CDN-unsupported)
fs.writeFileSync(path.join(deployDir, 'api', 'stub.json'),
  JSON.stringify({ success: false, error: 'این اندپوینت در دیپلوی استاتیک Netlify در دسترس نیست.' }, null, 2));
fs.writeFileSync(path.join(deployDir, 'api', 'auth.stub.json'),
  JSON.stringify({ success: false, error: 'حالت استاتیک: نوشتن/احراز هویت روی Netlify غیرفعال است.' }, null, 2));
// ── 4) _redirects + _headers ─────────────────────────────────────────────────
console.log('[4/4] Writing _redirects & _headers…');
const redirects = `# Studio X — static CDN routing (order matters)
/os        /os.html   200
/os/       /os.html   200
/cms       /cms.html  200
/cms/      /cms.html  200
/erp       /erp.html  200
/erp/      /erp.html  200

/api/health                /api/health.json                 200
/api/stats                 /api/stats.json                  200
/api/settings              /api/settings.json               200
/api/audit-logs            /api/audit-logs.json             200
/api/export/cursor         /api/export.cursor.json          200

/api/leads                 /api/leads.json                  200
/api/leads/*               /api/leads.json                  200
/api/projects/meta/phases  /api/projects.meta.phases.json   200
/api/projects              /api/projects.json               200
/api/projects/*            /api/projects.json               200
/api/hubs/meta/services    /api/hubs.meta.services.json     200
/api/hubs                  /api/hubs.json                   200
/api/hubs/*                /api/hubs.json                   200

/api/knowledge/documents   /api/knowledge.documents.json    200
/api/knowledge/documents/* /api/knowledge.documents.json    200
/api/knowledge/sops        /api/knowledge.sops.json         200
/api/knowledge/prompts     /api/knowledge.prompts.json      200

/api/agents/mesh/core      /api/agents.mesh.core.json       200
/api/agents/mesh/all       /api/agents.mesh.all.json        200
/api/agents/meta/logs      /api/agents.meta.logs.json       200
/api/agents/*/run          /api/agents.run.json             200
/api/agents                /api/agents.json                 200
/api/agents/*              /api/agents.json                 200

/api/kpi/satisfaction      /api/kpi.satisfaction.json       200
/api/kpi                   /api/kpi.json                    200

/api/erp/finance           /api/erp.finance.json            200
/api/erp/financials        /api/erp.finance.json            200
/api/erp/team              /api/erp.team.json               200
/api/erp/nexus             /api/erp.nexus.json              200
/api/erp/vendors           /api/erp.vendors.json            200
/api/erp/okrs              /api/erp.okrs.json               200
/api/erp/contracts         /api/erp.contracts.json          200
/api/erp/*                 /api/erp.finance.json            200

/api/cms/auth/*            /api/auth.stub.json              200
/api/cms/settings          /api/cms.settings.json           200
/api/cms/schemas           /api/cms.schemas.json            200
/api/cms/records           /api/cms.records.json            200
/api/cms/media             /api/cms.media.json              200
/api/cms/*                 /api/stub.json                   200

/api/os/workflow/*         /api/os.workflow.json            200
/api/os/workflow           /api/os.workflow.json            200
/api/os/agents/*           /api/os.agents.json              200
/api/os/agents             /api/os.agents.json              200
/api/os/sops               /api/os.sops.json                200
/api/os/prompt-standard    /api/os.prompt-standard.json     200
/api/os/qa-framework/score /api/os.qa-score.json            200
/api/os/qa-framework       /api/os.qa-framework.json        200
/api/os/stage-gates        /api/os.stage-gates.json         200
/api/os/metadata-schema    /api/os.metadata-schema.json     200
/api/os/id-standards       /api/os.id-standards.json        200
/api/os/kpi-framework      /api/os.kpi-framework.json       200
/api/os/agentic-analysis   /api/os.agentic-analysis.json    200
/api/os/agent-system-prompts/* /api/os.agent-system-prompts.json 200
/api/os/agent-system-prompts   /api/os.agent-system-prompts.json 200
/api/os/media-architecture-layers /api/os.media-architecture-layers.json 200
/api/os/proposal-blueprint /api/os.proposal-blueprint.json   200
/api/os/proposal-pipeline  /api/os.proposal-pipeline.json    200
/api/os/simulation-cases/* /api/os.simulation-cases.json     200
/api/os/simulation-cases   /api/os.simulation-cases.json     200
/api/os/intelligence-engines /api/os.intelligence-engines.json 200
/api/os/interaction-architecture /api/os.interaction-architecture.json 200
/api/os/tech-stack         /api/os.tech-stack.json           200
/api/os/dashboard-model    /api/os.dashboard-model.json      200
/api/os/db-init            /api/os.db-init.json              200
/api/os/media-assets-ddl   /api/os.media-assets-ddl.json     200
/api/os/db-triggers        /api/os.db-triggers.json          200
/api/os/id-generator       /api/os.id-generator.json         200
/api/os/workflow-matrix    /api/os.workflow-matrix.json      200
/api/os/automation-map     /api/os.automation-map.json       200
/api/os/rag-pipeline       /api/os.rag-pipeline.json         200
/api/os/fastapi-orchestrator /api/os.fastapi-orchestrator.json 200
/api/os/id/generate        /api/stub.json                   200
/api/os/id/validate        /api/stub.json                   200
/api/os/export             /api/os.json                     200
/api/os                    /api/os.json                     200

/api/ai/*                  /api/stub.json                   200
/api/*                     /api/stub.json                   200
`;
fs.writeFileSync(path.join(deployDir, '_redirects'), redirects);
fs.writeFileSync(path.join(deployDir, '_headers'), `/*
  X-Frame-Options: DENY
  X-XSS-Protection: 1; mode=block
  X-Content-Type-Options: nosniff
  Referrer-Policy: strict-origin-when-cross-origin
/_next/static/*
  Cache-Control: public, max-age=31536000, immutable
/api/*.json
  Cache-Control: public, max-age=300
`);

console.log(`[build-netlify] ✓ deploy/ ready — ${fs.readdirSync(deployDir).length} root entries`);


