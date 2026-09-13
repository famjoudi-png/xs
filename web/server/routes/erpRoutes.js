const express = require('express');
const router = express.Router();
const db = require('../db');

// ─────────────────────────────────────────────────────────────
// ERP Financial Engine — Contracts (multi-row, staged checks,
// installments, equity shares & barter with IRR/USD equivalents)
// ─────────────────────────────────────────────────────────────

// Compute a contract's totals from its line items & payment structure
function computeContract(body) {
  const fxRate = Number(body.fxRate) || 0; // IRR per 1 USD

  // 1) Line items (multi-row scope of work)
  const lineItems = (body.lineItems || []).map(li => ({
    description: li.description || 'ردیف خدمات',
    qty: Number(li.qty) || 1,
    unitPrice: Number(li.unitPrice) || 0,
    currency: li.currency || 'IRR',
    total: (Number(li.qty) || 1) * (Number(li.unitPrice) || 0),
    currencyKey: li.currency || 'IRR'
  }));

  const totalIRR = lineItems.filter(li => li.currencyKey === 'IRR').reduce((s, li) => s + li.total, 0);
  const totalUSD = lineItems.filter(li => li.currencyKey === 'USD').reduce((s, li) => s + li.total, 0);
  const grandTotalIRR = totalIRR + totalUSD * (fxRate || 0);

  // 2) Payment structure
  const ps = body.paymentStructure || {};
  const type = ps.type || 'cash';
  let installments = [], shares = [], barter = [];
  let paidIRR = 0;

  if (type === 'installments') {
    installments = (ps.installments || []).map((ins, idx) => ({
      no: idx + 1,
      amountIRR: Number(ins.amountIRR) || 0,
      dueDate: ins.dueDate || null,
      method: ins.method || 'cash', // cash | check
      checkNo: ins.checkNo || null,
      checkDueDate: ins.checkDueDate || null,
      checkStatus: ins.checkStatus || 'pending', // pending | registered | cleared | bounced
      status: ins.status || 'pending'
    }));
    paidIRR = installments.filter(i => i.status === 'paid' || i.checkStatus === 'cleared')
      .reduce((s, i) => s + i.amountIRR, 0);
  }

  if (type === 'share') {
    shares = (ps.shares || []).map(sh => ({
      partner: sh.partner || 'شریک',
      percent: Number(sh.percent) || 0,
      note: sh.note || ''
    }));
  }

  if (type === 'barter') {
    barter = (ps.barter || []).map(b => ({
      asset: b.asset || 'کالا/خدمت',
      valuationIRR: Number(b.valuationIRR) || 0,
      valuationUSD: Number(b.valuationUSD) || 0,
      fxRate: Number(b.fxRate) || fxRate,
      equivalentIRR: Number(b.valuationIRR) || (Number(b.valuationUSD) || 0) * (Number(b.fxRate) || fxRate)
    }));
  }

  const barterEquivalentIRR = barter.reduce((s, b) => s + b.equivalentIRR, 0);
  const remainingIRR = Math.max(0, grandTotalIRR - paidIRR - barterEquivalentIRR);
  const sharesSum = shares.reduce((s, sh) => s + sh.percent, 0);

  return {
    lineItems, paymentStructure: { type, installments, shares, barter },
    totalIRR: grandTotalIRR, totalUSD,
    paidIRR, barterEquivalentIRR, remainingIRR,
    sharesSum, fxRate
  };
}

// Financial Overview & Invoices (aliases: /finance, /financials, / overview)
const financeHandler = (req, res) => {
  const totalRevenue = db.data.invoices.filter(i => i.status === "Paid").reduce((sum, i) => sum + i.amount, 0);
  const pendingRevenue = db.data.invoices.filter(i => i.status === "Pending").reduce((sum, i) => sum + i.amount, 0);

  const contracts = db.data.contracts || [];
  const outstandingIRR = contracts.reduce((s, c) => s + (Number(c.remainingIRR) || 0), 0);

  res.json({
    totalPaidRevenueIRR: totalRevenue,
    pendingRevenueIRR: pendingRevenue,
    contractsOutstandingIRR: outstandingIRR,
    revenueStreams: [
      { stream: "خدمات تخصصی مدیا و استراتژی (Services)", sharePercent: 50, targetAnnualIRR: "6,000,000,000" },
      { stream: "مش ایجنت‌ها و اتوماسیون (AI Agents)", sharePercent: 10, targetAnnualIRR: "1,200,000,000" },
      { stream: "لایسنس پلتفرم (Media OS)", sharePercent: 10, targetAnnualIRR: "1,200,000,000" },
      { stream: "آموزش و آکادمی (X Academy)", sharePercent: 10, targetAnnualIRR: "1,200,000,000" },
      { stream: "شبکه فریلنسرها (X Nexus Marketplace)", sharePercent: 10, targetAnnualIRR: "1,200,000,000" },
      { stream: "سرمایه‌گذاری مشترک و مشارکت (X Venture)", sharePercent: 10, targetAnnualIRR: "1,200,000,000" }
    ],
    invoices: db.data.invoices,
    contracts: db.data.contracts
  });
};

router.get('/finance', financeHandler);
router.get('/financials', financeHandler); // apiBridge compatibility
router.get('/', financeHandler);           // ERP overview

