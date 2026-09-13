document.addEventListener('DOMContentLoaded', async () => {
  // Initialize State
  Store.setLang(Store.state.lang);

  // Bind Language Toggle
  const langToggleBtn = document.getElementById('lang-toggle-btn');
  if (langToggleBtn) {
    langToggleBtn.addEventListener('click', () => {
      const nextLang = Store.state.lang === 'fa' ? 'en' : 'fa';
      Store.setLang(nextLang);
      langToggleBtn.textContent = nextLang === 'fa' ? 'EN / فا' : 'FA / فارسی';
      renderLandingPageContent();
    });
  }

  await loadLandingData();
  bindLeadIntakeForm();
  initScrollMotionAndSpotlights();
});

function initScrollMotionAndSpotlights() {
  // 3D Perspective Scroll Motion on Hero Showcase
  const showcaseFrame = document.getElementById('showcase-frame');
  if (showcaseFrame) {
    window.addEventListener('scroll', () => {
      const scrollY = window.scrollY;
      const progress = Math.min(scrollY / 400, 1);
      const rotateX = 12 * (1 - progress);
      const scale = 0.96 + (0.04 * progress);

      showcaseFrame.style.transform = `rotateX(${rotateX}deg) scale(${scale})`;
      if (progress > 0.3) {
        showcaseFrame.classList.add('in-view');
      } else {
        showcaseFrame.classList.remove('in-view');
      }
    }, { passive: true });
  }

  // Spotlight mouse tracker on glassmorphic cards
  document.querySelectorAll('.border-beam-card, .hub-card, .visual-suite-card').forEach(card => {
    card.addEventListener('mousemove', (e) => {
      const rect = card.getBoundingClientRect();
      const x = e.clientX - rect.left;
      const y = e.clientY - rect.top;
      card.style.setProperty('--mouse-x', `${x}px`);
      card.style.setProperty('--mouse-y', `${y}px`);
    });
  });

  // Intersection Observer for Section Reveal
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.style.opacity = '1';
        entry.target.style.transform = 'translateY(0)';
      }
    });
  }, { threshold: 0.1 });

  document.querySelectorAll('.section, .hub-card, .visual-suite-card').forEach(el => {
    el.style.transition = 'opacity 0.6s ease-out, transform 0.6s ease-out';
    observer.observe(el);
  });
}

async function loadLandingData() {
  try {
    const [stats, hubs, services, meta] = await Promise.all([
      API.getStats(),
      API.getHubs(),
      API.getServices(),
      API.getPhasesMeta()
    ]);

    Store.setState({ stats, hubs, services, phases: meta.phases });
    renderLandingPageContent();
  } catch (err) {
    console.warn("Using offline fallback data for landing page.");
  }
}

function renderLandingPageContent() {
  const lang = Store.state.lang;
  const t = I18N[lang] || I18N.fa;

  // Static Elements i18n
  setText('nav-link-hubs', t.navHubs);
  setText('nav-link-services', t.navServices);
  setText('nav-link-cycle', t.navCycle);
  setText('nav-link-intake', t.navIntake);
  setText('hero-pill-text', t.heroPill);
  setHTML('hero-title-text', t.heroTitle);
  setText('hero-subtitle-text', t.heroSubtitle);
  setText('hero-btn-os', t.heroBtnOs);
  setText('hero-btn-intake', t.heroBtnIntake);

  setText('label-stat-docs', t.statDocs);
  setText('label-stat-hubs', t.statHubs);
  setText('label-stat-agents', t.statAgents);
  setText('label-stat-projects', t.statProjects);

  setText('hud-platform-tag', t.hudPlatform);
  setText('hud-headline-text', t.hudHeadline);
  setText('hud-subline-text', t.hudSubline);
  setText('hud-live-core-text', t.hudLiveCore);
  setText('hud-hubs-sync-text', t.hudHubsSync);

  setText('tag-visual-suite', t.visualSuiteTag);
  setText('title-visual-suite', t.visualSuiteTitle);
  setText('desc-visual-suite', t.visualSuiteDesc);

  setText('tag-philosophy', t.philosophyTag);
  setText('title-philosophy', t.philosophyTitle);
  setText('desc-philosophy', t.philosophyDesc);

  setText('tag-hubs', t.hubsTag);
  setText('title-hubs', t.hubsTitle);
  setText('desc-hubs', t.hubsDesc);

  setText('tag-services', t.servicesTag);
  setText('title-services', t.servicesTitle);
  setText('desc-services', t.servicesDesc);

  setText('tag-cycle', t.cycleTag);
  setText('title-cycle', t.cycleTitle);
  setText('desc-cycle', t.cycleDesc);

  setText('tag-intake', t.intakeTag);
  setText('title-intake', t.intakeTitle);
  setText('desc-intake', t.intakeDesc);

  setText('footer-copyright-text', t.footerText);
  setText('footer-founder-text', t.footerFounder);

  // Dynamic Elements
  renderStats(Store.state.stats);
  renderHubs(Store.state.hubs);
  renderServiceFamilies(Store.state.services);
  render15PhaseCycle(Store.state.phases);
}

function setText(id, text) {
  const el = document.getElementById(id);
  if (el && text) el.textContent = text;
}

function setHTML(id, html) {
  const el = document.getElementById(id);
  if (el && html) el.innerHTML = html;
}

function renderStats(stats) {
  if (!stats) return;
  setText('stat-docs', stats.governanceDocs || 86);
  setText('stat-hubs', stats.hubs || 8);
  setText('stat-agents', stats.aiAgents || 30);
  setText('stat-projects', stats.activeProjects || 12);
}

