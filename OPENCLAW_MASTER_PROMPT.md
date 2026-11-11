# مستر پرامپت اپن کلا — ساخت و آماده‌سازی اسکیل‌ها و اتوماسیون‌های تعبیه‌شده و پیش‌بینی‌شده

> **پروژه:** XStudio-AntiGravity  
> **عامل هدف:** اپن کلا (OpenClaw) — ای‌دی `xstudio`  
> **مدل اصلی:** `nvidia/nemotron-3-ultra-550b-a55b` (فول‌بک `ollama/hermes3:3b-8k` → `ollama/qwen3:8b`)  
> **پلتفرم:** Windows 11 · Node v24 · Python 3.12 · Ollama `127.0.0.1:11434` · گیت‌گateway `127.0.0.1:18789`  
> **ساختار:** اکوسیستم ۶‌جزئی (FastAPI:8000، Express/JSON:5000، Firestore:5000، Next.js AI Studio، RAG فارسی «هِژي»، اندروید)  
> **سیاست شواهد:** هر ادعا باید با برچسب `CONFIRMED` / `INFERRED` / `RECOMMENDED` / `GAP` همراه باشد (مستند `PROJECT_DEVELOPMENT_REPORT.md` §۶–§۱۰)

---

## ۱. هدف از این مستر پرامپت

ساخت، ثبت، تعبیه و آماده‌سازی **اسکیل‌ها (Skills)** و **اتوماسیون‌ها (Automations)** برای عامل اپن کلا در پروژه XStudio-AntiGravity، به گونه‌ای که:

1. **اسکیل‌ها** ماژول‌های قابلا-اجرا و قابلا-تست باشند و در `.agents/skills/` قرار گیرند.
2. **اتوماسیون‌ها** recurring checks، ingesterهای RAG، Health-check و پیش‌بینی‌شده (anticipated) باشند و از طریق `openclaw automations` مدیریت شوند.
3. همه چیز **تعبیه‌شده (embedded)** در زیرسیستم‌های موجود باشد و **پیش‌بینی‌شده (anticipated)** برای فازهای ۱۸–۲۱ (گزارش توسعه §۶–§۱۰) آماده باشد.
4. هیچ ادعایی بدون مستند/شاهد نداشته باشد (سیاست شواهد).

---

## ۲. وضعیت فعلی پروژه (مving از MEMORY.md و PROJECT_DEVELOPMENT_REPORT.md)

| # | زیرسیستم | مسیر | استک | وضعیت CONFIRMED |
|---|-----------|------|------|------------------|
| ۱ | X OS Backend | `main.py` + `xos_services/` | FastAPI, Pydantic, SQLAlchemy (8000) | ۱۵/۱۵ pytest • ۸ روتر • فاز ۲۱ Content OS |
| ۲ | Express Web Platform | `web/` | Express 4, Socket.io, JSON DB (5000) | ۷۰/۷۰ API • ۱۲ روتر |
| ۳ | Firestore Backend v2 | `backend/` | Express ESM, Firebase Admin, Zod (5000) | ۴۴/۴۴ vitest • ۲۲ Collection • fallback در حافظه |
| ۴ | Next.js AI Studio | `ai-studio-web/` | Next 16, React 19, Zustand, Tailwind v4 | بیلد ✅ • ۱۳۹ assertion • ۱۰/۱۴ سوئیت |
| ۵ | ایجنت RAG فارسی «هِژي» | `agent.py`, `guard.py`, `app.py`, `ingest.py` | LangGraph, Chroma, Gradio, bge-m3 | کد کامل • وابستگی `.venv` نصب نشده |
| ۶ | اپ اندروید | `remix-x-studio/` | Kotlin Compose, Room, Hilt, Firebase | کد + wrapper آماده • JDK17 تأیید نشده |

**اسکیل‌های نصب‌شده در `.agents/skills/`:** banner-design, brand, brief-generator, concept-generator, design, design-system, knowledge-capture, lead-qualify, qa-checker, slides, strategy-analysis, ui-styling, ui-ux-pro-max  
**هوک‌ها:** `session-ingest` (داخلی) + `session-ingest` (ورک‌اسپیس `hooks/`)  
**مرحلهٔ فعلی:** فاز ۱۷–۲۱ (تثبیت → کلاینت واحد + Auth → تولید محتوا)

---

## ۳. دستورالعملاتی که اپن کلا باید اجرا کند

### مرحله الف — بررسی پیش‌نیازها (Preflight)

قبل از هر تغییر، این‌ها را بررسی کن:
- [ ] `git status` تمیز است؟ (۵۱ فایل کامیت‌نشده وجود دارد — بررسی شود)
- [ ] `PROJECT_DEVELOPMENT_REPORT.md` §۱۰ (G1–G5) خوانده شده و تصمیمات معماری ثبت شده؟
- [ ] `.env` و `.env.example` متغیرهای `DB_FILE_PATH`, `AI_MEMORY_STORE_PATH`, `DB_USERS_FILE_PATH`, `AI_FALLBACK_PROVIDER` را پشتیبانی می‌کنند؟
- [ ] پورت ۸۰۰۰ (FastAPI)، ۵۰۰۰ (Express)، ۱۸۷۸۹ (Gateway) در دسترس؟
- [ ] Ollama فعال و مدل `qwen3:8b` پاسخ ۲۰۰ می‌دهد؟