// Create Invoice
router.post('/finance/invoices', (req, res) => {
  const invoice = {
    id: `inv-${Date.now()}`,
    client: req.body.client || "کارفرما",
    amount: Number(req.body.amount) || 0,
    currency: req.body.currency || "IRR",
    status: req.body.status || "Pending",
    description: req.body.description || "فاکتور خدمات رسانه‌ای Studio X",
    date: new Date().toISOString().slice(0, 10)
  };

  db.data.invoices.unshift(invoice);
  db.logAudit("INVOICE_CREATED", "Finance Agent", `صدور فاکتور برای ${invoice.client}`);
  db.save();
  res.status(201).json(invoice);
});

// ─────────────────────────────────────────────────────────────
// Contracts — issuance & lifecycle (multi-stage, mixed settlement)
// ─────────────────────────────────────────────────────────────

// List all contracts
router.get('/contracts', (req, res) => {
  res.json(db.data.contracts);
});

// Issue (create) a new contract
router.post('/contracts', (req, res) => {
  const body = req.body || {};
  if (!body.client) return res.status(400).json({ error: "نام کارفرما الزامی است." });
  if (!Array.isArray(body.lineItems) || body.lineItems.length === 0) {
    return res.status(400).json({ error: "حداقل یک ردیف خدمات (line item) الزامی است." });
  }

  const computed = computeContract(body);

  if (computed.totalIRR <= 0) {
    return res.status(400).json({ error: "مبلغ کل قرارداد باید بزرگ‌تر از صفر باشد." });
  }
  if (computed.paymentStructure.shares.length > 0 && Math.abs(computed.sharesSum - 100) > 0.5) {
    return res.status(400).json({ error: `مجموع درصدهای سهم شرکا باید ۱۰۰٪ باشد (فعلی: ${computed.sharesSum}٪).` });
  }

  const contract = {
    id: `ct-${Date.now()}`,
    number: `CTX-${new Date().getFullYear()}-${String(db.data.contracts.length + 1).padStart(3, '0')}`,
    client: body.client,
    title: body.title || `قرارداد ${body.client}`,
    status: body.status || 'issued', // draft | issued | signed | in-progress | completed
    ...computed,
    timeline: [],
    createdAt: new Date().toISOString()
  };

  db.data.contracts.unshift(contract);
  db.logAudit("CONTRACT_ISSUED", "Finance Agent", `صدور قرارداد ${contract.number} برای ${contract.client} — مبلغ ${Math.round(computed.totalIRR / 10)} تومان`);
  db.save();
  res.status(201).json(contract);
});

// Get single contract
router.get('/contracts/:id', (req, res) => {
  const contract = db.data.contracts.find(c => c.id === req.params.id || c.number === req.params.id);
  if (!contract) return res.status(404).json({ error: "قرارداد یافت نشد." });
  res.json(contract);
});

// Update check / installment status on a contract (multi-stage tracking)
router.patch('/contracts/:id/installments/:no', (req, res) => {
  const contract = db.data.contracts.find(c => c.id === req.params.id || c.number === req.params.id);
  if (!contract) return res.status(404).json({ error: "قرارداد یافت نشد." });

  const ins = (contract.paymentStructure.installments || []).find(i => i.no === Number(req.params.no));
  if (!ins) return res.status(404).json({ error: "قسط یافت نشد." });

  if (req.body.checkStatus) ins.checkStatus = req.body.checkStatus;
  if (req.body.status) ins.status = req.body.status;
  if (req.body.method) ins.method = req.body.method;
  if (req.body.checkNo !== undefined) ins.checkNo = req.body.checkNo;

  // Recompute paid & remaining
  contract.paidIRR = contract.paymentStructure.installments
    .filter(i => i.status === 'paid' || i.checkStatus === 'cleared')
    .reduce((s, i) => s + i.amountIRR, 0);
  contract.remainingIRR = Math.max(0, contract.totalIRR - contract.paidIRR - (contract.barterEquivalentIRR || 0));

  db.logAudit("CONTRACT_INSTALLMENT_UPDATED", "Finance Agent", `قسط ${ins.no} قرارداد ${contract.number} → ${ins.checkStatus || ins.status}`);
  db.save();
  res.json(contract);
});

// Update contract status (workflow: draft → issued → signed → in-progress → completed)
router.patch('/contracts/:id/status', (req, res) => {
  const contract = db.data.contracts.find(c => c.id === req.params.id || c.number === req.params.id);
  if (!contract) return res.status(404).json({ error: "قرارداد یافت نشد." });

  contract.status = req.body.status || contract.status;
  contract.timeline.push({ status: contract.status, at: new Date().toISOString() });
  db.logAudit("CONTRACT_STATUS_CHANGED", "Finance Agent", `وضعیت ${contract.number} → ${contract.status}`);
  db.save();
  res.json(contract);
});

// Team & Human Capital
router.get('/team', (req, res) => {
  res.json(db.data.team);
});

// Nexus Marketplace Partners (Freelancers)
router.get('/nexus', (req, res) => {
  res.json(db.data.nexus_partners);
});

// Vendors & Suppliers
router.get('/vendors', (req, res) => {
  res.json(db.data.vendors);
});

// Strategic OKRs
router.get('/okrs', (req, res) => {
  res.json(db.data.okrs);
});

module.exports = router;
