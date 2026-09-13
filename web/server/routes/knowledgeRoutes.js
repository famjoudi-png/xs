const express = require('express');
const router = express.Router();
const db = require('../db');

// Search Knowledge Graph (RAG Search Endpoint)
router.get('/search', (req, res) => {
  const q = (req.query.q || req.query.query || '').toLowerCase();
  let results = db.data.documents;

  if (q) {
    results = results.filter(d => 
      d.title.toLowerCase().includes(q) || 
      d.filename.toLowerCase().includes(q) ||
      (d.fullContent && d.fullContent.toLowerCase().includes(q))
    );
  }

  res.json({
    count: results.length,
    results: results.map(d => ({
      id: d.id,
      filename: d.filename,
      title: d.title,
      category: d.category,
      excerpt: d.contentSnippet,
      content: d.fullContent ? d.fullContent.slice(0, 1500) : d.contentSnippet
    }))
  });
});

// Get Documents (Knowledge Graph items) with Search & Filter
router.get('/documents', (req, res) => {
  const { query, category } = req.query;
  let results = db.data.documents;

  if (category) {
    results = results.filter(d => d.category.toLowerCase().includes(category.toLowerCase()));
  }

  if (query) {
    const q = query.toLowerCase();
    results = results.filter(d => 
      d.title.toLowerCase().includes(q) || 
      d.filename.toLowerCase().includes(q) ||
      (d.fullContent && d.fullContent.toLowerCase().includes(q))
    );
  }

  // Return list with snippet
  res.json(results.map(d => ({
    id: d.id,
    filename: d.filename,
    title: d.title,
    category: d.category,
    sizeBytes: d.sizeBytes,
    wordCount: d.wordCount,
    readingTimeMin: d.readingTimeMin,
    updatedAt: d.updatedAt,
    contentSnippet: d.contentSnippet
  })));
});

// Get Full Content of a Single Document
router.get('/documents/:id', (req, res) => {
  const doc = db.data.documents.find(d => d.id === req.params.id || d.filename === req.params.id);
  if (!doc) return res.status(404).json({ error: "سند یافت نشد." });
  res.json(doc);
});

// Get Standard Operating Procedures (SOPs)
router.get('/sops', (req, res) => {
  res.json(db.data.sops);
});

// Get AI Prompt Library
router.get('/prompts', (req, res) => {
  res.json(db.data.prompts);
});

module.exports = router;
