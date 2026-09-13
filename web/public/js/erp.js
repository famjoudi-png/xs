// Enterprise Resource Planning (ERP) Suite Logic
document.addEventListener('DOMContentLoaded', async () => {
  await loadErpData();
  await renderKpiStrip();
  bindErpTabs();
  bindNewInvoiceForm();
  bindContractForm();
  bindContractsPane();
});

async function loadErpData() {
  const [finance, team, nexus, okrs] = await Promise.all([
    API.getFinance(),
    API.getTeam(),
    API.getNexus(),
    API.getOkrs()
  ]);

  renderFinanceOverview(finance);
  renderTeamNexus(team, nexus);
  renderOkrs(okrs);
}

function renderFinanceOverview(finance) {
  if (!finance) return;

  const paidRevenueEl = document.getElementById('metric-paid-revenue');
  const pendingRevenueEl = document.getElementById('metric-pending-revenue');
  const streamBarsContainer = document.getElementById('revenue-stream-bars');
  const invoicesTbody = document.getElementById('invoices-tbody');

  if (paidRevenueEl) paidRevenueEl.textContent = (finance.totalPaidRevenueIRR / 1000000).toLocaleString('fa-IR') + ' م.ت';
  if (pendingRevenueEl) pendingRevenueEl.textContent = (finance.pendingRevenueIRR / 1000000).toLocaleString('fa-IR') + ' م.ت';

  if (streamBarsContainer && finance.revenueStreams) {
    streamBarsContainer.innerHTML = finance.revenueStreams.map(s => `
      <div class="stream-row">
        <div class="stream-label-row">
          <span>${s.stream}</span>
          <span style="color: var(--accent-orange);">${s.sharePercent}% (${s.targetAnnualIRR} ریال)</span>
        </div>
        <div class="stream-bar-track">
          <div class="stream-bar-fill" style="width: ${s.sharePercent * 2}%"></div>
        </div>
      </div>
    `).join('');
  }

  if (invoicesTbody && finance.invoices) {
    invoicesTbody.innerHTML = finance.invoices.map(inv => `
      <tr>
        <td style="font-family: var(--font-mono); font-size: 11px;">${inv.id}</td>
        <td><strong>${inv.client}</strong></td>
        <td style="color: var(--accent-cyan);">${(inv.amount / 1000000).toLocaleString('fa-IR')} میلیون تومان</td>
        <td><span class="status-badge ${inv.status === 'Paid' ? 'published' : 'draft'}">${inv.status === 'Paid' ? 'تسویه شده' : 'در انتظار پرداخت'}</span></td>
        <td>${inv.description}</td>
        <td style="font-size: 11px; color: var(--text-muted);">${inv.date}</td>
      </tr>
    `).join('');
  }
}

function renderTeamNexus(team, nexus) {
  const teamContainer = document.getElementById('team-members-grid');
  const nexusContainer = document.getElementById('nexus-partners-grid');

  if (teamContainer && team) {
    teamContainer.innerHTML = team.map(m => `
      <div class="nexus-card">
        <div class="nexus-header">
          <div class="nexus-avatar">${m.name.slice(0, 2)}</div>
          <div>
            <strong style="color: var(--text-primary);">${m.name}</strong>
            <div style="font-size: 11px; color: var(--accent-orange);">${m.role}</div>
          </div>
        </div>
        <div style="font-size: 12px; color: var(--text-secondary); margin-top: 8px;">هاب تخصصی: ${m.hub}</div>
        <div style="font-size: 11px; color: var(--text-muted); margin-top: 4px;">ایمیل: ${m.email}</div>
      </div>
    `).join('');
  }

  if (nexusContainer && nexus) {
    nexusContainer.innerHTML = nexus.map(n => `
      <div class="nexus-card">
        <div class="nexus-header">
          <div class="nexus-avatar" style="background: rgba(16,185,129,0.15); color: #10B981;">★</div>
          <div>
            <strong style="color: var(--text-primary);">${n.name}</strong>
            <div style="font-size: 11px; color: var(--accent-emerald);">${n.specialty}</div>
          </div>
        </div>
        <div style="display: flex; justify-content: space-between; font-size: 12px; margin-top: 10px;">
          <span>امتیاز کیفی: <strong>${n.rating} / 5</strong></span>
          <span>پروژه‌ها: <strong>${n.completedProjects}</strong></span>
        </div>
      </div>
    `).join('');
  }
}

