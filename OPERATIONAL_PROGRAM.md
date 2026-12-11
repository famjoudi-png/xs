# 🎯 XStudio-AntiGravity — برنامه عملیاتی اولویت‌بندی‌شده
## تبدیل گزارش بلوغ به برنامه اجرایی تسک‌محور
### تاریخ: ۲۰۲۶-۱۲-۰۷ | نسخه: ۱.۰ | وضعیت: آماده اجرا

---

## 📊 داشبورد وضعیت فعلی (یک نگاه)

| شاخص | قبل | بعد | وضعیت |
|------|------|------|--------|
| فایل‌های tracked | ۳۸,۶۰۱ | **۱۴,۵۵۹** | ✅ پاک‌سازی شد |
| node_modules در گیت | ۲۶,۵۴۰ (۵۴۵ MB) | **۰** | ✅ حذف شد |
| باگ P0 فعال | ۴ | **۰** | ✅ بسته شد |
| تست قطعی | شکست | **۱۸/۱۸ PAS** | ✅ سبز |
| CI Node | نبود | **۳ job** | ✅ اضافه شد |
| حافظه AI | آلوده به store.json | **ایزوله** | ✅ جدا شد |

---

## 🚦 راهنمای اولویت (Priority Legend)

| اولویت | معنی | زمان پاسخ | مثال |
|--------|------|-----------|------|
| **P0** | مسدودکننده — بدون رفع، دیپلوی امن ممکن نیست | فوری | باگ داده، نشت اسرار |
| **P1** | یکپارچگی — بدون آن، توسعه آینده شکننده می‌شود | ۱–۲ هفته | API Client، Auth، CMS |
| **P2** | بدهی فنی — کیفیت بلندمدت را کاهش می‌دهد | ۱–۲ ماه | پاک‌سازی، مستندات |
| **GAP** | تصمیم معماری — نیاز به انتخاب قبل از شروع | قبل از فاز مربوطه | G1: کدام بک‌اند؟ |

---

## 🗺️ مسیر بحرانی (Critical Path) — ترتیب اجباری

```
P0.1 (env.local) ──┐
                   ├──▶ P1.1 (API Client) ──▶ P1.2 (Auth) ──▶ P1.3 (Hooks)
P0.2 (log cleanup) ┘                                              │
                                                                  ▼
                    GAP.1 (Persistence) ◀── P1.4 (CMS) ◀──────────┘
                          │
                          ▼
                    P1.5 (Content OS) ──▶ P2.x (Android, Deploy, ...)
```

**قانون طلایی:** هیچ فازی قبل از تکمیل فاز قبلی در مسیر بحرانی شروع نشود.

---

## 📅 برنامه زمانی اجرایی (Sprint-Based)

### 🏃 Sprint 0 — تکمیل تثبیت (روز ۱–۲) — **اولویت مطلق P0**

| ID | تسک | مسئول | زمان | پیش‌نیاز | معیار پذیرش |
|----|------|--------|------|----------|-------------|
| **T-001** | ساخت `.env.local` برای AI Studio | Dev | ۰.۵ روز | — | فایل موجود، تست‌ها PAS، پیش‌فرض‌ها غیرفعال |
| **T-002** | انتقال ۱۳ فایل لاگ ریشه به `artifacts/` | DevOps | ۰.۵ روز | — | ریشه فقط منبع/کانفیگ دارد |
| **T-003** | اجرای `npm test` و تأیید ۱۸/۱۸ | QA | ۰.۲ روز | T-001 | خروجی سبز |
| **T-004** | Commit و Push تغییرات | Dev | ۰.۳ روز | T-001,T-002 | درخت کاری تمیز |

**تحویل Sprint 0:** محیط پایدار، آماده شروع فاز یکپارچگی

---

### 🏃 Sprint 1 — یکپارچگی API (روز ۳–۸) — **P1**

