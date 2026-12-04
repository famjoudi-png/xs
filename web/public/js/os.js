// @ts-nocheck
// Studio X Universal Web OS — Window Manager & 8 Core Engines
class XStudioOS {
  constructor() {
    this.windows = new Map();
    this.activeWindowId = null;
    this.zIndexCounter = 100;
    this.init();
  }

  async init() {
    this.setupClock();
    this.bindDesktopEvents();
    await this.loadInitialData();

    // Default open Workflow Engine on boot
    this.openApp('workflow');
  }

  setupClock() {
    const clockEl = document.getElementById('os-live-clock');
    const update = () => {
      if (clockEl) {
        const now = new Date();
        clockEl.textContent = now.toLocaleTimeString('fa-IR', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
      }
    };
    update();
    setInterval(update, 1000);
  }

  async loadInitialData() {
    try {
      const [projects, docs, agents, sops, logs] = await Promise.all([
        API.getProjects(),
        API.getDocuments(),
        API.getAgents(),
        API.getSops(),
        API.getAuditLogs()
      ]);
      this.projects = projects;
      this.docs = docs;
      this.agents = agents;
      this.sops = sops;
      this.logs = logs;
    } catch (e) {
      console.warn("OS loaded with cached state.");
    }
  }

  bindDesktopEvents() {
    // Start button
    const startBtn = document.getElementById('os-start-btn');
    const startMenu = document.getElementById('os-start-menu');
    if (startBtn && startMenu) {
      startBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        startMenu.classList.toggle('open');
      });
      document.addEventListener('click', () => {
        startMenu.classList.remove('open');
      });
    }

