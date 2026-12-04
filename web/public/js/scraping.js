// @ts-nocheck
// Scraping Hub — UI logic for scraping.html
// Communicates with /api/scraping/* and /api/browser/* endpoints

// Tabs
document.querySelectorAll('.tab').forEach((tab) => {
  tab.addEventListener('click', () => {
    document.querySelectorAll('.tab').forEach((t) => t.classList.remove('active'));
    tab.classList.add('active');
    document.querySelectorAll('.tab-content').forEach((c) => c.classList.remove('active'));
    document.getElementById('tab-' + tab.dataset.tab).classList.add('active');
  });
});

function addAction() {
  const container = document.getElementById('auto-actions');
  const row = document.createElement('div');
  row.className = 'action-row';

  const select = document.createElement('select');
  ['click', 'fill', 'wait', 'scroll', 'press', 'wait_ms'].forEach((t) => {
    const opt = document.createElement('option');
    opt.value = t;
    opt.textContent = t;
    select.appendChild(opt);
  });

  const input = document.createElement('input');
  input.placeholder = 'selector / value';
  input.style.flex = '1';

  const remove = document.createElement('button');
  remove.textContent = '✕';
  remove.onclick = () => row.remove();

  row.appendChild(select);
  row.appendChild(input);
  row.appendChild(remove);
  container.appendChild(row);
}

// ── Scrape single URL ──
async function scrapeSingle() {
  const url = document.getElementById('single-url').value.trim();
  if (!url) { showError('لطفاً URL وارد کنید'); return; }

  const resultEl = document.getElementById('single-result');
  resultEl.innerHTML = '<div class="loading">در حال استخراج...</div>';

  try {
    const res = await fetch('/api/scraping/url', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        url,
        useBrowser: document.getElementById('single-browser').checked,
        selector: document.getElementById('single-selector').value.trim() || undefined,
        screenshot: document.getElementById('single-screenshot').checked,
      }),
    });

    if (!res.ok) {
      const err = await res.json();
      showError(err.error || 'خطای ناشناخته');
      return;
    }

    const data = await res.json();
    if (data.success) {
      const d = data.data;
      resultEl.innerHTML = `
        <div class="result-panel">
          <h3>✅ ${escapeHtml(d.title || 'نتایج')}</h3>
          <div class="result-meta">
            <span dir="ltr">📍 ${escapeHtml(d.url || '')}</span>
            <span>⚙️ ${d.method || 'unknown'}</span>
            ${d.scrapedAt ? `<span>🕒 ${d.scrapedAt}</span>` : ''}
          </div>
          <div class="result-content">${escapeHtml((d.content || '---').slice(0, 5000))}</div>
        </div>
        ${d.screenshot ? `<div class="screenshot-result"><img src="data:image/jpeg;base64,${d.screenshot}" alt="screenshot" /></div>` : ''}`;
    } else {
      showError('محتوایی یافت نشد');
    }
  } catch (err) {
    showError('خطای شبکه: ' + err.message);
  }
}

function showError(msg) {
  const el = document.getElementById('single-result');
  if (el) el.innerHTML = `<div class="error-msg">❌ ${escapeHtml(msg)}</div>`;
}

function escapeHtml(str) {
  const div = document.createElement('div');
  div.textContent = String(str);
  return div.innerHTML;
}

// ── Batch scrape ──
async function scrapeBatch() {
  const urlsText = document.getElementById('batch-urls').value.trim();
  const urls = urlsText.split('\n').map((u) => u.trim()).filter(Boolean);
  if (urls.length === 0) { showErrorBatch('لطفاً URL وارد کنید'); return; }
  if (urls.length > 50) { showErrorBatch('حداکثر ۵۰ URL مجاز'); return; }

  const resultEl = document.getElementById('batch-result');
  resultEl.innerHTML = '<div class="loading">در حال پردازش batch...</div>';

  try {
    const res = await fetch('/api/scraping/batch', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ urls, concurrency: parseInt(document.getElementById('batch-concurrency').value) || 3, useBrowser: document.getElementById('batch-browser').checked }),
    });

    if (!res.ok) { const err = await res.json(); showErrorBatch(err.error || 'خطا'); return; }

    const data = await res.json();
    if (data.success) {
      resultEl.innerHTML = `
        <div class="result-panel">
          <h3>✅ Batch شروع شد — ${data.data.total} URL</h3>
          <div class="result-meta">
            <span>🆔 Job ID: ${escapeHtml(data.data.jobId)}</span>
            <span>✅ انجام: ${data.data.done}/${data.data.total}</span>
          </div>
          <div class="result-content" style="max-height: 300px;">${JSON.stringify(data.data.results.slice(0, 5), null, 2)}</div>
        </div>`;
    }
  } catch (err) {
    showErrorBatch('خطای شبکه: ' + err.message);
  }
}

