// @ts-nocheck
const express = require('express');
const router = express.Router();
const db = require('../db');
const {
  XOS_VERSION,
  XOS_WORKFLOW,
  XOS_AGENTS,
  XOS_SOPS,
  PROMPT_STANDARD,
  QA_FRAMEWORK,
  STAGE_GATES,
  XOS_KPI_FRAMEWORK,
  AGENTIC_KPI_FRAMEWORK,
  AGENT_SYSTEM_PROMPTS,
  MEDIA_ARCHITECTURE_LAYERS,
  PROPOSAL_BLUEPRINT_SECTIONS,
  PROPOSAL_ENGINEERING_PIPELINE,
  XOS_SIMULATION_CASES,
  X_INTELLIGENCE_ENGINES,
  XOS_INTERACTION_ARCHITECTURE,
  XOS_TECH_STACK,
  XOS_DASHBOARD_MODEL,
  METADATA_SCHEMA,
  XOS_SIX_LAYERS,
  BUSINESS_HUBS_DIRECTORY,
  REVENUE_ENGINES_MODEL,
  ID_STANDARDS,
  DB_INIT_SCRIPT,
  MEDIA_ASSETS_DDL,
  DB_TRIGGERS,
  UNIVERSAL_ID_GENERATOR,
  validateXosId,
  WORKFLOW_MATRIX,
  AUTOMATION_MAP,
  RAG_PIPELINE,
  FASTAPI_ORCHESTRATOR,
  computeQaScore,
  generateXosId,
  findCoreAgent,
  buildXosPackage
} = require('../xosArchitecture');

// ─────────────────────────────────────────────────────────────
// X OS - 5-Layer Enterprise Architecture API
// Layer 1: Production Workflows (+ Automation Map)
// Layer 2: Agent Mesh (Anatomy + SOP + KPI)
// Layer 3: Prompt Engineering Standard (6-part formula)
// Layer 4: QA Scorecard + 10 Stage Gates + KPI & Agentic Analysis Frameworks
// Layer 4+: Agent System Prompts (AGT-PROP-001 / AGT-QA-001) + Media Architecture
// Layer 4+: Proposal Engineering Pipeline + Operational Simulation Cases
// Intelligence Layer: 12 X Intelligence Engines + Interaction Architecture
// Backend/Infra: Tech Stack (SX-XOS-TECH-BACKEND) + Dashboard Model
// Layer 5: Metadata Schema + Universal ID Standards
// ─────────────────────────────────────────────────────────────

// GET /api/os - full architecture package (canonical buildXosPackage + generatedAt)
router.get('/', (req, res) => {
  res.json({ generatedAt: new Date().toISOString(), ...buildXosPackage() });
});

// ── Layer 1 - Workflow ───────────────────────────────────────

// GET /api/os/workflow - 14-stage cycle with automation map
router.get('/workflow', (req, res) => {
  res.json({
    nameFa: XOS_WORKFLOW.nameFa,
    nameEn: XOS_WORKFLOW.nameEn,
    cycleLength: XOS_WORKFLOW.cycleLength,
    automationLegend: XOS_WORKFLOW.automationLegend,
    knowledgeLoop: XOS_WORKFLOW.knowledgeLoop,
    phases: XOS_WORKFLOW.phases
  });
});

// GET /api/os/workflow/:phase - single stage (0..13)
router.get('/workflow/:phase', (req, res) => {
  const idx = Number(req.params.phase);
  const phase = XOS_WORKFLOW.phases.find(p => p.phase === idx);
  if (!phase) return res.status(404).json({ error: "فاز مورد نظر یافت نشد (بازه معتبر: ۰ تا ۱۳)." });
  res.json(phase);
});
// ── Layer 2 - Agent Mesh ─────────────────────────────────────

// GET /api/os/agents - 7 core agents (anatomy + SOPs + KPIs)
router.get('/agents', (req, res) => {
  res.json(XOS_AGENTS);
});

// GET /api/os/agents/:code - single agent by id / code / universalId
router.get('/agents/:code', (req, res) => {
  const agent = findCoreAgent(req.params.code);
  if (!agent) return res.status(404).json({ error: "عامل هوشمند مورد نظر یافت نشد." });
  res.json(agent);
});

// GET /api/os/agents/:code/kpis - agent KPIs
router.get('/agents/:code/kpis', (req, res) => {
  const agent = findCoreAgent(req.params.code);
  if (!agent) return res.status(404).json({ error: "عامل هوشمند مورد نظر یافت نشد." });
  res.json({ agent: agent.code, universalId: agent.universalId, kpis: agent.kpis });
});

// GET /api/os/agents/:code/sops - resolved SOP registry entries of an agent
router.get('/agents/:code/sops', (req, res) => {
  const agent = findCoreAgent(req.params.code);
  if (!agent) return res.status(404).json({ error: "عامل هوشمند مورد نظر یافت نشد." });
  res.json({ agent: agent.code, sops: XOS_SOPS.filter(s => agent.sops.includes(s.code)) });
});