### مرحله ب — شناسایی اسکل‌ها (Skills)

برای هر زیرسیستم، یک اسکل اپن کلا بساز یا به‌روزرسانی کن. هر اسکل باید شامل:

1. `SKILL.md` — توضیح، ورودی، خروجی، مدل مورد نیاز، مثال اجرا
2. فایل‌های اجرایی (Python / TypeScript / PowerShell)
3. تست واحد (pytest / vitest / node)
4. ثبت در رجیستری اسکل‌ها (اگر وجود دارد)

**اسکل‌های ضروری (مستقر / confined):**

| # | اسکل | زیرسیستم هدف | ورودی | خروجی | اولویت |
|---|------|--------------|--------|--------|--------|
| S1 | knowledge-capture | RAG فارسی / xos_services | مسیر سند (`Scripts/*.docx`, `docs/*`) | چانک‌سازی، امبدینگ bge-m3، ذخیره در Chroma | بالا |
| S2 | qa-checker | همه زیرسیستم‌ها | کد / پرامپت / اسناد | گزارش QA ۴ لایه (تکنیک، خلاقیت، برند، کسب‌وکار) | بالا |
| S3 | brief-generator | Content OS (فاز ۲۱) | خلاقیتی، رفرنس، هدف | brief.ts/brandGuard.ts برای cms_schemas.content_brief | متوسط |
| S4 | ui-ux-pro-max | ai-studio-web / web | ساختار UI، استک React/Next | توکن‌ها، رنگ، تایپوگرافی، قطعه کامپوننت | متوسط |
| S5 | strategy-analysis | تصمیمات G1–G5 | maturity matrix، ریسک‌ها | گزارش تصمیم‌پذیری با رمز CONFIRMED/INFERRED | متوسط |
| S6 | lead-qualify | CRM / xos_services HRM | ورودی شرکته/عملیاتی | امتیاز ۵D، سطح تایید (Gate) | پایین |

**اسکل‌های پیش‌بینی‌شده (anticipated — برای فاز ۱۸–۲۱):**

| # | اسکل | Ziel | توضیح |
|---|------|------|-------|
| SA1 | automation-runner | همه | اجرای `openclaw automations` و به‌روزرسانی scratch |
| SA2 | embed-pipeline | RAG + Chroma | لوله تولید امبدینگ برای ۸۴ سند حکایتی + ۱۳۴ سند / ۳٬۴۲۰ چانک |
| SA3 | health-monitor | ۶ بک‌اند/فرانت | Health-check پورت ۸۰۰۰/۵۰۰۰/۱۸۷۸۹ و گزارش زنده |
| SA4 | failover-orchestrator | NVIDIA Build → Ollama | زنجیره failover دومرتبه (مثل §۸–۳ گزارش توسعه) |
| SA5 | secret-scan | کل ریPO | اسکن قبل از کامیت (نکات nvapi-/sk-/AIza/key) |


### مرحله ج — طراحی اتوماسیون‌ها (Automations)

اتوماسیون‌ها را با دستور `openclaw automations` تعریف کن. هر اتوماسیون باید:

- یک `jobId` منحصر‌به‌فرد داشته باشد
- scratch داشته باشد (`openclaw automations scratch <jobId> --set "..."`)
- چک temporal (2–4 بار در روز برای موارد فوری، روزانه برای देरانی)
- لاگ و وضعیت (ACTIVE / FAILED / STAGED) داشته باشد

**اتوماسیون‌های تعبیه‌شده (embedded):**

| # | jobId پیشنهاcido | فرکانس | acted | scratch کلیدی |
|---|------------------|---------|-------|--------------|
| A1 | `session-ingest` | بعد از `command:new` / `command:reset` / `session:auto-reset` | اجرا `python ingest.py` → Chroma | `last_ingest_ts`, `collection: hozhi_scripts` |
| A2 | `health-check-backends` | هر ۳۰ دقیقه | curl پورت ۸۰۰۰، ۵۰۰۰، ۱۸۷۸۹ | `status_8000`, `status_5000`, `status_18789` |
| A3 | `test-runner-web` | هر اجرا / قبل از کامیت | `cd web; node tests/api.test.js` (۷۰/۷۰) | `last_web_pass`, `last_web_fail` |
| A4 | `test-runner-firestore` | هر اجرا / قبل از کامیت | `cd backend; npx vitest run` (۴۴/۴۴) | `last_fs_pass`, `last_fs_fail` |
| A5 | `test-runner-python` | هر اجرا / قبل از کامیت | `.venv\Scripts\python.exe -m pytest tests/ -q` (۱۵/۱۵) | `last_py_pass`, `last_py_fail` |


**اتوماسیون‌های پیش‌بینی‌شده (anticipated):**

