const express = require('express');
const router = express.Router();
const agentMesh = require('../agentMesh');

// Get All 30 AI Agents (extended mesh — backward compatible)
router.get('/', (req, res) => {
  res.json(agentMesh.getAgents());
});

// Get X OS Core Agent Mesh (7 cognitive-core agents of the 5-layer architecture)
router.get('/mesh/core', (req, res) => {
  res.json(agentMesh.getCoreAgents());
});

// Get Unified Mesh (7 core + 30 extended = 37, core normalized to legacy shape)
router.get('/mesh/all', (req, res) => {
  res.json(agentMesh.getAllAgents());
});

// Get Single Agent
router.get('/:id', (req, res) => {
  const agent = agentMesh.getAgentById(req.params.id);
  if (!agent) return res.status(404).json({ error: "ایجنت یافت نشد." });
  res.json(agent);
});

// Execute Task with Agent
router.post('/:id/run', async (req, res) => {
  try {
    const { prompt, context } = req.body;
    if (!prompt) return res.status(400).json({ error: "پرامپت ارسالی نمی‌تواند خالی باشد." });

    const result = await agentMesh.runAgentTask(req.params.id, prompt, context);
    res.json({
      success: true,
      result: result
    });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Get Agent Execution Logs
router.get('/meta/logs', (req, res) => {
  res.json(agentMesh.getExecutionLogs());
});

module.exports = router;
