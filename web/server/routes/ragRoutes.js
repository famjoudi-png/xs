/**
 * RAG Routes — /api/rag/*
 * Retrieval-Augmented Generation endpoints.
 */
const express = require('express');
const router = express.Router();
const ragService = require('../services/ragService');
const { optionalAuth } = require('../middleware/authMiddleware');

// POST /api/rag/ingest — Ingest a document into knowledge base
router.post('/ingest', optionalAuth, async (req, res) => {
  try {
    const { url, title, content, projectId, agentId, stageGate } = req.body;
    if (!content) return res.status(400).json({ error: 'content is required' });
    const result = await ragService.ingest({ url, title, content, projectId, agentId, stageGate });
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// POST /api/rag/retrieve — Retrieve relevant chunks
router.post('/retrieve', optionalAuth, async (req, res) => {
  try {
    const { query, topK, minScore, filter } = req.body;
    if (!query) return res.status(400).json({ error: 'query is required' });
    const results = await ragService.retrieve(query, { topK, minScore, filter });
    res.json({ success: true, data: results });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// POST /api/rag/generate — Full RAG pipeline (retrieve + generate)
router.post('/generate', optionalAuth, async (req, res) => {
  try {
    const { query, topK, systemPrompt, temperature } = req.body;
    if (!query) return res.status(400).json({ error: 'query is required' });
    const result = await ragService.generate(query, { topK, systemPrompt, temperature });
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// DELETE /api/rag/document/:docId — Delete document
router.delete('/document/:docId', optionalAuth, async (req, res) => {
  try {
    const result = await ragService.deleteDocument(req.params.docId);
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// GET /api/rag/stats — Collection statistics
router.get('/stats', optionalAuth, async (req, res) => {
  try {
    const stats = await ragService.stats();
    res.json({ success: true, data: stats });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;
