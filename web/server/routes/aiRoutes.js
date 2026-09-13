const express = require('express');
const router = express.Router();
const { generate } = require('../aiProvider');

/**
 * POST /api/ai/generate
 * Body: { messages: [{role:string, content:string}] }
 * Returns: { response: string }
 */
router.post('/generate', async (req, res) => {
  try {
    const { messages } = req.body;
    if (!messages || !Array.isArray(messages)) {
      return res.status(400).json({ error: 'messages array required' });
    }
    const content = await generate(messages);
    res.json({ response: content });
  } catch (err) {
    console.error('[AI Provider Error]', err);
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;