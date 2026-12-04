/**
 * Strategic Routes — /api/strategic/*
 * Agent Mesh, Intelligence, Governance, Evolution endpoints.
 */
const express = require('express');
const router = express.Router();
const strategicService = require('../services/strategicService');
const { optionalAuth } = require('../middleware/authMiddleware');

// POST /api/strategic/delegate — Delegate task to agent
router.post('/delegate', optionalAuth, async (req, res) => {
  try {
    const { agentId, urls, query, options } = req.body;
    if (!agentId) return res.status(400).json({ error: 'agentId is required' });
    const result = await strategicService.delegateToAgent(agentId, { urls, query, options });
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// GET /api/strategic/agents — List all agents
router.get('/agents', optionalAuth, (req, res) => {
  res.json({ success: true, data: strategicService.listAgents() });
});

// POST /api/strategic/agents — Register custom agent
router.post('/agents', optionalAuth, (req, res) => {
  try {
    const result = strategicService.registerAgent(req.body);
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

// GET /api/strategic/intelligence — Intelligence dashboard
router.get('/intelligence', optionalAuth, (req, res) => {
  res.json({ success: true, data: strategicService.getIntelligenceDashboard() });
});

// GET /api/strategic/audit — Governance audit log
router.get('/audit', optionalAuth, (req, res) => {
  const { agentId, startDate, endDate, limit } = req.query;
  const logs = strategicService.getAuditLog({
    agentId, startDate, endDate,
    limit: limit ? parseInt(limit) : undefined,
  });
  res.json({ success: true, data: logs });
});

// GET /api/strategic/evolution — Evolution report
router.get('/evolution', optionalAuth, (req, res) => {
  res.json({ success: true, data: strategicService.getEvolutionReport() });
});

module.exports = router;
