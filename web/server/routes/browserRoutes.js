/**
 * Browser Routes — /api/browser/*
 * Screenshot, PDF generation, automation sequences.
 */
const express = require('express');
const router = express.Router();
const browserService = require('../services/browserService');
const { optionalAuth } = require('../middleware/authMiddleware');

// POST /api/browser/screenshot
router.post('/screenshot', optionalAuth, async (req, res) => {
  try {
    const { url, viewport, fullPage, type, quality, waitFor } = req.body;
    if (!url) return res.status(400).json({ error: 'url is required' });

    const result = await browserService.screenshot(url, {
      viewport, fullPage, type, quality, waitFor,
    });
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// POST /api/browser/pdf
router.post('/pdf', optionalAuth, async (req, res) => {
  try {
    const { url, format, landscape, printBackground } = req.body;
    if (!url) return res.status(400).json({ error: 'url is required' });

    const result = await browserService.pdf(url, { format, landscape, printBackground });
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// POST /api/browser/automate
router.post('/automate', optionalAuth, async (req, res) => {
  try {
    const { url, actions } = req.body;
    if (!url || !actions) return res.status(400).json({ error: 'url and actions are required' });

    const result = await browserService.automate(url, actions);
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;