// GET /api/os/sops - SOP library (?agent=AGT-PROD-001 to filter)
router.get('/sops', (req, res) => {
  const agentCode = req.query.agent;
  const sops = agentCode ? XOS_SOPS.filter(s => s.ownerAgent === agentCode) : XOS_SOPS;
  res.json(sops);
});

// ── Layer 3 - Prompt Standard ────────────────────────────────

router.get('/prompt-standard', (req, res) => {
  res.json(PROMPT_STANDARD);
});
// ── Layer 4 - QA Framework & Stage Gates ─────────────────────

router.get('/qa-framework', (req, res) => {
  res.json({ scorecard: QA_FRAMEWORK, stageGatesCount: STAGE_GATES.length });
});

// POST /api/os/qa-framework/score - compute Final QA Score (4-layer formula)
router.post('/qa-framework/score', (req, res) => {
  try {
    const result = computeQaScore(req.body || {});
    res.json({
      success: true,
      formula: QA_FRAMEWORK.formula,
      ...result
    });
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

router.get('/stage-gates', (req, res) => {
  res.json({ gates: STAGE_GATES });
});

// GET /api/os/kpi-framework - organizational KPIs (project / knowledge / organism health)
router.get('/kpi-framework', (req, res) => {
  res.json(XOS_KPI_FRAMEWORK);
});

// GET /api/os/agentic-analysis - agentic analysis framework (4-level anatomy + 5 agentic KPIs)
router.get('/agentic-analysis', (req, res) => {
  res.json(AGENTIC_KPI_FRAMEWORK);
});

// GET /api/os/agent-system-prompts - codified system prompts of the core agents
router.get('/agent-system-prompts', (req, res) => {
  res.json(AGENT_SYSTEM_PROMPTS);
});

// GET /api/os/agent-system-prompts/:code - single agent prompt by id / code / universalId
router.get('/agent-system-prompts/:code', (req, res) => {
  const agent = findCoreAgent(req.params.code);
  const entry = agent && AGENT_SYSTEM_PROMPTS.prompts.find(p => p.agentCode === agent.code);
  if (!entry) return res.status(404).json({ error: "پرامپت سیستمی برای عامل مورد نظر یافت نشد." });
  res.json(entry);
});

// GET /api/os/media-architecture-layers - 5 Media Architecture Layers (Attention -> Advocacy)
router.get('/media-architecture-layers', (req, res) => {
  res.json({ layers: MEDIA_ARCHITECTURE_LAYERS });
});

// GET /api/os/proposal-blueprint - 10-part proposal structure (SOP-018)
router.get('/proposal-blueprint', (req, res) => {
  res.json({ sop: "SOP-018", sections: PROPOSAL_BLUEPRINT_SECTIONS });
});

// GET /api/os/proposal-pipeline - 6-phase proposal engineering cycle (SOP-018 / AGT-PROP-001)
router.get('/proposal-pipeline', (req, res) => {
  res.json(PROPOSAL_ENGINEERING_PIPELINE);
});

// GET /api/os/simulation-cases - operational simulation cases (agent execution traces)
router.get('/simulation-cases', (req, res) => {
  res.json(XOS_SIMULATION_CASES);
});

// GET /api/os/simulation-cases/:caseId - single simulation case
router.get('/simulation-cases/:caseId', (req, res) => {
  const c = XOS_SIMULATION_CASES.cases.find(x => x.caseId === req.params.caseId);
  if (!c) return res.status(404).json({ error: "مورد شبیه‌سازی مورد نظر یافت نشد." });
  res.json(c);
});

// GET /api/os/intelligence-engines - 12 X Intelligence Engines (Intelligence Layer cognitive core)
router.get('/intelligence-engines', (req, res) => {
  res.json({ layer: "Intelligence Layer", engines: X_INTELLIGENCE_ENGINES });
});

// GET /api/os/interaction-architecture - human+AI cycle, agent mesh chain, reasoning flows, evolution loop
router.get('/interaction-architecture', (req, res) => {
  res.json(XOS_INTERACTION_ARCHITECTURE);
});

// GET /api/os/tech-stack - backend/database/AI infrastructure (SX-XOS-TECH-BACKEND-v1.0)
router.get('/tech-stack', (req, res) => {
  res.json(XOS_TECH_STACK);
});

// GET /api/os/dashboard-model - management dashboard monitoring layers & role views
router.get('/dashboard-model', (req, res) => {
  res.json(XOS_DASHBOARD_MODEL);
});

// ── Layer 5 - Metadata Schema & Universal ID ─────────────────

router.get('/metadata-schema', (req, res) => {
  res.json(METADATA_SCHEMA);
});

router.get('/id-standards', (req, res) => {
  res.json(ID_STANDARDS);
});

// POST /api/os/id/generate - generate a Universal ID (SX-[Type]-[Domain]-[Year]-[ID])
router.post('/id/generate', (req, res) => {
  try {
    const { type, domain, seq, includeYear, pad } = req.body || {};
    const id = generateXosId(type, domain, seq, { includeYear, pad });
    db.logAudit("ID_GENERATED", "X OS Engine", `شناسه یکتای ${id} تولید شد.`);
    res.status(201).json({ success: true, id, formula: ID_STANDARDS.formula });
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

// ── Phase 1–5 - Infrastructure Specs (DB / ID / Workflow / RAG / FastAPI) ──

// GET /api/os/db-init - Phase 1 database bootstrap script (idempotent SQL)
router.get('/db-init', (req, res) => {
  res.json(DB_INIT_SCRIPT);
});

// GET /api/os/media-assets-ddl - media_assets DDL (4-layer metadata + VECTOR(1024))
router.get('/media-assets-ddl', (req, res) => {
  res.json(MEDIA_ASSETS_DDL);
});

// GET /api/os/db-triggers - automation triggers (updated_at, gate policy, asset IDs)
router.get('/db-triggers', (req, res) => {
  res.json(DB_TRIGGERS);
});

// GET /api/os/id-generator - Universal ID generator (SQL + JS parity)
router.get('/id-generator', (req, res) => {
  res.json(UNIVERSAL_ID_GENERATOR);
});

// POST /api/os/id/validate - validate a Universal ID (SX-[Type]-[Domain]-[Year]-[ID])
router.post('/id/validate', (req, res) => {
  const result = validateXosId((req.body || {}).id);
  if (result.valid) return res.json({ success: true, ...result });
  res.status(400).json({ success: false, error: result.reason });
});

// GET /api/os/workflow-matrix - 6 services × 11 stages matrix (●◐○★)
router.get('/workflow-matrix', (req, res) => {
  res.json(WORKFLOW_MATRIX);
});

// GET /api/os/automation-map - 12 operations across Human/AI/System columns
router.get('/automation-map', (req, res) => {
  res.json(AUTOMATION_MAP);
});

// GET /api/os/rag-pipeline - 6-step knowledge retrieval pipeline (bge-m3 / pgvector)
router.get('/rag-pipeline', (req, res) => {
  res.json(RAG_PIPELINE);
});

// GET /api/os/fastapi-orchestrator - FastAPI AI orchestrator contract
router.get('/fastapi-orchestrator', (req, res) => {
  res.json(FASTAPI_ORCHESTRATOR);
});

// GET /api/os/export - full architecture package as a JSON attachment
router.get('/export', (req, res) => {
  res.setHeader('Content-Type', 'application/json');
  res.setHeader('Content-Disposition', 'attachment; filename="xos-architecture-package.json"');
  res.json({
    system: "X OS",
    version: XOS_VERSION,
    exportedAt: new Date().toISOString(),
    workflow: XOS_WORKFLOW,
    agents: XOS_AGENTS,
    sops: XOS_SOPS,
    promptStandard: PROMPT_STANDARD,
    qa: { scorecard: QA_FRAMEWORK, stageGates: STAGE_GATES },
    kpiFramework: XOS_KPI_FRAMEWORK,
    agenticAnalysis: AGENTIC_KPI_FRAMEWORK,
    agentSystemPrompts: AGENT_SYSTEM_PROMPTS,
    mediaArchitectureLayers: MEDIA_ARCHITECTURE_LAYERS,
    proposalBlueprint: PROPOSAL_BLUEPRINT_SECTIONS,
    proposalPipeline: PROPOSAL_ENGINEERING_PIPELINE,
    simulationCases: XOS_SIMULATION_CASES,
    intelligenceEngines: X_INTELLIGENCE_ENGINES,
    interactionArchitecture: XOS_INTERACTION_ARCHITECTURE,
    techStack: XOS_TECH_STACK,
    dashboardModel: XOS_DASHBOARD_MODEL,
    metadata: METADATA_SCHEMA,
    idStandards: ID_STANDARDS
  });
});

// ── Workspace UI preferences (Phase 19 / T-036) ──────────────
// Stored under settings.preferences — deliberately SEPARATE from
// settings.defaultPasskey, which must never be readable or writable
// through this endpoint (P2-1).
const { requireAuth } = require('../middleware/authMiddleware');

router.get('/settings', (req, res) => {
  const preferences = (db.data.settings && db.data.settings.preferences) || {};
  res.json({ success: true, preferences });
});

router.put('/settings', requireAuth, (req, res) => {
  const incoming = req.body || {};
  if (typeof incoming !== 'object' || Array.isArray(incoming)) {
    return res.status(400).json({ error: 'بدنهٔ درخواست باید یک آبجکت JSON باشد.' });
  }
  if (!db.data.settings) db.data.settings = {};
  if (!db.data.settings.preferences) db.data.settings.preferences = {};

  const rejected = [];
  for (const [key, value] of Object.entries(incoming)) {
    // Never allow credential-shaped keys through the preferences channel.
    if (/passkey|password|secret|token/i.test(key)) {
      rejected.push(key);
      continue;
    }
    db.data.settings.preferences[key] = value;
  }
  db.logAudit('OS_SETTINGS_UPDATED', req.user.username, `کلیدها: ${Object.keys(incoming).join(', ')}`);
  db.save();

  res.json({ success: true, preferences: db.data.settings.preferences, rejected });
});

module.exports = router;