function renderOkrs(okrs) {
  const okrsContainer = document.getElementById('okrs-container');
  if (!okrsContainer || !okrs) return;

  okrsContainer.innerHTML = okrs.map(o => `
    <div class="okr-card">
      <div class="okr-header">
        <div>
          <span class="hub-code" style="margin-inline-end: 8px;">${o.quarter}</span>
          <strong style="font-size: 15px; color: var(--text-primary);">${o.objective}</strong>
        </div>
        <span style="font-size: 18px; font-weight: 800; color: var(--accent-orange);">${o.progress}%</span>
      </div>
      <div>
        ${o.keyResults.map(kr => `
          <div class="kr-item">
            <span>✦ ${kr.kr}</span>
            <span style="font-weight: 700; color: var(--accent-cyan);">${kr.current} / ${kr.target} ${kr.unit}</span>
          </div>
        `).join('')}
      </div>
    </div>
  `).join('');
}

function bindErpTabs() {
  const tabs = document.querySelectorAll('.erp-tab-btn');
  const sections = document.querySelectorAll('.erp-section-pane');

  tabs.forEach(tab => {
    tab.addEventListener('click', () => {
      tabs.forEach(t => t.classList.remove('active'));
      sections.forEach(s => s.style.display = 'none');

      tab.classList.add('active');
      const targetId = tab.dataset.target;
      const targetEl = document.getElementById(targetId);
      if (targetEl) targetEl.style.display = 'block';
    });
  });
}

function bindNewInvoiceForm() {
  const btn = document.getElementById('btn-new-invoice');
  const modal = document.getElementById('invoice-modal');
  const form = document.getElementById('invoice-form');

  if (btn && modal) {
    btn.addEventListener('click', () => modal.classList.add('open'));
  }

  if (form) {
    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const invoiceData = {
        client: form.client.value,
        amount: Number(form.amount.value),
        description: form.description.value,
        status: form.status.value
      };

      try {
        await API.createInvoice(invoiceData);
        API.showToast('فاکتور سازمانی با موفقیت ثبت شد.', 'success');
        modal.classList.remove('open');
        form.reset();
        const finance = await API.getFinance();
        renderFinanceOverview(finance);
      } catch (err) {
        API.showToast('خطا در صدور فاکتور.', 'error');
      }
    });
  }
}

// ═════════════════════════════════════════════════════════════
// Contracts Engine — multi-row issuance, staged checks &
// installments, equity shares and barter (IRR/USD equivalents)
// ═════════════════════════════════════════════════════════════

let contractLines = [];
let contractInstallments = [];
let contractShares = [];
let contractBarter = [];

function addContractLine(desc = '', qty = 1, price = '', currency = 'IRR') {
  contractLines.push({ desc, qty, price, currency });
  renderContractLines();
}
function addContractInstallment(amount = '', due = '', method = 'check', checkNo = '') {
  contractInstallments.push({ amount, due, method, checkNo });
  renderContractInstallments();
}
function addContractShare(partner = '', percent = '') {
  contractShares.push({ partner, percent });
  renderContractShares();
}
function addContractBarter(asset = '', irr = '', usd = '') {
  contractBarter.push({ asset, irr, usd });
  renderContractBarter();
}

function rowGrid(cols) { return `display:grid; grid-template-columns:${cols}; gap:8px; align-items:center;`; }

