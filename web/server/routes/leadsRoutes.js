const express = require('express');
const router = express.Router();
const db = require('../db');
const workflowEngine = require('../workflowEngine');
const { validate } = require('../middleware/validationMiddleware');
const { requireAuth, requireRole } = require('../middleware/authMiddleware');

// Get All Leads
router.get('/', (req, res) => {
  res.json(db.data.leads);
});

// Get Single Lead
router.get('/:id', (req, res) => {
  const lead = db.data.leads.find(l => l.id === req.params.id || l.code === req.params.id);
  if (!lead) return res.status(404).json({ error: "لید یافت نشد." });
  res.json(lead);
});

// Create Lead (Public Intake Form) — validation but no auth (public form)
router.post('/', validate('leadCreate'), (req, res) => {
  try {
    const newLead = workflowEngine.createLead(req.validated);
    res.status(201).json({
      success: true,
      message: "لید با موفقیت ثبت شد و در صف ارزیابی اولیه قرار گرفت.",
      leadCode: newLead.code,
      lead: newLead
    });
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

// Convert Lead to 15-Phase Project (auth required)
router.post('/:id/convert', requireAuth, requireRole('PM', 'Admin', 'SuperAdmin'), (req, res) => {
  try {
    const project = workflowEngine.convertLeadToProject(req.params.id, req.body);
    res.json({
      success: true,
      message: `لید با موفقیت به پروژه سازمانی با کد ${project.code} تبدیل شد.`,
      projectCode: project.code,
      project: project
    });
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

module.exports = router;
