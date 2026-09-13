const express = require('express');
const router = express.Router();
const agentMesh = require('../agentMesh');

// Get All 30 AI Agents
router.get('/', (req, res) => {
  res.json(agentMesh.getAgents());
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