function renderContractLines() {
  const c = document.getElementById('contract-line-items');
  if (!c) return;
  c.innerHTML = contractLines.map((li, i) => `
    <div style="${rowGrid('2fr 70px 1fr 110px 36px')}">
      <input type="text" class="form-input" placeholder="شرح ردیف خدمات" value="${li.desc}" data-g="lines" data-i="${i}" data-f="desc" />
      <input type="number" class="form-input" placeholder="تعداد" min="1" value="${li.qty}" data-g="lines" data-i="${i}" data-f="qty" />
      <input type="number" class="form-input contract-unit-price" placeholder="مبلغ واحد" min="0" value="${li.price}" data-g="lines" data-i="${i}" data-f="price" />
      <select class="form-select" data-g="lines" data-i="${i}" data-f="currency">
        <option value="IRR" ${li.currency === 'IRR' ? 'selected' : ''}>ریال/تومان</option>
        <option value="USD" ${li.currency === 'USD' ? 'selected' : ''}>دلار (USD)</option>
      </select>
      <button type="button" class="btn btn-sm btn-secondary" data-del="lines" data-i="${i}">×</button>
    </div>
  `).join('');
  bindRowInputs(); updateContractTotals();
}

function renderContractInstallments() {
  const c = document.getElementById('contract-installments');
  if (!c) return;
  c.innerHTML = contractInstallments.map((ins, i) => `
    <div style="${rowGrid('1fr 130px 120px 120px 36px')}">
      <input type="number" class="form-input" placeholder="مبلغ قسط (تومان)" min="0" value="${ins.amount}" data-g="installments" data-i="${i}" data-f="amount" />
      <input type="date" class="form-input" value="${ins.due}" data-g="installments" data-i="${i}" data-f="due" />
      <select class="form-input" data-g="installments" data-i="${i}" data-f="method">
        <option value="check" ${ins.method === 'check' ? 'selected' : ''}>چک</option>
        <option value="cash" ${ins.method === 'cash' ? 'selected' : ''}>نقدی</option>
      </select>
      <input type="text" class="form-input contract-check-no" placeholder="شماره چک" value="${ins.checkNo}" data-g="installments" data-i="${i}" data-f="checkNo" />
      <button type="button" class="btn btn-sm btn-secondary" data-del="installments" data-i="${i}">×</button>
    </div>
  `).join('');
  bindRowInputs(); updateContractTotals();
}

function renderContractShares() {
  const c = document.getElementById('contract-shares');
  if (!c) return;
  c.innerHTML = contractShares.map((sh, i) => `
    <div style="${rowGrid('2fr 120px 110px 36px')}">
      <input type="text" class="form-input" placeholder="نام شریک" value="${sh.partner}" data-g="shares" data-i="${i}" data-f="partner" />
      <input type="number" class="form-input" placeholder="درصد %" min="0" max="100" value="${sh.percent}" data-g="shares" data-i="${i}" data-f="percent" />
      <span style="font-size:11px; color:var(--text-muted);" id="share-sum-label">مجموع: ${contractShares.reduce((s, x) => s + (Number(x.percent) || 0), 0)}٪</span>
      <button type="button" class="btn btn-sm btn-secondary" data-del="shares" data-i="${i}">×</button>
    </div>
  `).join('');
  bindRowInputs();
}

// ═════════════════════════════════════════════════════════════
// Contracts — modal lifecycle, staged checks & installments,
// equity shares and barter (IRR/USD equivalents) — bind logic
// ═════════════════════════════════════════════════════════════