| # | jobId پیشنهاcido | فرکانس | acted | scratch کلیدی |
|---|------------------|---------|-------|--------------|
| AA1 | `content-os-pipeline` | روزانه / از طرف کاربر | برند، طراحی، اسلاید، بنر، UI/UX (۷ اسکیل AI آفلاین) | `content_generated`, `qa_score` |
| AA2 | `failover-monitor` | هر ۵ دقیقه | نرخ خطا 429/5xx → جابجایی به GEN_FALLBACKS | `provider_active`, `fallback_count` |
| AA3 | `store-guard` | قبل هر نوشتن در `web/data/store.json` | جلوگیری از بازنویسی دیتابیس زندهٔ Express (P0-1) | `store_last_write`, `alert_count` |
| AA4 | `secret-precommit` | قبل هر `git commit` | اسکن رازهای لو رفته (P2-1) | `secrets_found`, `clean_status` |
| AA5 | `memory-review` | هر ۳–۴ روز | مرور daily notes → USER.md / MEMORY.md | `last_review_date`, `folded_items` |

### مرحله د — تعبیه در زیرسیستم‌ها (Embedding)

اسکل‌ها و اتوماسیون‌ها را **تعبیه (embed)** کن در نقاط زیر:

1. **FastAPI X OS Backend** (`xos_services/`): routerهای knowledge, production, intelligence را به اسکل‌های knowledge-capture و qa-checker وصل کن.
2. **Express Web** (`web/`): اتوماسیون test-runner-web را در `web/tests/` قرار ده و از `DB_FILE_PATH` برای دیتابیس موقت استفاده کن (ننویس مستقیماً در `store.json`).
3. **Firestore Backend** (`backend/`): اتوماسیون test-runner-firestore را در `backend/` قرار ده و از fallback در حافظه برای لوکال استفاده کن.
4. **Next.js AI Studio** (`ai-studio-web/`): اسکل brief-generator و ui-ux-pro-max را در فاز ۲۱ Content OS تعبیه کن.
5. **RAG فارسی** (`agent.py`, `ingest.py`): اتوماسیون session-ingest را به هوک `hooks/session-ingest/HOOK.md` وصل کن و مجموعه `hozhi_scripts` در Chroma را به‌روزرسانی کن.
6. **Gateway / OpenClaw** (۱۸۷۸۹): اتوماسیون health-check-backends و failover-orchestrator را از طریق MCP server `hermes` (v0.21.3) اجرا کن.

### مرحله هـ — تست و اعتبارسنجی (Validation)

هر اسکل و اتوماسیون پس از ساخت را با این‌ها اعتبارسنجی کن:

- [ ] `pytest tests/ -q` → ۱۵/۱۵ پاس
- [ ] `cd web; node tests/api.test.js` → ۷۰/۷۰ پاس
- [ ] `cd backend; npx vitest run` → ۴۴/۴۴ پاس
- [ ] `cd ai-studio-web; npm test` → ۱۵/۱۵ پاس (بعد از رفع ۴ سوئیت شکست‌خورده)
- [ ] `openclaw automations list --all` → jobIdها ACTIVE/STAGED نمایش داده شوند
- [ ] `openclaw automations scratch <jobId> --set "..."` → scratch به‌روزرسانی شود
- [ ] هر ادعا در لاگ/تست با برچسب CONFIRMED / INFERRED / RECOMMENDED / GAP tagged شود

### مرحله و — مستندسازی وCommit

1. فایل `SKILL.md` را برای هر اسکل جدید بساز.
2. اتوماسیون‌ها را در `AGENTS.md` یا `MEMORY.md` ثبت کن.
3. تصمیمات G1–G5 در `DECISIONS_G1-G5.md` را تکمیل کن.
4. همه تغییرات را با پیام کامیت واضح کامیت کن (ترکی habits گیت تمیز).


---

## ۴. نمونه فرمان اجرایی برای اپن کلا

```text
"/build-skills-and-automations for XStudio-AntiGravity:
- Scan .agents/skills/ and list existing skills
- Create missing skills S1–S6 with SKILL.md, executable files, and unit tests
- Register automations A1–A5 and AA1–AA5 via openclaw automations
- Embed skills into xos_services/, web/, backend/, ai-studio-web/, hooks/
- Run validation: pytest (15/15), web tests (70/70), vitest (44/44)
- Tag all claims with CONFIRMED / INFERRED / RECOMMENDED / GAP
- Commit with descriptive message and update AGENTS.md / MEMORY.md"
```

---

## ۵. قوانین (Red Lines) — نباید انجام شود

- ❌ هرگز مستقیماً در `web/data/store.json` تست ننویس (دیتابیس زندهٔ Express است)
- ❌ راز (nvapi-/sk-/AIza/key) را در فایل trackedcommit نکن
- ❌ بدون بررسی `PROJECT_DEVELOPMENT_REPORT.md` §۱۰، تصمیم معماری نگیری
- ❌ بدون تست واحد، اسکل را «تکمیل» شمار نکن
- ❌ ادعای بدون شاهد (بدون برچسب شواهد) ثبت نکن

---

> **نسخه:** ۱.۰ · **تاریخ:** ۱۴۰۵/۰۸/۰۶ (۲۰۲۶-۱۰-۲۸) · **مالک:** عامل `xstudio` (OpenClaw)