function showErrorBatch(msg) {
  const el = document.getElementById('batch-result');
  if (el) el.innerHTML = `<div class="error-msg">❌ ${escapeHtml(msg)}</div>`;
}

// ── Screenshot ──
async function doScreenshot() {
  const url = document.getElementById('ss-url').value.trim();
  if (!url) { showErrorSS('لطفاً URL وارد کنید'); return; }

  const resultEl = document.getElementById('ss-result');
  resultEl.innerHTML = '<div class="loading">در حال گرفتن اسکرین‌شات...</div>';

  try {
    const res = await fetch('/api/browser/screenshot', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ url, fullPage: document.getElementById('ss-fullpage').checked }),
    });

    if (!res.ok) { const err = await res.json(); showErrorSS(err.error || 'خطا'); return; }

    const data = await res.json();
    if (data.success && data.data.image) {
      resultEl.innerHTML = `
        <div class="result-panel screenshot-result">
          <h3>📸 اسکرین‌شات</h3>
          <img src="data:image/jpeg;base64,${data.data.image}" alt="screenshot" />
        </div>`;
    }
  } catch (err) {
    showErrorSS('خطای شبکه: ' + err.message);
  }
}

function showErrorSS(msg) {
  const el = document.getElementById('ss-result');
  if (el) el.innerHTML = `<div class="error-msg">❌ ${escapeHtml(msg)}</div>`;
}

// ── Automate ──
async function doAutomate() {
  const url = document.getElementById('auto-url').value.trim();
  if (!url) { showErrorAuto('لطفاً URL وارد کنید'); return; }
  const actions = [];
  document.querySelectorAll('#auto-actions .action-row').forEach((row) => {
    const select = row.querySelector('select');
    const input = row.querySelector('input');
    actions.push({ type: select.value, selector: input.value.trim() || undefined, value: input.value.trim() || undefined });
  });
  if (actions.length === 0) { showErrorAuto('حداقل یک اکشن اضافه کنید'); return; }
  if (actions.length > 30) { showErrorAuto('حداکثر ۳۰ اکشن مجاز است'); return; }

  const resultEl = document.getElementById('auto-result');
  resultEl.innerHTML = '<div class="loading">در حال اجرای اتوماسیون...</div>';

  try {
    const res = await fetch('/api/browser/automate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ url, actions }),
    });

    if (!res.ok) { const err = await res.json(); showErrorAuto(err.error || 'خطا'); return; }

    const data = await res.json();
    if (data.success) {
      resultEl.innerHTML = `
        <div class="result-panel">
          <h3>✅ اتوماسیون موفق</h3>
          <div class="result-meta">
            <span>🔗 ${escapeHtml(data.data.finalUrl || '')}</span>
            <span>📄 ${escapeHtml(data.data.title || '')}</span>
          </div>
          ${data.data.actionLog ? `<div class="result-content"><h4>لاگ اکشن‌ها</h4><pre>${JSON.stringify(data.data.actionLog, null, 2)}</pre></div>` : ''}
        </div>`;
    }
  } catch (err) {
    showErrorAuto('خطای شبکه: ' + err.message);
  }
}

function showErrorAuto(msg) {
  const el = document.getElementById('auto-result');
  if (el) el.innerHTML = `<div class="error-msg">❌ ${escapeHtml(msg)}</div>`;
}

// Wire buttons
document.getElementById('btn-scrape').addEventListener('click', scrapeSingle);
document.getElementById('btn-batch').addEventListener('click', scrapeBatch);
document.getElementById('btn-screenshot').addEventListener('click', doScreenshot);
document.getElementById('btn-automate').addEventListener('click', doAutomate);

