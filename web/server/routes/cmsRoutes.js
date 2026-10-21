const express = require('express');
const fs = require('fs');
const path = require('path');
const router = express.Router();
const db = require('../db');
const { generate } = require('../aiProvider');

// Verify Passkey Gate (supports both /auth/verify-passkey and /verify-passkey)
const handlePasskeyVerification = (req, res) => {
  const { passkey } = req.body;
  // Single source of truth: the (rotatable) defaultPasskey stored in the DB.
  // Hardcoded bypass values were removed as part of P2-1 secret cleanup.
  if (passkey && typeof passkey === 'string' && passkey === db.data.settings.defaultPasskey) {
    return res.json({
      success: true,
      token: "xst_sec_token_" + Buffer.from(Date.now().toString()).toString('base64'),
      role: "SuperAdmin",
      message: "احراز هویت امن با موفقیت انجام شد."
    });
  }
  res.status(401).json({ success: false, error: "رمز عبور یا Passkey نامعتبر است." });
};

router.post('/auth/verify-passkey', handlePasskeyVerification);
router.post('/verify-passkey', handlePasskeyVerification);

// Get All Schemas
router.get('/schemas', (req, res) => {
  res.json(db.data.cms_schemas);
});

// Create New Schema
router.post('/schemas', (req, res) => {
  const { title, slug, fields } = req.body;
  if (!title || !slug) return res.status(400).json({ error: "عنوان و اسلاگ الزامی است." });

  const newSchema = {
    id: `schema-${Date.now()}`,
    title,
    slug,
    fields: fields || []
  };

  db.data.cms_schemas.push(newSchema);
  db.logAudit("CMS_SCHEMA_CREATED", "Admin", `ساخت اسکیما جدید با اسلاگ ${slug}`);
  db.save();
  res.status(201).json(newSchema);
});

// Get Records by Schema Slug or All
// Filters: ?schema=<slug> & ?status=published|draft (used by the live website)
router.get('/records', (req, res) => {
  const { schema, status } = req.query;
  let out = db.data.cms_records;
  if (schema) out = out.filter(r => r.schemaSlug === schema);
  if (status) out = out.filter(r => (r.status || 'draft') === status);
  res.json(out);
});

// Create Record
router.post('/records', (req, res) => {
  const record = {
    id: `rec-${Date.now()}`,
    ...req.body,
    status: req.body.status || "draft",
    createdAt: new Date().toISOString()
  };

  db.data.cms_records.unshift(record);
  db.logAudit("CMS_RECORD_CREATED", "Admin", `ثبت رکورد در اسکیما ${record.schemaSlug}`);
  db.save();
  res.status(201).json(record);
});

// Update Record
router.put('/records/:id', (req, res) => {
  const index = db.data.cms_records.findIndex(r => r.id === req.params.id);
  if (index === -1) return res.status(404).json({ error: "رکورد یافت نشد." });

  db.data.cms_records[index] = {
    ...db.data.cms_records[index],
    ...req.body,
    updatedAt: new Date().toISOString()
  };

  db.logAudit("CMS_RECORD_UPDATED", "Admin", `ویرایش رکورد با شناسه ${req.params.id}`);
  db.save();
  res.json(db.data.cms_records[index]);
});

// Delete Record
router.delete('/records/:id', (req, res) => {
  const index = db.data.cms_records.findIndex(r => r.id === req.params.id);
  if (index === -1) return res.status(404).json({ error: "رکورد یافت نشد." });

  const deleted = db.data.cms_records.splice(index, 1)[0];
  db.logAudit("CMS_RECORD_DELETED", "Admin", `حذف رکورد با شناسه ${req.params.id}`);
  db.save();
  res.json({ success: true, deleted });
});

// ─────────────────────────────────────────────────────────────
// Media Library (Images, Slider Assets, Files)
// ─────────────────────────────────────────────────────────────
const uploadsDir = path.resolve(__dirname, '../../public/uploads');
const ALLOWED_EXT = ['.jpg', '.jpeg', '.png', '.webp', '.gif', '.svg', '.mp4', '.webm', '.pdf'];

router.get('/media', (req, res) => {
  res.json(db.data.cms_media);
});