function bindContractForm() {
  const btn = document.getElementById('btn-new-contract');
  const modal = document.getElementById('contract-modal');
  const form = document.getElementById('contract-form');
  if (!btn || !modal || !form) return;

  btn.addEventListener('click', () => {
    contractLines = []; contractInstallments = []; contractShares = []; contractBarter = [];
    form.reset();
    addContractLine();
    modal.classList.add('open');
    switchPaymentSection('cash');
  });

  document.getElementById('btn-add-line-item')?.addEventListener('click', () => addContractLine());
  document.getElementById('btn-add-installment')?.addEventListener('click', () => addContractInstallment());
  document.getElementById('btn-add-share')?.addEventListener('click', () => addContractShare());
  document.getElementById('btn-add-barter')?.addEventListener('click', () => addContractBarter());
  document.getElementById('contract-fx-rate')?.addEventListener('input', updateContractTotals);

  document.getElementById('contract-payment-type')?.addEventListener('change', (e) => {
    switchPaymentSection(e.target.value);
  });

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const paymentType = form.paymentType.value;
    const payload = {
      client: form.client.value,
      title: form.title.value,
      fxRate: Number(form.fxRate.value) || 0,
      lineItems: contractLines.map(li => ({
        description: li.desc,
        qty: Number(li.qty) || 1,
        unitPrice: Number(li.price) || 0,
        currency: li.currency
      })),
      paymentStructure: { type: paymentType },
      status: 'issued'
    };

    if (paymentType === 'installments') {
      payload.paymentStructure.installments = contractInstallments.map(ins => ({
        amountIRR: Number(ins.amount) || 0,
        dueDate: ins.due || null,
        method: ins.method,
        checkNo: ins.method === 'check' ? ins.checkNo : null,
        checkStatus: 'pending',
        status: 'pending'
      }));
    }
    if (paymentType === 'share') {
      payload.paymentStructure.shares = contractShares.map(sh => ({
        partner: sh.partner, percent: Number(sh.percent) || 0
      }));
    }
    if (paymentType === 'barter') {
      payload.paymentStructure.barter = contractBarter.map(b => ({
        asset: b.asset,
        valuationIRR: Number(b.irr) || 0,
        valuationUSD: Number(b.usd) || 0
      }));
    }

    try {
      await API.createContract(payload);
      API.showToast('قرارداد با موفقیت صادر شد.', 'success');
      modal.classList.remove('open');
      contractLines = []; contractInstallments = []; contractShares = []; contractBarter = [];
      await loadContractsTable();
      const finance = await API.getFinance();
      renderFinanceOverview(finance);
    } catch (err) {
      API.showToast(err.message || 'خطا در صدور قرارداد.', 'error');
    }
  });
}

function renderContractBarter() {
  const c = document.getElementById('contract-barter');
  if (!c) return;
  c.innerHTML = contractBarter.map((b, i) => `
    <div style="${rowGrid('2fr 1fr 1fr 36px')}">
      <input type="text" class="form-input" placeholder="کالا / خدمت (تهاتر)" value="${b.asset}" data-g="barter" data-i="${i}" data-f="asset" />
      <input type="number" class="form-input" placeholder="ارزش ریالی" min="0" value="${b.irr}" data-g="barter" data-i="${i}" data-f="irr" />
      <input type="number" class="form-input" placeholder="ارزش دلاری" min="0" value="${b.usd}" data-g="barter" data-i="${i}" data-f="usd" />
      <button type="button" class="btn btn-sm btn-secondary" data-del="barter" data-i="${i}">×</button>
    </div>
  `).join('');
  bindRowInputs(); updateContractTotals();
}

function bindRowInputs() {
  document.querySelectorAll('[data-g]').forEach(el => {
    if (el.__bound) return;
    el.__bound = true;
    el.addEventListener('input', () => {
      const g = el.dataset.g, i = Number(el.dataset.i), f = el.dataset.f;
      const store = { lines: contractLines, installments: contractInstallments, shares: contractShares, barter: contractBarter }[g];
      store[i][f] = el.value;
      if (g === 'shares') {
        const label = document.getElementById('share-sum-label');
        if (label) label.textContent = `مجموع: ${contractShares.reduce((s, x) => s + (Number(x.percent) || 0), 0)}٪`;
      }
      if (g === 'lines' || g === 'barter') updateContractTotals();
    });
  });
  document.querySelectorAll('[data-del]').forEach(btn => {
    if (btn.__bound) return;
    btn.__bound = true;
    btn.addEventListener('click', () => {
      const g = btn.dataset.del, i = Number(btn.dataset.i);
      ({ lines: contractLines, installments: contractInstallments, shares: contractShares, barter: contractBarter })[g].splice(i, 1);
      ({ lines: renderContractLines, installments: renderContractInstallments, shares: renderContractShares, barter: renderContractBarter })[g]();
    });
  });
}

