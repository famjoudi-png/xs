// Headless CMS Portal Logic & Passkey Gate
document.addEventListener('DOMContentLoaded', async () => {
  const authOverlay = document.getElementById('cms-auth-overlay');
  const passkeyForm = document.getElementById('cms-passkey-form');
  const passkeyInput = document.getElementById('cms-passkey-input');
  const exportBtn = document.getElementById('btn-download-cursor-export');

  // Check existing token
  const token = localStorage.getItem('xstudio_cms_token');
  if (token) {
    authOverlay.style.display = 'none';
    await initCmsDashboard();
  }

  if (passkeyForm) {
    passkeyForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const key = passkeyInput.value.trim();
      try {
        const res = await API.verifyPasskey(key);
        localStorage.setItem('xstudio_cms_token', res.token);
        authOverlay.style.display = 'none';
        API.showToast(res.message, 'success');
        await initCmsDashboard();
      } catch (err) {
        API.showToast("رمز عبور نامعتبر است. (پیش‌فرض: xstudio2026)", 'error');
      }
    });
  }

  if (exportBtn) {
    exportBtn.addEventListener('click', () => {
      window.location.href = '/api/export/cursor';
      API.showToast('بسته JSON داده‌های Cursor IDE با موفقیت دانلود شد.', 'success');
    });
  }
});

async function initCmsDashboard() {
  const schemas = await API.getCmsSchemas();
  const records = await API.getCmsRecords();

  renderCmsSidebar(schemas);
  renderCmsRecordsTable(records);
  bindCmsActions();
  initCmsTabs();
  bindAiDraft();
  await initMediaLibrary();
  await initHomepagePane();
  await initSettingsPane();
}

// ── Workspace Tabs (Content / Media / Homepage / Settings) ──
function initCmsTabs() {
  const tabs = document.querySelectorAll('.cms-tab-btn');
  const panes = document.querySelectorAll('.cms-pane');
  const sidebar = document.getElementById('cms-sidebar');

  tabs.forEach(tab => {
    tab.addEventListener('click', () => {
      tabs.forEach(t => t.classList.remove('active'));
      panes.forEach(p => p.style.display = 'none');
      tab.classList.add('active');
      const target = document.getElementById(tab.dataset.target);
      if (target) target.style.display = 'block';
      if (sidebar) sidebar.style.display = tab.dataset.target === 'cms-pane-content' ? 'block' : 'none';
    });
  });
}

function renderCmsSidebar(schemas) {
  const navContainer = document.getElementById('cms-schemas-nav');
  if (!navContainer || !schemas) return;

  navContainer.innerHTML = `
    <div class="cms-nav-item active" data-schema-slug="">
      <span>📄 همه محتواها</span>
      <span class="hub-code">All</span>
    </div>
    ${schemas.map(s => `
      <div class="cms-nav-item" data-schema-slug="${s.slug}">
        <span>📁 ${s.title}</span>
        <span class="hub-code">${s.slug}</span>
      </div>
    `).join('')}
  `;

  navContainer.querySelectorAll('.cms-nav-item').forEach(item => {
    item.addEventListener('click', async () => {
      navContainer.querySelectorAll('.cms-nav-item').forEach(i => i.classList.remove('active'));
      item.classList.add('active');
      const slug = item.dataset.schemaSlug;
      const records = await API.getCmsRecords(slug);
      renderCmsRecordsTable(records);
    });
  });
}