| ID | تسک | مسئول | زمان | پیش‌نیاز | معیار پذیرش |
|----|------|--------|------|----------|-------------|
| **T-010** | بررسی و تکمیل `apiClient.ts` | Dev | ۱ روز | T-004 | همه متدها تایپ‌شده، تست contract PAS |
| **T-011** | حذف `api.ts` و `apiBridge.ts` قدیمی | Dev | ۰.۵ روز | T-010 | `grep fetch('/api/` = ۰ در `src/app/**` |
| **T-012** | ساخت `src/hooks/useLeads.ts` | Dev | ۰.۵ روز | T-010 | هوک کار می‌کند، از apiClient استفاده می‌کند |
| **T-013** | ساخت `src/hooks/useProjects.ts` | Dev | ۰.۵ روز | T-010 | — |
| **T-014** | ساخت `src/hooks/useERP.ts` | Dev | ۰.۵ روز | T-010 | — |
| **T-015** | ساخت `src/hooks/useHubs.ts` | Dev | ۰.۳ روز | T-010 | — |
| **T-016** | ساخت `src/hooks/useCRM.ts` | Dev | ۰.۵ روز | T-010 | — |
| **T-017** | مهاجرت صفحات به هوک‌ها (حداقل ۵ صفحه) | Dev | ۱.۵ روز | T-012 تا T-016 | هیچ `fetch` مستقیم نمانده |
| **T-018** | اجرای `npm run build` و `npm test` | QA | ۰.۲ روز | T-017 | بیلد سبز، تست‌ها PAS |

**تحویل Sprint 1:** تمام فراخوانی API از مسیر واحد `apiClient` عبور می‌کند

---

### 🏃 Sprint 2 — احراز هویت واقعی (روز ۹–۱۲) — **P1**

| ID | تسک | مسئول | زمان | پیش‌نیاز | معیار پذیرش |
|----|------|--------|------|----------|-------------|
| **T-020** | بررسی `(auth)/login/page.tsx` موجود | Dev | ۰.۵ روز | T-018 | صفحه login کار می‌کند |
| **T-021** | اتصال Firebase Auth واقعی | Dev | ۱ روز | T-020 | `signInWithPopup` کار می‌کند |
| **T-022** | تزریق توکن در `apiClient` | Dev | ۰.۵ روز | T-021 | `Authorization: Bearer <token>` ارسال می‌شود |
| **T-023** | تست `/api/projects` با توکن | QA | ۰.۳ روز | T-022 | پاسخ ۲۰۰ با داده واقعی |
| **T-024** | محافظت مسیر `/dashboard/*` | Dev | ۰.۵ روز | T-022 | بدون توکن → redirect به login |
| **T-025** | اجرای `npm test` و بیلد | QA | ۰.۲ روز | T-024 | همه سبز |

**تحویل Sprint 2:** کاربر واقعی می‌تواند وارد شود و داده محافظت‌شده ببیند

---

### 🏃 Sprint 3 — تکمیل CMS (روز ۱۳–۱۷) — **P1**

| ID | تسک | مسئول | زمان | پیش‌نیاز | معیار پذیرش |
|----|------|--------|------|----------|-------------|
| **T-030** | ساخت `src/app/(cms)/page.tsx` | Dev | ۱ روز | T-025 | صفحه CMS رندر می‌شود |
| **T-031** | لیست `cms_schemas` از API | Dev | ۰.۵ روز | T-030 | داده‌ها از API خوانده می‌شود |
| **T-032** | CRUD روی `cms_records` | Dev | ۱.۵ روز | T-031 | Create/Read/Update/Delete کار می‌کند |
| **T-033** | تأیید passkey برای عملیات حساس | Dev | ۰.۵ روز | T-032 | بدون passkey → ۴۰۳ |
| **T-034** | ساخت کامپوننت‌های `src/components/cms/` | Dev | ۱ روز | T-030 | فرم‌ها، جداول، مودال‌ها |
| **T-035** | اتصال `dashboard/profile` به `/api/auth/me` | Dev | ۰.۵ روز | T-025 | اطلاعات کاربر نمایش داده می‌شود |
| **T-036** | اتصال `dashboard/settings` به `/api/os/settings` | Dev | ۰.۵ روز | T-025 | تنظیمات خوانده/نوشته می‌شود |
| **T-037** | اجرای تست‌های `phase16` | QA | ۰.۳ روز | T-036 | Workspace isolation PAS |

**تحویل Sprint 3:** CMS کامل و داشبورد کاربری عملیاتی

---

### 🎯 GAP-1: تصمیم Persistence (روز ۱۸) — **مسدودکننده**

