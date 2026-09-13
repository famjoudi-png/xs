const express = require('express');
const router = express.Router();
const db = require('../db');
const workflowEngine = require('../workflowEngine');

// Get All Projects
router.get('/', (req, res) => {
  res.json(db.data.projects);
});

// Create Project (Dashboard "New Project" dialog)
router.post('/', (req, res) => {
  try {
    const project = workflowEngine.createProject(req.body || {});
    res.status(201).json(project);
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

// Get Project Lifecycle Metadata (15 Phases & 10 Gates)
router.get('/meta/phases', (req, res) => {
  res.json({
    phases: workflowEngine.getWorkflowPhases(),
    qaLayers: workflowEngine.getQaLayers()
  });
});

// Get Single Project
router.get('/:id', (req, res) => {
  const project = db.data.projects.find(p => p.id === req.params.id || p.code === req.params.id);
  if (!project) return res.status(404).json({ error: "پروژه یافت نشد." });
  res.json(project);
});

// Advance Project Phase & Pass Stage Gate
router.post('/:id/advance', (req, res) => {
  try {
    const approvedBy = req.body.approvedBy || "Lead Architect";
    const updatedProject = workflowEngine.advanceProjectPhase(req.params.id, approvedBy);
    res.json({
      success: true,
      message: `پروژه با موفقیت به فاز «${updatedProject.currentPhaseName}» منتقل شد.`,
      project: updatedProject
    });
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

// Delete Project
router.delete('/:id', (req, res) => {
  const index = db.data.projects.findIndex(p => p.id === req.params.id || p.code === req.params.id);
  if (index === -1) return res.status(404).json({ error: "پروژه یافت نشد." });
  const removed = db.data.projects.splice(index, 1)[0];
  db.save();
  res.json({ success: true, deleted: removed.id, title: removed.title });
});

// Add Task to Project
router.post('/:id/tasks', (req, res) => {
  const project = db.data.projects.find(p => p.id === req.params.id || p.code === req.params.id);
  if (!project) return res.status(404).json({ error: "پروژه یافت نشد." });

  const newTask = {
    id: `tsk-${Date.now()}`,
    title: req.body.title || "تسک جدید",
    status: req.body.status || "todo",
    assignee: req.body.assignee || "تیم Studio X"
  };

  project.tasks.push(newTask);
  db.save();
  res.status(201).json(newTask);
});

// Update Task Status
router.patch('/:id/tasks/:taskId', (req, res) => {
  const project = db.data.projects.find(p => p.id === req.params.id || p.code === req.params.id);
  if (!project) return res.status(404).json({ error: "پروژه یافت نشد." });

  const task = project.tasks.find(t => t.id === req.params.taskId);
  if (!task) return res.status(404).json({ error: "تسک یافت نشد." });

  if (req.body.status) task.status = req.body.status;
  if (req.body.title) task.title = req.body.title;
  if (req.body.assignee) task.assignee = req.body.assignee;

  db.save();
  res.json(task);
});

module.exports = router;