// ── RAG ──
async function ragGenerate() {
  const query = document.getElementById('rag-query').value.trim();
  if (!query) { showErr('rag-result', 'لطفاً سؤال وارد کنید'); return; }
  const el = document.getElementById('rag-result');
  el.innerHTML = '<div class="loading">در حال تولید پاسخ...</div>';
  try {
    const res = await fetch('/api/rag/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        query,
        topK: parseInt(document.getElementById('rag-topk').value) || 5,
        temperature: parseFloat(document.getElementById('rag-temp').value) || 0.3,
      }),
    });
    const data = await res.json();
    if (!res.ok) { showErr('rag-result', data.error || 'خطا'); return; }
    const d = data.data;
    el.innerHTML = `
      <div class="result-panel">
        <h3>💡 پاسخ</h3>
        <div class="result-content">${escapeHtml(d.answer)}</div>
        <div class="result-meta">
          <span>🎯 اعتماد: ${(d.confidence || 0).toFixed(3)}</span>
          <span>📚 منابع: ${(d.sources || []).length}</span>
        </div>
        ${(d.sources || []).length ? `<div class="result-content"><h4>منابع</h4><ul>${
          d.sources.map((s) => `<li dir="ltr">${escapeHtml(s.title || s.url || '')} — ${(s.score || 0).toFixed(3)}</li>`).join('')
        }</ul></div>` : ''}
      </div>`;
  } catch (err) { showErr('rag-result', 'خطای شبکه: ' + err.message); }
}

async function ragRetrieve() {
  const query = document.getElementById('rag-query').value.trim();
  if (!query) { showErr('rag-result', 'لطفاً سؤال وارد کنید'); return; }
  const el = document.getElementById('rag-result');
  el.innerHTML = '<div class="loading">در حال بازیابی...</div>';
  try {
    const res = await fetch('/api/rag/retrieve', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ query, topK: parseInt(document.getElementById('rag-topk').value) || 5 }),
    });
    const data = await res.json();
    if (!res.ok) { showErr('rag-result', data.error || 'خطا'); return; }
    const items = data.data || [];
    el.innerHTML = `
      <div class="result-panel">
        <h3>🔍 ${items.length} قطعه بازیابی شد</h3>
        ${items.map((it, i) => `
          <div class="result-content">
            <h4>قطعه ${i + 1} — امتیاز ${(it.score || 0).toFixed(3)}</h4>
            <div dir="ltr" style="font-size:0.8rem;opacity:0.7">${escapeHtml(it.metadata?.url || '')}</div>
            <div>${escapeHtml((it.content || '').slice(0, 800))}</div>
          </div>`).join('')}
      </div>`;
  } catch (err) { showErr('rag-result', 'خطای شبکه: ' + err.message); }
}

async function ragStats() {
  const el = document.getElementById('rag-result');
  el.innerHTML = '<div class="loading">در حال دریافت آمار...</div>';
  try {
    const res = await fetch('/api/rag/stats');
    const data = await res.json();
    if (!res.ok) { showErr('rag-result', data.error || 'خطا'); return; }
    const d = data.data;
    el.innerHTML = `
      <div class="result-panel">
        <h3>📊 آمار پایگاه دانش</h3>
        <div class="result-meta">
          <span>🗂️ کالکشن: ${escapeHtml(d.collection || '-')}</span>
          <span>🔢 تعداد قطعات: ${d.totalChunks || 0}</span>
        </div>
      </div>`;
  } catch (err) { showErr('rag-result', 'خطای شبکه: ' + err.message); }
}

function showErr(id, msg) {
  const el = document.getElementById(id);
  if (el) el.innerHTML = `<div class="error-msg">❌ ${escapeHtml(msg)}</div>`;
}

// ── Workflow ──
function parseUrlList(id) {
  return document.getElementById(id).value.split('\n').map((u) => u.trim()).filter(Boolean);
}

async function wfScrape() {
  const projectId = document.getElementById('wf-project').value.trim();
  const phase = parseInt(document.getElementById('wf-phase').value);
  const urls = parseUrlList('wf-urls');
  if (!projectId) { showErr('wf-result', 'Project ID الزامی است'); return; }
  if (!urls.length) { showErr('wf-result', 'حداقل یک URL وارد کنید'); return; }
  if (!phase || phase < 1 || phase > 15) { showErr('wf-result', 'فاز باید بین ۱ تا ۱۵ باشد'); return; }
  const el = document.getElementById('wf-result');
  el.innerHTML = '<div class="loading">در حال اجرای workflow...</div>';
  try {
    const res = await fetch('/api/workflow/scrape', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        projectId, phase, urls,
        options: {
          useBrowser: document.getElementById('wf-browser').checked,
          screenshot: document.getElementById('wf-screenshot').checked,
        },
      }),
    });
    const data = await res.json();
    if (!res.ok) { showErr('wf-result', data.error || 'خطا'); return; }
    const d = data.data;
    el.innerHTML = `
      <div class="result-panel">
        <h3>⚡ Workflow اجرا شد</h3>
        <div class="result-meta">
          <span>🆔 ${escapeHtml(d.workflowId)}</span>
          <span>📄 scrape: ${d.scrapeResults.length}</span>
          <span>🗂️ ingest: ${d.ragResults.length}</span>
        </div>
        <div class="result-content"><pre>${escapeHtml(JSON.stringify(d.scrapeResults.map(r => ({ url: r.url, title: r.title, error: r.error })), null, 2))}</pre></div>
      </div>`;
  } catch (err) { showErr('wf-result', 'خطای شبکه: ' + err.message); }
}