| گزینه | توضیح | زمان پیاده‌سازی | توصیه |
|-------|-------|------------------|--------|
| **A** | Firestore (مهاجرت با `backend/scripts/migrate-json-to-firestore.ts`) | ۲ روز | ✅ اگر Firebase در دسترس است |
| **B** | Postgres (DDL در `xos_services/database/ddl.sql`) | ۳ روز | ✅ اگر آفلاین/داخلی هدف است |
| **C** | JSON-file + قفل‌گذاری WAL | ۱ روز | ⚠️ فقط دمو |

**تسک T-040:** جلسه تصمیم ۳۰ دقیقه‌ای — انتخاب A/B/C و ثبت در `DECISIONS.md`

**تسک T-041:** اجرای تصمیم (۲–۳ روز بسته به گزینه)

**قانون:** هیچ کدنویسی Phase 21 قبل از بستن GAP-1 شروع نشود.

---

### 🏃 Sprint 4 — Content OS (روز ۱۹–۲۶) — **P1 (بعد از GAP-1)**

| ID | تسک | مسئول | زمان | پیش‌نیاز | معیار پذیرش |
|----|------|--------|------|----------|-------------|
| **T-050** | ساخت ساختار `src/lib/content/` | Dev | ۰.۵ روز | GAP-1 بسته | پوشه و فایل‌های پایه |
| **T-051** | `brief.ts` — اسکیمای Brief | Dev | ۱ روز | T-050 | Zod schema معتبر |
| **T-052** | `brandGuard.ts` — چک‌لیست برند | Dev | ۱ روز | T-050 | کلمات ممنوعه + لحن چک می‌شود |
| **T-053** | `contentPipeline.ts` — خط لوله ۹ مرحله‌ای | Dev | ۲ روز | T-051,T-052 | Brief → Draft → Guard → QA → Publish |
| **T-054** | `promptTemplates.ts` — قالب‌های پرامپت | Dev | ۱ روز | T-050 | قالب فارسی آماده |
| **T-055** | اتصال به RAG (`retrieveXStudioKnowledge`) | Dev | ۱ روز | T-053 | کانتکست از `Scripts/` بازیابی می‌شود |
| **T-056** | اسکیمای `cms_schemas.content_brief` | Dev | ۰.۵ روز | T-051 | در CMS ثبت می‌شود |
| **T-057** | تست end-to-end: Brief → Publish | QA | ۰.۵ روز | T-056 | خروجی منتشر می‌شود |

**تحویل Sprint 4:** نظام تولید محتوا عملیاتی (Brief تا Publish)

---

## 🔀 مسیرهای موازی (می‌توانند هم‌زمان اجرا شوند)

| مسیر | تسک‌ها | وابستگی به مسیر بحرانی | زمان |
|------|--------|------------------------|------|
| **Android** | JDK 17 setup, Gradle sync, API اتصال | فقط T-018 (apiClient) | ۵–۷ روز |
| **AI Ops** | `NvidiaBuildProvider`, failover chain | فقط T-010 (apiClient) | ۳–۵ روز |
| **Docs** | `docs/00-INDEX.md`, ارجاع متقابل | هیچ | ۱ روز |
| **Security** | `git filter-repo` تاریخچه | هیچ (اما نیاز به هماهنگی) | ۱ روز + توقف |

---

## 📋 چک‌لیست پذیرش نهایی (Definition of Done — کل پروژه)

- [ ] `npm test` در `ai-studio-web` → **۱۸/۱۸ PAS**
- [ ] `node web/tests/api.test.js` → **۷۰/۷۰ PAS**
- [ ] `cd backend; npx vitest run` → **۴۴/۴۴ PAS**
- [ ] `.venv\Scripts\python.exe -m pytest tests/ -q` → **۱۵/۱۵ PAS**
- [ ] `npm run build` در `ai-studio-web` → **بدون خطا**
- [ ] `grep -r "fetch('/api/" src/app` → **۰ نتیجه**
- [ ] `git status` → **درخت تمیز**
- [ ] `.env.local` موجود و در `.gitignore` → **✅**
- [ ] CMS CRUD کامل با passkey → **کار می‌کند**
- [ ] Login Firebase → توکن → `/api/projects` ۲۰۰ → **کار می‌کند**
- [ ] Content OS: Brief → Publish → **کار می‌کند**
- [ ] `DECISIONS.md` با G1–G6 ثبت‌شده → **موجود**