function renderCmsRecordsTable(records) {
  const tbody = document.getElementById('cms-records-tbody');
  if (!tbody || !records) return;

  if (records.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5" style="text-align:center; color: var(--text-muted); padding: 30px;">هیچ رکوردی یافت نشد.</td></tr>`;
    return;
  }

  tbody.innerHTML = records.map(r => `
    <tr>
      <td><strong style="color: var(--text-primary);">${r.title || r.projectName || 'بدون عنوان'}</strong></td>
      <td><span class="hub-code">${r.schemaSlug}</span></td>
      <td><span class="status-badge ${(r.status || 'draft') === 'published' ? 'published' : 'draft'}">${(r.status || 'draft') === 'published' ? 'منتشر شده' : 'پیش‌نویس'}</span></td>
      <td>${r.author || r.client || 'تیم استودیو'}</td>
      <td style="display:flex; gap:6px;">
        <button class="btn btn-sm btn-secondary btn-toggle-record" data-id="${r.id}" data-next="${(r.status || 'draft') === 'published' ? 'draft' : 'published'}">
          ${(r.status || 'draft') === 'published' ? '↩ لغو انتشار' : '🚀 انتشار'}
        </button>
        <button class="btn btn-sm btn-secondary btn-del-record" data-id="${r.id}">حذف</button>
      </td>
    </tr>
  `).join('');

  tbody.querySelectorAll('.btn-toggle-record').forEach(btn => {
    btn.addEventListener('click', async (e) => {
      const id = e.currentTarget.dataset.id;
      const next = e.currentTarget.dataset.next;
      await API.updateCmsRecord(id, { status: next });
      API.showToast(next === 'published' ? 'محتوا منتشر شد و در سایت نمایش داده می‌شود.' : 'محتوا به پیش‌نویس بازگشت.', 'success');
      const updated = await API.getCmsRecords();
      renderCmsRecordsTable(updated);
    });
  });

  tbody.querySelectorAll('.btn-del-record').forEach(btn => {
    btn.addEventListener('click', async (e) => {
      if (confirm('آیا از حذف این رکورد اطمینان دارید؟')) {
        const id = e.currentTarget.dataset.id;
        await API.deleteCmsRecord(id);
        API.showToast('رکورد با موفقیت حذف شد.', 'success');
        const updated = await API.getCmsRecords();
        renderCmsRecordsTable(updated);
      }
    });
  });
}

function bindCmsActions() {
  const newRecordBtn = document.getElementById('btn-new-cms-record');
  const modal = document.getElementById('cms-new-record-modal');
  const form = document.getElementById('cms-new-record-form');

  if (newRecordBtn && modal) {
    newRecordBtn.addEventListener('click', () => {
      modal.classList.add('open');
    });
  }

  if (form) {
    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const recordData = {
        title: form.title.value,
        schemaSlug: form.schemaSlug.value,
        summary: form.summary.value,
        content: form.content.value,
        author: form.author.value || "پیمان جودی",
        status: form.status.value
      };

      try {
        await API.createCmsRecord(recordData);
        API.showToast('رکورد جدید با موفقیت در CMS ذخیره شد.', 'success');
        modal.classList.remove('open');
        form.reset();
        const updated = await API.getCmsRecords();
        renderCmsRecordsTable(updated);
      } catch (err) {
        API.showToast('خطا در ثبت رکورد.', 'error');
      }
    });
  }

  // Close modals
  document.querySelectorAll('.modal-close-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.modal-backdrop').forEach(m => m.classList.remove('open'));
    });
  });
}

// ── Media Library ──
async function initMediaLibrary() {
  const input = document.getElementById('cms-media-file-input');
  if (input) {
    input.addEventListener('change', async (e) => {
      const file = e.target.files[0];
      if (!file) return;
      if (file.size > 10 * 1024 * 1024) {
        API.showToast('حجم فایل نباید بیش از ۱۰ مگابایت باشد.', 'error');
        return;
      }
      const reader = new FileReader();
      reader.onload = async () => {
        try {
          await API.uploadCmsMedia(file.name, reader.result);
          API.showToast('فایل با موفقیت در کتابخانه رسانه ذخیره شد.', 'success');
          await renderMediaGrid();
        } catch (err) {
          API.showToast('خطا در بارگذاری فایل.', 'error');
        }
      };
      reader.readAsDataURL(file);
    });
  }
  await renderMediaGrid();
}

