const express = require('express');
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