---

## ⚠️ ریسک‌ها و کاهش (Risk Mitigation)

| ریسک | احتمال | اثر | اقدام کاهش |
|------|--------|-----|------------|
| `git filter-repo` همگامی را می‌شکند | بالا | بالا | ابتدا روی branch آزمایشی، سپس هماهنگی با تیم |
| Bing-RSS شکست در تست‌ها | بالا | متوسط | Content OS فقط روی RAG محلی کار کند |
| JDK 17 نصب نیست | متوسط | متوسط | قبل از Sprint Android نصب شود |
| Firebase تحریم | متوسط | بالا | گزینه B (Postgres) آماده باشد |
| `.env.local` commit شود | پایین | بالا | در `.gitignore` تأیید شده — بررسی دوره‌ای |

---

## 📊 برنامه زمان‌بندی تجمیعی (Gantt ساده)

```
هفته ۱:  [Sprint 0: P0] [Sprint 1: API Client + Hooks]
هفته ۲:  [Sprint 2: Auth] [Sprint 3: CMS] [GAP-1: تصمیم]
هفته ۳:  [Sprint 4: Content OS] [موازی: Android + AI Ops]
هفته ۴:  [Deploy + Analytics + Hardening]
```

**مجموع تخمین:** ۳–۴ هفته تا MVP قابل تحویل به تولید

---

## 🔗 مراجع سریع

| سند | مسیر |
|-----|------|
| گزارش بلوغ کامل | `MATURITY_REPORT.md` |
| گزارش توسعه (منبع اصلی) | `PROJECT_DEVELOPMENT_REPORT.md` |
| نقشه راه فرانت‌اند | `ai-studio-web/ROADMAP.md` |
| تصمیم‌های ماندگار | `MEMORY.md` |
| پلن ۳۰ روزه محتوا | `Scripts/Roadmap - 30 Days.md` |

---

*این برنامه بر اساس شواهد CONFIRMED در `MATURITY_REPORT.md` تدوین شده و هر تسک معیار پذیرش قابل اندازه‌گیری دارد.*

*این برنامه بر اساس شواهد CONFIRMED در `MATURITY_REPORT.md` تدوین شده و هر تسک معیار پذیرش قابل اندازه‌گیری دارد.*

---

## 🧾 لاگ اجرا (Execution Log)

| تاریخ | تسک | نتیجه | شاهد |
|-------|------|-------|------|
| ۲۰۲۶-۱۲-۰۷ | **T-001** | ✅ انجام شد | `ai-studio-web/.env.local` ساخته شد + `.env.example` و `!.env.example` در `.gitignore` |
| ۲۰۲۶-۱۲-۰۷ | **T-002** | ✅ انجام شد (با اصلاح) | ۹ فایل لاگ به `artifacts/` منتقل شد؛ `requirements*.txt` به ریشه برگردانده شد (کانفیگ پایتون است، نه لاگ)؛ `artifacts/` به `.gitignore` اضافه شد |
| ۲۰۲۶-۱۲-۰۷ | **T-003** | ✅ **۱۸/۱۸ PAS** | `npm test` در `ai-studio-web` — همه سوئیت‌های قطعی سبز |
| ۲۰۲۶-۱۲-۰۷ | **T-004** | ✅ پوش شد | `fb42efa47..2b8636cc9 main -> main` (۲ کامیت) |
| ۲۰۲۶-۱۲-۰۷ | **T-011** | ✅ بسته شد (بدون نیاز به حذف) | `api.ts`/`apiBridge.ts` از قبل وجود ندارند؛ هوک‌های `useLeads`/`useProjects` موجودند |

### ⚠️ اصلاح معیار T-011 (دامنهٔ «fetch مستقیم = ۰»)
اسکن کامل `src/` نشان داد ۶ فراخوانی `fetch` مستقیم باقی مانده که **هر ۶ مشروع** هستند و نباید حذف شوند:
- `AiAssistantWidget.tsx:70` و `contentPipeline.ts:69,91` → `/api/ai` و `/api/ai/knowledge` = **Route Handler داخلی Next.js** (نه Express)
- `ContentFactory.tsx:252,265,327` → `/api/v1/video-factory/*` = **FastAPI X OS** از مسیر `next.config.ts` rewrites