function updateContractTotals() {
  const fxInput = document.getElementById('contract-fx-rate');
  const fx = Number(fxInput ? fxInput.value : 0) || 0;
  let irr = 0, usd = 0;
  contractLines.forEach(li => {
    const line = (Number(li.qty) || 1) * (Number(li.price) || 0);
    if (li.currency === 'USD') usd += line; else irr += line;
  });
  const grand = irr + usd * fx;
  const el = document.getElementById('contract-total-display');
  if (el) el.textContent = grand.toLocaleString('fa-IR') + ' تومان';
  const usdEl = document.getElementById('contract-total-usd');
  if (usdEl) usdEl.textContent = usd > 0 ? `شامل ${usd.toLocaleString('fa-IR')} دلار (معادل با نرخ ${fx.toLocaleString('fa-IR')} ریال)` : 'همه ردیف‌ها ریالی';
}

// ═════════════════════════════════════════════════════════════
// X OS KPI Engine — live delivery, revenue & satisfaction metrics
// ═════════════════════════════════════════════════════════════

async function renderKpiStrip() {
  const pane = document.getElementById('erp-pane-finance');
  if (!pane) return;
  let strip = document.getElementById('kpi-strip');
  if (!strip) {
    strip = document.createElement('div');
    strip.id = 'kpi-strip';
    strip.style.cssText = 'margin-top: 28px;';
    strip.innerHTML = `
      <h3 style="font-size: 16px; font-weight: 800; color: var(--accent-emerald); margin-bottom: 12px;">
        شاخص‌های کلیدی عملکرد (X OS KPI — Live)
      </h3>
      <div class="erp-metrics-row" id="kpi-cards"></div>`;
    pane.appendChild(strip);
  }

  const cards = document.getElementById('kpi-cards');
  if (!cards) return;
  try {
    const kpiData = await API.getKpis();
    if (!kpiData || !Array.isArray(kpiData.kpis)) return;
    const unitLabel = (u) => (u === 'pts' ? 'امتیاز' : '٪');
    cards.innerHTML = kpiData.kpis.map(k => `
      <div class="erp-metric-box" style="--metric-color: ${k.trend === 'up' ? 'var(--accent-emerald)' : 'var(--accent-amber)'};">
        <div class="erp-metric-title">${k.label}</div>
        <div class="erp-metric-value">${(k.value ?? 0).toLocaleString('fa-IR')} ${unitLabel(k.unit)}</div>
        <div class="erp-metric-sub" style="color: var(--text-muted);">
          هدف: ${(k.target ?? 0).toLocaleString('fa-IR')} ${unitLabel(k.unit)} • ${k.trend === 'up' ? '▲ در مسیر هدف' : '⏳ نیازمند توجه'}
        </div>
      </div>`).join('');
  } catch (err) { /* KPI engine unreachable */ }
}

// ═════════════════════════════════════════════════════════════
// Contracts — live table & staged check / installment tracking
// ═════════════════════════════════════════════════════════════

