/**
 * Workflow Routes — /api/workflow/*
 * Scraping integrated with 15-phase workflow engine.
 */
const express = require('express');
const router = express.Router();
const workflowIntegration = require('../services/workflowIntegration');
const { optionalAuth } = require('../middleware/authMiddleware');

// POST /api/workflow/scrape — Execute phase-linked scrape
router.post('/scrape', optionalAuth, async (req, res) => {
  try {
    const { projectId, phase, urls, options } = req.body;
    if (!projectId || !phase || !Array.isArray(urls) || urls.length === 0) {
      return res.status(400).json({ error: 'projectId, phase, and urls array are required' });
    }
    if (phase < 1 || phase > 15) {
      return res.status(400).json({ error: 'phase must be between 1 and 15' });
    }
    if (urls.length > 20) {
      return res.status(400).json({ error: 'Maximum 20 URLs per workflow scrape' });
    }

    const result = await workflowIntegration.executePhaseScrape({ projectId, phase, urls, options });
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// GET /api/workflow/project/:projectId — List project workflows
// NOTE: must be registered before /:workflowId, otherwise the catch-all shadows it.
router.get('/project/:projectId', optionalAuth, (req, res) => {
  const wfs = workflowIntegration.listProjectWorkflows(req.params.projectId);
  res.json({ success: true, data: wfs });
});

// GET /api/workflow/preset/:phase — Get phase scraping preset
router.get('/preset/:phase', optionalAuth, (req, res) => {
  const phase = parseInt(req.params.phase);
  if (isNaN(phase) || phase < 1 || phase > 15) {
    return res.status(400).json({ error: 'phase must be 1-15' });
  }
  const preset = workflowIntegration.getPhasePreset(phase);
  res.json({ success: true, data: { phase, ...preset } });
});

// GET /api/workflow/:workflowId — Get workflow status (catch-all, registered last)
router.get('/:workflowId', optionalAuth, (req, res) => {
  const wf = workflowIntegration.getWorkflow(req.params.workflowId);
  if (!wf) return res.status(404).json({ error: 'Workflow not found' });
  res.json({ success: true, data: wf });
});

module.exports = router;