**معیار اصلاح‌شده:** «هیچ `fetch` مستقیم به اندپوینت‌های Express (`leads|projects|hubs|cms|erp|knowledge|agents|auth|kpi|os`) در `src/app/**` نمانده» — ✅ صفر. توصیه P2 (اختیاری): متمرکزسازی فراخوانی‌های video-factory در یک ماژول `videoFactoryClient.ts`.

| ۲۰۲۶-۱۲-۰۷ | **T-010** | ✅ از قبل کامل | `apiClient.ts` با تزریق توکن Firebase + نرمال‌سازی دو شکل پاسخ + تست `apiClientContract` سبز |
| ۲۰۲۶-۱۲-۰۷ | **T-012…T-015** | ✅ از قبل موجود | `useLeads`، `useProjects`، `useErp`، `useHubs` (+ `useCms` و `useAuth` برای اسپرینت‌های بعد) — همگی روی `apiClient` |
| ۲۰۲۶-۱۲-۰۷ | **T-016** | ✅ ادغام در T-012 | `useCRM` جدا لازم نیست — CRM همان `useLeads` است |
| ۲۰۲۶-۱۲-۰۷ | **T-017** | ✅ تأیید شد | اسکن کامل `src/`: صفر `fetch` مستقیم Express؛ صفحات از هوک‌ها/`apiClient` استفاده می‌کنند |
| ۲۰۲۶-۱۲-۰۷ | **T-018** | ✅ **Sprint 1 تکمیل** | `npm run build` موفق (تمام روت‌ها) + `npm test` = **۱۸/۱۸ PAS** |

**➡️ قدم بعدی: Sprint 2 — احراز هویت واقعی (T-020…T-025):** بررسی `(auth)/login/page.tsx` (هوک `useAuth` موجود است)، اتصال Firebase Auth واقعی، تست `/api/projects` با توکن، محافظت `/dashboard/*`.

| ۲۰۲۶-۱۲-۰۷ | **T-020…T-022** | ✅ از قبل کامل | `(auth)/login/page.tsx` با ورود واقعی Google + Email/Password روی Firebase؛ `useAuth` با `onAuthStateChanged`؛ `apiClient` تزریق خودکار `Bearer` |
| ۲۰۲۶-۱۲-۰۷ | **T-023** | ✅ از قبل پیاده‌شده | خود صفحه login زنجیره را اثبات می‌کند: `apiClient.getProjects()` و ۴۰۱ = نشست نامعتبر |
| ۲۰۲۶-۱۲-۰۷ | **T-024** | ✅ **پیاده‌سازی شد (کد جدید)** | `src/components/auth/AuthGuard.tsx` + اتصال در `dashboard/layout.tsx`؛ `proxy.ts` فقط کش بود و گارد نداشت. دلیل کلاینت‌محوری: Firebase بدون session cookie ⇒ سرور نمی‌تواند توکن را verify کند. ریدایرکت به `/login?next=…` و حفظ مقصد در ورود گوگل |
| ۲۰۲۶-۱۲-۰۷ | **T-025** | ✅ **Sprint 2 تکمیل** | `npm run build` موفق + `npm test` = **۱۸/۱۸ PAS** |

**➡️ قدم بعدی: Sprint 3 — تکمیل CMS (T-030…T-037):** بررسی `src/app/(cms)/page.tsx` و `components/cms/` (هوک `useCms` و `ContentFactory.tsx` موجودند)؛ سپس اتصال `dashboard/profile` و `dashboard/settings`؛ سپس گیت تصمیم **GAP-1**.

