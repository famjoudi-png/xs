/**
 * Scraping Routes — /api/scraping/*
 * Endpoints for single URL scrape, batch scrape, job status.
 */
const express = require('express');
const router = express.Router();
const scrapingService = require('../services/scrapingService');
const { requireAuth, optionalAuth } = require('../middleware/authMiddleware');

// POST /api/scraping/url — Scrape single URL
router.post('/url', optionalAuth, async (req, res) => {
  try {
    const { url, useBrowser, selector, waitFor, screenshot } = req.body;
    if (!url) return res.status(400).json({ error: 'url is required' });

    const result = await scrapingService.scrapeUrl(url, {
      useBrowser, selector, waitFor, screenshot,
    });

    if (!result) return res.status(404).json({ error: 'محتوایی یافت نشد' });
    if (result.error) return res.status(422).json({ error: result.error, url: result.url });

    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// POST /api/scraping/batch — Scrape multiple URLs (max 50)
router.post('/batch', optionalAuth, async (req, res) => {
  try {
    const { urls, concurrency, useBrowser } = req.body;
    if (!Array.isArray(urls) || urls.length === 0) {
      return res.status(400).json({ error: 'urls array is required' });
    }
    if (urls.length > 50) {
      return res.status(400).json({ error: 'حداکثر ۵۰ URL در هر batch مجاز است' });
    }

    const result = await scrapingService.scrapeBatch(urls, { concurrency, useBrowser });
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// GET /api/scraping/jobs — List all jobs
router.get('/jobs', optionalAuth, (req, res) => {
  res.json({ success: true, data: scrapingService.listJobs() });
});

// GET /api/scraping/jobs/:jobId — Get specific job
router.get('/jobs/:jobId', optionalAuth, (req, res) => {
  const job = scrapingService.getJob(req.params.jobId);
  if (!job) return res.status(404).json({ error: 'Job not found' });
  res.json({ success: true, data: job });
});

module.exports = router;
