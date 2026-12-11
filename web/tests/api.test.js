const http = require('http');
const fs = require('fs');
const os = require('os');
const path = require('path');

// ── Hermetic database ────────────────────────────────────────────────────────
// This suite creates leads, converts them to projects and writes audit logs.
// Without this override every run mutated `web/data/store.json` — the tracked,
// LIVE platform database — leaving the repo permanently dirty
// (`M web/data/store.json` with real test records inside).
// `DB_FILE_PATH` is honoured by server/db.js; point it at a throwaway file.
// See PROJECT_DEVELOPMENT_REPORT.md §5 (R1-2).
const TMP_STORE_DIR = fs.mkdtempSync(path.join(os.tmpdir(), 'xstudio-web-tests-'));
process.env.DB_FILE_PATH = path.join(TMP_STORE_DIR, 'store.json');
// Hermetic, throwaway credentials for this suite only (P2-1: never reuse real values)
process.env.XSTUDIO_DEFAULT_PASSKEY = 'test-org-passkey';
process.env.XSTUDIO_SEED_PASSWORD = 'test-seed-password';

const app = require('../server/server');
const db = require('../server/db');

let server;
let authToken = null;
const PORT = 3099;

async function getAuthToken() {
  if (authToken) return authToken;
  const res = await request('POST', '/api/auth/login', { username: 'admin', password: process.env.XSTUDIO_SEED_PASSWORD }, false);
  if (res.status === 200 && res.data.token) {
    authToken = res.data.token;
    return authToken;
  }
  throw new Error('Failed to get auth token');
}

function request(method, path, body = null, useAuth = true) {
  return new Promise((resolve, reject) => {
    const headers = {
      'Content-Type': 'application/json'
    };
    if (useAuth) {
      getAuthToken().then(token => {
        headers['Authorization'] = `Bearer ${token}`;
        doRequest(method, path, body, headers, resolve, reject);
      }).catch(reject);
    } else {
      doRequest(method, path, body, headers, resolve, reject);
    }
  });
}

function doRequest(method, path, body, headers, resolve, reject) {
  const options = {
    hostname: '127.0.0.1',
    port: PORT,
    path: path,
    method: method,
    headers: headers
  };

  const req = http.request(options, (res) => {
    let data = '';
    res.on('data', chunk => data += chunk);
    res.on('end', () => {
      try {
        const parsed = JSON.parse(data);
        resolve({ status: res.statusCode, data: parsed });
      } catch (e) {
        resolve({ status: res.statusCode, text: data });
      }
    });
  });

  req.on('error', reject);
  if (body) {
    req.write(JSON.stringify(body));
  }
  req.end();
}