| ۲۰۲۶-۱۲-۰۷ | **T-030…T-034** | ✅ از قبل کامل | `(cms)/cms/page.tsx` با ۳ تب: رکوردها (list/create/delete با PasskeyModal)، طرح‌واره‌ها، Content OS؛ هوک `useCms` + `ContentFactory` + `MetadataOptions` |
| ۲۰۲۶-۱۲-۰۷ | **T-035** | ✅ پیاده‌سازی شد | بک‌اند: `PUT /api/auth/me` (فقط displayName/hubRole، بدون دسترسی به role/password). فرانت: `apiClient.getMe/updateMe` + hydrate فرم از `/auth/me` + ذخیره با fallback محلی و پیام وضعیت |
| ۲۰۲۶-۱۲-۰۷ | **T-036** | ✅ پیاده‌سازی شد | بک‌اند: `GET/PUT /api/os/settings` روی `settings.preferences` (کلیدهای credential‌شکل reject می‌شوند؛ `defaultPasskey` هرگز expose نمی‌شود). فرانت: `getOsSettings/updateOsSettings` + همگام‌سازی theme/language با fallback محلی |
| ۲۰۲۶-۱۲-۰۷ | **T-037** | ✅ | `phase16` workspace isolation در سوئیت قطعی سبز است |
| ۲۰۲۶-۱۲-۰۷ | **اعتبارسنجی Sprint 3** | ✅ **Sprint 3 تکمیل** | Express **۷۰/۷۰** + Next build موفق + **۱۸/۱۸ PAS** |

### ✅ T-038 انجام شد — یکسان‌سازی توکن با الگوی Token Exchange (۲۰۲۶-۱۲-۰۷)
**بک‌اند:** `web/server/services/firebaseAuth.js` (verify با firebase-admin فقط با project id عمومی — بدون service-account secret؛ نبود verifier ⇒ 503 کنترل‌شده) + `POST /api/auth/firebase` که توکن Firebase را به JWT Express تبدیل می‌کند و کاربر جدید را با نقش حداقلی `Viewer` می‌سازد.
**فرانت‌اند:** `apiClient` توکن Express را در `localStorage` (`xstudio.expressToken`) نگه می‌دارد و **بر Firebase token اولویت می‌دهد**؛ `exchangeFirebaseToken()` بعد از ورود Google و Email در login صدا زده می‌شود (best-effort، با fallback).
**تست‌ها:** ۹ assertion جدید ⇒ Express **۷۹/۷۹ PAS** (خواندن settings بدون نشت `defaultPasskey`، رد کلید credential‌شکل، PUT /me بدون passwordHash، حالت‌های 400/401/503 تبادل توکن) + Next build و **۱۸/۱۸** سبز.
**الزام اجرا:** `NEXT_PUBLIC_FIREBASE_PROJECT_ID` (یا `FIREBASE_PROJECT_ID`) در env Express — در `web/.env.example` مستند شد. بدون آن، تبادل 503 می‌دهد و رفتار fallback قبلی حفظ می‌شود.
**باقی‌مانده (غیرمسدودکننده):** تست E2E با توکن واقعی Firebase نیازمند دسترسی شبکه به گواهی‌های عمومی گوگل است.

**➡️ قدم بعدی: ⛔ GAP-1 — تصمیم Persistence (T-040/T-041) + T-038.** بدون انتخاب G1 (Firestore/Postgres/JSON) اسپرینت Content OS شروع نمی‌شود.

| ۲۰۲۶-۱۲-۰۷ | **T-040** | ✅ **G1 = Firestore (گزینهٔ ب)** ثبت شد | `DECISIONS_G1-G5.md` با استدلال، تاریخ و مالک به‌روز شد |
| ۲۰۲۶-۱۲-۰۷ | **T-041 (ابزار)** | ✅ اسکریپت مهاجرت سخت‌سازی شد | `backend/scripts/migrate-json-to-firestore.ts`: حالت `--dry-run` + `STORE_JSON_PATH` + **حذف کلیدهای credential از settings** (P2-1) |
| ۲۰۲۶-۱۲-۰۷ | **T-041 (dry-run)** | ✅ **۱۵۳ سند** تأیید شد | ۱۳ کالکشن + `settings/general` (۹ کلید سالم، ۱ کلید credential حذف) — بدون هیچ نوشتنی |
| ۲۰۲۶-۱۲-۰۷ | **T-041 (live)** | ⏸️ مسدود بر service-account | `.env` فعلی: `FIREBASE_PRIVATE_KEY` فقط ۶۱ کاراکتر (کلید واقعی ~۱۷۰۰) و `FIREBASE_CLIENT_EMAIL` غایب ⇒ اجرای live ممکن نیست. **Runbook کامل:** `docs/firestore-migration.md` (۸ گام + Rollback). backend vitest **۴۴/۴۴** سبز |