async function renderMediaGrid() {
  const grid = document.getElementById('cms-media-grid');
  if (!grid) return;
  try {
    const media = await API.getCmsMedia();
    if (!media || media.length === 0) {
      grid.innerHTML = `<div style="color: var(--text-muted); font-size: 13px; padding: 20px;">هنوز فایلی بارگذاری نشده است.</div>`;
      return;
    }
    grid.innerHTML = media.map(m => `
      <div class="nexus-card" style="padding: 10px;">
        ${m.kind === 'image'
          ? `<img src="${m.url}" alt="${m.originalName}" style="width:100%; height:110px; object-fit:cover; border-radius:8px; margin-bottom:8px;" />`
          : `<div style="height:110px; display:flex; align-items:center; justify-content:center; font-size:34px; background: rgba(0,229,255,0.06); border-radius:8px; margin-bottom:8px;">${m.kind === 'video' ? '🎬' : '📄'}</div>`}
        <div style="font-size: 11px; color: var(--text-secondary); word-break: break-all;">${m.originalName}</div>
        <div style="font-size: 10px; color: var(--text-muted); margin: 4px 0 8px;">${Math.round(m.sizeBytes / 1024)} KB • <code style="font-size:10px;">${m.url}</code></div>
        <div style="display:flex; gap:6px;">
          <button class="btn btn-sm btn-secondary btn-copy-media" data-url="${m.url}">کپی آدرس</button>
          <button class="btn btn-sm btn-secondary btn-del-media" data-id="${m.id}">حذف</button>
        </div>
      </div>
    `).join('');

    grid.querySelectorAll('.btn-copy-media').forEach(btn => {
      btn.addEventListener('click', async () => {
        try { await navigator.clipboard.writeText(btn.dataset.url); API.showToast('آدرس فایل کپی شد.', 'success'); } catch (_) {}
      });
    });
    grid.querySelectorAll('.btn-del-media').forEach(btn => {
      btn.addEventListener('click', async (e) => {
        if (!confirm('این فایل حذف شود؟')) return;
        await API.deleteCmsMedia(e.currentTarget.dataset.id);
        API.showToast('فایل حذف شد.', 'success');
        await renderMediaGrid();
      });
    });
  } catch (err) { /* server unreachable */ }
}

// ── Homepage & Slider Manager ──
async function initHomepagePane() {
  const settings = await API.getCmsSiteSettings();
  if (!settings) return;
  window.__cmsSettings = settings;
  renderSliders(settings.sliders || []);
  renderModules(settings.siteModules || {});

  const addSlideBtn = document.getElementById('btn-add-slide');
  if (addSlideBtn) {
    addSlideBtn.addEventListener('click', () => {
      const sliders = window.__cmsSettings.sliders || [];
      sliders.push({
        id: `slide-${Date.now()}`,
        title: 'عنوان اسلاید جدید',
        subtitle: 'زیرنویس اسلاید',
        image: '',
        order: sliders.length + 1,
        active: true
      });
      renderSliders(sliders);
    });
  }

  const saveBtn = document.getElementById('btn-save-homepage');
  if (saveBtn) {
    saveBtn.addEventListener('click', async () => {
      try {
        await API.updateCmsSiteSettings({
          sliders: window.__cmsSettings.sliders,
          siteModules: window.__cmsSettings.siteModules
        });
        API.showToast('صفحه نخست و ماژول‌های سایت ذخیره شد.', 'success');
      } catch (err) {
        API.showToast('خطا در ذخیره صفحه نخست.', 'error');
      }
    });
  }
}

function renderSliders(sliders) {
  const container = document.getElementById('cms-sliders-list');
  if (!container) return;
  window.__cmsSettings.sliders = sliders;
  container.innerHTML = sliders.map((s, i) => `
    <div class="nexus-card" style="display:grid; grid-template-columns: 1fr 1fr 1fr auto; gap:10px; align-items:center; padding:12px;">
      <input type="text" class="form-input" value="${(s.title || '').replace(/"/g, '&quot;')}" data-slider-idx="${i}" data-field="title" placeholder="عنوان" />
      <input type="text" class="form-input" value="${(s.subtitle || '').replace(/"/g, '&quot;')}" data-slider-idx="${i}" data-field="subtitle" placeholder="زیرنویس" />
      <input type="text" class="form-input" value="${(s.image || '').replace(/"/g, '&quot;')}" data-slider-idx="${i}" data-field="image" placeholder="آدرس تصویر (/uploads/...)" />
      <div style="display:flex; gap:6px; align-items:center;">
        <label style="font-size:11px; display:flex; align-items:center; gap:4px; cursor:pointer;">
          <input type="checkbox" data-slider-idx="${i}" data-field="active" ${s.active ? 'checked' : ''} /> فعال
        </label>
        <button class="btn btn-sm btn-secondary btn-del-slide" data-idx="${i}">حذف</button>
      </div>
    </div>
  `).join('');

  container.querySelectorAll('[data-slider-idx]').forEach(el => {
    el.addEventListener('change', () => {
      const idx = Number(el.dataset.sliderIdx);
      const field = el.dataset.field;
      window.__cmsSettings.sliders[idx][field] = el.type === 'checkbox' ? el.checked : el.value;
    });
  });
  container.querySelectorAll('.btn-del-slide').forEach(btn => {
    btn.addEventListener('click', () => {
      const idx = Number(btn.dataset.idx);
      window.__cmsSettings.sliders.splice(idx, 1);
      renderSliders(window.__cmsSettings.sliders);
    });
  });
}

