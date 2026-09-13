const express = require('express');
const router = express.Router();
const db = require('../db');
const workflowEngine = require('../workflowEngine');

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

// Create Lead (Public Intake Form)
router.post('/', (req, res) => {
  try {
    const newLead = workflowEngine.createLead(req.body);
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

// Convert Lead to 15-Phase Project
router.post('/:id/convert', (req, res) => {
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