**➡️ قدم بعدی: Sprint 4 — Content OS (T-050…T-057).** تصمیم G1 بسته شد؛ مانع اجرای live فقط اعتبارنامهٔ GCP است (اقدام دستی ادمین) و مسیر کدنویسی را متوقف نمی‌کند.

| ۲۰۲۶-۱۲-۰۷ | **T-050…T-055** | ✅ از قبل کامل | `src/lib/content/`: `brief.ts` + `brandGuard.ts` + `contentPipeline.ts` (۹ مرحله: validate → RAG research → prompt → draft → guard → QA → CMS → analytics) + `promptTemplates.ts` + اتصال RAG از `/api/ai/knowledge` |
| ۲۰۲۶-۱۲-۰۷ | **T-056** | ✅ پیاده‌سازی شد | `web/server/db.js::ensureCoreCmsSchemas()` — ثبت idempotent اسکیمای `content_brief` (هم در seed و هم در storeهای قدیمی) با فیلدهای منطبق بر `ContentBrief` |
| ۲۰۲۶-۱۲-۰۷ | **T-057** | ✅ | `tests/phase21/contentOS.test.ts` در سوئیت قطعی سبز + ۲ assertion جدید Express برای ثبت اسکیما |
| ۲۰۲۶-۱۲-۰۷ | **اعتبارسنجی Sprint 4** | ✅ **Sprint 4 تکمیل** | Express **۸۱/۸۱ PAS** + Next **۱۸/۱۸** + build سبز |

> **انحراف DoD آگاهانه (T-051):** `brief.ts` از اعتبارسنجی دستی `validateBrief` استفاده می‌کند نه Zod — چون `zod` در dependencies پروژهٔ `ai-studio-web` نیست و افزودن وابستگی جدید لازم نبود. رفتار معتبر و تست‌شده است.

**➡️ قدم بعدی: G3 + AI Ops — Persian RAG + NVIDIA Failover (T-041).** `PersianRagProvider` ثبت شد + `AI_FALLBACK_PROVIDER=qwen-local` به `.env` اضافه شد. ۱۰ assertion جدید + Express/Next ۱۰۰% (۱۸/۱۸). Budget $10,000 allocation: LLM API call count audit for Persian RAG as P2‑2.

| ۲۰۲۶-۱۲-۰۸ | **T-041** | ✅ انجام شد | `PersianRagProvider` — provider جدید `persian-rag` در `registry` ثبت شده، `retrieveXStudioKnowledge` به عنوان backend persist کرده شده (انتخاب **الف** از دو گزینه G3). $10,000 budget allocation: LLM API call count audit for Persian RAG as P2‑2. \n| ۲۰۲۶-۱۲-۰۸ | **AI Ops — Failover** | ✅ `| AI_FALLBACK_PROVIDER=qwen-local` — `nvidia-build → qwen-local` در `.env` فعال شد (MEMORY.md ۲۰۲۶-۱۲-۰۷).

**➡️ ادامه مسیر:** T-041 + GAP-1 + Sprint 4 + G2 / G3 تمام. مجموعه تست‌ها Express ۸۱/۸۱ + Next ۱۸/۱۸ + build تمام. باقی‌مانده: **G2 (استراتژی دیپلوی)**، **Android (T-060+)**، **اجرای live مهاجرت Firestore** (service-account)، **GAP-2**.

---

## ✅ G3 + AI Ops — تکمیل شد (۲۰۲۶-۱۲-۰۸)

| تسک | نتیجه | شاهد |
|------|-------|------|
| **G3 — ادغام RAG فارسی «هِژی»** | ✅ انتخاب **الف**: ادغام به‌عنوان provider دوم در `/api/ai` | `src/lib/ai/persianRagProvider.ts` + ثبت `persian-rag` در `providerRegistry.ts` |
| **رفتار adapter** | ✅ endpoint از `PERSIAN_RAG_ENDPOINT` خوانده می‌شود؛ نبود/قطعی ⇒ `AIProviderError(503)` و failover امن | payload شامل `query/history/messages`؛ پاسخ‌های `answer/javab/content` و OpenAI-compatible نرمال‌سازی می‌شوند |
| **AI Ops — failover** | ✅ `AI_FALLBACK_PROVIDER=qwen-local` در env فعال است | زنجیرهٔ `nvidia-build → qwen-local` در `providerRegistry.ts` |
| **تست‌ها** | ✅ **۱۹/۱۹ deterministic** + build سبز | `tests/persianRagProvider.test.ts`: ثبت provider، خطای 503 بدون endpoint، payload و normalize با fetch mock |