async function loadContractsTable() {
  const tbody = document.getElementById('contracts-tbody');
  if (!tbody) return;
  try {
    const contracts = await API.getContracts();
    if (!contracts || contracts.length === 0) {
      tbody.innerHTML = `<tr><td colspan="8" style="text-align:center; color: var(--text-muted); padding: 24px;">هنوز قراردادی صادر نشده است.</td></tr>`;
      return;
    }
    const typeLabels = { cash: 'نقدی', installments: 'اقساطی/چکی', share: 'سهم درصدی', barter: 'تهاتر' };
    const statusLabels = { draft: 'پیش‌نویس', issued: 'صادرشده', signed: 'امضاشده', 'in-progress': 'در جریان', completed: 'تکمیل‌شده' };
    tbody.innerHTML = contracts.map(ct => `
      <tr>
        <td style="font-family: var(--font-mono); font-size: 11px;">${ct.number || ct.id}</td>
        <td><strong>${ct.client}</strong></td>
        <td style="color: var(--accent-cyan);">${((ct.totalIRR || 0) / 10).toLocaleString('fa-IR')} تومان${ct.totalUSD > 0 ? ` + $${ct.totalUSD.toLocaleString('fa-IR')}` : ''}</td>
        <td style="color: var(--accent-emerald);">${((ct.paidIRR || 0) / 10).toLocaleString('fa-IR')}</td>
        <td style="color: var(--accent-amber);">${((ct.remainingIRR || 0) / 10).toLocaleString('fa-IR')}</td>
        <td>${typeLabels[ct.paymentStructure?.type] || ct.paymentStructure?.type || '—'}</td>
        <td><span class="status-badge ${ct.status === 'completed' ? 'published' : 'draft'}">${statusLabels[ct.status] || ct.status}</span></td>
        <td><button class="btn btn-sm btn-secondary btn-view-contract" data-id="${ct.id}">جزئیات / چک‌ها</button></td>
      </tr>`).join('');

    tbody.querySelectorAll('.btn-view-contract').forEach(btn => {
      btn.addEventListener('click', async (e) => {
        const all = await API.getContracts();
        const ct = all.find(c => c.id === e.currentTarget.dataset.id);
        if (ct) renderContractDetail(ct);
      });
    });
  } catch (err) { /* server unreachable */ }
}

function switchPaymentSection(type) {
  const map = { installments: 'ps-installments', share: 'ps-shares', barter: 'ps-barter' };
  Object.values(map).forEach(id => {
    const el = document.getElementById(id);
    if (el) el.style.display = 'none';
  });
  if (map[type]) {
    const el = document.getElementById(map[type]);
    if (el) el.style.display = 'block';
  }
}

function bindContractsPane() {
  return loadContractsTable();
}