async function wfPreset() {
  const phase = parseInt(document.getElementById('wf-phase').value);
  if (!phase || phase < 1 || phase > 15) { showErr('wf-result', 'فاز باید بین ۱ تا ۱۵ باشد'); return; }
  const el = document.getElementById('wf-result');
  el.innerHTML = '<div class="loading">در حال دریافت preset...</div>';
  try {
    const res = await fetch(`/api/workflow/preset/${phase}`);
    const data = await res.json();
    if (!res.ok) { showErr('wf-result', data.error || 'خطا'); return; }
    const d = data.data;
    document.getElementById('wf-browser').checked = !!d.useBrowser;
    document.getElementById('wf-screenshot').checked = !!d.screenshot;
    el.innerHTML = `
      <div class="result-panel">
        <h3>📋 Preset فاز ${d.phase}</h3>
        <div class="result-meta">
          <span>🌐 مرورگر: ${d.useBrowser ? 'بله' : 'خیر'}</span>
          <span>📸 اسکرین‌شات: ${d.screenshot ? 'بله' : 'خیر'}</span>
        </div>
        <div class="result-content">${escapeHtml(d.description || '')}</div>
      </div>`;
  } catch (err) { showErr('wf-result', 'خطای شبکه: ' + err.message); }
}

// ── Strategic ──
async function stratDelegate() {
  const agentId = document.getElementById('strat-agent').value;
  const urls = parseUrlList('strat-urls');
  const query = document.getElementById('strat-query').value.trim();
  if (!urls.length) { showErr('strat-result', 'حداقل یک URL وارد کنید'); return; }
  const el = document.getElementById('strat-result');
  el.innerHTML = '<div class="loading">در حال delegate به agent...</div>';
  try {
    const res = await fetch('/api/strategic/delegate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ agentId, urls, query: query || undefined }),
    });
    const data = await res.json();
    if (!res.ok) { showErr('strat-result', data.error || 'خطا'); return; }
    const d = data.data;
    el.innerHTML = `
      <div class="result-panel">
        <h3>🤖 ${escapeHtml(d.agentName || d.agentId)}</h3>
        <div class="result-meta">
          <span>📄 نتایج: ${d.results.length}</span>
          <span>🎯 وضعیت: ${escapeHtml(d.audit?.status || '-')}</span>
        </div>
        ${d.ragAnswer ? `<div class="result-content"><h4>پاسخ RAG</h4><div>${escapeHtml(d.ragAnswer.answer)}</div></div>` : ''}
        <div class="result-content"><pre>${escapeHtml(JSON.stringify(d.results.map(r => ({ url: r.url, title: r.title, error: r.error })), null, 2))}</pre></div>
      </div>`;
  } catch (err) { showErr('strat-result', 'خطای شبکه: ' + err.message); }
}

async function stratGet(path, title) {
  const el = document.getElementById('strat-result');
  el.innerHTML = '<div class="loading">در حال دریافت داده...</div>';
  try {
    const res = await fetch('/api/strategic/' + path);
    const data = await res.json();
    if (!res.ok) { showErr('strat-result', data.error || 'خطا'); return; }
    el.innerHTML = `
      <div class="result-panel">
        <h3>${title}</h3>
        <div class="result-content"><pre>${escapeHtml(JSON.stringify(data.data, null, 2))}</pre></div>
      </div>`;
  } catch (err) { showErr('strat-result', 'خطای شبکه: ' + err.message); }
}

// Wire new buttons
document.getElementById('btn-rag-generate').addEventListener('click', ragGenerate);
document.getElementById('btn-rag-retrieve').addEventListener('click', ragRetrieve);
document.getElementById('btn-rag-stats').addEventListener('click', ragStats);
document.getElementById('btn-wf-scrape').addEventListener('click', wfScrape);
document.getElementById('btn-wf-preset').addEventListener('click', wfPreset);
document.getElementById('btn-strat-delegate').addEventListener('click', stratDelegate);
document.getElementById('btn-strat-dashboard').addEventListener('click', () => stratGet('intelligence', '📊 Intelligence Dashboard'));
document.getElementById('btn-strat-evolution').addEventListener('click', () => stratGet('evolution', '🔄 Evolution Report'));
document.getElementById('btn-strat-audit').addEventListener('click', () => stratGet('audit', '🛡️ Audit Log'));

