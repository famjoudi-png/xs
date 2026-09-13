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
      agents: { icon: "🤖", title: "Agent Orchestrator — مش ۳۰ ایجنت هوش مصنوعی" },
      automation: { icon: "⚙️", title: "Automation Engine — پایپ‌لاین‌های خودکارسازی" },
      experience: { icon: "🎯", title: "Experience Engine — تله‌متری رضایت و رادار NPS" },
      governance: { icon: "🛡️", title: "Governance Engine — ممیزی لاگ‌ها و استانداردهای حاکمیت" },
      evolution: { icon: "🔄", title: "Evolution Engine — حلقه یادگیری مستمر و بازخورد" }
    };
    return configs[key] || { icon: "📁", title: key };
  }

  async renderAppContent(appKey, bodyEl) {
    switch (appKey) {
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
          const fullDoc = await API.getDocumentById(docId);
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
    const agents = await API.getAgents();
    let selectedAgent = agents[0];

    container.innerHTML = `
      <div class="agents-terminal-layout">
        <div class="agents-list-pane">
          <div style="font-size: 12px; font-weight: 700; color: var(--accent-cyan); margin-bottom: 10px;">
            مش ۳۰ ایجنت تخصصی Studio X
          </div>
          <div id="agents-cards-list" style="max-height: 420px; overflow-y: auto;">
            ${agents.map((a, i) => `
              <div class="agent-item-card ${i === 0 ? 'active' : ''}" data-agent-id="${a.id}">
                <div style="font-weight: 700; font-size: 12px; color: var(--text-primary);">${a.name}</div>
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
}

document.addEventListener('DOMContentLoaded', () => {
  window.xOS = new XStudioOS();
});