async function runTests() {
  console.log('🧪 Starting Studio X Universal Web Platform Automated Tests...\n');
  console.log(`   store.json → ${db.storageFile}  (hermetic, not the tracked DB)\n`);
  let passed = 0;
  let failed = 0;

  function assert(condition, testName) {
    if (condition) {
      console.log(`  ✅ PASS: ${testName}`);
      passed++;
    } else {
      console.error(`  ❌ FAIL: ${testName}`);
      failed++;
    }
  }

  // Start temporary server
  await new Promise((resolve) => {
    server = app.listen(PORT, resolve);
  });

  try {
    // Test 1: Health Endpoint
    const health = await request('GET', '/api/health', null, false);
    assert(health.status === 200 && health.data.status === 'ok', 'GET /api/health returns 200 OK');

    // Test 2: System Stats & 86 Markdown Docs Indexing
    const stats = await request('GET', '/api/stats', null, false);
    assert(stats.status === 200 && stats.data.governanceDocs >= 70, `Knowledge Engine indexed ${stats.data.governanceDocs} governance docs`);
    assert(stats.data.hubs === 8, '8 Hubs registered in database');
    assert(stats.data.aiAgents === 30, '30 AI Agents Mesh loaded in database');

    // Test 3: Hubs & 5 Service Families
    const hubs = await request('GET', '/api/hubs', null, false);
    assert(hubs.status === 200 && hubs.data.length === 8, 'GET /api/hubs returns 8 Hubs');

    const services = await request('GET', '/api/hubs/meta/services', null, false);
    assert(services.status === 200 && services.data.length === 5, 'GET /api/hubs/meta/services returns 5 Service Families');

    // Test 4: Lead Intake Submission & Code Generation
    const newLead = await request('POST', '/api/leads', {
      clientName: "شرکت تست خودکار",
      contactPerson: "آزمون‌گر سیستم",
      email: "test@xstudio.io",
      phone: "09120000000",
      projectTitle: "پروژه تست اعتبارسنجی سرور",
      selectedHubs: ["X Architectury", "X AI Lab"],
      budgetTier: "استاندارد"
    }, false);
    assert(newLead.status === 201 && newLead.data.lead.code.startsWith('XST-LEAD-'), `POST /api/leads creates lead with code: ${newLead.data.lead?.code}`);

    // Test 5: Lead to Project Conversion & 15-Phase Advance
    const convert = await request('POST', `/api/leads/${newLead.data.lead.id}/convert`, {
      title: "پروژه تبدیل‌شده تست",
      hubId: "hub-architectury"
    });
    assert(convert.status === 200 && convert.data.project.code.startsWith('XST-PRJ-'), `Lead converted to 15-phase project: ${convert.data.project?.code}`);

    const projectId = convert.data.project.id;
    const advance = await request('POST', `/api/projects/${projectId}/advance`, {
      approvedBy: "Automated QA"
    });
    assert(advance.status === 200 && advance.data.project.currentPhaseIndex === 2, 'Project advanced to Phase 2 (Brand & Market Intel)');

    // Test 6: AI Agent Prompt Execution
    const agentRun = await request('POST', '/api/agents/agt-architect/run', {
      prompt: "تحلیل هویت برند و کهن‌الگو برای پلتفرم جدید"
    });
    assert(agentRun.status === 200 && agentRun.data.result.response.includes('Brand Architect'), 'POST /api/agents/agt-architect/run executed successfully');

    // Test 7: Knowledge Graph Doc Search
    const docSearch = await request('GET', '/api/knowledge/documents?query=blueprint', null, false);
    assert(docSearch.status === 200 && docSearch.data.length > 0, `Search query for 'blueprint' found ${docSearch.data.length} docs`);

    // Test 8: CMS Passkey Verification
    const authOk = await request('POST', '/api/cms/auth/verify-passkey', { passkey: process.env.XSTUDIO_DEFAULT_PASSKEY }, false);
    assert(authOk.status === 200 && authOk.data.success === true, 'CMS passkey verification succeeds');

    const authFail = await request('POST', '/api/cms/auth/verify-passkey', { passkey: "wrong_key" }, false);
    assert(authFail.status === 401, 'CMS rejects invalid passkey');

    // Test 9: Cursor IDE Data Export
    const cursorExport = await request('GET', '/api/export/cursor', null, false);
    assert(cursorExport.status === 200 && cursorExport.data.manifest.system === "Studio X Universal Content OS", 'GET /api/export/cursor generates unified IDE package');

    // Test 10: ERP Financials
    const finance = await request('GET', '/api/erp/finance', null, false);
    assert(finance.status === 200 && finance.data.revenueStreams.length === 6, 'GET /api/erp/finance returns 6 revenue streams');

    // Test 11: X OS 5-Layer Architecture Package
    const xos = await request('GET', '/api/os', null, false);
    assert(xos.status === 200 && Array.isArray(xos.data.layers) && xos.data.layers.length === 5, 'GET /api/os exposes the 5-layer X OS architecture package');
    assert(xos.data.workflow.cycleLength === 14 && xos.data.workflow.phases.length === 14, 'X OS Layer 1 exposes the 14-stage cycle with automation map');
    assert(xos.data.workflow.knowledgeLoop && xos.data.workflow.knowledgeLoop.steps.length === 5, 'Knowledge Compounding Loop registered with 5 steps');
    assert(xos.data.sops.length === 19, `X OS SOP library loaded with ${xos.data.sops.length} standard procedures`);

    // Test 12: X OS Core Agent Mesh (7 agents with anatomy + SOPs + KPIs)
    const xosAgents = await request('GET', '/api/os/agents', null, false);
    assert(xosAgents.status === 200 && xosAgents.data.length === 7, 'X OS Layer 2 exposes 7 core agents');
    const salesAgent = xosAgents.data.find(a => a.code === 'AGT-SALES-001');
    assert(salesAgent && salesAgent.anatomy.perception && salesAgent.sops.length === 3 && salesAgent.kpis.length === 3, 'AGT-SALES-001 has 4-layer anatomy, 3 SOPs and 3 KPIs');

    // Test 13: QA Scorecard Formula (4 layers)
    const qaScore = await request('POST', '/api/os/qa-framework/score', { technical: 90, creative: 95, brand: 85, business: 80 }, false);
    assert(qaScore.status === 200 && Math.abs(qaScore.data.score - 88.25) < 0.01 && qaScore.data.band.code === 'X_STANDARD', 'QA Scorecard computes 88.25 → X Standard');

    // Test 14: 10 Stage Gates
    const gates = await request('GET', '/api/os/stage-gates', null, false);
    assert(gates.status === 200 && gates.data.gates.length === 10, 'X OS Layer 4 exposes 10 Stage Gates');

    // Test 15: Universal ID Generator (SX-[Type]-[Domain]-[Year]-[ID])
    const idGen = await request('POST', '/api/os/id/generate', { type: 'AST', domain: 'IMG', seq: 41 }, false);
    assert(idGen.status === 201 && /^SX-AST-IMG-\d{4}-00041$/.test(idGen.data.id), `Universal ID generated: ${idGen.data.id}`);

    // Test 16: Legacy-format Universal ID (without year, per source spec examples)
    const idLegacy = await request('POST', '/api/os/id/generate', { type: 'SOP', domain: 'AI', seq: 8, includeYear: false }, false);
    assert(idLegacy.status === 201 && idLegacy.data.id === 'SX-SOP-AI-008', `Legacy Universal ID generated: ${idLegacy.data.id}`);

    // Test 17: X OS stats surfaced in /api/stats
    const xosStats = await request('GET', '/api/stats', null, false);
    assert(xosStats.status === 200 && xosStats.data.xos && xosStats.data.xos.coreAgents === 7 && xosStats.data.xos.stageGates === 10, 'GET /api/stats surfaces X OS architecture summary');

    // Test 18: Core + unified agent mesh endpoints
    const meshCore = await request('GET', '/api/agents/mesh/core', null, false);
    assert(meshCore.status === 200 && meshCore.data.length === 7, 'GET /api/agents/mesh/core returns 7 core agents');
    const meshAll = await request('GET', '/api/agents/mesh/all', null, false);
    assert(meshAll.status === 200 && meshAll.data.length === 37 && meshAll.data[0].mesh === 'core', 'GET /api/agents/mesh/all returns unified 37-agent mesh (core first)');

    // Test 19: Core agent execution through the legacy engine endpoint
    const coreRun = await request('POST', '/api/agents/AGT-SALES-001/run', { prompt: 'گزارش لیدهای جدید هفته' });
    assert(coreRun.status === 200 && coreRun.data.result.response.includes('AGT-SALES-001') && coreRun.data.result.response.includes('SOP-001'), 'POST /api/agents/AGT-SALES-001/run executes core agent with SOP references');
    assert(coreRun.data.result.mesh === 'core', 'Core agent execution is tagged with mesh=core');

    // Test 20: QA Governance Agent computes score from execution context
    const qaRun = await request('POST', '/api/agents/AGT-QA-001/run', { prompt: 'ارزیابی خروجی نهایی', context: { scores: { technical: 96, creative: 97, brand: 95, business: 94 } } });
    assert(qaRun.status === 200 && qaRun.data.result.response.includes('X_PLATINUM') && qaRun.data.result.response.includes('95.65'), 'AGT-QA-001 computes QA score 95.65 → X Platinum inside agent run');

    // Test 21: Organizational KPI Framework (project / knowledge / organism health)
    const kpiFw = await request('GET', '/api/os/kpi-framework', null, false);
    assert(kpiFw.status === 200 && kpiFw.data.categories.length === 3, 'GET /api/os/kpi-framework exposes 3 KPI categories (project, knowledge, organism health)');

    // Test 22: Agentic Analysis Framework (4-level anatomy + 5 agentic KPIs)
    const agentic = await request('GET', '/api/os/agentic-analysis', null, false);
    assert(agentic.status === 200 && agentic.data.kpis.length === 5 && agentic.data.anatomy && agentic.data.anatomy.perception, 'GET /api/os/agentic-analysis exposes 4-level anatomy + 5 agentic KPIs');

    // Test 23: Agent System Prompts codification (AGT-PROP-001 / AGT-QA-001)
    const promptsLib = await request('GET', '/api/os/agent-system-prompts', null, false);
    assert(promptsLib.status === 200 && promptsLib.data.prompts.length === 2, 'GET /api/os/agent-system-prompts exposes codified prompts for 2 core agents');
    const qaPrompt = promptsLib.data.prompts.find(p => p.agentCode === 'AGT-QA-001');
    assert(qaPrompt && qaPrompt.systemPrompt.includes('(Technical * 0.25) + (Creative * 0.30)'), 'AGT-QA-001 system prompt carries the 4-layer QA formula');
    const propPrompt = promptsLib.data.prompts.find(p => p.agentCode === 'AGT-PROP-001');
    assert(propPrompt && propPrompt.systemPrompt.includes('10-Part Media Architecture Proposal'), 'AGT-PROP-001 system prompt carries the 10-part proposal mission');

    // Test 24: Media Architecture Layers + 10-part Proposal Blueprint
    const mediaLayers = await request('GET', '/api/os/media-architecture-layers', null, false);
    const proposalBlueprint = await request('GET', '/api/os/proposal-blueprint', null, false);
    assert(mediaLayers.status === 200 && mediaLayers.data.layers.length === 5, '5 Media Architecture Layers (Attention -> Advocacy) exposed');
    assert(proposalBlueprint.status === 200 && proposalBlueprint.data.sections.length === 10, '10-part Proposal Blueprint (SOP-018) exposed');

    // Test 25: Proposal Engineering Pipeline (6-phase cycle, SOP-018 / AGT-PROP-001)
    const propPipe = await request('GET', '/api/os/proposal-pipeline', null, false);
    assert(propPipe.status === 200 && propPipe.data.phases.length === 6 && propPipe.data.agentCode === 'AGT-PROP-001', 'GET /api/os/proposal-pipeline exposes the 6-phase proposal engineering cycle');

    // Test 26: BMW proposal simulation case (AGT-PROP-001 + AGT-QA-001 execution trace)
    const simCase = await request('GET', '/api/os/simulation-cases/SIM-2026-054', null, false);
    assert(simCase.status === 200 && simCase.data.proposal.sections.length === 10, 'Simulation case exposes the 10-part BMW proposal (PRJ-2026-054)');
    assert(simCase.data.qaAuditReport.final_qa_score === 94.15 && simCase.data.qaAuditReport.quality_tier === 'X Gold', 'Simulation QA audit scores 94.15 → X Gold (Gate 8 passed)');
    assert(simCase.data.knowledgePackage.governance_metadata.x_ip_registered === true, 'Simulation knowledge package registered with X IP flag');

    // Test 27: QA formula consistency with simulation scores (96/92/95/94 → 94.15 X_GOLD)
    const simQa = await request('POST', '/api/os/qa-framework/score', { technical: 96, creative: 92, brand: 95, business: 94 }, false);
    assert(simQa.status === 200 && Math.abs(simQa.data.score - 94.15) < 0.01 && simQa.data.band.code === 'X_GOLD', 'QA Scorecard reproduces simulation result 94.15 → X Gold');

    // Test 28: 12 X Intelligence Engines with upstream operational missions
    const engines = await request('GET', '/api/os/intelligence-engines', null, false);
    assert(engines.status === 200 && engines.data.engines.length === 12, 'GET /api/os/intelligence-engines exposes the 12-engine cognitive core');
    const decisionEngine = engines.data.engines.find(e => e.id === 'ENG-DECISION');
    assert(decisionEngine && decisionEngine.role.includes('ریزش'), 'ENG-DECISION carries the predictive churn-alert mission');
    const proposalEngine = engines.data.engines.find(e => e.id === 'ENG-PROPOSAL');
    assert(proposalEngine && proposalEngine.role.includes('سیستم رشد'), 'ENG-PROPOSAL carries the growth-system proposal mission');

    // Test 29: Interaction architecture (Human Directed — AI Accelerated)
    const interaction = await request('GET', '/api/os/interaction-architecture', null, false);
    assert(interaction.status === 200 && interaction.data.corePrinciple.nameEn === 'Human Directed — AI Accelerated' && interaction.data.humanAiCycle.length === 6, 'Human+AI interaction cycle (6 steps) exposed');
    assert(interaction.data.agentMesh.chain.length === 7 && interaction.data.reasoningFlows.decisionFilters.length === 5, 'Agent Mesh chain (7 agents) + 5 decision filters exposed');
    assert(interaction.data.reasoningFlows.reasoningPipeline.length === 5 && interaction.data.evolutionLoop.engine === 'Evolution Engine', 'Reasoning pipeline (5 steps) + Evolution Loop exposed');

    // Test 30: Backend tech stack (SX-XOS-TECH-BACKEND-v1.0) + security governance
    const tech = await request('GET', '/api/os/tech-stack', null, false);
    assert(tech.status === 200 && tech.data.infrastructureStack.length === 6 && tech.data.security.dataClassification.length === 4, 'Backend tech stack exposes 6 infrastructure components + 4-level data classification');
    assert(tech.data.entityRegistry.entityCodes.length === 7, 'Entity registry exposes 7 entity code families (CL/PRJ/AST/PRM/SOP/AGT/RSH)');
    assert(tech.data.bootstrapRoadmap && tech.data.bootstrapRoadmap.steps.length === 4, 'Backend bootstrap roadmap exposes 4 operational steps (SQL/JWT/RAG/System Prompts)');

    // Test 31: Dashboard model (4 layers + 3 role views) + AI production simulation + enriched metadata
    const dash = await request('GET', '/api/os/dashboard-model', null, false);
    assert(dash.status === 200 && dash.data.monitoringLayers.length === 4 && dash.data.roleViews.length === 3, 'Dashboard model exposes 4 monitoring layers + 3 role views');
    const aiSim = await request('GET', '/api/os/simulation-cases/SIM-AI-2026-089', null, false);
    assert(aiSim.status === 200 && aiSim.data.pipeline.length === 6, 'AI production simulation exposes the 6-step pipeline (BMW teaser)');
    assert(aiSim.data.steps.qaAudit.log.qa_verification.style_consistency === 0.96 && aiSim.data.steps.qaAudit.result.includes('X Gold'), 'AI production QA log: style consistency 0.96 → X Gold');
    const metaSchema = await request('GET', '/api/os/metadata-schema', null, false);
    assert(metaSchema.status === 200 && metaSchema.data.categories.find(c => c.key === 'contextual').fields.includes('Temperature'), 'Core metadata schema enriched with DB-level fields (Temperature in contextual)');

    // Test 32: Phase 1 — DB bootstrap script + media_assets DDL (4-layer metadata + vector)
    const dbInit = await request('GET', '/api/os/db-init', null, false);
    assert(dbInit.status === 200 && dbInit.data.sql.includes('CREATE TABLE IF NOT EXISTS projects') && dbInit.data.sql.includes('v_project_gate_state'), 'GET /api/os/db-init exposes Phase 1 bootstrap SQL (tables + v_project_gate_state view)');
    const mediaDdl = await request('GET', '/api/os/media-assets-ddl', null, false);
    assert(mediaDdl.status === 200 && mediaDdl.data.embedding.dimensions === 1024 && mediaDdl.data.sql.includes('VECTOR(1024)'), 'GET /api/os/media-assets-ddl exposes VECTOR(1024) column with bge-m3 embedding spec');
    assert(mediaDdl.data.sql.includes('operational_metadata') && mediaDdl.data.sql.includes('governance_metadata') && mediaDdl.data.sql.includes('vector_cosine_ops'), 'media_assets DDL carries 4 metadata layers + HNSW cosine index');

    // Test 33: Phase 2 — DB triggers + Universal ID generator/validator
    const trg = await request('GET', '/api/os/db-triggers', null, false);
    assert(trg.status === 200 && trg.data.items.length === 3 && trg.data.items.find(t => t.name === 'trg_gate_advance'), 'GET /api/os/db-triggers exposes trg_gate_advance + 2 automation triggers');
    const idGenSpec = await request('GET', '/api/os/id-generator', null, false);
    assert(idGenSpec.status === 200 && idGenSpec.data.formula === 'SX-[Type]-[Domain]-[Year]-[ID]', 'GET /api/os/id-generator exposes SQL/JS parity spec');
    const idOk = await request('POST', '/api/os/id/validate', { id: 'SX-AST-IMG-00041' }, false);
    assert(idOk.status === 200 && idOk.data.valid === true && idOk.data.parts.type === 'AST', 'POST /api/os/id/validate accepts SX-AST-IMG-00041');
    const idBad = await request('POST', '/api/os/id/validate', { id: 'XST-INVALID' }, false);
    assert(idBad.status === 400 && idBad.data.success === false, 'POST /api/os/id/validate rejects malformed IDs with 400');

    // Test 34: Phase 3 — workflow matrix (6×11, ●◐○★) + automation map (12 operations)
    const wm = await request('GET', '/api/os/workflow-matrix', null, false);
    assert(wm.status === 200 && wm.data.stages.length === 11 && wm.data.services.length === 6 && wm.data.cellCount === 66, 'GET /api/os/workflow-matrix exposes the 6×11 service workflow matrix');
    assert(wm.data.legend.map(l => l.symbol).join('') === '●◐○★', 'Workflow matrix legend carries ●◐○★ symbols');
    const am = await request('GET', '/api/os/automation-map', null, false);
    assert(am.status === 200 && am.data.operations.length === 12 && am.data.levels.length === 5, 'GET /api/os/automation-map exposes 12 operations across 5 automation levels');

    // Test 35: Phase 4 — RAG pipeline + FastAPI orchestrator
    const rag = await request('GET', '/api/os/rag-pipeline', null, false);
    assert(rag.status === 200 && rag.data.steps.length === 6 && rag.data.vectorStore.embeddingModel === 'Xenova/bge-m3', 'GET /api/os/rag-pipeline exposes the 6-step bge-m3 retrieval pipeline');
    const fa = await request('GET', '/api/os/fastapi-orchestrator', null, false);
    assert(fa.status === 200 && fa.data.framework.name === 'FastAPI' && fa.data.interfaces.length === 5, 'GET /api/os/fastapi-orchestrator exposes the 5 service interfaces');

    // Test 36: STAGE_GATES automationLevel enrichment + package wiring of Phase 1–4 constants
    const gatesAutomation = await request('GET', '/api/os/stage-gates', null, false);
    assert(gatesAutomation.status === 200 && gatesAutomation.data.gates.length === 10 && gatesAutomation.data.gates.every(g => typeof g.automationLevel === 'string' && g.automationLevel.length > 0), 'All 10 STAGE_GATES carry automationLevel (Human / Hybrid / AI Assisted)');
    const pkg = await request('GET', '/api/os', null, false);
    assert(pkg.status === 200 && pkg.data.dbInit && pkg.data.workflowMatrix && pkg.data.automationMap && pkg.data.ragPipeline && pkg.data.fastapiOrchestrator, 'buildXosPackage embeds Phase 1–4 spec constants (dbInit/workflowMatrix/automationMap/rag/fastapi)');

    // Test 37: OS settings read is public and never leaks credentials (T-036)
    const settingsRead = await request('GET', '/api/os/settings', null, false);
    assert(settingsRead.status === 200 && settingsRead.data.success === true && typeof settingsRead.data.preferences === 'object', 'GET /api/os/settings returns a preferences object');
    assert(!JSON.stringify(settingsRead.data).includes('defaultPasskey'), 'GET /api/os/settings never exposes defaultPasskey');

    // Test 38: settings write requires auth and strips credential-shaped keys (T-036)
    const settingsAnon = await request('PUT', '/api/os/settings', { themeMode: 'DARK' }, false);
    assert(settingsAnon.status === 401, 'PUT /api/os/settings without token → 401');
    const settingsWrite = await request('PUT', '/api/os/settings', { themeMode: 'DARK', isPersian: true, roguePasskey: 'x' });
    assert(settingsWrite.status === 200 && settingsWrite.data.preferences.themeMode === 'DARK' && settingsWrite.data.preferences.isPersian === true, 'PUT /api/os/settings persists allowed preference keys');
    assert(Array.isArray(settingsWrite.data.rejected) && settingsWrite.data.rejected.includes('roguePasskey') && settingsWrite.data.preferences.roguePasskey === undefined, 'PUT /api/os/settings rejects credential-shaped keys');

    // Test 39: profile self-update via PUT /api/auth/me (T-035)
    const meUpdate = await request('PUT', '/api/auth/me', { displayName: 'مدیر آزمون', hubRole: 'X Media' });
    assert(meUpdate.status === 200 && meUpdate.data.user.displayName === 'مدیر آزمون' && meUpdate.data.user.hubRole === 'X Media', 'PUT /api/auth/me updates displayName + hubRole for the current user');
    assert(meUpdate.data.user.passwordHash === undefined, 'PUT /api/auth/me never returns passwordHash');

    // Test 40: Firebase exchange input validation + failure modes (T-038)
    const fbMissing = await request('POST', '/api/auth/firebase', {}, false);
    assert(fbMissing.status === 400, 'POST /api/auth/firebase without idToken → 400');
    const fbInvalid = await request('POST', '/api/auth/firebase', { idToken: 'not-a-real-token' }, false);
    assert(fbInvalid.status === 401 || fbInvalid.status === 503, 'POST /api/auth/firebase with invalid token → 401 (or 503 when verifier unavailable)');

    // Test 41: Content OS brief schema is registered in the CMS (T-056)
    const cmsSchemas = await request('GET', '/api/cms/schemas', null, false);
    const briefSchema = Array.isArray(cmsSchemas.data)
      ? cmsSchemas.data.find(s => s.slug === 'content_brief')
      : (cmsSchemas.data.schemas || []).find(s => s.slug === 'content_brief');
    assert(!!briefSchema, 'GET /api/cms/schemas includes the content_brief schema (T-056)');
    assert(!!briefSchema && ['hub', 'channel', 'objective'].every(f => briefSchema.fields.some(field => field.name === f && field.required === true)), 'content_brief enforces required hub/channel/objective fields matching ContentBrief');

    // Test 42: production readiness + security guards
    const ready = await request('GET', '/api/health/ready', null, false);
    assert(ready.status === 200 && ready.data.status === 'ready' && ready.data.checks.database.ok === true, 'GET /api/health/ready validates a readable JSON store');
    assert(ready.data.checks.rag && typeof ready.data.checks.rag.configured === 'boolean', 'readiness reports Persian RAG configuration without network calls');

    const { validateProductionSecurity, DEFAULT_JWT_SECRET } = require('../server/productionGuards');
    assert(validateProductionSecurity({ NODE_ENV: 'development' }).skipped === true, 'production security guard is skipped outside production');
    let rejectedWeakSecret = false;
    try {
      validateProductionSecurity({ NODE_ENV: 'production', JWT_SECRET: 'short' });
    } catch {
      rejectedWeakSecret = true;
    }
    assert(rejectedWeakSecret, 'production boot rejects a short JWT_SECRET');
    let rejectedDefaultSecret = false;
    try {
      validateProductionSecurity({ NODE_ENV: 'production', JWT_SECRET: DEFAULT_JWT_SECRET });
    } catch {
      rejectedDefaultSecret = true;
    }
    assert(rejectedDefaultSecret, 'production boot rejects the repository default JWT_SECRET');
    assert(validateProductionSecurity({ NODE_ENV: 'production', JWT_SECRET: 'a'.repeat(40) }).ok === true, 'production boot accepts a strong JWT_SECRET');

  } catch (err) {
    console.error('Test execution failed:', err);
    failed++;
  } finally {
    server.close();
    // Drop the throwaway store — nothing from this run may survive.
    fs.rmSync(TMP_STORE_DIR, { recursive: true, force: true });
  }

  console.log(`\n========================================`);
  console.log(`📊 Test Results: ${passed} Passed, ${failed} Failed`);
  console.log(`========================================\n`);

  if (failed > 0) {
    process.exit(1);
  }
}

if (require.main === module) {
  runTests();
}

module.exports = runTests;
