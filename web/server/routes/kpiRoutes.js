const express = require('express');
const router = express.Router();
const db = require('../db');

// ─────────────────────────────────────────────────────────────
// X OS — KPI & Client Satisfaction Engine (Live Computed)
// ─────────────────────────────────────────────────────────────

function computeNps(surveys) {
  if (!surveys || surveys.length === 0) return { nps: null, promoters: 0, passives: 0, detractors: 0, responses: 0 };
  const promoters = surveys.filter(s => s.score >= 9).length;
  const detractors = surveys.filter(s => s.score <= 6).length;
  const passives = surveys.length - promoters - detractors;
  const nps = Math.round(((promoters - detractors) / surveys.length) * 100);
  return { nps, promoters, passives, detractors, responses: surveys.length };
}

// GET /api/kpi — Live KPI dashboard for X OS & ERP
router.get('/', (req, res) => {
  const projects = db.data.projects || [];
  const invoices = db.data.invoices || [];
  const records = db.data.cms_records || [];
  const surveys = db.data.satisfaction_surveys || [];
  const okrs = db.data.okrs || [];

  // Project Delivery: average phase progress across all projects (0-14 phases)
  const avgPhase = projects.length
    ? projects.reduce((sum, p) => sum + (Number(p.currentPhase) || 0), 0) / projects.length
    : 0;
  const projectCompletion = Math.round((avgPhase / 14) * 100);

  // Revenue Collection Rate
  const paid = invoices.filter(i => i.status === 'Paid').reduce((s, i) => s + (Number(i.amount) || 0), 0);
  const billed = invoices.reduce((s, i) => s + (Number(i.amount) || 0), 0);
  const collectionRate = billed > 0 ? Math.round((paid / billed) * 100) : 0;

  // Content Publishing Health
  const published = records.filter(r => (r.status || 'draft') === 'published').length;
  const contentPublishRate = records.length ? Math.round((published / records.length) * 100) : 0;

  // Strategic OKR Realization (avg of OKR progress)
  const okrProgress = okrs.length
    ? Math.round(okrs.reduce((s, o) => s + (Number(o.progress) || 0), 0) / okrs.length)
    : 0;

  const npsStats = computeNps(surveys);

  res.json({
    generatedAt: new Date().toISOString(),
    kpis: [
      { key: 'project_completion', label: 'میانگین پیشرفت پروژه‌ها', value: projectCompletion, target: 80, unit: '%', trend: projectCompletion >= 80 ? 'up' : 'watch' },
      { key: 'revenue_collection', label: 'نرخ وصول درآمد', value: collectionRate, target: 85, unit: '%', trend: collectionRate >= 85 ? 'up' : 'watch' },
      { key: 'nps', label: 'شاخص رضایت مشتری (NPS)', value: npsStats.nps ?? 0, target: 90, unit: 'pts', trend: (npsStats.nps ?? 0) >= 90 ? 'up' : 'watch', meta: npsStats },
      { key: 'content_publishing', label: 'سلامت انتشار محتوا', value: contentPublishRate, target: 70, unit: '%', trend: contentPublishRate >= 70 ? 'up' : 'watch' },
      { key: 'okr_realization', label: 'تحقق OKR استراتژیک', value: okrProgress, target: 75, unit: '%', trend: okrProgress >= 75 ? 'up' : 'watch' }
    ],
    summary: {
      activeProjects: projects.length,
      publishedContent: published,
      totalRevenuePaid: paid,
      totalBilled: billed
    }
  });
});

// GET /api/kpi/satisfaction — survey list + NPS breakdown
router.get('/satisfaction', (req, res) => {
  const surveys = db.data.satisfaction_surveys || [];
  res.json({ ...computeNps(surveys), surveys });
});

// POST /api/kpi/satisfaction — record a client satisfaction survey (NPS 0-10)
router.post('/satisfaction', (req, res) => {
  const score = Number(req.body.score);
  if (Number.isNaN(score) || score < 0 || score > 10) {
    return res.status(400).json({ error: "امتیاز رضایت باید عددی بین ۰ تا ۱۰ باشد." });
  }

  const survey = {
    id: `sat-${Date.now()}`,
    client: req.body.client || 'کارفرما',
    project: req.body.project || '—',
    score,
    category: score >= 9 ? 'promoter' : score >= 7 ? 'passive' : 'detractor',
    comment: req.body.comment || '',
    createdAt: new Date().toISOString()
  };

  db.data.satisfaction_surveys.unshift(survey);
  db.logAudit('SATISFACTION_RECORDED', 'Experience Agent', `نظرسنجی رضایت ${survey.client} با امتیاز ${score}/10`);
  db.save();

  res.status(201).json({ success: true, survey, nps: computeNps(db.data.satisfaction_surveys) });
});

module.exports = router;