// Contract detail — line items, staged checks (status lifecycle),
// cash installments (mark-paid), equity shares & barter equivalents
function renderContractDetail(ct) {
  const box = document.getElementById('contract-detail-box');
  if (!box) return;
  const checkLabels = { pending: 'در جریان', registered: 'ثبت‌شده', cleared: 'پاس‌شده', bounced: 'برگشتی' };

  let html = `
    <div class="nexus-card" style="padding: 16px;">
      <div style="display:flex; justify-content:space-between; margin-bottom: 12px; flex-wrap: wrap; gap: 8px;">
        <strong style="color: var(--text-primary);">📄 ${ct.title || ct.number} — ${ct.client}</strong>
        <span style="font-size: 12px; color: var(--text-muted);">
          ردیف‌ها: ${(ct.lineItems || []).length} • وصول: ${((ct.paidIRR || 0) / 10).toLocaleString('fa-IR')} • باقی‌مانده: ${((ct.remainingIRR || 0) / 10).toLocaleString('fa-IR')} تومان
        </span>
      </div>
      <div style="margin-bottom: 12px;">
        ${(ct.lineItems || []).map(li => `
          <div style="font-size:12px; color:var(--text-secondary);">
            • ${li.description} — ${(li.qty || 1).toLocaleString('fa-IR')} × ${(li.unitPrice || 0).toLocaleString('fa-IR')} ${li.currency === 'USD' ? 'دلار' : 'تومان'}
          </div>`).join('')}
      </div>`;

  if (ct.paymentStructure?.installments?.length) {
    html += `<div style="font-size:13px; font-weight:700; color: var(--accent-cyan); margin-bottom: 8px;">جدول اقساط و چک‌ها</div>`;
    html += ct.paymentStructure.installments.map(ins => `
      <div style="display:flex; gap:8px; align-items:center; font-size:12px; padding:6px 0; border-bottom: 1px solid var(--border-subtle); flex-wrap: wrap;">
        <span style="min-width: 48px;">قسط ${ins.no}:</span>
        <span>${((ins.amountIRR || 0) / 10).toLocaleString('fa-IR')} تومان</span>
        <span style="color: var(--text-muted);">${ins.method === 'check' ? `چک ${ins.checkNo || ''}` : 'نقدی'}</span>
        <span style="color: var(--text-muted);">${ins.dueDate || ''}</span>
        <span class="status-badge ${ins.method === 'check' ? (ins.checkStatus === 'cleared' ? 'published' : 'draft') : (ins.status === 'paid' ? 'published' : 'draft')}">
          ${ins.method === 'check' ? (checkLabels[ins.checkStatus] || ins.checkStatus) : (ins.status === 'paid' ? 'پرداخت‌شده' : 'در جریان')}
        </span>
        ${ins.method === 'check'
          ? `<select class="form-select btn-check-status" data-contract="${ct.id}" data-no="${ins.no}" style="width: auto; padding: 2px 8px; font-size: 11px;">
              <option value="">تغییر وضعیت چک…</option>
              <option value="registered">ثبت‌شده</option>
              <option value="cleared">پاس‌شده</option>
              <option value="bounced">برگشتی</option>
            </select>`
          : ins.status !== 'paid'
            ? `<button class="btn btn-sm btn-secondary btn-mark-paid" data-contract="${ct.id}" data-no="${ins.no}">ثبت پرداخت</button>`
            : ''}
      </div>`).join('');
  }

  if (ct.paymentStructure?.shares?.length) {
    html += `<div style="font-size:13px; font-weight:700; color: var(--accent-cyan); margin: 12px 0 8px;">سهم شرکا (درصدی)</div>`;
    html += ct.paymentStructure.shares.map(sh => `
      <div style="font-size:12px; color:var(--text-secondary);">
        • ${sh.partner}: <strong style="color: var(--accent-orange);">${(sh.percent || 0).toLocaleString('fa-IR')}٪</strong> ${sh.note || ''}
      </div>`).join('');
  }

  if (ct.paymentStructure?.barter?.length) {
    html += `<div style="font-size:13px; font-weight:700; color: var(--accent-cyan); margin: 12px 0 8px;">تهاتر (معادل ریالی-دلاری)</div>`;
    html += ct.paymentStructure.barter.map(b => `
      <div style="font-size:12px; color:var(--text-secondary);">
        • ${b.asset} — ریالی: ${(((b.valuationIRR || 0)) / 10).toLocaleString('fa-IR')} تومان
        ${b.valuationUSD ? ` | دلاری: $${(b.valuationUSD || 0).toLocaleString('fa-IR')} (معادل ${((b.equivalentIRR || 0) / 10).toLocaleString('fa-IR')} تومان)` : ''}
      </div>`).join('');
  }

  html += `</div>`;
  box.innerHTML = html;

  box.querySelectorAll('.btn-check-status').forEach(sel => {
    sel.addEventListener('change', async () => {
      if (!sel.value) return;
      await API.updateInstallment(sel.dataset.contract, sel.dataset.no, { checkStatus: sel.value });
      API.showToast('وضعیت چک به‌روزرسانی شد.', 'success');
      await loadContractsTable();
    });
  });
  box.querySelectorAll('.btn-mark-paid').forEach(btn => {
    btn.addEventListener('click', async () => {
      await API.updateInstallment(btn.dataset.contract, btn.dataset.no, { status: 'paid' });
      API.showToast('قسط به‌عنوان پرداخت‌شده ثبت شد.', 'success');
      await loadContractsTable();
    });
  });
}