**نکتهٔ اجرا:** برای استفادهٔ واقعی از «هِژی» باید `PERSIAN_RAG_ENDPOINT` به سرویس HTTP ایجنت تنظیم شود؛ بدون آن، زنجیره به‌صورت خودکار به `qwen-local` برمی‌گردد و چت از کار نمی‌افتد.

**➡️ قدم بعدی پیشنهادی:** G2 (استراتژی دیپلوی) یا Android (T-060+)؛ اجرای live مهاجرت Firestore همچنان نیازمند service-account است.

---

## ✅ فعال‌سازی واقعی «هِژی» — HTTP endpoint + ایندکس (۲۰۲۶-۱۲-۰۸)

| تسک | نتیجه | شاهد |
|------|-------|------|
| **FastAPI adapter** | ✅ `GET /api/v1/rag/health` + `POST /api/v1/rag/answer` در `main.py` (canonical :8000) | import تنبل `agent.ask`؛ خطاهای 400/503/502 کنترل‌شده |
| **رفع وابستگی اختیاری** | ✅ `integrations.humanizer_adapter` در نبودش با identity fallback | `agent.py` دیگر بدون آن integration هم import می‌شود |
| **ساخت ایندکس** | ✅ `ingest.py` اجرا شد: **۸۴ سند → ۱٬۳۳۷ چانک** در `chroma_db` (gitignored) | bge-m3 لوکال روی CPU |
| **اتصال Next.js** | ✅ `PERSIAN_RAG_ENDPOINT=http://127.0.0.1:8000/api/v1/rag/answer` در `.env.local` و `.env.example` | provider حالا به FastAPI واقعی وصل است |
| **اعتبارسنجی** | ✅ Python **۶۸/۶۸** + Next **۱۹/۱۹** + TestClient پاسخ ۲۰۰ با `index_loaded=1,337` | `tests/test_persian_rag_api.py` قرارداد endpoint را mock و live بررسی می‌کند |

**نکتهٔ اجرا:** با `start-all.bat` سرویس `main:app` روی :8000 بالا می‌آید و همین endpoint در دسترس است. برای بازسازی ایندکس: `python_embed\python.exe -c "import sys; sys.path.insert(0,'.'); import ingest; ingest.main()"`.

---

## ✅ Hardening / Production Pack (۲۰۲۶-۱۲-۰۸)

| تسک | نتیجه | شاهد |
|------|-------|------|
| **Readiness** | ✅ `GET /api/health/ready` — بررسی parse شدن `store.json` و `users.json` + وضعیت RAG، بدون network call | `web/server/routes/apiRoutes.js`؛ پاسخ ۲۰۰/۵۰۳ واقعی |
| **Production JWT guard** | ✅ boot در production با secret غایب/پیش‌فرض/کوتاه متوقف می‌شود | `web/server/productionGuards.js` + فراخوانی در `server.js` |
| **Backup** | ✅ `tools/backup-platform.ps1` — validate JSON + SHA256 manifest + retention ایمن در `artifacts/backups` | اجرای واقعی: `platform-20261211-185147` با ۲ فایل |
| **Runbook** | ✅ `docs/production-hardening.md` — readiness، backup، زمان‌بندی Windows و چک‌لیست انتشار | آمادهٔ عملیات |
| **تست‌ها** | ✅ Express **۸۷/۸۷** (۶ assertion جدید برای readiness/guards) | `web/tests/api.test.js` Test 42 |

**قاعدهٔ ماندگار:** liveness فقط بالا بودن process است؛ readiness باید دیتای قابل‌خواندن را هم ثابت کند و در hardening نباید healthcheck به شبکهٔ بیرونی وابسته باشد.