function renderHubs(hubs) {
  const container = document.getElementById('hubs-grid-container');
  if (!container || !hubs) return;

  const isFa = Store.state.lang === 'fa';
  container.innerHTML = hubs.map(hub => `
    <div class="hub-card border-beam-card" style="--hub-color: ${hub.color || '#FF6B00'}">
      <div class="hub-top">
        <span class="hub-code">${hub.code}</span>
        <span class="hub-icon">✦</span>
      </div>
      <h3 class="hub-name">${isFa ? hub.nameFa : hub.nameEn}</h3>
      <p class="hub-desc">${hub.description}</p>
      <div class="hub-services-list">
        ${hub.services.slice(0, 3).map(s => `<span class="hub-service-tag">${s}</span>`).join('')}
      </div>
      <div class="hub-footer">
        <span>${isFa ? 'ایجنت راهبر:' : 'Lead Agent:'}</span>
        <span class="hub-agent-lead">${hub.leadAgent}</span>
      </div>
    </div>
  `).join('');
}

function renderServiceFamilies(services) {
  const tabsNav = document.getElementById('services-tabs-nav');
  const contentGrid = document.getElementById('services-packages-grid');
  if (!tabsNav || !contentGrid || !services) return;

  const isFa = Store.state.lang === 'fa';

  tabsNav.innerHTML = services.map((fam, idx) => `
    <button class="service-tab-btn ${idx === 0 ? 'active' : ''}" data-idx="${idx}">
      ${isFa ? fam.familyFa : fam.familyEn}
    </button>
  `).join('');

  function showFamily(idx) {
    const fam = services[idx];
    if (!fam) return;

    contentGrid.innerHTML = fam.packages.map(pkg => `
      <div class="service-package-card">
        <h4 class="package-name">${pkg.name}</h4>
        <div class="package-sla">⏱ SLA: ${pkg.sla}</div>
        <div class="package-deliverables">
          <strong>${isFa ? 'خروجی‌های قابل تحویل (Deliverables):' : 'Deliverables:'}</strong><br/>
          ${pkg.deliverables}
        </div>
      </div>
    `).join('');
  }

  showFamily(0);

  tabsNav.querySelectorAll('.service-tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      tabsNav.querySelectorAll('.service-tab-btn').forEach(b => b.classList.remove('active'));
      btn.classList.add('active');
      showFamily(Number(btn.dataset.idx));
    });
  });
}

function render15PhaseCycle(phases) {
  const container = document.getElementById('cycle-tracks-container');
  if (!container || !phases) return;

  const isFa = Store.state.lang === 'fa';
  const tracks = isFa ? [
    { key: "TRACK A — ENTRY", name: "مسیر A — ورود و ارزیابی (Intake)" },
    { key: "TRACK B — RESEARCH", name: "مسیر B — کشف و هوشمندی (Research)" },
    { key: "TRACK C — STRATEGY", name: "مسیر C — راهبرد و کانسپت (Strategy)" },
    { key: "TRACK D — PRODUCTION", name: "مسیر D — تولید تا تکامل (Production & Close)" }
  ] : [
    { key: "TRACK A — ENTRY", name: "Track A — Entry & Intake" },
    { key: "TRACK B — RESEARCH", name: "Track B — Discovery & Intelligence" },
    { key: "TRACK C — STRATEGY", name: "Track C — Strategy & Concept" },
    { key: "TRACK D — PRODUCTION", name: "Track D — Production & Evolution" }
  ];

  container.innerHTML = tracks.map(t => {
    const trackPhases = phases.filter(p => p.track.includes(t.key.split(' — ')[1] || t.key));
    return `
      <div class="track-col">
        <div class="track-header">
          <span class="track-name">${t.name}</span>
          <span class="phase-count-tag">${trackPhases.length} ${isFa ? 'فاز' : 'Phases'}</span>
        </div>
        ${trackPhases.map(p => `
          <div class="phase-card">
            <div class="phase-meta">
              <span class="phase-number">P${p.index}</span>
              ${p.gate ? `<span class="phase-gate-badge">${p.gate.split(' ')[0]}</span>` : ''}
            </div>
            <div class="phase-title">${isFa ? (p.nameFa || p.name) : p.name}</div>
          </div>
        `).join('')}
      </div>
    `;
  }).join('');
}

function bindLeadIntakeForm() {
  const form = document.getElementById('lead-intake-form');
  if (!form) return;

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const submitBtn = form.querySelector('button[type="submit"]');
    const originalText = submitBtn.innerHTML;

    submitBtn.innerHTML = '<span class="spinner"></span> در حال ثبت و اعتبارسنجی...';
    submitBtn.disabled = true;

    const checkedHubs = Array.from(form.querySelectorAll('input[name="hubs"]:checked')).map(cb => cb.value);

    const leadData = {
      clientName: form.clientName.value,
      contactPerson: form.contactPerson.value,
      email: form.email.value,
      phone: form.phone.value,
      projectTitle: form.projectTitle.value,
      selectedHubs: checkedHubs.length > 0 ? checkedHubs : ["X Architectury"],
      budgetTier: form.budgetTier.value,
      urgency: form.urgency.value,
      notes: form.notes.value
    };

    try {
      const result = await API.createLead(leadData);
      API.showToast(`شرح پروژه شما با کد پیگیری ${result.lead.code} ثبت شد!`, 'success');
      form.reset();

      const successModal = document.getElementById('lead-success-modal');
      if (successModal) {
        document.getElementById('lead-success-code').textContent = result.lead.code;
        successModal.classList.add('open');
      }
    } catch (err) {
      API.showToast('خطا در ثبت اطلاعات. لطفاً مجدداً تلاش فرمایید.', 'error');
    } finally {
      submitBtn.innerHTML = originalText;
      submitBtn.disabled = false;
    }
  });
}
