const express = require('express');
const router = express.Router();
const db = require('../db');

// Get All 8 Hubs
router.get('/', (req, res) => {
  res.json(db.data.hubs);
});

// Get Single Hub by ID or Code
router.get('/:id', (req, res) => {
  const hub = db.data.hubs.find(h => h.id === req.params.id || h.code === req.params.id);
  if (!hub) return res.status(404).json({ error: "هاب یافت نشد." });
  res.json(hub);
});

// Get 5 Service Families
router.get('/meta/services', (req, res) => {
  res.json(db.data.services);
});

module.exports = router;