function renderModules(modules) {
  const grid = document.getElementById('cms-modules-grid');
  if (!grid) return;
  window.__cmsSettings.siteModules = modules;
  const labels = {
    blog: 'بلاگ', portfolio: 'نمونه‌کارها', store: 'فروشگاه', nexus: 'شبکه نکسوس',
    venture: 'ونچر', academy: 'آکادمی', knowledge: 'دانش‌نامه', network: 'شبکه'
  };
  grid.innerHTML = Object.keys(labels).map(key => `
    <label class="nexus-card" style="display:flex; align-items:center; justify-content:space-between; cursor:pointer; padding:12px;">
      <span style="font-size:13px; color:var(--text-primary);">${labels[key]}</span>
      <input type="checkbox" data-module="${key}" ${modules[key] !== false ? 'checked' : ''} />
    </label>
  `).join('');

  grid.querySelectorAll('[data-module]').forEach(el => {
    el.addEventListener('change', () => {
      window.__cmsSettings.siteModules[el.dataset.module] = el.checked;
    });
  });
}

// ── Site Settings (Copyright, Brand, Hero) ──
async function initSettingsPane() {
  const form = document.getElementById('cms-settings-form');
  if (!form) return;
  const settings = window.__cmsSettings || await API.getCmsSiteSettings();
  form.companyName.value = settings.companyName || '';
  form.brandPromise.value = settings.brandPromise || '';
  form.copyright.value = settings.copyright || '';
  form.heroImage.value = settings.heroImage || '';

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
      await API.updateCmsSiteSettings({
        companyName: form.companyName.value,
        brandPromise: form.brandPromise.value,
        copyright: form.copyright.value,
        heroImage: form.heroImage.value
      });
      API.showToast('تنظیمات سایت (کپی‌رایت و برند) ذخیره شد.', 'success');
    } catch (err) {
      API.showToast('خطا در ذخیره تنظیمات.', 'error');
    }
  });
}

// ── AI Draft Assistant (record modal) ──
function bindAiDraft() {
  const btn = document.getElementById('btn-ai-draft');
  const form = document.getElementById('cms-new-record-form');
  const status = document.getElementById('cms-ai-status');
  if (!btn || !form) return;

  btn.addEventListener('click', async () => {
    const topic = form.aiTopic.value.trim();
    if (!topic) {
      API.showToast('ابتدا موضوع محتوا را وارد کنید.', 'error');
      return;
    }
    status.textContent = '⏳ در حال تولید پیش‌نویس توسط موتور هوش مصنوعی...';
    btn.disabled = true;
    try {
      const res = await API.generateCmsDraft(
        topic,
        form.schemaSlug.value === 'case-studies' ? 'case-study' : 'article',
        form.aiTone.value,
        form.aiKeywords.value
      );
      const summaryMatch = res.draft.match(/##\s*خلاصه([\s\S]*?)(?=##|$)/);
      const bodyMatch = res.draft.match(/##\s*متن کامل([\s\S]*)$/);
      form.summary.value = (summaryMatch ? summaryMatch[1] : res.draft).trim().slice(0, 300);
      form.content.value = (bodyMatch ? bodyMatch[1].trim() : res.draft);
      if (!form.title.value) form.title.value = topic;
      status.textContent = '✓ پیش‌نویس تولید شد — پیش از انتشار، بازبینی کنید.';
      API.showToast('پیش‌نویس هوش مصنوعی آماده شد.', 'success');
    } catch (err) {
      status.textContent = '⚠ موتور AI در دسترس نیست.';
      API.showToast('خطا در تولید پیش‌نویس AI.', 'error');
    } finally {
      btn.disabled = false;
    }
  });
}