    // App launcher links
    document.querySelectorAll('[data-app-launch]').forEach(btn => {
      btn.addEventListener('click', (e) => {
        const appKey = e.currentTarget.dataset.appLaunch;
        this.openApp(appKey);
        if (startMenu) startMenu.classList.remove('open');
      });
    });
  }

  openApp(appKey) {
    if (this.windows.has(appKey)) {
      this.bringToFront(appKey);
      return;
    }

    const appConfig = this.getAppConfig(appKey);
    const winEl = document.createElement('div');
    winEl.id = `win-${appKey}`;
    winEl.className = 'os-window active';
    winEl.style.zIndex = ++this.zIndexCounter;

    // Offset position for staggered windows
    const count = this.windows.size;
    const topPos = 40 + (count * 30) % 180;
    const leftPos = 40 + (count * 30) % 240;
    winEl.style.top = `${topPos}px`;
    winEl.style.left = `${leftPos}px`;

    winEl.innerHTML = `
      <div class="os-window-header" id="win-hdr-${appKey}">
        <div class="os-window-title">
          <span>${appConfig.icon}</span>
          <span>${appConfig.title}</span>
        </div>
        <div class="os-window-controls">
          <button class="win-btn minimize" title="کوچک‌نمایی"></button>
          <button class="win-btn maximize" title="بزرگ‌نمایی"></button>
          <button class="win-btn close" title="بستن"></button>
        </div>
      </div>
      <div class="os-window-body" id="win-body-${appKey}">
        <div class="spinner" style="margin: 40px auto;"></div>
      </div>
    `;

    document.getElementById('os-workspace').appendChild(winEl);
    this.windows.set(appKey, { element: winEl, config: appConfig });
    this.activeWindowId = appKey;

    this.makeDraggable(winEl, winEl.querySelector('.os-window-header'));
    this.bindWindowControls(appKey, winEl);
    this.updateTaskbar();
    this.renderAppContent(appKey, winEl.querySelector('.os-window-body'));
  }

  bringToFront(appKey) {
    const winObj = this.windows.get(appKey);
    if (!winObj) return;

    this.windows.forEach(w => w.element.classList.remove('active'));
    winObj.element.classList.add('active');
    winObj.element.style.display = 'flex';
    winObj.element.style.zIndex = ++this.zIndexCounter;
    this.activeWindowId = appKey;
    this.updateTaskbar();
  }

  bindWindowControls(appKey, winEl) {
    winEl.addEventListener('mousedown', () => this.bringToFront(appKey));

    const closeBtn = winEl.querySelector('.win-btn.close');
    const minBtn = winEl.querySelector('.win-btn.minimize');
    const maxBtn = winEl.querySelector('.win-btn.maximize');

    closeBtn.addEventListener('click', (e) => {
      e.stopPropagation();
      winEl.remove();
      this.windows.delete(appKey);
      this.updateTaskbar();
    });

    minBtn.addEventListener('click', (e) => {
      e.stopPropagation();
      winEl.style.display = 'none';
      this.updateTaskbar();
    });

    maxBtn.addEventListener('click', (e) => {
      e.stopPropagation();
      winEl.classList.toggle('maximized');
    });
  }

  makeDraggable(el, handle) {
    let pos1 = 0, pos2 = 0, pos3 = 0, pos4 = 0;
    handle.onmousedown = dragMouseDown;

    function dragMouseDown(e) {
      if (e.target.classList.contains('win-btn')) return;
      e.preventDefault();
      pos3 = e.clientX;
      pos4 = e.clientY;
      document.onmouseup = closeDragElement;
      document.onmousemove = elementDrag;
    }

    function elementDrag(e) {
      e.preventDefault();
      pos1 = pos3 - e.clientX;
      pos2 = pos4 - e.clientY;
      pos3 = e.clientX;
      pos4 = e.clientY;
      el.style.top = (el.offsetTop - pos2) + "px";
      el.style.left = (el.offsetLeft - pos1) + "px";
    }

    function closeDragElement() {
      document.onmouseup = null;
      document.onmousemove = null;
    }
  }

  updateTaskbar() {
    const taskbarApps = document.getElementById('os-taskbar-apps');
    if (!taskbarApps) return;

    taskbarApps.innerHTML = '';
    this.windows.forEach((winObj, appKey) => {
      const btn = document.createElement('button');
      btn.className = `taskbar-item-btn ${this.activeWindowId === appKey ? 'active' : ''}`;
      btn.innerHTML = `${winObj.config.icon} <span>${winObj.config.title}</span>`;
      btn.addEventListener('click', () => this.bringToFront(appKey));
      taskbarApps.appendChild(btn);
    });
  }

  getAppConfig(key) {
    const configs = {
      workflow: { icon: "⚡", title: "Workflow Engine — بورد ۱۵ فازی و استیج‌گیت‌ها" },
      knowledge: { icon: "📚", title: "Knowledge Engine — دانشنامه و ۸۶ سند حاکمیتی" },
      intelligence: { icon: "📊", title: "Intelligence Engine — ۱۲ داشبورد تحلیلی و تصمیم‌سازی" },
      architecture: { icon: "🧬", title: "X OS Architecture — بسته معماری ۵ لایه" },
      agents: { icon: "🤖", title: "Agent Orchestrator — مش ۳۷ ایجنت (۷ هسته‌ای + ۳۰ گسترش‌یافته)" },
      automation: { icon: "⚙️", title: "Automation Engine — پایپ‌لاین‌های خودکارسازی" },
      experience: { icon: "🎯", title: "Experience Engine — تله‌متری رضایت و رادار NPS" },
      governance: { icon: "🛡️", title: "Governance Engine — ممیزی لاگ‌ها و استانداردهای حاکمیت" },
      evolution: { icon: "🔄", title: "Evolution Engine — حلقه یادگیری مستمر و بازخورد" }
    };
    return configs[key] || { icon: "📁", title: key };
  }

  async renderAppContent(appKey, bodyEl) {
    switch (appKey) {
      case 'architecture':
        await this.renderArchitectureApp(bodyEl);
        break;
      case 'workflow':
        await this.renderWorkflowEngine(bodyEl);
        break;
      case 'knowledge':
        await this.renderKnowledgeEngine(bodyEl);
        break;
      case 'intelligence':
        this.renderIntelligenceEngine(bodyEl);
        break;
      case 'agents':
        await this.renderAgentMesh(bodyEl);
        break;
      case 'automation':
        this.renderAutomationEngine(bodyEl);
        break;
      case 'experience':
        this.renderExperienceEngine(bodyEl);
        break;
      case 'governance':
        await this.renderGovernanceEngine(bodyEl);
        break;
      case 'evolution':
        this.renderEvolutionEngine(bodyEl);
        break;
      case 'scraping':
      case 'browserlab':
        bodyEl.innerHTML = `<iframe src="/scraping.html" style="width:100%;height:100%;border:none;border-radius:8px;" title="Scraping Hub"></iframe>`;
        break;
      default:
        bodyEl.innerHTML = `<p>محتوای ماژول در دسترس است.</p>`;
    }
  }

  // 1. Workflow Engine Renderer
  async renderWorkflowEngine(container) {
    const projects = await API.getProjects();
    container.innerHTML = `
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
        <h4 style="font-size: 14px; font-weight: 700; color: var(--accent-orange);">
          چرخه فعال پروژه‌ها بر اساس پروتکل ۱۵ فازی
        </h4>
        <button class="btn btn-sm btn-primary" id="btn-refresh-projects">🔄 به‌روزرسانی وضعیت</button>
      </div>
      <div class="kanban-board-container">
        ${projects.map(p => `
          <div class="kanban-col">
            <div class="kanban-header">
              <span>${p.code}</span>
              <span style="color: var(--accent-cyan);">${p.progress}%</span>
            </div>
            <div class="kanban-card">
              <strong style="color: var(--text-primary); font-size: 14px;">${p.title}</strong>
              <div style="color: var(--text-secondary); font-size: 12px; margin: 8px 0;">کارفرما: ${p.client}</div>
              <div style="background: rgba(255,107,0,0.1); color: var(--accent-orange); padding: 4px 8px; border-radius: 6px; font-size: 11px; margin-bottom: 8px;">
                ${p.currentPhaseName}
              </div>
              <div style="font-size: 11px; color: var(--text-muted); margin-bottom: 12px;">
                تیم: ${p.assignedTeam.join(', ')}
              </div>
              <div style="border-top: 1px solid var(--border-subtle); padding-top: 8px;">
                <div style="font-weight: 600; font-size: 11px; margin-bottom: 4px;">دروازه‌های کیفیت (Stage Gates):</div>
                <div style="display: flex; flex-wrap: wrap; gap: 4px;">
                  ${p.stageGates.slice(0, 5).map(g => `
                    <span style="font-size: 9px; padding: 2px 5px; border-radius: 3px; background: ${g.status === 'passed' ? 'rgba(16,185,129,0.2)' : 'rgba(255,255,255,0.05)'}; color: ${g.status === 'passed' ? '#10B981' : '#94A3B8'};">
                      G${g.gate}: ${g.status}
                    </span>
                  `).join('')}
                </div>
              </div>
              <div style="margin-top: 12px;">
                <button class="btn btn-sm btn-cyan full-width btn-advance-phase" data-id="${p.id}">
                  ▶ تأیید و انتقال به فاز بعد
                </button>
              </div>
            </div>
          </div>
        `).join('')}
      </div>
    `;

    container.querySelectorAll('.btn-advance-phase').forEach(btn => {
      btn.addEventListener('click', async (e) => {
        const id = e.currentTarget.dataset.id;
        try {
          const res = await API.advanceProject(id, "Lead Architect");
          API.showToast(res.message, 'success');
          this.renderWorkflowEngine(container);
        } catch (err) {}
      });
    });
  }

  // 2. Knowledge Engine Wiki Renderer
  async renderKnowledgeEngine(container) {
    const docs = await API.getDocuments();
    container.innerHTML = `
      <div class="wiki-layout">
        <div class="wiki-sidebar">
          <input type="text" id="wiki-search-input" class="form-input" placeholder="🔍 جستجو در ۸۶ سند..." style="margin-bottom: 12px; font-size: 12px;" />
          <div id="wiki-docs-list">
            ${docs.map((d, i) => `
              <a href="#" class="wiki-doc-link ${i === 0 ? 'active' : ''}" data-doc-id="${d.id}">
                📄 ${d.title}
              </a>
            `).join('')}
          </div>
        </div>
        <div class="wiki-content-viewer" id="wiki-doc-viewer">
          <h3 style="color: var(--accent-orange); margin-bottom: 8px;">${docs[0]?.title || ''}</h3>
          <div style="color: var(--text-muted); font-size: 12px; margin-bottom: 14px;">دسته‌بندی: ${docs[0]?.category || ''} | تعداد کلمات: ${docs[0]?.wordCount || 0}</div>
          <pre style="white-space: pre-wrap; font-family: inherit; color: var(--text-secondary);">${docs[0]?.contentSnippet || ''}</pre>
        </div>
      </div>
    `;

    const searchInput = container.querySelector('#wiki-search-input');
    const docsList = container.querySelector('#wiki-docs-list');
    const docViewer = container.querySelector('#wiki-doc-viewer');

    searchInput.addEventListener('input', async (e) => {
      const q = e.target.value;
      const filtered = await API.getDocuments({ query: q });
      docsList.innerHTML = filtered.map(d => `
        <a href="#" class="wiki-doc-link" data-doc-id="${d.id}">📄 ${d.title}</a>
      `).join('');
      bindDocLinks();
    });

    const bindDocLinks = () => {
      container.querySelectorAll('.wiki-doc-link').forEach(link => {
        link.addEventListener('click', async (e) => {
          e.preventDefault();
          container.querySelectorAll('.wiki-doc-link').forEach(l => l.classList.remove('active'));
          link.classList.add('active');

          const docId = link.dataset.docId;
          const docResp = await API.getDocumentById(docId);
          // Static/CDN deploys may return the full documents array — resolve locally.
          const fullDoc = Array.isArray(docResp)
            ? (docResp.find(d => d.id === docId) || docResp[0] || {})
            : docResp;
          docViewer.innerHTML = `
            <h3 style="color: var(--accent-orange); margin-bottom: 8px;">${fullDoc.title}</h3>
            <div style="color: var(--text-muted); font-size: 12px; margin-bottom: 14px;">فایل: ${fullDoc.filename} | ${fullDoc.category}</div>
            <div style="background: rgba(0,0,0,0.3); padding: 16px; border-radius: 8px; white-space: pre-wrap; font-size: 13px; line-height: 1.8; color: var(--text-primary); max-height: 400px; overflow-y: auto;">
              ${fullDoc.fullContent || fullDoc.contentSnippet}
            </div>
          `;
        });
      });
    };
    bindDocLinks();
  }

  // 3. Intelligence Engine 12 Dashboards
  renderIntelligenceEngine(container) {
    container.innerHTML = `
      <div class="intelligence-grid">
        <div class="intel-card">
          <div style="font-size: 12px; color: var(--text-muted);">Brand Diagnostic Radar</div>
          <div class="intel-metric-val">96.4%</div>
          <div style="font-size: 12px; color: var(--accent-emerald);">همسویی کامل با هویت Sage+Creator</div>
        </div>
        <div class="intel-card">
          <div style="font-size: 12px; color: var(--text-muted);">SLA Delivery Index</div>
          <div class="intel-metric-val">11.8 روز</div>
          <div style="font-size: 12px; color: var(--accent-cyan);">سریع‌تر از میانگین بازار (۱۴ روز)</div>
        </div>
        <div class="intel-card">
          <div style="font-size: 12px; color: var(--text-muted);">AI Prompt Efficiency</div>
          <div class="intel-metric-val">99.1%</div>
          <div style="font-size: 12px; color: var(--accent-emerald);">کاهش ۸۰٪ مصرف توکن با فرانت پرامپت</div>
        </div>
        <div class="intel-card">
          <div style="font-size: 12px; color: var(--text-muted);">Knowledge Reusability</div>
          <div class="intel-metric-val">84.2%</div>
          <div style="font-size: 12px; color: var(--accent-orange);">استفاده مجدد از SOPها در پروژه‌ها</div>
        </div>
        <div class="intel-card">
          <div style="font-size: 12px; color: var(--text-muted);">Client Friction Index</div>
          <div class="intel-metric-val">0.03</div>
          <div style="font-size: 12px; color: var(--accent-emerald);">پایین‌ترین سطح اصطکاک تحویل</div>
        </div>
        <div class="intel-card">
          <div style="font-size: 12px; color: var(--text-muted);">Market Competitor Benchmark</div>
          <div class="intel-metric-val">Rank #1</div>
          <div style="font-size: 12px; color: var(--accent-cyan);">نخستین Media OS فارسی‌زبان</div>
        </div>
      </div>
    `;
  }

  // 4. 30 Agent Mesh Console
  async renderAgentMesh(container) {
    let agents;
    try {
      agents = await API.getAllAgentsMesh();
    } catch (e) {
      agents = await API.getAgents();
    }
    let selectedAgent = agents[0];

    container.innerHTML = `
      <div class="agents-terminal-layout">
        <div class="agents-list-pane">
          <div style="font-size: 12px; font-weight: 700; color: var(--accent-cyan); margin-bottom: 10px;">
            مش ${agents.length} ایجنت Studio X
            <div style="font-size: 9px; color: var(--text-muted); font-weight: 400; margin-top: 2px;">۷ هسته‌ای X OS (SX-AGT-*) + ${agents.length - 7} گسترش‌یافته</div>
          </div>
          <div id="agents-cards-list" style="max-height: 420px; overflow-y: auto;">
            ${agents.map((a, i) => `
              <div class="agent-item-card ${i === 0 ? 'active' : ''}" data-agent-id="${a.id}">
                <div style="display: flex; justify-content: space-between; align-items: center; gap: 6px;">
                  <div style="font-weight: 700; font-size: 12px; color: var(--text-primary);">${a.name}</div>
                  ${a.mesh === 'core' ? '<span style="font-size: 8px; padding: 1px 6px; border-radius: 9999px; background: rgba(45,212,191,0.15); color: #2DD4BF; border: 1px solid rgba(45,212,191,0.4); white-space: nowrap;">هسته X OS</span>' : ''}
                </div>
                <div style="font-size: 10px; color: var(--accent-orange);">${a.role}</div>
                <div style="font-size: 9px; color: var(--text-muted);">${a.engine} | ${a.archetype}</div>
              </div>
            `).join('')}
          </div>
        </div>
        <div class="agent-console-pane">
          <div style="border-bottom: 1px solid var(--border-subtle); padding-bottom: 8px; margin-bottom: 10px; display: flex; justify-content: space-between;">
            <span id="active-agent-title" style="color: var(--accent-cyan); font-weight: 700;">${selectedAgent.name} [${selectedAgent.code}]</span>
            <span style="color: var(--accent-emerald); font-size: 11px;">● آماده پردازش (Online)</span>
          </div>
          <div class="agent-console-output" id="agent-console-output">
            > ترمینال مش هوش مصنوعی Studio X آماده است.
            > پرامپت یا دستور عملیاتی خود را وارد کرده و Enter یا ارسال را بزنید...
          </div>
          <div class="agent-console-input-row">
            <input type="text" id="agent-prompt-input" class="form-input" placeholder="دستور کار ایجنت یا درخواست استراتژیک..." style="font-family: inherit; font-size: 13px;" />
            <button class="btn btn-sm btn-primary" id="btn-run-agent-prompt">ارسال به ایجنت</button>
          </div>
        </div>
      </div>
    `;

    const cardsList = container.querySelector('#agents-cards-list');
    const consoleOutput = container.querySelector('#agent-console-output');
    const promptInput = container.querySelector('#agent-prompt-input');
    const runBtn = container.querySelector('#btn-run-agent-prompt');
    const titleEl = container.querySelector('#active-agent-title');

    cardsList.querySelectorAll('.agent-item-card').forEach(card => {
      card.addEventListener('click', () => {
        cardsList.querySelectorAll('.agent-item-card').forEach(c => c.classList.remove('active'));
        card.classList.add('active');
        const agentId = card.dataset.agentId;
        selectedAgent = agents.find(a => a.id === agentId);
        titleEl.textContent = `${selectedAgent.name} [${selectedAgent.code}]`;
        consoleOutput.innerHTML += `\n> تغییر ایجنت فعال به: ${selectedAgent.name} (${selectedAgent.role})\n`;
        consoleOutput.scrollTop = consoleOutput.scrollHeight;
      });
    });

    const executePrompt = async () => {
      const prompt = promptInput.value.trim();
      if (!prompt) return;

      consoleOutput.innerHTML += `\n> [کاربر]: ${prompt}\n> [${selectedAgent.name}] در حال پردازش در ${selectedAgent.engine}...\n`;
      promptInput.value = '';

      try {
        const res = await API.runAgentPrompt(selectedAgent.id, prompt);
        consoleOutput.innerHTML += `\n${res.result.response}\n`;
        consoleOutput.scrollTop = consoleOutput.scrollHeight;
      } catch (err) {
        consoleOutput.innerHTML += `\n[خطا]: ${err.message}\n`;
      }
    };

    runBtn.addEventListener('click', executePrompt);
    promptInput.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') executePrompt();
    });
  }

  // 5. Automation Engine
  renderAutomationEngine(container) {
    container.innerHTML = `
      <div style="font-size: 13px;">
        <h4 style="color: var(--accent-orange); margin-bottom: 12px;">پایپ‌لاین‌های خودکارسازی Studio X</h4>
        <div style="display: flex; flex-direction: column; gap: 10px;">
          <div style="background: var(--bg-card); padding: 14px; border-radius: 8px; border: 1px solid var(--border-glass); display: flex; justify-content: space-between; align-items: center;">
            <div>
              <strong>خودکارسازی ورود لید به استیج‌گیت دیسکاوری</strong>
              <div style="font-size: 11px; color: var(--text-muted);">Trigger: POST /api/leads ➔ Action: ارسال نوتیفیکیشن تلگرام و ساخت کارت ترلو</div>
            </div>
            <span style="color: var(--accent-emerald); font-weight: 600;">● فعال (Active)</span>
          </div>
          <div style="background: var(--bg-card); padding: 14px; border-radius: 8px; border: 1px solid var(--border-glass); display: flex; justify-content: space-between; align-items: center;">
            <div>
              <strong>تست خودکار ۷ لایه تضمین کیفیت (7-Layer QA Pipeline)</strong>
              <div style="font-size: 11px; color: var(--text-muted);">Trigger: Phase 7 Completed ➔ Action: ارزیابی مش ایجنت‌های QA و ثبت شاخص انطباق</div>
            </div>
            <span style="color: var(--accent-emerald); font-weight: 600;">● فعال (Active)</span>
          </div>
          <div style="background: var(--bg-card); padding: 14px; border-radius: 8px; border: 1px solid var(--border-glass); display: flex; justify-content: space-between; align-items: center;">
            <div>
              <strong>استخراج اتوماتیک دانش و فرموله‌سازی SOP پس از تحویل پروژه</strong>
              <div style="font-size: 11px; color: var(--text-muted);">Trigger: Gate 10 Passed ➔ Action: تولید پیش‌نویس درس‌آموخته در Knowledge Engine</div>
            </div>
            <span style="color: var(--accent-emerald); font-weight: 600;">● فعال (Active)</span>
          </div>
        </div>
      </div>
    `;
  }

  // 6. Experience Engine
  renderExperienceEngine(container) {
    container.innerHTML = `
      <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px;">
        <div style="background: var(--bg-card); padding: 20px; border-radius: 8px; border: 1px solid var(--border-glass);">
          <h4 style="color: var(--accent-cyan); margin-bottom: 10px;">شاخص ترویج‌کنندگان کارفرما (NPS)</h4>
          <div style="font-size: 36px; font-weight: 900; color: var(--accent-emerald); font-family: var(--font-latin);">+94</div>
          <p style="font-size: 12px; color: var(--text-secondary); margin-top: 8px;">رضایت ۹۶٪ از پایبندی به زمان‌بندی و کیفیت سینمایی خروجی‌ها.</p>
        </div>
        <div style="background: var(--bg-card); padding: 20px; border-radius: 8px; border: 1px solid var(--border-glass);">
          <h4 style="color: var(--accent-orange); margin-bottom: 10px;">نبض و انگیزه تیم (Team Pulse)</h4>
          <div style="font-size: 36px; font-weight: 900; color: var(--accent-orange); font-family: var(--font-latin);">98.2%</div>
          <p style="font-size: 12px; color: var(--text-secondary); margin-top: 8px;">توزیع متعادل وظایف با کمک مش ایجنت‌های هوش مصنوعی.</p>
        </div>
      </div>
    `;
  }

  // 7. Governance Engine
  async renderGovernanceEngine(container) {
    const logs = await API.getAuditLogs();
    container.innerHTML = `
      <div>
        <h4 style="color: var(--accent-orange); margin-bottom: 12px;">لاگ‌های ممیزی حاکمیت و امنیت سازمان (Audit Trail)</h4>
        <div style="max-height: 380px; overflow-y: auto; border: 1px solid var(--border-subtle); border-radius: 8px;">
          <table class="cms-table">
            <thead>
              <tr>
                <th>شناسه لاگ</th>
                <th>نوع رویداد</th>
                <th>عامل / ایجنت</th>
                <th>شرح عملیات</th>
                <th>زمان ثبت</th>
              </tr>
            </thead>
            <tbody>
              ${logs.map(l => `
                <tr>
                  <td style="font-family: var(--font-mono); font-size: 11px;">${l.id}</td>
                  <td><span class="status-badge published">${l.action}</span></td>
                  <td>${l.actor}</td>
                  <td>${l.details}</td>
                  <td style="font-size: 11px; color: var(--text-muted);">${new Date(l.timestamp).toLocaleTimeString('fa-IR')}</td>
                </tr>
              `).join('')}
            </tbody>
          </table>
        </div>
      </div>
    `;
  }

  // 8. Evolution Engine
  renderEvolutionEngine(container) {
    container.innerHTML = `
      <div style="background: var(--bg-card); padding: 24px; border-radius: 8px; border: 1px solid var(--border-glass);">
        <h4 style="color: var(--accent-cyan); margin-bottom: 10px;">حلقه خودتکاملی سازمان (Continuous Improvement Feedback)</h4>
        <p style="font-size: 13px; color: var(--text-secondary); line-height: 1.8;">
          این موتور پس از بسته شدن هر پروژه در Gate 10، پرسش‌های بنیادین یادگیری را مطرح کرده و تغییرات پیشنهادی در SOPها و پرامپت‌ها را استخراج می‌کند.
        </p>
        <div style="margin-top: 16px; display: flex; flex-direction: column; gap: 8px; font-size: 12px;">
          <div style="padding: 8px 12px; background: rgba(255,255,255,0.03); border-radius: 6px;">
            ✦ به‌روزرسانی اخیر: ارتقای فرمول پرامپت استودیوی AI Lab به نسخه ۲.۰ پس از پروژه Nova Frontier
          </div>
          <div style="padding: 8px 12px; background: rgba(255,255,255,0.03); border-radius: 6px;">
            ✦ بهینه‌سازی فرآیند: کاهش زمان جلسه دیسکاوری از ۱۲۰ به ۹۰ دقیقه بر اساس تحلیل اصطکاک
          </div>
        </div>
      </div>
    `;
  }

  // 9. X OS Architecture — 5-Layer Package Dashboard (ترکیب با موتورهای موجود)
  async renderArchitectureApp(container) {
    container.innerHTML = `<div class="spinner" style="margin: 40px auto;"></div>`;
    try {
      const [workflow, coreAgents, promptStd, qaFw, gates, meta, ids, workflowMatrix, automationMap, dbInit, mediaDdl, dbTriggers, idGen, rag, fastapi] = await Promise.all([
        API.getOsWorkflow(),
        API.getCoreAgents(),
        API.getPromptStandard(),
        API.getQaFramework(),
        API.getStageGates(),
        API.getMetadataSchema(),
        API.getIdStandards(),
        // Phase 1–5 specs (optional on static snapshots — degrade gracefully)
        API.getWorkflowMatrix().catch(() => null),
        API.getAutomationMap().catch(() => null),
        API.getDbInit().catch(() => null),
        API.getMediaAssetsDdl().catch(() => null),
        API.getDbTriggers().catch(() => null),
        API.getIdGenerator().catch(() => null),
        API.getRagPipeline().catch(() => null),
        API.getFastapiOrchestrator().catch(() => null)
      ]);
      this.xosData = { workflow, coreAgents, promptStd, qaFw, gates, meta, ids, workflowMatrix, automationMap, dbInit, mediaDdl, dbTriggers, idGen, rag, fastapi };

      container.innerHTML = `
        <div>
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; flex-wrap: wrap; gap: 8px;">
            <div>
              <h4 style="font-size: 14px; font-weight: 800; color: #2DD4BF;">🧬 بسته معماری ۵ لایه‌ای X OS — منبع حقیقت واحد</h4>
              <div style="font-size: 11px; color: var(--text-muted);">نسخه ۱.۰ • چرخه ${workflow.cycleLength} فازی • ${coreAgents.length} عامل هسته‌ای • ${gates.gates.length} دروازه کنترل</div>
            </div>
            <a class="btn btn-sm btn-cyan" href="/api/os/export" style="text-decoration: none;">⬇ خروجی JSON کامل</a>
          </div>
          <div class="xos-arch-tabs" id="xos-arch-tabs">
            <button class="xos-arch-tab active" data-layer="workflow">۱️⃣ چرخه عملیات</button>
            <button class="xos-arch-tab" data-layer="agents">۲️⃣ مش عامل‌ها</button>
            <button class="xos-arch-tab" data-layer="prompt">۳️⃣ استاندارد پرامپت</button>
            <button class="xos-arch-tab" data-layer="qa">۴️⃣ QA و دروازه‌ها</button>
            <button class="xos-arch-tab" data-layer="metadata">۵️⃣ متادیتا و شناسه</button>
            <button class="xos-arch-tab" data-layer="matrix">۶️⃣ ماتریس گردش‌کار</button>
            <button class="xos-arch-tab" data-layer="infra">۷️⃣ زیرساخت دیتابیس</button>
            <button class="xos-arch-tab" data-layer="rag">۸️⃣ RAG و اورکستراتور</button>
          </div>
          <div id="xos-arch-content" class="xos-arch-content"></div>
        </div>
      `;

      container.querySelectorAll('.xos-arch-tab').forEach(tab => {
        tab.addEventListener('click', () => {
          container.querySelectorAll('.xos-arch-tab').forEach(t => t.classList.remove('active'));
          tab.classList.add('active');
          this.renderArchLayer(tab.dataset.layer, container.querySelector('#xos-arch-content'));
        });
      });

      this.renderArchLayer('workflow', container.querySelector('#xos-arch-content'));
    } catch (e) {
      container.innerHTML = `<p style="color: var(--accent-orange); font-size: 13px;">خطا در بارگذاری بسته معماری X OS: ${e.message}</p>`;
    }
  }

  renderArchLayer(layer, el) {
    if (!el) return;
    if (layer === 'workflow') this.renderArchWorkflow(el);
    else if (layer === 'agents') this.renderArchAgents(el);
    else if (layer === 'prompt') this.renderArchPrompt(el);
    else if (layer === 'qa') this.renderArchQa(el);
    else if (layer === 'metadata') this.renderArchMetadata(el);
    else if (layer === 'matrix') this.renderArchMatrix(el);
    else if (layer === 'infra') this.renderArchDb(el);
    else if (layer === 'rag') this.renderArchRag(el);
  }
  // ── Layer 1: 15-phase workflow + automation map ──
  renderArchWorkflow(el) {
    const { workflow } = this.xosData;
    const legend = workflow.automationLegend.map(l => `
      <span class="xos-legend-chip" style="border-color: ${l.color}55; color: ${l.color};">● ${l.nameFa}</span>
    `).join('');
    el.innerHTML = `
      <div style="display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 14px;">${legend}</div>
      <div class="xos-phase-grid">
        ${workflow.phases.map(p => `
          <div class="xos-phase-card">
            <div class="xos-phase-head">
              <span class="xos-phase-num">${p.phase}</span>
              <div>
                <div style="font-weight: 800; font-size: 13px; color: var(--text-primary);">${p.nameFa}</div>
                <div style="font-size: 10px; color: var(--text-muted);">${p.nameEn} • ${p.track}</div>
              </div>
            </div>
            <div style="display: flex; flex-wrap: wrap; gap: 4px; margin: 8px 0;">
              <span class="xos-mini-chip">🔧 ${p.engine}</span>
              ${p.ownerAgent ? `<span class="xos-mini-chip" style="color: #2DD4BF; border-color: rgba(45,212,191,0.4);">🤖 ${p.ownerAgent}</span>` : ''}
              ${p.gate ? `<span class="xos-mini-chip" style="color: var(--accent-orange); border-color: rgba(255,107,0,0.4);">🚪 ${p.gate}</span>` : ''}
              ${p.extraGate ? `<span class="xos-mini-chip" style="color: var(--accent-orange); border-color: rgba(255,107,0,0.4);">🚪 ${p.extraGate}</span>` : ''}
            </div>
            ${['system', 'ai', 'human'].map(key => {
              const items = (p.automation[key] || []);
              if (!items.length) return '';
              const label = { system: '⚙️ System', ai: '🤖 AI', human: '👤 Human' }[key];
              return `<div class="xos-automation-row xos-automation-${key}">
                <div class="xos-automation-label">${label}</div>
                <div>${items.map(i => `<div>• ${i}</div>`).join('')}</div>
              </div>`;
            }).join('')}
          </div>
        `).join('')}
      </div>
    `;
  }

  // ── Layer 2: 7 core agents (anatomy + SOPs + KPIs + live run) ──
  renderArchAgents(el) {
    const { coreAgents } = this.xosData;
    el.innerHTML = `
      <div class="xos-agent-grid">
        ${coreAgents.map(a => `
          <div class="xos-agent-card">
            <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 8px;">
              <div>
                <div style="font-weight: 800; font-size: 13px; color: var(--text-primary);">${a.nameFa}</div>
                <div style="font-size: 10px; color: var(--text-muted);">${a.nameEn} • ${a.archetype}</div>
              </div>
              <div style="text-align: left;">
                <div class="xos-code-chip">${a.code}</div><br/>
                <div class="xos-code-chip" style="margin-top: 3px; color: var(--text-muted);">${a.universalId}</div>
              </div>
            </div>
            <div class="xos-anatomy">
              <div>۱. ادراک: ${a.anatomy.perception}</div>
              <div>۲. استدلال: ${a.anatomy.reasoning}</div>
              <div>۳. اقدام: ${a.anatomy.action}</div>
              <div>۴. تکامل: ${a.anatomy.improvement}</div>
            </div>
            <div style="display: flex; flex-wrap: wrap; gap: 4px; margin-top: 10px;">
              ${(a.sops || []).map(s => `<span class="xos-mini-chip" style="color: var(--accent-cyan); border-color: rgba(0,229,255,0.35);">📋 ${s}</span>`).join('')}
            </div>
            <div style="margin-top: 10px; font-size: 10.5px; color: var(--text-secondary); line-height: 1.9;">
              ${(a.kpis || []).map(k => `<div>🎯 <b>${k.target}</b> — ${k.description}</div>`).join('')}
            </div>
            <button class="btn btn-sm btn-cyan xos-run-agent" data-agent="${a.id}" style="margin-top: 10px; width: 100%;">▶ اجرای عامل در موتور مش</button>
            <div class="xos-agent-output" id="xos-out-${a.id}"></div>
          </div>
        `).join('')}
      </div>
    `;

    el.querySelectorAll('.xos-run-agent').forEach(btn => {
      btn.addEventListener('click', async () => {
        const agentId = btn.dataset.agent;
        const out = el.querySelector(`#xos-out-${agentId}`);
        btn.disabled = true;
        out.style.display = 'block';
        out.textContent = '> در حال پردازش در موتور اجرای مش...';
        try {
          const res = await API.runAgentPrompt(agentId, 'گزارش وضعیت، اولویت‌های عملیاتی و KPIهای تحت پایش خود را ارائه کن.');
          out.textContent = res.result.response;
        } catch (err) {
          out.textContent = `[خطا]: ${err.message}`;
        }
        btn.disabled = false;
      });
    });
  }
  // ── Layer 3: 6-part prompt engineering standard ──
  renderArchPrompt(el) {
    const { promptStd } = this.xosData;
    el.innerHTML = `
      <div class="xos-formula-banner">✍️ ${promptStd.syntax}</div>
      <div style="font-size: 11px; color: var(--text-muted); margin: 10px 0;">مالک استاندارد: ${promptStd.ownerAgent} • SOP: ${promptStd.sop}</div>
      <div class="xos-meta-grid">
        ${promptStd.segments.map(s => `
          <div class="xos-meta-card">
            <div style="font-weight: 800; font-size: 12px; color: var(--accent-orange);">${s.order}. ${s.nameFa} <span style="color: var(--text-muted); font-weight: 400;">(${s.nameEn})</span></div>
            <div style="font-size: 11px; color: var(--text-secondary); margin-top: 6px; line-height: 1.8;">${s.description}</div>
            <div class="xos-code-chip" style="display: block; margin-top: 8px;">${s.example}</div>
          </div>
        `).join('')}
      </div>
      <h5 style="margin: 14px 0 6px; color: var(--text-primary);">پرامپت نمونه استاندارد</h5>
      <div class="xos-code-chip" style="display: block; line-height: 1.9;">${promptStd.examplePrompt}</div>
      <div style="display: flex; flex-wrap: wrap; gap: 6px; margin-top: 10px;">
        ${promptStd.modelRegistry.map(m => `<span class="xos-mini-chip">🧠 ${m}</span>`).join('')}
      </div>
    `;
  }

  // ── Layer 4: QA scorecard calculator + 10 stage gates ──
  renderArchQa(el) {
    const { qaFw, gates } = this.xosData;
    const bandsHtml = qaFw.scorecard.bands.map(b => `
      <div class="xos-band-row ${b.code === 'REJECTED' ? 'xos-band-reject' : ''}">
        <span class="xos-band-range">${b.min} – ${b.max}</span>
        <span style="font-weight: 700;">${b.nameFa}</span>
        <span style="color: var(--text-secondary); font-size: 11px;">${b.action}</span>
      </div>
    `).join('');
    const layersHtml = qaFw.scorecard.layers.map(l => `
      <div class="xos-qa-input">
        <label>${l.nameFa} <span style="color: var(--text-muted);">(وزن ${(l.weight * 100).toFixed(0)}٪)</span></label>
        <input type="number" min="0" max="100" value="90" data-layer-key="${l.key}" />
      </div>
    `).join('');
    const autoColors = { 'Human': '#F59E0B', 'Hybrid': '#00E5FF', 'AI Assisted': '#10B981', 'AI': '#10B981' };
    const gatesHtml = gates.gates.map(g => {
      const ac = autoColors[g.automationLevel] || '#94A3B8';
      return `
      <div class="xos-gate-row">
        <span class="xos-gate-num">${g.gate}</span>
        <div style="flex: 1;">
          <div style="font-weight: 700; font-size: 12px;">${g.nameFa} <span style="color: var(--text-muted); font-weight: 400;">(${g.nameEn} • ${g.code})</span></div>
          <div style="font-size: 11px; color: var(--text-secondary);">✅ ${g.criteria}</div>
          <div style="margin-top: 4px;"><span class="xos-mini-chip" style="color: ${ac}; border: 1px solid ${ac}55; border-radius: 999px; padding: 2px 8px; font-size: 10px; font-weight: 700;">⚙️ سطح اتوماسیون: ${g.automationLevel}</span></div>
        </div>
        <div style="text-align: left; font-size: 10px; color: var(--text-muted);">
          ${g.ownerAgent ? `<div>🤖 ${g.ownerAgent}</div>` : ''}
          ${g.legacyGateRef ? `<div>↔ ${g.legacyGateRef}</div>` : ''}
        </div>
      </div>
    `;
    }).join('');

    el.innerHTML = `
      <div class="xos-formula-banner">🧮 ${qaFw.scorecard.formula}</div>
      <div class="xos-two-col" style="margin-top: 12px;">
        <div>
          <h5 style="color: var(--accent-cyan); margin-bottom: 8px;">محاسبه‌گر زنده امتیاز QA</h5>
          <div class="xos-qa-calc">
            ${layersHtml}
            <button class="btn btn-sm btn-primary" id="xos-qa-compute">محاسبه امتیاز نهایی</button>
            <div id="xos-qa-result" class="xos-qa-result">آماده محاسبه…</div>
          </div>
        </div>
        <div>
          <h5 style="color: var(--accent-cyan); margin-bottom: 8px;">سطوح کیفیت (Quality Bands)</h5>
          ${bandsHtml}
        </div>
      </div>
      <h5 style="color: var(--accent-cyan); margin: 14px 0 8px;">۱۰ دروازه کنترل پروژه (Stage Gates)</h5>
      <div>${gatesHtml}</div>
    `;

    el.querySelector('#xos-qa-compute').addEventListener('click', async () => {
      const scores = {};
      el.querySelectorAll('.xos-qa-input input').forEach(inp => { scores[inp.dataset.layerKey] = Number(inp.value); });
      const resultEl = el.querySelector('#xos-qa-result');
      resultEl.textContent = 'در حال محاسبه…';
      try {
        const r = await API.computeQaScore(scores);
        resultEl.innerHTML = `امتیاز نهایی: <b style="color: var(--accent-emerald); font-size: 20px;">${r.score}</b> / ۱۰۰ — ${r.band.nameFa}<br/><span style="font-size: 11px; color: var(--text-secondary);">${r.band.action} | عبور از آستانه ۸۰: ${r.passed ? '✅' : '❌'}</span>`;
      } catch (err) {
        resultEl.textContent = `[خطا]: ${err.message}`;
      }
    });
  }
  // ── Layer 5: metadata schema + universal ID generator ──
  async renderArchMetadata(el) {
    const { meta, ids } = this.xosData;
    const catsHtml = meta.categories.map(c => `
      <div class="xos-meta-card">
        <div style="font-weight: 800; font-size: 12px; color: var(--accent-cyan);">${c.nameFa} <span style="color: var(--text-muted); font-weight: 400;">(${c.nameEn})</span></div>
        <div style="display: flex; flex-wrap: wrap; gap: 4px; margin-top: 8px;">
          ${c.fields.map(f => `<span class="xos-mini-chip">${f}</span>`).join('')}
        </div>
      </div>
    `).join('');

    el.innerHTML = `
      <div class="xos-formula-banner">🗂 ${meta.nameFa} — ${meta.purpose}</div>
      <div style="font-size: 11px; color: var(--text-muted); margin: 10px 0;">
        زیرساخت Vector DB: ${meta.vectorDb.engine} • Collection: ${meta.vectorDb.collection} • Embedding: ${meta.vectorDb.embeddingModel}
      </div>
      <div class="xos-meta-grid">${catsHtml}</div>
      <div class="xos-formula-banner" style="margin-top: 16px;">🆔 ${ids.nameFa}: ${ids.formula}</div>
      <div class="xos-two-col" style="margin-top: 10px;">
        <div>
          <h5 style="color: var(--accent-cyan); margin-bottom: 8px;">مولد شناسه یکتا</h5>
          <div class="xos-qa-calc">
            <div class="xos-qa-input">
              <label>نوع (Type)</label>
              <select id="xos-id-type">${ids.types.map(t => `<option value="${t.code}">${t.code} — ${t.nameFa}</option>`).join('')}</select>
            </div>
            <div class="xos-qa-input">
              <label>دامنه (Domain)</label>
              <select id="xos-id-domain">${ids.domains.map(d => `<option value="${d.code}">${d.code} — ${d.nameFa}</option>`).join('')}</select>
            </div>
            <div class="xos-qa-input">
              <label>شماره توالی (Seq)</label>
              <input type="number" id="xos-id-seq" min="0" value="1" />
            </div>
            <label style="font-size: 11px; display: flex; gap: 6px; align-items: center; color: var(--text-secondary);"><input type="checkbox" id="xos-id-year" checked /> درج سال [Year]</label>
            <button class="btn btn-sm btn-primary" id="xos-id-generate">تولید شناسه</button>
            <div id="xos-id-result" class="xos-qa-result">—</div>
          </div>
        </div>
        <div>
          <h5 style="color: var(--accent-cyan); margin-bottom: 8px;">نمونه‌های مرجع سند معماری</h5>
          <div style="display: flex; flex-direction: column; gap: 4px;">
            ${ids.examples.map(x => `<div class="xos-code-chip" style="display: block;">${x}</div>`).join('')}
          </div>
          <div style="font-size: 10px; color: var(--text-muted); margin-top: 8px; line-height: 1.8;">${ids.legacyNote}</div>
        </div>
      </div>
    `;

    el.querySelector('#xos-id-generate').addEventListener('click', async () => {
      const resultEl = el.querySelector('#xos-id-result');
      try {
        const r = await API.generateXosId({
          type: el.querySelector('#xos-id-type').value,
          domain: el.querySelector('#xos-id-domain').value,
          seq: Number(el.querySelector('#xos-id-seq').value),
          includeYear: el.querySelector('#xos-id-year').checked
        });
        resultEl.innerHTML = `<b style="color: var(--accent-emerald); font-family: var(--font-mono); font-size: 14px;">${r.id}</b>`;
      } catch (err) {
        resultEl.textContent = `[خطا]: ${err.message}`;
      }
    });
  }

  // ── Phase 3: Workflow Matrix (6×11) + Automation Map ──
  renderArchMatrix(el) {
    const { workflowMatrix, automationMap } = this.xosData;
    if (!workflowMatrix || !automationMap) {
      el.innerHTML = `<p style="color: var(--accent-orange); font-size: 13px;">ماتریس گردش‌کار/نقشه اتوماسیون در دسترس نیست (snapshot سرور یافت نشد).</p>`;
      return;
    }
    const chip = (html) => `<span class="xos-mini-chip" style="border: 1px solid var(--border-glass); border-radius: 999px; padding: 3px 10px; font-size: 11px;">${html}</span>`;
    const legendHtml = workflowMatrix.legend.map(l => chip(`<b style="color: #2DD4BF;">${l.symbol}</b> ${l.nameFa} <span style="color: var(--text-muted);">(${l.nameEn})</span>`)).join(' ');
    const cellColor = c => c === '★' ? '#F59E0B' : c === '●' ? '#10B981' : c === '◐' ? '#00E5FF' : 'var(--text-muted)';
    const headCells = workflowMatrix.services.map(s => `<th style="text-align: center; font-size: 10px; padding: 6px 4px; border-bottom: 1px solid var(--border-subtle);">${s.nameFa}</th>`).join('');
    const matrixRows = workflowMatrix.stages.map(st => `
      <tr>
        <td style="font-size: 11px; padding: 6px; border-bottom: 1px solid var(--border-subtle);">${st.order}. ${st.nameFa} <span style="color: var(--text-muted); font-size: 10px;">(${st.nameEn})</span></td>
        ${st.cells.map(c => `<td style="text-align: center; font-weight: 800; padding: 6px; border-bottom: 1px solid var(--border-subtle); color: ${cellColor(c)};">${c}</td>`).join('')}
      </tr>`).join('');
    const levelHtml = automationMap.levels.map(l => chip(`${l.nameFa} <span style="color: var(--text-muted);">(${l.nameEn})</span>`)).join(' ');
    const opHead = automationMap.columns.map(c => `<th style="text-align: center; font-size: 10px; padding: 6px 4px; border-bottom: 1px solid var(--border-subtle);">${c}</th>`).join('');
    const opRows = automationMap.operations.map(o => `
      <tr>
        <td style="font-size: 11px; padding: 6px; border-bottom: 1px solid var(--border-subtle);">${o.nameFa}</td>
        ${automationMap.columns.map(col => {
          const v = String(o[col] == null ? '' : o[col]);
          const color = v === '—' || v === '' ? 'var(--text-muted)' : v === '✓' ? '#10B981' : v.indexOf('◐') >= 0 ? '#00E5FF' : '#F59E0B';
          return `<td style="text-align: center; font-size: 10.5px; font-weight: 700; padding: 6px 4px; border-bottom: 1px solid var(--border-subtle); color: ${color};">${v || '—'}</td>`;
        }).join('')}
      </tr>`).join('');
    const maturityHtml = automationMap.maturityLevels.map(m => `
      <div style="padding: 10px 12px; background: rgba(255,255,255,0.03); border-radius: 6px; border: 1px solid var(--border-glass);">
        <div style="font-weight: 800; font-size: 12px; color: #F59E0B;">سطح ${m.level} — ${m.nameFa}</div>
        <div style="font-size: 11px; color: var(--text-secondary); margin-top: 6px; line-height: 1.8;">${m.items.join(' • ')}</div>
      </div>`).join('');
    el.innerHTML = `
      <div class="xos-formula-banner">📐 ${workflowMatrix.nameFa} <span style="font-size: 11px; color: var(--text-muted);">(${workflowMatrix.docId})</span></div>
      <div style="display: flex; flex-wrap: wrap; gap: 6px; margin: 10px 0;">${legendHtml}</div>
      <div style="overflow-x: auto;"><table style="width: 100%; border-collapse: collapse; font-size: 11px;">
        <thead><tr><th style="text-align: right; font-size: 11px; padding: 6px; border-bottom: 1px solid var(--border-subtle);">مرحله (${workflowMatrix.stageCount}×${workflowMatrix.serviceCount}=${workflowMatrix.cellCount})</th>${headCells}</tr></thead>
        <tbody>${matrixRows}</tbody>
      </table></div>
      <div style="font-size: 11px; color: var(--text-muted); margin-top: 8px; line-height: 1.9;">📌 ${workflowMatrix.preNote}<br/>💡 ${workflowMatrix.usage}</div>
      <h5 style="color: var(--accent-cyan); margin: 18px 0 6px;">🗺️ ${automationMap.nameFa} <span style="font-size: 11px; color: var(--text-muted); font-weight: 400;">(${automationMap.docId})</span></h5>
      <div style="font-size: 11px; color: var(--text-secondary); margin-bottom: 8px;">${automationMap.purpose}</div>
      <div style="display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px;">${levelHtml}</div>
      <div style="overflow-x: auto;"><table style="width: 100%; border-collapse: collapse; font-size: 11px;">
        <thead><tr><th style="text-align: right; font-size: 11px; padding: 6px; border-bottom: 1px solid var(--border-subtle);">عملیات (${automationMap.operations.length})</th>${opHead}</tr></thead>
        <tbody>${opRows}</tbody>
      </table></div>
      <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 8px; margin-top: 12px;">${maturityHtml}</div>
      <div style="font-size: 10.5px; color: var(--text-muted); margin-top: 10px; line-height: 1.9;">🛤 مسیر تکامل: ${automationMap.evolutionPath.join(' ← ')}<br/>🔗 ${automationMap.gateLinkage}</div>
    `;
  }

  // ── Phase 1–2: DB init + media DDL + triggers + universal ID generator ──
  renderArchDb(el) {
    const { dbInit, mediaDdl, dbTriggers, idGen } = this.xosData;
    const miss = [];
    if (!dbInit) miss.push('db-init');
    if (!mediaDdl) miss.push('media-assets-ddl');
    if (!dbTriggers) miss.push('db-triggers');
    if (!idGen) miss.push('id-generator');
    const sqlBox = sql => `<pre style="direction: ltr; text-align: left; font-family: var(--font-mono); font-size: 10.5px; line-height: 1.7; background: rgba(0,0,0,0.35); border: 1px solid var(--border-glass); border-radius: 6px; padding: 12px; overflow: auto; max-height: 340px; white-space: pre-wrap;">${sql}</pre>`;
    const sum = t => `<summary style="cursor: pointer; color: var(--accent-cyan); font-size: 12px; font-weight: 700;">${t}</summary>`;
    const noteList = n => (n || []).map(x => `• ${x}`).join('<br/>');
    const triggerRows = dbTriggers ? dbTriggers.items.map(t => `
      <div class="xos-gate-row">
        <span class="xos-gate-num">T</span>
        <div style="flex: 1;">
          <div style="font-weight: 700; font-size: 12px; direction: ltr; text-align: left;">${t.name}</div>
          <div style="font-size: 11px; color: var(--text-secondary);">${t.purpose}</div>
          <div style="font-size: 10px; color: var(--text-muted); direction: ltr; text-align: left; margin-top: 4px;">table: ${t.table} • event: ${t.event}</div>
        </div>
      </div>`).join('') : '';
    el.innerHTML = `
      ${miss.length ? `<p style="color: var(--accent-orange); font-size: 12px; margin-bottom: 10px;">⚠ بخش‌هایی از زیرساخت موجود نیست: ${miss.join(', ')}</p>` : ''}
      ${dbInit ? `
      <div class="xos-formula-banner">🗄️ ${dbInit.nameFa} <span style="font-size: 11px; color: var(--text-muted);">(${dbInit.docId})</span></div>
      <div style="font-size: 11px; color: var(--text-secondary); margin: 8px 0;">موتور: <b>${dbInit.engine}</b> • افزونه‌ها: <b>${dbInit.extensions.join('، ')}</b></div>
      <details open style="margin-bottom: 8px;">${sum('📜 SQL مقداردهی اولیه')}<div style="margin-top: 8px;">${sqlBox(dbInit.sql)}</div></details>
      <div style="font-size: 11px; color: var(--text-muted); line-height: 1.9;">${noteList(dbInit.notes)}</div>` : ''}
      ${mediaDdl ? `
      <h5 style="color: var(--accent-cyan); margin: 16px 0 6px;">🗄️ ${mediaDdl.nameFa} <span style="font-size: 11px; color: var(--text-muted); font-weight: 400;">(${mediaDdl.docId})</span></h5>
      <div style="font-size: 11px; color: var(--text-secondary); margin-bottom: 8px;">Embedding: <b style="direction: ltr; display: inline-block;">${mediaDdl.embedding.model}</b> (${mediaDdl.embedding.dimensions}-D) • ایندکس: <b style="direction: ltr; display: inline-block;">${mediaDdl.embedding.index}</b></div>
      <details style="margin-bottom: 8px;">${sum('📜 DDL جدول media_assets')}<div style="margin-top: 8px;">${sqlBox(mediaDdl.sql)}</div></details>
      <div style="font-size: 11px; color: var(--text-muted); line-height: 1.9;">${noteList(mediaDdl.notes)}</div>` : ''}
      ${dbTriggers ? `
      <h5 style="color: var(--accent-cyan); margin: 16px 0 6px;">⚡ ${dbTriggers.nameFa} <span style="font-size: 11px; color: var(--text-muted); font-weight: 400;">(${dbTriggers.docId})</span></h5>
      <div>${triggerRows}</div>
      <details style="margin: 8px 0;">${sum('📜 SQL تریگرها')}<div style="margin-top: 8px;">${sqlBox(dbTriggers.sql)}</div></details>` : ''}
      ${idGen ? this.archIdGenHtml(idGen) : ''}
    `;
    this.bindArchIdValidator(el);
  }
  archIdGenHtml(idGen) {
    const chips = arr => arr.map(t => `<span class="xos-mini-chip" style="border: 1px solid var(--border-glass); border-radius: 999px; padding: 3px 8px; font-size: 10.5px;">${t}</span>`).join(' ');
    const pads = Object.entries(idGen.padRules).map(([k, v]) => `<span style="direction: ltr; display: inline-block; background: rgba(0,0,0,0.3); padding: 3px 8px; border-radius: 4px; font-family: var(--font-mono); font-size: 10.5px;">${k}: ${v}</span>`).join(' ');
    const examples = idGen.examples.map(x => `<code style="direction: ltr; display: inline-block; background: rgba(45,212,191,0.1); padding: 3px 8px; border-radius: 4px; font-size: 11px;">${x}</code>`).join(' ');
    return `
      <h5 style="color: var(--accent-cyan); margin: 16px 0 6px;">🆔 ${idGen.nameFa} <span style="font-size: 11px; color: var(--text-muted); font-weight: 400;">(${idGen.docId})</span></h5>
      <div class="xos-formula-banner" style="direction: ltr; text-align: left;">${idGen.formula} <span style="font-size: 10px; color: var(--text-muted);">— legacy: ${idGen.legacyFormula}</span></div>
      <div style="display: flex; flex-wrap: wrap; gap: 6px; margin: 8px 0;">${chips(idGen.types)}</div>
      <div style="font-size: 11px; color: var(--text-secondary); margin-bottom: 6px;">Pad rules: ${pads}</div>
      <div style="font-size: 11px; color: var(--text-secondary); margin-bottom: 6px;">مثال‌ها: ${examples}</div>
      <div style="color: var(--text-muted); background: rgba(0,0,0,0.3); padding: 8px 10px; border-radius: 6px; font-family: var(--font-mono); font-size: 10.5px; direction: ltr; text-align: left; overflow-x: auto;">${idGen.validationRegex}</div>
      <details style="margin: 8px 0;">${`<summary style="cursor: pointer; color: var(--accent-cyan); font-size: 12px; font-weight: 700;">📜 تابع SQL مولد</summary>`}<div style="margin-top: 8px;">${`<pre style="direction: ltr; text-align: left; font-family: var(--font-mono); font-size: 10.5px; line-height: 1.7; background: rgba(0,0,0,0.35); border: 1px solid var(--border-glass); border-radius: 6px; padding: 12px; overflow: auto; max-height: 300px; white-space: pre-wrap;">${idGen.sqlFunction}</pre>`}</div></details>
      <div style="margin-top: 8px; display: flex; gap: 8px; align-items: center; flex-wrap: wrap;">
        <input id="xos-id-validate-input" type="text" placeholder="SX-AST-IMG-00041" style="background: rgba(0,0,0,0.3); border: 1px solid var(--border-glass); border-radius: 6px; padding: 8px 10px; color: var(--text-primary); font-family: var(--font-mono); font-size: 12px; direction: ltr; min-width: 200px;" />
        <button class="btn btn-sm btn-cyan" id="xos-id-validate-btn">✔ اعتبارسنجی شناسه</button>
        <div id="xos-id-validate-result" class="xos-qa-result" style="flex: 1; min-width: 200px;">آماده بررسی…</div>
      </div>`;
  }
  bindArchIdValidator(el) {
    const btn = el.querySelector('#xos-id-validate-btn');
    if (!btn) return;
    btn.addEventListener('click', async () => {
      const out = el.querySelector('#xos-id-validate-result');
      const val = (el.querySelector('#xos-id-validate-input').value || '').trim();
      if (!val) { out.textContent = 'شناسه‌ای وارد کنید.'; return; }
      out.textContent = 'در حال بررسی…';
      try {
        const r = await API.validateXosId(val);
        out.innerHTML = r.valid
          ? `<b style="color: var(--accent-emerald);">✅ معتبر</b> — نوع: ${r.parts.type} • دامنه: ${r.parts.domain} • سال: ${r.parts.year || '—'} • ترتیب: ${r.parts.seq}`
          : `<b style="color: var(--accent-orange);">❌ نامعتبر:</b> ${r.reason || 'قالب نادرست'}`;
      } catch (err) { out.textContent = `[خطا]: ${err.message}`; }
    });
  }

  // ── Phase 4: RAG pipeline + FastAPI orchestrator ──
  renderArchRag(el) {
    const { rag, fastapi } = this.xosData;
    if (!rag && !fastapi) {
      el.innerHTML = `<p style="color: var(--accent-orange); font-size: 13px;">داده‌های RAG/FastAPI در دسترس نیست (snapshot سرور یافت نشد).</p>`;
      return;
    }
    const stepHtml = rag ? rag.steps.map(s => `
      <div class="xos-gate-row">
        <span class="xos-gate-num">${s.order}</span>
        <div style="flex: 1;">
          <div style="font-weight: 700; font-size: 12px;">${s.nameFa} <span style="color: var(--text-muted); font-weight: 400;">(${s.nameEn})</span></div>
          <div style="font-size: 10.5px; color: var(--text-muted); direction: ltr; text-align: left; margin-top: 2px;">${s.key}</div>
        </div>
      </div>`).join('') : '';
    const ifaceRows = fastapi ? fastapi.interfaces.map(i => `
      <tr>
        <td style="font-size: 10.5px; padding: 6px; border-bottom: 1px solid var(--border-subtle);"><b style="color: ${i.method === 'GET' ? '#10B981' : '#F59E0B'};">${i.method}</b></td>
        <td style="font-family: var(--font-mono); font-size: 10.5px; direction: ltr; text-align: left; padding: 6px; border-bottom: 1px solid var(--border-subtle);">${i.path}</td>
        <td style="font-size: 11px; padding: 6px; border-bottom: 1px solid var(--border-subtle);">${i.nameFa}</td>
        <td style="font-size: 10px; color: var(--text-muted); padding: 6px; border-bottom: 1px solid var(--border-subtle); direction: ltr; text-align: left;">${i.auth}</td>
      </tr>`).join('') : '';
    const bindHtml = fastapi ? Object.entries(fastapi.bindings).map(([k, v]) => `
      <div style="padding: 8px 12px; background: rgba(255,255,255,0.03); border-radius: 6px; border: 1px solid var(--border-glass); font-size: 11px;">
        <b style="color: var(--accent-cyan); direction: ltr; display: inline-block;">${k}</b> — <span style="color: var(--text-secondary);">${v}</span>
      </div>`).join('') : '';
    const agentChips = rag ? rag.feedsAgents.map(a => `<span class="xos-mini-chip" style="border: 1px solid var(--border-glass); border-radius: 999px; padding: 3px 10px; font-size: 11px;">${a}</span>`).join(' ') : '';
    const maturity = fastapi ? Object.values(fastapi.maturityTags).map(v => `<span class="xos-mini-chip" style="border: 1px solid var(--border-glass); border-radius: 999px; padding: 3px 10px; font-size: 10.5px;">${v}</span>`).join(' ') : '';
    el.innerHTML = `
      ${rag ? `
      <div class="xos-formula-banner">🧠 ${rag.nameFa} <span style="font-size: 11px; color: var(--text-muted);">(${rag.docId})</span></div>
      <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 8px; margin: 10px 0;">
        <div style="padding: 10px 12px; background: rgba(255,255,255,0.03); border-radius: 6px; border: 1px solid var(--border-glass); font-size: 11px;">
          <b style="color: var(--accent-cyan);">ذخیره‌سازی برداری</b><br/>تولید: <span style="direction: ltr; display: inline-block;">${rag.vectorStore.production}</span><br/>مخزن: <span style="direction: ltr; display: inline-block;">${rag.vectorStore.repository}</span>
        </div>
        <div style="padding: 10px 12px; background: rgba(255,255,255,0.03); border-radius: 6px; border: 1px solid var(--border-glass); font-size: 11px;">
          <b style="color: var(--accent-cyan);">مدل Embedding</b><br/><span style="direction: ltr; display: inline-block;">${rag.vectorStore.embeddingModel}</span> — ${rag.vectorStore.dimensions} ابعاد
        </div>
        <div style="padding: 10px 12px; background: rgba(255,255,255,0.03); border-radius: 6px; border: 1px solid var(--border-glass); font-size: 11px;">
          <b style="color: var(--accent-cyan);">Chunking</b><br/>${rag.chunkingPolicy}
        </div>
      </div>
      <div class="xos-formula-banner">🛡️ ${rag.guardrail}</div>
      <h5 style="color: var(--accent-cyan); margin: 14px 0 8px;">🔗 مراحل خط لوله بازیابی (${rag.steps.length} گام)</h5>
      <div>${stepHtml}</div>
      <div style="margin-top: 10px; display: flex; flex-wrap: wrap; gap: 6px; align-items: center;"><span style="font-size: 11px; color: var(--text-secondary);">تغذیه عامل‌ها:</span>${agentChips}</div>` : ''}
      ${fastapi ? `
      <h5 style="color: var(--accent-cyan); margin: 18px 0 6px;">⚙️ ${fastapi.nameFa} <span style="font-size: 11px; color: var(--text-muted); font-weight: 400;">(${fastapi.docId})</span></h5>
      <div style="font-size: 11px; color: var(--text-secondary); line-height: 1.9; margin-bottom: 8px;">${fastapi.role}</div>
      <div style="margin-bottom: 10px;"><span class="xos-mini-chip" style="border: 1px solid var(--border-glass); border-radius: 999px; padding: 3px 10px; font-size: 11px;">${fastapi.framework.name} • ${fastapi.framework.language} • ${fastapi.framework.server} • ${fastapi.framework.containers}</span></div>
      <div style="overflow-x: auto;"><table style="width: 100%; border-collapse: collapse; font-size: 11px;">
        <thead><tr><th style="text-align: right; padding: 6px; font-size: 11px; border-bottom: 1px solid var(--border-subtle);">متد</th><th style="padding: 6px; font-size: 11px; border-bottom: 1px solid var(--border-subtle);">مسیر</th><th style="text-align: right; padding: 6px; font-size: 11px; border-bottom: 1px solid var(--border-subtle);">شرح</th><th style="padding: 6px; font-size: 11px; border-bottom: 1px solid var(--border-subtle);">Auth</th></tr></thead>
        <tbody>${ifaceRows}</tbody>
      </table></div>
      <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 8px; margin-top: 10px;">${bindHtml}</div>
      <div class="xos-formula-banner" style="margin-top: 12px; font-size: 12px;">🔁 ${fastapi.orchestrationPattern}</div>
      <div style="display: flex; flex-wrap: wrap; gap: 6px; margin-top: 10px;">${maturity}</div>` : ''}
    `;
  }

}






document.addEventListener('DOMContentLoaded', () => {
  window.xOS = new XStudioOS();
});
