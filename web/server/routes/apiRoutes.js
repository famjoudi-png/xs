const express = require('express');
const fs = require('fs');
const router = express.Router();
const db = require('../db');

// System Health & Overview Stats
router.get('/health', (req, res) => {
  res.json({
    status: "ok",
    system: "Studio X Universal Content OS",
    uptime: process.uptime(),
    timestamp: new Date().toISOString()
  });
});

// Production readiness (no external network calls, deterministic).
// Liveness (/health) only proves the process is up; readiness also proves the
// JSON store and optional users file are readable and parseable.
router.get('/health/ready', (req, res) => {
  const checks = {
    database: { ok: false, path: db.storageFile },
    users: { ok: true, path: db.usersFile, optional: true },
    rag: {
      ok: true,
      configured: Boolean(process.env.PERSIAN_RAG_ENDPOINT),
      endpoint: process.env.PERSIAN_RAG_ENDPOINT || null
    }
  };

  try {
    const parsed = JSON.parse(fs.readFileSync(db.storageFile, 'utf8'));
    checks.database.ok = Boolean(parsed && typeof parsed === 'object');
    checks.database.collections = Object.keys(parsed).length;
  } catch (err) {
    checks.database.error = err.message;
  }

  if (db.usersFile && fs.existsSync(db.usersFile)) {
    try {
      const parsedUsers = JSON.parse(fs.readFileSync(db.usersFile, 'utf8'));
      checks.users.ok = Array.isArray(parsedUsers.users);
      checks.users.count = parsedUsers.users.length;
    } catch (err) {
      checks.users.ok = false;
      checks.users.error = err.message;
    }
  }

  const ready = checks.database.ok && checks.users.ok;
  res.status(ready ? 200 : 503).json({
    status: ready ? 'ready' : 'not_ready',
    system: 'Studio X Universal Content OS',
    uptime: process.uptime(),
    timestamp: new Date().toISOString(),
    checks
  });
});

router.get('/stats', (req, res) => {
  res.json({
    governanceDocs: db.data.documents.length,
    hubs: db.data.hubs.length,
    serviceFamilies: db.data.services.length,
    aiAgents: db.data.agents.length,
    activeProjects: db.data.projects.length,
    leads: db.data.leads.length,
    sops: db.data.sops.length,
    prompts: db.data.prompts.length,
    teamMembers: db.data.team.length,
    nexusPartners: db.data.nexus_partners.length,
    xos: {
      version: db.data.xos.version,
      layers: db.data.xos.layers.length,
      coreAgents: db.data.xos.agents.length,
      sops: db.data.xos.sops.length,
      stageGates: db.data.xos.qa.stageGates.length,
      workflowPhases: db.data.xos.workflow.cycleLength
    }
  });
});

// Settings & Brand Metadata
router.get('/settings', (req, res) => {
  res.json(db.data.settings);
});

// Audit Trail Logs
router.get('/audit-logs', (req, res) => {
  res.json(db.data.audit_logs);
});

// Cursor IDE Data Export Bundle
router.get('/export/cursor', (req, res) => {
  const exportPackage = db.generateCursorDataExport();
  res.setHeader('Content-Type', 'application/json');
  res.setHeader('Content-Disposition', 'attachment; filename="cursor-data-export.json"');
  res.json(exportPackage);
});

module.exports = router;