// Upload media via base64 payload (JSON, no multer dependency needed)
router.post('/media', (req, res) => {
  const { filename, dataBase64 } = req.body;
  if (!filename || !dataBase64) {
    return res.status(400).json({ error: "نام فایل و داده‌ی base64 الزامی است." });
  }

  const safeName = filename.replace(/[^\w.\-\u0600-\u06FF]/g, '_');
  const ext = path.extname(safeName).toLowerCase();
  if (!ALLOWED_EXT.includes(ext)) {
    return res.status(400).json({ error: `فرمت ${ext} مجاز نیست. فرمت‌های مجاز: ${ALLOWED_EXT.join(', ')}` });
  }

  try {
    if (!fs.existsSync(uploadsDir)) fs.mkdirSync(uploadsDir, { recursive: true });
    const buffer = Buffer.from(String(dataBase64).replace(/^data:[^;]+;base64,/, ''), 'base64');
    const finalName = `media-${Date.now()}-${safeName}`;
    fs.writeFileSync(path.join(uploadsDir, finalName), buffer);

    const mediaItem = {
      id: `media-${Date.now()}`,
      filename: finalName,
      originalName: safeName,
      url: `/uploads/${finalName}`,
      sizeBytes: buffer.length,
      kind: ['.mp4', '.webm'].includes(ext) ? 'video' : ext === '.pdf' ? 'document' : 'image',
      uploadedBy: 'Admin',
      createdAt: new Date().toISOString()
    };

    db.data.cms_media.unshift(mediaItem);
    db.logAudit("CMS_MEDIA_UPLOADED", "Admin", `بارگذاری فایل ${safeName} (${Math.round(buffer.length / 1024)} KB)`);
    db.save();
    res.status(201).json(mediaItem);
  } catch (err) {
    res.status(500).json({ error: "خطا در ذخیره‌سازی فایل: " + err.message });
  }
});

router.delete('/media/:id', (req, res) => {
  const index = db.data.cms_media.findIndex(m => m.id === req.params.id);
  if (index === -1) return res.status(404).json({ error: "فایل یافت نشد." });

  const deleted = db.data.cms_media.splice(index, 1)[0];
  try { fs.unlinkSync(path.join(uploadsDir, deleted.filename)); } catch (_) { /* already removed */ }
  db.logAudit("CMS_MEDIA_DELETED", "Admin", `حذف فایل ${deleted.originalName}`);
  db.save();
  res.json({ success: true, deleted });
});

// ─────────────────────────────────────────────────────────────
// Site Settings — Copyright, Homepage, Modules, Hero Slider
// (These drive the live website footer & sections)
// ─────────────────────────────────────────────────────────────
router.get('/settings', (req, res) => {
  res.json(db.data.settings);
});

router.put('/settings', (req, res) => {
  const allowed = ['companyName', 'brandPromise', 'copyright', 'heroImage', 'siteModules', 'sliders'];
  const updates = req.body || {};
  allowed.forEach(key => {
    if (updates[key] !== undefined) db.data.settings[key] = updates[key];
  });

  db.logAudit("CMS_SETTINGS_UPDATED", "Admin", "به‌روزرسانی تنظیمات سایت (کپی‌رایت/صفحه نخست/ماژول‌ها/اسلایدر)");
  db.save();
  res.json(db.data.settings);
});

// ─────────────────────────────────────────────────────────────
// AI Content Layer — draft generation wired to the resident AI provider
// ─────────────────────────────────────────────────────────────
router.post('/ai/draft', async (req, res) => {
  const { topic, type = 'article', tone = 'professional', keywords = '' } = req.body || {};
  if (!topic) return res.status(400).json({ error: "موضوع (topic) الزامی است." });

  const typeMap = {
    article: 'مقاله وبلاگ تخصصی',
    'case-study': 'مطالعه موردی (نمونه‌کار)',
    slider: 'کپشن کوتاه اسلایدر صفحه نخست',
    social: 'پست شبکه اجتماعی'
  };

  const messages = [
    { role: 'system', content: 'تو دستیار تولید محتوای Studio X هستی. خروجی را به زبان فارسی روان، با ساختار Markdown و شامل تیتر، خلاصه و متن اصلی تولید کن.' },
    { role: 'user', content: `یک ${typeMap[type] || type} درباره «${topic}» بنویس.\nلحن: ${tone}\nکلیدواژه‌ها: ${keywords || 'ندارد'}\nساختار خروجی: ابتدا «## خلاصه» و سپس «## متن کامل».` }
  ];

  try {
    const response = await generate(messages);
    db.logAudit("CMS_AI_DRAFT", "Content Agent", `تولید پیش‌نویس AI برای: ${topic}`);
    res.json({ success: true, draft: response });
  } catch (err) {
    res.status(500).json({ error: "موتور AI در دسترس نیست: " + err.message });
  }
});

module.exports = router;
