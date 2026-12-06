# 📊 گزارش جامع توسعه پروژه XStudio-AntiGravity
### ممیزی کامل کد، نواقص، گلوگاه‌ها، نقشهٔ راه فازهای بعدی + برنامهٔ توسعهٔ Copywriting + پیکربندی مدل رایگان «کلاس اپوس»

> **تاریخ ممیزی:** ۲۰۲۶-۰۹-۲۹ • **محیط:** Windows 11 / pwsh 7.6.6 • **Node:** v24.19.0 • **Python:** 3.12.10
> **شعبهٔ گیت:** `main` @ `9815de0b` • **Commit تاریخی:** ۳ کامیت رسمی (آخرین: ۲۰۲۶-۰۹-۱۶) + ۵۱ فایل تغییریافته/کامیت‌نشده
> **روش‌شناسی (Evidence Policy):** هر ادعا با یکی از برچسب‌های `CONFIRMED` (اجرا/فایل دیده شد) · `INFERRED` (استنتاج از کد) · `RECOMMENDED` (پیشنهاد) · `GAP` (نیازمند تصمیم) مشخص شده است. هیچ ادعایی بدون شاهد نوشته نشده.

---

## ۰) نتیجهٔ نهایی در یک نگاه (Executive Verdict)

**پروژه یک «اکوسیستم ۶جزئی» است که هر جزء آن به‌تنهایی زنده و قابل اجراست، اما اجزا به هم «دوخته نشده‌اند» — اتصال‌ها نیمه‌کاره‌اند.**

| زیرسیستم | مسیر | استک | وضعیت واقعی (CONFIRMED) | امتیاز |
|---|---|---|---|---|
| **1. X OS Backend** | `main.py` + `xos_services/` | FastAPI, Pydantic, SQLAlchemy | ✅ ۱۵/۱۵ تست pytest پاس • ۸ روتر • ۱۱ اندپوینت | **۹/۱۰** |
| **2. Express Web Platform** | `web/` | Express 4, Socket.io, JSON-file DB | ✅ ۷۰/۷۰ تست API پاس • ۱۲ روتر • CMS/ERP/OS | **۸/۱۰** |
| **3. Firestore Backend v2** | `backend/` | Express ESM, Firebase Admin, Zod, Vitest | ✅ ۴۴/۴۴ تست پاس (۸ فایل) • ۲۲ Collection | **۷/۱۰** (موازی و بی‌استفاده) |
| **4. Next.js AI Studio** | `ai-studio-web/` | Next 16, React 19, Zustand, Tailwind v4 | ⚠️ بیلد ✅ ولی **۴ سوئیت تست شکست خورده** (۳۷ خطا) | **۵/۱۰** |
| **5. ایجنت RAG فارسی** | `agent.py`,`app.py`,`guard.py`,`ingest.py` | LangGraph, Chroma, Gradio | ⚠️ کد کامل، **اما وابستگی‌ها در `.venv` نصب نیست → قابل اجرا نیست** | **۶/۱۰** |
| **6. اپ اندروید** | `remix-x-studio/` | Kotlin Compose, Room, Hilt, Firebase | ⚠️ کد + wrapper آماده، JDK 17 و Sync تأیید نشده | **۵/۱۰** |

### 🎯 خلاصهٔ صادقانه (۳ جمله)
1. **موتور آماده است، ولی چرخ‌ها به هم وصل نیستند:** سه بک‌اند موازی (FastAPI:8000، Express/JSON:5000، Express/Firestore:5000) و دو سیستم RAG مستقل (TF-IDF در Next.js و Chroma در Python) وجود دارد که هیچ‌کدام هم‌دیگر را نمی‌شناسند.
2. **چت هوش مصنوعی در محیط dev واقعاً کار می‌کند** (Ollama روی `127.0.0.1:11434` فعال + `qwen3:8b` تست شد ✅)، **اما در دیپلوی استاتیک Netlify کاملاً می‌شکند** چون `out/api/` خالی است — هیچ API Route استاتیک export نمی‌شود.
3. **بزرگ‌ترین خطر فنی، یک باگ دادهٔ خاموش است:** ذخیره‌ساز حافظهٔ Next.js مستقیماً در `web/data/store.json` می‌نویسد — همان فایلی که دیتابیس زندهٔ پلتفرم Express است. هر اجرای تست، دیتابیس پلتفرم را آلوده می‌کند (اثبات در §۵-۱).

**حکم:** پروژه از نظر «محتوا و معماری» بالغ است (۸۴ سند حاکمیتی، ۸ هاب، چرخهٔ ۱۵فازی، ۳۰ ایجنت)، ولی از نظر «مهندسی یکپارچگی» در مرحلهٔ MVP ناتمام است. با ۸ فاز متمرکز (§۶) قابل تحویل به تولید می‌شود؛ بدون آن، هر دیپلوی جدید یک نقطهٔ شکست تازه می‌سازد.

---

## ۱) روش ممیزی — چه چیزی واقعاً اجرا و اندازه‌گیری شد

| # | دستور اجراشده | نتیجهٔ عینی |
|---|---|---|
| ۱ | `.venv\Scripts\python.exe -m pytest tests/ -q` | `15 passed, 1 warning in 1.93s` ✅ |
| ۲ | `cd web; node tests/api.test.js` | `Test Results: 70 Passed, 0 Failed` ✅ |
| ۳ | `cd backend; npx vitest run` | `Test Files 8 passed (8) / Tests 44 passed (44)` ✅ |
| ۴ | `cd ai-studio-web; node_modules/.bin/tsx tests/*.test.ts` (۱۶ سوئیت) | **۴ سوئیت شکست خورده:** `orchestrator` (404 مدل)، `routes` (۲ خطا)، `phase14` (T1)، `phase16` (۶ خطا) ❌ |
| ۵ | `curl http://127.0.0.1:11434/api/tags` | مدل‌های موجود: **`qwen3:8b`**, **`hermes3:3b`** — مدل پیش‌فرض کد `qwen2.5:3b-instruct` **موجود نیست** ❌ |
| ۶ | `curl -X POST .../v1/chat/completions -d '{"model":"qwen3:8b"...}'` | پاسخ `200 OK` با `content: "OK."` ✅ (اندپوینت OpenAI-compatible سالم است) |
| ۷ | `git ls-files \| wc` | **۳۸٬۶۰۱ فایل tracked** که **۲۶٬۵۴۰** تای آن `web/node_modules` (۵۴۵ مگابایت) است ❌ |
| ۸ | `ConvertFrom-Json web/data/store.json` | ۲۲ کلید شامل `leads, projects, users(با passwordHash), settings(defaultPasskey), memories` ⚠️ |
| ۹ | `ls ai-studio-web/out/api` | **خالی** — API Route در بیلد استاتیک وجود ندارد ❌ |

---

## ۲) نقشهٔ کامل پروژه — چه چیزی، کجاست، برای چیست

```
XStudio-AntiGravity/                                     (۳۸٬۶۰۱ فایل tracked)
│
├── main.py                      ← [FastAPI entry] create_app() : روترهای HRM/BPM/Knowledge/VideoFactory
├── service_config.py            ← کانفیگ محیطی سرویس (XOS_STORE_BACKEND, DATABASE_URL, SERVER_PORT)
├── config.py                    ← [RAG] اتصال مدل + زنجیرهٔ failover + امبدینگ bge-m3 لوکال
├── agent.py        (۶۰۶ خط)    ← [RAG] گراف LangGraph با ۷ گره: استقلال‌سازی→بازیابی→داوری→بازنویسی→تولید→وب
├── guard.py        (۱۴۶ خط)    ← [RAG] ۳ لایهٔ گاردریل prompt-injection (ورودی/داده/خروجی)
├── app.py          (  ۷۳ خط)    ← [RAG] رابط چت Gradio فارسی RTL
├── ingest.py       (۲۲۵ خط)    ← [RAG] docx → chunk → embed → Chroma
│
├── xos_services/                ← [FastAPI] ۸ روتر: hub, intelligence, knowledge, production, hrm, bpm,
│   ├── store.py                 ←            video_factory, cognitive_router(اختیاری/import-guarded)
│   ├── database.py, db.py, migrate.py  ← SQLAlchemy + مهاجرت SQLite/Postgres + seed ۸ هاب
│   ├── database/ddl.sql         ← DDL تولید (۵ جدول)
│   ├── contracts_5d.py / _qa.py / _workflow.py / _ids.py  ← قراردادهای ثابت (فرمول 5D، ۱۰ Stage Gate، …)
│   └── hrm/ bpm/ knowledge/ video_factory/  ← هر کدام: router.py + schemas.py (+scoring.py)
│
├── web/                         ← [Express v1] پلتفرم وب org (JSON-file DB)
│   ├── server/server.js (۲۱۴)   ← helmet, cors, rateLimit, socket.io, static, ۱۲ روت, SPA fallback
│   ├── server/routes/*.js       ← auth, api, leads, projects, hubs, cms, knowledge, agents, erp, ai, kpi, os
│   ├── server/{db,config,agentMesh,workflowEngine,aiProvider}.js
│   ├── server/middleware/{authMiddleware,validationMiddleware,xosProxy}.js   ← xosProxy → FastAPI:8000
│   ├── public/{index,os,cms,erp}.html + css/ + js/    ← پورتال‌های استاتیک فارسی
│   ├── data/store.json (۲۰۳KB)  ← دیتابیس زنده: ۲۲ کلید (leads, projects, users, memories, …)
│   └── tests/api.test.js        ← ۷۰ تست ✅
│
├── backend/                     ← [Express v2 — Firestore] ES Module + TS
│   ├── src/app.ts, server.ts
│   ├── src/config/{env,firebase,logger,index}.ts
│   ├── src/middleware/{auth,errorHandler,validate,index}.ts    ← Firebase ID Token + RBAC
│   ├── src/models/schemas.ts    ← ۲۲ Zod schema
│   ├── src/routes/{auth,cms,crm,erp,health,index,leads,os,projects}.ts
│   ├── src/services/{base,leads,projects,cms,crm,erp,os}.repository.ts + audit.service + user.service
│   ├── scripts/{seed,migrate-json-to-firestore,backup}.ts
│   └── tests/*.test.ts          ← ۴۴ تست ✅ (vitest)
│
├── ai-studio-web/               ← [Next.js 16 فرانت‌اند اصلی]
│   ├── src/app/(website)/       ← ۱۵ صفحهٔ سایت: /, hubs, nexus, portfolio, academy, store, blog,
│   │                              clients, contact, knowledge, network, venture
│   ├── src/app/(auth)/          ← login, 2fa
│   ├── src/app/dashboard/       ← dashboard, crm, erp, projects, phase0, profile, settings
│   ├── src/app/(ai)/            ← chat, remixer
│   ├── src/app/(cms)/           ← ⚠️ خالی (بدون page.tsx)
│   ├── src/app/api/             ← ai/route.ts, ai/knowledge/route.ts, cms/governance/route.ts
│   ├── src/lib/ai/              ← orchestrator, queryRouter, providerRegistry, qwenLocalProvider,
│   │                              webSearch, bingRssProvider, sourceAttribution, conversationService
│   ├── src/lib/rag/             ← knowledgeBase, documentLoader, chunker, retriever, textSearch
│   ├── src/lib/memory/          ← inMemoryStore ⚠️, memoryManager, memoryStore, types
│   ├── src/lib/security/        ← guard, rbac
│   ├── src/lib/tools/           ← calculator, toolRegistry, toolSelector, webSearchTool
│   ├── src/lib/analytics|audit/ ← analyticsService, auditService
│   ├── src/stores/              ← aiStore, authStore, navigationStore, projectStore (Zustand+persist)
│   ├── src/hooks/               ← ⚠️ خالی
│   ├── tests/                   ← ۱۶ فایل تست (اجرا با `tsx` نه runner) ⚠️
│   ├── next.config.ts           ← static export گزینشی + rewrites به Express:5000 و FastAPI:8000
│   ├── .env.local               ← Firebase keys + NEXT_PUBLIC_API_URL (بدون AI_MODEL/AI_PROVIDER) ⚠️
│   └── out/ → deploy/           ← بیلد استاتیک ۲۰ مسیر (⚠️ بدون api/)
│
├── remix-x-studio/              ← [Android] Kotlin/Compose + Room + Hilt + Retrofit + Firebase
│   ├── app/src/main/java/com/example/remixstudio/{data,auth,cms,local,ui}
│   ├── app/src/test/            ← ۷ فایل تست واحد
│   ├── gradle/ + gradlew.bat + wrapper 8.10.2  ✅ (اصلاح‌شده)
│   └── .github/workflows/android.yml  ← CI: JDK 17 → test → assembleDebug
│
├── Scripts/                     ← ۸۴ سند حاکمیتی MD (بدنهٔ دانش RAG) + ۲ اسکریپت build/serve
├── docs/                        ← ۴ سند فنی: X-Media-OS-Architecture, Hub-Prompt-Templates,
│                                  Execution-Checklist, video-factory
├── .agents/skills/              ← ۷ اسکیل AI: brand, design, design-system, slides, banner-design,
│                                  ui-styling, ui-ux-pro-max  (شامل data/*.csv مرجع طراحی)
├── Skill/                       ← پکیج اسکیل UI/UX اصلی + claude-code frontend-design
├── tests/                       ← ۱۵ تست pytest برای xos_services (+ live_test, smoke_test)
├── .github/workflows/xos-deploy.yml  ← CI: backend-tests + db-migration + docker-build
├── Dockerfile / .dockerignore   ← ایمیج lean با HEALTHCHECK
├── netlify.toml (root)          ← build: node scripts/build-netlify.mjs → publish: deploy/
└── web/netlify.toml             ← publish: public, command: node tests/api.test.js
```

---

## ۳) ماتریس تست و بیلد — سند اثبات

### ۳-۱) سوئیت‌هایی که پاس می‌شوند ✅ (CONFIRMED)

| سوئیت | دستور | نتیجه |
|---|---|---|
| Python X OS | `.venv\Scripts\python.exe -m pytest tests/ -q` | **۱۵/۱۵ پاس** — `test_bpm, test_contracts, test_hrm, test_knowledge, test_video_factory, live_test, smoke_test` |
| Express Platform | `node web/tests/api.test.js` | **۷۰/۷۰ پاس** — شامل `/api/os/*` (id-generator, workflow-matrix, automation-map, rag-pipeline, fastapi-orchestrator, stage-gates, db-triggers) |
| Firestore Backend | `npx vitest run` در `backend/` | **۴۴/۴۴ پاس** در ۸ فایل (`auth, cms, crm, erp, health, os, repository, schemas`) |

### ۳-۲) سوئیت‌های `ai-studio-web` — اجرا با `tsx` (CONFIRMED)

| سوئیت | نتیجه | جزئیات |
|---|---|---|
| `memory.test.ts` | ✅ ۱۴/۱۴ | — |
| `queryRouter.test.ts` | ✅ ۲۳/۲۳ | مسیریابی ۵ حالته |
| `router-rag-integration.test.ts` | ✅ ۱۰/۱۰ | — |
| `sourceAttribution.test.ts` | ✅ ۱۶/۱۶ | Phase 5 — Trust Layer |
| `tools.test.ts` | ✅ ۱۱/۱۱ | Phase 9 — ابزارهای قطعی |
| `webSearch.test.ts` | ✅ ۵/۵ | — |
| `phase10/security.test.ts` | ✅ ۸/۸ | — |
| `phase12/conversation.test.ts` | ✅ ۱۲/۱۲ | Conversation/History |
| `phase13/governance.test.ts` | ✅ ۳۰/۳۰ | RBAC + Governance |
| `providerLayer.test.ts` | ✅ ۱۲/۱۲ | Provider Isolation |
| `orchestrator.test.ts` | ❌ شکست | `AIProviderError: LiteLLM error (404): model 'qwen2.5:3b-instruct' not found` |
| `routes.test.ts` | ❌ ۲۹ پاس / ۲ خطا | `[FAIL] Web returned 0 results via bing-rss` |
| `phase14/memoryPersistence.test.ts` | ❌ T1 | `AssertionError: T1: Create memory persisted` |
| `phase16/workspaceProject.test.ts` | ❌ ۶ خطا | `1. WS create, 2. WS persist, 3. WS reload, 4. WS owner, 5. WS isolation, 6. WS invalid` |

> **نکتهٔ مهم:** هیچ‌یک از این ۱۶ سوئیت با یک `runner` استاندارد اجرا نمی‌شود؛ هر فایل یک اسکریپت مستقل با شمارندهٔ دستی `pass/fail` است و با `npx tsx` اجرا می‌شود. `package.json` این پروژه **هیچ اسکریپت `test` ندارد** و `vitest` در آن نصب نیست. (CONFIRMED)

### ۳-۳) بیلد و دیپلوی

| مورد | وضعیت |
|---|---|
| `ai-studio-web/out/` | ✅ ۲۰ مسیر ساخته شده (`/`, `/hubs`, `/nexus`, `/chat`, `/dashboard`, …) |
| `ai-studio-web/out/api/` | ❌ **خالی** → در دیپلوی استاتیک، `/api/ai` و `/api/ai/knowledge` وجود ندارند |
| `deploy/` | ✅ باندل کامل (Next static + پورتال‌های CSS/JS + api dump) |
| `next.config.ts` → `typescript.ignoreBuildErrors: true` | ⚠️ خطاهای تایپ بیلد را متوقف نمی‌کنند (۲۲ خطای شناخته‌شده در `ROADMAP.md`) |
| `.github/workflows/xos-deploy.yml` | ✅ فقط برای پایتون (۳ job) |
| `.github/workflows/android.yml` | ✅ برای اپ اندروید |
| CI برای `web/` و `backend/` و `ai-studio-web/` | ❌ **وجود ندارد** |

---

## ۴) معماری واقعی جریان داده (بر اساس پورت‌ها و rewrite ها)

```mermaid
graph TB
    subgraph Browser["مرورگر کاربر"]
        NEXT["Next.js :3000 — ۲۰ صفحه"]
        PORTALS["پورتال‌های /os /cms /erp"]
    end

    subgraph Next["ai-studio-web (Next 16)"]
        APPROUTE["/api/ai (Route Handler)<br/>orchestrator → RAG(TF-IDF) + Web(Bing-RSS) + Memory + Tools"]
        REWRITE["next.config.ts rewrites"]
    end

    subgraph Exp["web/ (Express :5000)"]
        E_API["۱۲ روتر /api/*"]
        E_DB[("web/data/store.json<br/>۲۲ کلید")]
        XOSPROXY["middleware/xosProxy"]
    end

    subgraph FS["backend/ (Express :5000 — Firestore)"]
        B_API["۹ روتر + RBAC + Audit"]
        B_DB[("Cloud Firestore<br/>۲۲ Collection")]
    end

    subgraph Fast["xos_services (FastAPI :8000)"]
        F_API["۸ روتر /api/v1/*"]
        F_STORE[("Store پروسه‌ای<br/>یا Postgres")]
    end

    subgraph AI["لایهٔ مدل"]
        OLLAMA["Ollama :11434<br/>qwen3:8b / hermes3:3b"]
        NVIDIA["NVIDIA Build (free)<br/>kimi-k3, gpt-oss-120b, …"]
    end

    NEXT --> APPROUTE
    NEXT --> REWRITE
    NEXT -.->|NEXT_PUBLIC_API_URL=:3000/api| NEXT
    REWRITE -->|/api/leads, projects, hubs, cms,<br/>knowledge, agents, erp, health| E_API
    REWRITE -->|/api/v1/* , /health| F_API
    E_API --> E_DB
    E_API --> XOSPROXY --> F_API
    F_API --> F_STORE
    APPROUTE -->|AI_ENDPOINT| OLLAMA
    PORTALS --> E_API
    B_API --> B_DB
    OLLAMA -.->|موجود نیست: qwen2.5:3b-instruct| APPROUTE
```

### ۴-۱) تناقض‌های معماری (بحرانی — CONFIRMED)

| # | تناقض | شاهد |
|---|---|---|
| **A** | **دو بک‌اند Express هم‌پورت** — `web/server/server.js` (CommonJS، JSON-file) و `backend/src/server.ts` (ESM، Firestore) هر دو روی **:5000** تنظیم شده‌اند | `backend/.env.example` → `PORT=5000` · `start-all.bat` → `PORT=5000` برای `web/` |
| **B** | **دو منبع حقیقت داده** — `web/data/store.json` vs Cloud Firestore. `backend/scripts/migrate-json-to-firestore.ts` برای همین مهاجرت نوشته شده ولی **اجرا نشده** | وجود فایل مهاجرت + ۵۱ فایل تغییریافتهٔ کامیت‌نشده |
| **C** | **دو موتور RAG مستقل** — `ai-studio-web` با TF-IDF روی `Scripts/*.md` (۱۳۴ سند / ۳٬۴۲۰ chunk / ۸۹ منبع) و `agent.py` با Chroma + bge-m3 | لاگ `[XStudio RAG] Local KB built in 324ms. (134 docs, 3420 chunks, 89 sources, 0 warnings)` |
| **D** | **دو مسیر مدل موازی** — `config.py` (NVIDIA Build + زنجیرهٔ failover) و `qwenLocalProvider.ts` (Ollama مستقیم) | `config.py::call()` در برابر `qwenLocalProvider.generate()` |
| **E** | **rewrite های ناقص Next.js** — `/api/auth` (ورود!)، `/api/kpi`، `/api/os`، `/api/ai` هیچ rewrite ندارند، ولی Express هر سه را سرو می‌کند | `next.config.ts` فقط ۸ مسیر را proxy می‌کند |
| **F** | **شکل پاسخ ناسازگار** — `web/` آرایهٔ خام برمی‌گرداند (`GET /api/leads → [...]`)؛ `backend/` wrapper برمی‌گرداند (`{success, data, pagination}`)؛ صفحات Next.js منتظر آرایهٔ خام‌اند | `leadsRoutes.js:10 res.json(db.data.leads)` · `deep_analysis.md §1-3` |

---

## ۵) نواقص و گلوگاه‌ها — اولویت‌بندی‌شده با راه‌حل دقیق

### 🔴 P0 — مسدودکننده (بدون رفع این‌ها دیپلوی امن ممکن نیست)

#### P0-1) باگ دادهٔ خاموش: ذخیره‌ساز حافظهٔ Next.js در دیتابیس زندهٔ Express می‌نویسد
**شاهد (CONFIRMED):** در `ai-studio-web/src/lib/memory/inMemoryStore.ts` خطوط ۱۹–۲۱:

```ts
function getStoreFilePath(): string {
  return path.resolve(process.cwd(), '../web/data/store.json');
}
```

و در متد `saveToDisk()` (خط ۱۲۵) کل فایل بازنویسی می‌شود:
```ts
store.memories = [...this.memories.values()];
fs.writeFileSync(filePath, JSON.stringify(store, null, 2), 'utf8');
```

**اثر مخرب (اندازه‌گیری‌شده):** `web/data/store.json` واقعاً شامل کلید `memories` با ۹+ رکورد است که از اجرای تست‌ها اضافه شده — در حالی که همین فایل شامل `users` (با `passwordHash`)، `settings` (با `defaultPasskey=xstudio2026`)، `invoices`، `contracts`، `leads` و `projects` است. یعنی:
- هر اجرای تست، دیتابیس پلتفرم را تغییر می‌دهد (فایل tracked گیت: `M web/data/store.json`).
- `saveToDisk` کل فایل را با `JSON.stringify` بازنویسی می‌کند → ریسک از دست رفتن داده اگر سرور Express هم‌زمان بنویسد.
- **علت ریشه‌ای شکست T1 در `phase14` و ۶ خطای `phase16` همین است:** `count()` تعداد رکوردهای ذخیره‌شدهٔ قبلی را برمی‌گرداند، نه `1`.

**راه‌حل:**
```ts
function getStoreFilePath(): string {
  // مسیر اختصاصی حافظهٔ AI — جدا از دیتابیس پلتفرم Express
  return process.env.AI_MEMORY_STORE_PATH
    ?? path.resolve(process.cwd(), '.ai-memory/memories.json');
}
```
سپس `fs.mkdirSync(path.dirname(filePath), { recursive: true })` قبل از نوشتن، افزودن `ai-studio-web/.ai-memory/` به `.gitignore`، و حذف کلید `memories` از `web/data/store.json` + انتقال آن به مسیر جدید.

---

#### P0-2) `node_modules` کامیت‌شده — ۲۶٬۵۴۰ فایل / ۵۴۵ مگابایت
**شاهد (CONFIRMED):** `git ls-files web/node_modules` = **۲۶٬۵۴۰ فایل** · کل tracked = **۳۸٬۶۰۱** · حجم `web/node_modules` = **۵۴۵ MB**.

`.gitignore` خط ۲۱ عبارت `node_modules/` را دارد، **اما `.gitignore` فایل‌های قبلاً tracked را حذف نمی‌کند.** در نتیجه ~۶۹٪ مخزن باینری بی‌ارزش است.

**راه‌حل:**
```powershell
git rm -r --cached web/node_modules
git rm -r --cached remix-x-studio/.gradle
git rm -r --cached xos_migration.db
git commit -m "chore(repo): untrack node_modules/.gradle/db artifacts"
```

---

#### P0-3) واگرایی پیکربندی مدل — چت در محیط dev با ۴۰۴ می‌شکند
**شاهد (CONFIRMED):** `qwenLocalProvider.ts:59` پیش‌فرض را `'qwen2.5:3b-instruct'` می‌گذارد و `start-all.bat` هم همین را تبلیغ می‌کند. اما `curl http://127.0.0.1:11434/api/tags` نشان می‌دهد Ollama فقط `qwen3:8b` و `hermes3:3b` را دارد. نتیجه: `orchestrator.test.ts` با `404 model 'qwen2.5:3b-instruct' not found` می‌افتد و **`/api/ai` برای همهٔ پرسش‌های X Studio شکست می‌خورد**.

**راه‌حل (بدون تغییر کد — فقط env):** یک `ai-studio-web/.env.local` با:
```env
AI_PROVIDER=qwen-local
AI_ENDPOINT=http://127.0.0.1:11434/v1/chat/completions
AI_MODEL=qwen3:8b
AI_TIMEOUT_MS=180000
```
همچنین `next.config.ts` و `start-all.bat` را هم‌زمان به‌روز کنید تا واگرایی تکرار نشود.

> ⚠️ نکته: `qwen3:8b` قابلیت `thinking` دارد و فیلد `reasoning` را هم برمی‌گرداند (در تست ما ۱۵۵ توکن «فکر» قبل از «OK.»). برای چت سریع‌تر یا `/no_think` بگذارید یا `hermes3:3b` را انتخاب کنید.

---

#### P0-4) نبود runner تست و شکست `routes.test.ts`
**شاهد (CONFIRMED):** `ai-studio-web/package.json` هیچ اسکریپت `test` ندارد؛ `vitest` نصب نیست. ۲ خطای `routes.test.ts` (`Web returned 0 results via bing-rss`) ناشی از وابستگی به شبکهٔ خارجی است.

**راه‌حل:** افزودن `scripts/test`: `node scripts/run-tests.mjs` که همهٔ `tests/**/*.test.ts` را با `tsx` اجرا و کدهای خروجی را تجمیع می‌کند + افزودن provider دوم جست‌وجوی وب و تبدیل شکست شبکه به حالت `DEGRADED` به‌جای `FAIL`.

---

### 🟠 P1 — یکپارچگی و انسجام

| # | نقص | شاهد | راه‌حل |
|---|---|---|---|
| **P1-1** | `src/app/(cms)/` خالی — بدون `page.tsx` | پوشهٔ خالی (CONFIRMED) | ساخت `(cms)/page.tsx` تغذیه‌شده از `/api/cms/*` |
| **P1-2** | `src/hooks/` خالی — صفحات مستقیم `fetch` می‌زنند | `crm/page.tsx:24`, `ProjectsDashboard.tsx:50` | پیاده‌سازی `useLeads/useProjects/useERP/useHubs` روی یک `apiClient` واحد |
| **P1-3** | `fetch` بدون هدر `Authorization` در صفحات محافظت‌شده | `deep_analysis.md §1` | interceptor که `await user.getIdToken()` را تزریق کند |
| **P1-4** | وابستگی‌های ایجنت فارسی RAG نصب نیست | `.venv/Lib/site-packages` فقط `fastapi, uvicorn, pydantic, sqlalchemy, pytest` دارد؛ `langgraph/chromadb/gradio` **غایب** | `pip install -r requirements.txt` |
| **P1-5** | هیچ CI برای سه پروژهٔ Node | `.github/workflows/` فقط python + android | افزودن job برای `web/`, `backend/`, `ai-studio-web/` |
| **P1-6** | `/api/auth`, `/api/kpi`, `/api/os` rewrite ندارند → ورود می‌شکند | grep روی `next.config.ts` | افزودن ۳ rewrite |
| **P1-7** | دیپلوی استاتیک، API را از دست می‌دهد | `out/api/` خالی | خروج از `output:'export'` یا Netlify Functions |
| **P1-8** | `backend/` بی‌استفاده و موازی است | ۴۴ تست پاس ولی هیچ فرانت‌اندی وصل نیست | تصمیم `GAP`: مهاجرت کامل یا آرشیو |

### 🟡 P2 — بدهی فنی، امنیت و بهداشت مخزن

| # | مورد | شاهد (CONFIRMED) | اقدام |
|---|---|---|---|
| **P2-1** | اسرار و هش‌های رمز در مخزن | `web/data/store.json` شامل `passwordHash` bcrypt برای `usr-1/2/3` و `defaultPasskey=xstudio2026` · `.env.local` شامل Firebase API Key · `INTEGRATION_GUIDE.md` شامل همان کلید | چرخش کلیدها، انتقال passkey به env، افزودن `store.json` به `.gitignore`، افزودن ابزار `gitleaks` به CI |
| **P2-2** | `ignoreBuildErrors: true` | `next.config.ts:13` | حذف تدریجی: `npm run type-check` را در CI اجباری کنید |
| **P2-3** | ۲۰+ فایل لاگ/خروجی در ریشهٔ مخزن | `build.log, build_check.log, ..., typecheck-out.txt, t9_out.txt, rt_scenarios.log, sec_scan.log` | انتقال به `artifacts/` یا حذف |
| **P2-4** | دو `netlify.toml` با تنظیمات ناسازگار | ریشه (`publish=deploy`) در برابر `web/netlify.toml` (`publish=public`) | انتخاب یکی (پیشنهاد: ریشه‌ای) و حذف دیگری |
| **P2-5** | `qwenLocalProvider` از LiteLLM حرف می‌زند ولی Ollama را صدا می‌زند | کامنت‌های فایل + پیام خطا `LiteLLM error (...)` | یکسان‌سازی نام‌گذاری و پیام‌های خطا برای دیباگ‌پذیری |
| **P2-6** | `.env.local` با خط اول ادغام‌شده | خط ۱: `# Studio X Universal - Frontend Environment Configuration# Express API Gateway` | اصلاح قالب فایل |
| **P2-7** | پراکندگی مستندات | ۸۴ MD در `Scripts/` + ۴ در `docs/` + ۳ گزارش در ریشه + `ai-studio-web/ROADMAP.md` | ساخت `docs/00-INDEX.md` و ارجاع متقابل؛ حفظ `Scripts/` به‌عنوان بدنهٔ RAG |
| **P2-8** | تست‌های زندهٔ `tests/live_test.py` وابسته به بوت uvicorn | فقط در CI پایتون اجرا می‌شود | افزودن `pytest -m live` و مستندسازی |

---

## ۶) نقشهٔ راه فاز به فاز (Phase 17 → Phase 26) با معیار پذیرش

> **قاعدهٔ حاکم (از `ROADMAP.md` خودِ پروژه):** «هر بخشی که برچسب PHASE-2/PHASE-3 دارد فقط بعد از تثبیت MVP ساخته شود» — این گزارش هم به همان قاعده پایبند است.

### 🧱 Phase 17 — Stabilization & Integrity (۳–۵ روز) — **اولویت مطلق**
| تسک | فایل‌ها | معیار پذیرش (DoD) |
|---|---|---|
| جداسازی مسیر حافظهٔ AI | `src/lib/memory/inMemoryStore.ts` | `phase14` و `phase16` **۱۰۰٪ پاس**؛ `web/data/store.json` دیگر تغییر نمی‌کند |
| اصلاح مدل فعال | `.env.local`, `next.config.ts`, `start-all.bat`, `qwenLocalProvider.ts` | `orchestrator.test.ts` پاس شود؛ `POST /api/ai` پاسخ ۲۰۰ با محتوای فارسی بدهد |
| افزودن runner تست | `ai-studio-web/scripts/run-tests.mjs` + `package.json` | `npm test` همهٔ ۱۶ سوئیت را اجرا و کد خروجی درست بدهد |
| پاک‌سازی مخزن | `.gitignore`, `git rm --cached` | `git ls-files \| count` از ۳۸٬۶۰۱ به < ۱۲٬۰۰۰ برسد؛ clone زیر ۶۰ ثانیه |
| CI سه‌گانه | `.github/workflows/ci-node.yml` | هر PR سه بک‌اند را تست کند |

### 🔌 Phase 18 — Unified API Client & Auth (۴–۶ روز)
| تسک | فایل‌ها | DoD |
|---|---|---|
| کلاینت واحد | `src/lib/apiClient.ts` (جدید) | یک مسیر واحد با تزریق خودکار `Authorization` و parse کردن **هر دو** شکل پاسخ (خام و wrapper) |
| حذف دوگانگی | حذف `api.ts` و `apiBridge.ts` | هیچ `fetch('/api/...')` مستقیم در `src/app/**` نماند (تست grep در CI) |
| هوک‌ها | `src/hooks/{useLeads,useProjects,useERP,useHubs,useCRM}.ts` | هر صفحه فقط از هوک استفاده کند |
| تکمیل rewrite | `next.config.ts` | `/api/auth`, `/api/kpi`, `/api/os` هم proxy شوند + تست `curl` روی همه |
| ورود واقعی | `(auth)/login/page.tsx` + `authStore` | ورود با Firebase → توکن → فراخوانی موفق `/api/projects` محافظت‌شده |

### 🧩 Phase 19 — CMS & Workspace Completion (۳–۵ روز)
| تسک | فایل‌ها | DoD |
|---|---|---|
| صفحهٔ CMS | `src/app/(cms)/page.tsx` + `components/cms/*` | CRUD روی `cms_schemas`/`cms_records` با تأیید passkey |
| Workspace/Project | `src/lib/workspace/*` + `stores/projectStore.ts` | `phase16` + تست‌های جدید A/B isolation پاس |
| پروفایل و تنظیمات | `dashboard/profile`, `dashboard/settings` | اتصال به `/api/auth/me` و `/api/os/settings` |

### 🎯 Phase 20 — Persistence Decision (۲–۴ روز) — تصمیم معماری `GAP`
| گزینه | توضیح | توصیه |
|---|---|---|
| **A** | Firestore (مهاجرت با `backend/scripts/migrate-json-to-firestore.ts`) | ✅ اگر Firebase در دسترس است (پروژه `high-wave-3mbw7` موجود است) |
| **B** | Postgres (DDL موجود در `xos_services/database/ddl.sql`) | ✅ اگر استقرار داخلی/آفلاین هدف است |
| **C** | حفظ JSON-file + قفل‌گذاری | ⚠️ فقط برای دمو |
| **اقدام فوری در هر گزینه** | آرشیو یا ادغام `web/` و `backend/` در یک سرویس | حذف تناقض هم‌پورتی :5000 |

### 🎨 Phase 21 — Copy & Content OS (۵–۸ روز) → جزئیات کامل در §۷
### 🤖 Phase 22 — AI Ops & Model Routing (۳–۵ روز) → جزئیات کامل در §۸
### 📱 Phase 23 — Android Parity (۵–۷ روز) — Sync گِریدل با JDK 17، اتصال به همان API
### 🚀 Phase 24 — Production Deploy (۳–۵ روز) — Netlify + Functions، دامنه، Firebase Auth Domains، مانیتورینگ
### 📈 Phase 25 — Analytics & Knowledge Capture Loop (۵ روز) — چرخهٔ ۱۵فازی: Analytics → Knowledge Capture
### 🏛️ Phase 26 — Governance & Hardening (پایدار) — RBAC کامل، Audit، rate-limit، backup خودکار

---

## ۷) برنامه و مسیر توسعهٔ Copywriting (نظام محتوایی X Studio)

### ۷-۱) تعریف مسئله
پروژه در حال حاضر **بدنهٔ دانش دارد ولی نظام تولید محتوا ندارد.** ۸۴ سند حاکمیتی در `Scripts/` به‌عنوان کورپوس RAG ایندکس می‌شود (۱۳۴ سند / ۳٬۴۲۰ chunk، CONFIRMED) و `docs/X-Hub-Prompt-Templates.md` قالب پرامپت هر هاب را تعریف کرده، **اما هیچ لایه‌ای بین «سند حاکمیتی» و «کپی منتشرشده» وجود ندارد.** نه صف تولید، نه گیت برند، نه تقویم محتوا، نه اتصال به CMS.

### ۷-۲) معماری پیشنهادی «Content OS» — ۹ مرحله‌ای
```
[1] BRIEF            → ورودی ساختاریافته (هاب، هدف، کانال، مخاطب، KPI)
        │            فایل: src/lib/content/brief.ts + اسکیمای cms_schemas.content_brief
        ▼
[2] RESEARCH (RAG)   → retrieveXStudioKnowledge(brief) روی Scripts/*.md
        │            خروجی: ۵–۸ قطعه با منبع (title, section, score)
        ▼
[3] ANGLE & HOOK     → پرامپت «زاویه و قلاب» → انتخاب ۳ زاویهٔ برنده
        │            اعتبارسنجی: آیا هر زاویه منبع دارد؟ (sourceAttribution.ts)
        ▼
[4] DRAFT            → پرامپت تولید کپی (قالب §۷-۴) → متن فارسی + نسخهٔ EN
        ▼
[5] BRAND GUARD      → چک‌لیست زبان و لحن + اسکن کلمات ممنوعه + guard.paksazi_dade
        │            فایل: src/lib/content/brandGuard.ts
        ▼
[6] QA SCORECARD     → نمره‌دهی ۵بعدی محتوا (وضوح، وفاداری به برند، ارزش خبری،
        │            فراخوان، انطباق حقوقی) — آستانهٔ عبور ۸۰
        ▼
[7] HUMAN REVIEW     → تأیید انسانی (Stage Gate) — ثبت در auditService
        ▼
[8] PUBLISH          → CMS (cms_records) + کانال‌ها (وب/اینستاگرام/لینکدین/خبرنامه)
        ▼
[9] ANALYTICS → KNOWLEDGE CAPTURE
                     متن برنده → سند جدید در Scripts/ → ایندکس RAG (حلقه بسته)
```

**نکتهٔ کلیدی (RECOMMENDED):** مرحلهٔ ۹ همان «چارچوب فاز ۱۳ — Knowledge Capture & Evolution» در `docs/X-Media-OS-Architecture.md` است. با اتصال خروجی Analytics به `reloadKnowledgeBase()`، سیستم بعد از هر کمپین **خودآموز** می‌شود — این تنها راه کاهش دائمی «هزینهٔ ادراکی» برند است.

### ۷-۳) قالب‌های محتوا (Deliverable Matrix)
| نوع محتوا | کانال | طول هدف | منبع دانش | قالب پرامپت |
|---|---|---|---|---|
| Landing Copy | وب | ۳۰۰–۶۰۰ کلمه | Brand Guidelines, L4-Service Architecture | Headline + Sub + 3 Proof + CTA |
| صفحهٔ هاب | `/hubs/[hub]` | ۵۰۰–۹۰۰ | X-Master-Document-Part5-Hubs | Value Prop + Process + Cases |
| پست شبکهٔ اجتماعی | اینستاگرام/لینکدین | ۸۰–۲۲۰ کاراکتر | OKR + Marketing Calendar | Hook / Insight / CTA |
| Case Study | وب + PDF | ۸۰۰–۱٬۵۰۰ | Portfolio + Analytics | Challenge→Approach→Impact |
| ایمیل/خبرنامه | Email | ۱۵۰–۳۰۰ | SF Newsletter | Subject A/B + Body |
| اسکریپت ویدیو | X Media | ۱۰۰–۳۰۰ ثانیه | X-Hub-Prompt-Templates | Hook/Beat/Turn/Payoff |
| Copy فروش | Landing + Store | ۲۰۰–۵۰۰ | Package Comparator | Objection→Proof→Offer |
| SOP/پلی‌بوک | داخلی | آزاد | SLA + Project Handbook | Context→Steps→Gate |

### ۷-۴) قالب پرامپت کپی (فارسی — آمادهٔ استفاده)
```
نقش: کپی‌رایتر ارشد X Studio. زبان: فارسی‌فصیح، لحن: {لحن از Brand Book}.
قاعدهٔ مطلق: فقط از «کانتکست» زیر استفاده کن. اگر دادهٔ کافی نیست،
صریح بنویس «این مورد در پایگاه دانش X Studio موجود نیست» و از خودت نساز.

=== کانتکست (X Studio Knowledge) ===
{چانک‌های بازیابی‌شده با عنوان و بخش}

=== BRIEF ===
هاب: {hub} | هدف: {objective} | مخاطب: {audience}
کانال: {channel} | KPI: {kpi} | محدودیت: {constraints}

=== خروجی مورد نیاز ===
1) سه زاویهٔ متفاوت با ذکر «قلاب» هر کدام
2) متن نهایی (حداکثر {wordCount} کلمه) در ۳ بلوک: قلاب / بدنه / فراخوان
3) برای هر ادعا، منبعش را در قالب [سند: عنوان → بخش] ذکر کن
4) سه عنوان جایگزین (Headline/Subject)
5) هشدار: هر جمله‌ای که منبع ندارد را با «[بدون منبع]» علامت بزن
```

### ۷-۵) ابزارهای پیشنهادی کپی‌رایتینگ

| رده | ابزار | چرا | هزینه |
|---|---|---|---|
| **موتور اصلی تولید** | **Ollama لوکال (`qwen3:8b`)** — از قبل نصب و تست‌شده ✅ | بدون ریت‌لیمیت، بدون تحریم، فارسی قابل قبول، حریم خصوصی کامل | رایگان |
| **موتور کیفیت-بالا (رایگان)** | **NVIDIA Build** — از قبل در `config.py` سیم‌کشی شده ✅ (`moonshotai/kimi-k3`, `openai/gpt-oss-120b`, `minimaxai/minimax-m3`) | کیفیت نزدیک به مدل‌های گران، با زنجیرهٔ failover آماده | رایگان (لایهٔ رایگان، ~۴۰ req/min) |
| **موتور رایگان ابری** | **OpenRouter** با `openrouter/free` یا `openai/gpt-oss-120b:free` | دسترسی بدون کارت اعتباری، OpenAI-compatible | رایگان | 
| ویرایش و لحن فارسی | **خودنویس (khodnevisai.com)** | ابزار بومی فارسی برای بازنویسی | رایگان/فریمیوم (نیازمند بررسی) |
| ویرایش و لحن فارسی | **اُکیان (okian.ai)** | بازنویسی و خلاصه‌سازی فارسی | فریمیوم (نیازمند بررسی) |
| تولید کپشن و کمپین | **Athina (athina.app)** | راهنمای تخصصی کپیِ تبلیغاتی فارسی | فریمیوم (نیازمند بررسی) |
| چندزبانه (FA↔EN) | **DeepL + Rytr** | ترجمه و بازنویسی انگلیسی | فریمیوم |
| SEO فارسی | **Google Keyword Planner + یک ابزار بومی** | حجم جست‌وجوی فارسی | رایگان |
| بازبینی برند | `.agents/skills/brand` + `references/voice-framework.md` | چارچوب لحن و پیام‌رسانی **درون مخزن موجود است** ✅ | رایگان |
| گرافیک و بنر | `.agents/skills/banner-design`, `slides`, `design`, `design-system` | ۷ اسکیل آفلاین نصب‌شده در `.agents/skills/` ✅ | رایگان |
| اتوماسیون و تصویرسازی | **n8n / Make** (self-host) + **ComfyUI** لوکال | جریان تولید خودکار | خود-میزبان: رایگان |

> ⚠️ **هشدار (GAP):** ابزارهای بومی فارسی مانند خودنویس/اُکیان/آثینا در محیط شما **تأیید نشده‌اند** (دسترسی شبکه در شرایط فیلترینگ متغیر است). توصیهٔ عملی: ستون فقرات را روی **Ollama لوکال + NVIDIA Build** بگذارید که هر دو در همین پروژه تست شده‌اند، و ابزارهای بومی را فقط به‌عنوان «لایهٔ صیقل نهایی» اختیاری نگه دارید.

### ۷-۶) KPI های نظام محتوا
| شاخص | هدف ۹۰ روز اول | منبع اندازه‌گیری |
|---|---|---|
| نرخ عبور از Brand Guard در پاس اول | ≥ ۷۵٪ | `brandGuard` لاگ |
| میانگین امتیاز QA محتوا | ≥ ۸۵ | `auditService` |
| زمان چرخهٔ Brief→Publish | از ۳ روز به < ۴ ساعت | `analyticsService` |
| سهم محتوای دارای منبع (cite rate) | ۱۰۰٪ | `sourceAttribution` |
| سند جدید ثبت‌شده در Knowledge Capture | ≥ ۱۲ در ۹۰ روز | شاخص `Scripts/` + `knowledge_records` |
| نرخ تعامل (نسبت به بیس‌لاین) | +۴۰٪ | Analytics کانال |

---

## ۸) تکمیل کدنویسی با مدل «کلاس اپوس» اما رایگان — پیکربندی عملی

### ۸-۰) چرا این پروژه از قبل بهترین گزینه را دارد
پروژه **دو موتور رایگان آماده و تست‌شده** در اختیار دارد که هیچ‌کدام هزینه یا محدودیت تحریم ندارند:

| مسیر | وضعیت در پروژه | مزیت | محدودیت |
|---|---|---|---|
| **Ollama لوکال** | ✅ فعال روی `:11434` با `qwen3:8b` و `hermes3:3b` (تست‌شده با curl → ۲۰۰ OK) | بدون ریت‌لیمیت، آفلاین، خصوصی | نیاز به GPU/رم؛ کیفیت ۸B پایین‌تر از کلاس Opus |
| **NVIDIA Build (free tier)** | ✅ سیم‌کشی‌شده در `config.py` با زنجیرهٔ failover و backoff نمایی؛ مدل‌ها در `.env.txt`: `moonshotai/kimi-k3` (اصلی)، `openai/gpt-oss-120b`، `minimaxai/minimax-m3` (پشتیبان)، `nvidia/nemotron-3-nano-30b-a3b` (سریع) | کیفیت نزدیک به مدل‌های فرانتیر، رایگان | ~۴۰ درخواست/دقیقه، نیاز به `NVIDIA_API_KEY` |

> **نتیجهٔ عملی:** برای «کدنویسی با کیفیت اپوس به‌صورت رایگان»، نیازی به ابزار جدید نیست — فقط باید **زنجیرهٔ `config.call()` موجود در `config.py` را در ابزار کدنویسی (Cline/OpenCode) به‌عنوان provider معرفی کنید.** این دقیقاً همان کاری است که فایل آماده انجام می‌دهد (retry + failover + جلوگیری از کرش).

### ۸-۱) پلکان پیشنهادی (Tier ladder) — از رایگان به نزدیک-اپوس

| Tier | مدل / سرویس | شناسهٔ دقیق | اعتبار (زمان ممیزی) | کاربرد |
|---|---|---|---|---|
| **T0 — لوکال، رایگان مطلق** | Qwen3 8B (نصب‌شده) | `qwen3:8b` | ✅ تست شد | بازنویسی، تست، مستندسازی، کامیت‌مسیج |
| T0 | Hermes 3 3B (نصب‌شده) | `hermes3:3b` | ✅ در لیست Ollama | کارهای سریع و ارزان |
| T0+ | Qwen3-Coder 30B-A3B (خودمیزبان، Apache-2.0) | `qwen3-coder:30b` (کش کنید) | منابع ۲۰۲۶: «بهترین کدری که روی یک GPU ۲۴GB جا می‌شود (۱۷–۲۲GB در 4-bit)» | رفرکتور کامل کد |
| **T1 — رایگان ابری** | NVIDIA Build (از قبل متصل) | `moonshotai/kimi-k3`, `openai/gpt-oss-120b`, `minimaxai/minimax-m3` | ✅ در `.env.txt` پروژه | تولید کد چندفایلی، معماری |
| **T2 — رایگان ابری (OpenRouter)** | GPT-OSS 120B | `openai/gpt-oss-120b:free` | منابع ۲۰۲۶: «بهترین مدل کدنویسی رایگان OpenRouter» (Apache-2.0، ~۳۶ tok/s) | کارهای پیچیدهٔ یک‌شات |
| T2 | Cohere North Mini Code | `cohere/north-mini-code:free` | منابع ۲۰۲۶: «سریع‌ترین» (۶۹ tok/s، ۲۵۶K context) | تکرار سریع، اسکریپت |
| T2 | روتر رایگان | `openrouter/free` | مستندات رسمی OpenRouter | آزمایش بدون مدیریت مدل |
| **T3 — نزدیک-اپوس، ارزان (نه رایگان)** | GLM 5.2 (MIT، ۷۴۴B MoE) | `z-ai/glm-5.2` | منابع ۲۰۲۶: `$0.98/$3.08` به‌ازای ۱M توکن · Terminal-Bench 2.1 = ۸۱.۰ · SWE-bench Pro = ۶۲.۱ | کارهای سخت معماری/دیباگ |
| T3 | Qwen 3.7 Max | `qwen/qwen3.7-max` | `$1.25/$3.75` (پروموشن ۵۰٪) · SWE-Pro ۶۰.۶ | تسک‌های agentic طولانی |

> **مقایسهٔ هزینهٔ صریح:** یک جلسهٔ کدنویسی معمولاً ۵۰–۱۰۰ هزار توکن است. با GLM 5.2 حدود **۵ تا ۱۵ سنت** و با Qwen3.7 Max حدود ۱۰–۲۰ سنت؛ در حالی که همان حجم کار روی Claude Opus **۷ تا ۱۵ دلار** است. یعنی GLM 5.2 با ~۱٪ هزینه، عملاً «کلاس اپوس» را ارائه می‌دهد. (منابع: مقالات مقایسهٔ سپتامبر ۲۰۲۶)

### ۸-۲) پیاده‌سازی عملی — سه گام

**گام ۱ — Ollama به‌عنوان provider لوکال (رایگان، بدون کلید):**
```env
# ai-studio-web/.env.local
AI_PROVIDER=qwen-local
AI_ENDPOINT=http://127.0.0.1:11434/v1/chat/completions
AI_MODEL=qwen3:8b
AI_TIMEOUT_MS=180000
```

**گام ۲ — NVIDIA Build به‌عنوان provider رایگان دوم (در `config.py` از قبل آماده است):**
```env
# .env  (در ریشه، از .env.txt کپی کنید)
NVIDIA_API_KEY=nvapi-xxxxxxxxxxxxxxxx
NVIDIA_BASE_URL=https://integrate.api.nvidia.com/v1
GEN_MODEL=moonshotai/kimi-k3
GEN_FALLBACKS=openai/gpt-oss-120b,minimaxai/minimax-m3
FAST_MODEL=nvidia/nemotron-3-nano-30b-a3b
FAST_FALLBACKS=google/diffusiongemma-26b-a4b-it
EMBED_MODEL=BAAI/bge-m3
```

**گام ۳ — یک provider جدید در `providerRegistry.ts` برای زنجیرهٔ failover (RECOMMENDED):**
الگوی درست ساخت این provider **از قبل در تست Phase 6 اثبات شده** است (`setAIProvider(new MockProvider())` بدون هیچ تغییری در لایهٔ اپلیکیشن کار کرد — ۱۲/۱۲ پاس):
```ts
// src/lib/ai/nvidiaProvider.ts  (جدید)
export class NvidiaBuildProvider implements AIProvider {
  readonly id = 'nvidia-build';
  readonly name = 'NVIDIA Build (free tier, OpenAI-compatible)';
  readonly capabilities: AICapability[] = ['text', 'reasoning', 'long-context'];
  async generate(req: AIRequest): Promise<AIResponse> {
    // endpoint: process.env.NVIDIA_BASE_URL + '/chat/completions'
    // model   : process.env.GEN_MODEL (پیش‌فرض moonshotai/kimi-k3)
    // خطای 429 → AIProviderError(status 429) و اجازهٔ fallback به qwen-local
  }
}
// سپس: registerProvider('nvidia-build', NvidiaBuildProvider)
// و در providerRegistry: زنجیرهٔ primary → fallback
```

### ۸-۳) مدل مناسب برای «کدنویسی کل پروژه» — توصیهٔ نهایی
| سناریو | انتخاب | دلیل |
|---|---|---|
| کار روزمره، بدون هزینه، بدون اینترنت | **`qwen3:8b` روی Ollama** | در همین محیط تست و تأیید شد ✅ |
| رفرکتور سنگین، دیباگ ریشه‌ای، طراحی معماری | **`openai/gpt-oss-120b:free`** (OpenRouter) یا **`moonshotai/kimi-k3`** (NVIDIA Build) | رایگان؛ بهترین خروجی در آزمون‌های ۲۰۲۶ |
| تسک‌های چندساعته و agentic (مثل اتصال CMS، مهاجرت Firestore) | **`z-ai/glm-5.2`** (پرداختی ~۵–۱۵ سنت/جلسه) | نزدیک‌ترین چیز به Opus با ~۱٪ قیمت |
| آفلاین کامل با GPU ۲۴GB | **Qwen3-Coder 30B-A3B** | بهترین کدری که خودتان مالکش می‌شوید (Apache-2.0) |
| ابزار کدنویسی | **Cline (همین افزونه)** یا **OpenCode** (متن‌باز، provider-agnostic) | هر دو با endpoint سازگار OpenAI کار می‌کنند |
| سیاست ریت‌لیمیت | سه لایه: لوکال → NVIDIA → OpenRouter | با `config.call`-style backoff (۴s → ۸s → ۱۶s) که در `config.py` پیاده شده |

> ⚠️ **توصیهٔ بحرانی:** هرگز پروژه را به یک provider تک وابسته نکنید. `config.py` قبلاً الگوی صحیح را نشان داده است: **`max_retries=0` در کلاینت + مدیریت retry خودتان + زنجیرهٔ مدل**. همین الگو را به `providerRegistry.ts` منتقل کنید تا قطعی سرویس (که در شرایط شبکهٔ ایران بسیار محتمل است) باعث توقف توسعه نشود.

---

## ۹) ۷ روز اول — چک‌لیست عملیاتی دقیق (کپی-پیست)

### روز ۱ — تثبیت داده و حافظه (P0-1)
```powershell
cd c:\Users\Mohan\Documents\XStudio-AntiGravity

# ۱. مسیر حافظهٔ AI را جدا کنید (ویرایش inMemoryStore.ts — بخش getStoreFilePath)
# ۲. کلید memories را از دیتابیس پلتفرم حذف کنید:
$db = Get-Content web/data/store.json -Raw | ConvertFrom-Json
$db.PSObject.Properties.Remove('memories')
$db | ConvertTo-Json -Depth 20 | Set-Content web/data/store.json -Encoding utf8

# ۳. تست‌ها را اجرا و تأیید کنید:
cd ai-studio-web
node_modules\.bin\tsx.cmd tests\phase14\memoryPersistence.test.ts
node_modules\.bin\tsx.cmd tests\phase16\workspaceProject.test.ts
```
**معیار پایان روز:** هر دو سوئیت پاس + `git status` دیگر `M web/data/store.json` نشان ندهد.

### روز ۲ — رفع مدل و چت (P0-3)
```powershell
# ۱. فایل .env.local را بسازید (طبق §۸-۲ گام ۱)
# ۲. مدل را کش کنید:
ollama pull qwen3:8b
ollama list
# ۳. تأیید اندپوینت:
curl.exe -s -m 60 -X POST 'http://127.0.0.1:11434/v1/chat/completions' `
  -H 'Content-Type: application/json' `
  --data-binary '{"model":"qwen3:8b","messages":[{"role":"user","content":"سلام"}],"stream":false}'
# ۴. تست orchestrator:
cd ai-studio-web; node_modules\.bin\tsx.cmd tests\orchestrator.test.ts
```
**معیار پایان روز:** `orchestrator.test.ts` پاس شود.

### روز ۳ — پاک‌سازی مخزن (P0-2)
```powershell
git rm -r --cached web/node_modules
git rm -r --cached remix-x-studio/.gradle
git rm -r --cached xos_migration.db
Add-Content .gitignore "`n# AI memory store (P0-1)`nai-studio-web/.ai-memory/"
git add .gitignore
git commit -m "chore(repo): untrack node_modules/.gradle + isolate AI memory store"
git ls-files | Measure-Object | Select-Object -ExpandProperty Count   # باید < 12000 شود
```

### روز ۴ — runner تست و CI (P0-4 + P1-5)
```powershell
# ۱. اسکریپت اجراکنندهٔ تست‌ها را بسازید: ai-studio-web/scripts/run-tests.mjs
# ۲. به package.json اضافه کنید: "test": "node scripts/run-tests.mjs"
cd ai-studio-web; npm test
# ۳. workflow جدید: .github/workflows/ci-node.yml  (سه job: web, backend, ai-studio-web)
```

### روز ۵ — تکمیل rewrite و ورود (P1-6)
```typescript
// next.config.ts — افزودن به آرایهٔ rewrites:
{ source: "/api/auth/:path*", destination: `${EXPRESS_ORIGIN}/api/auth/:path*` },
{ source: "/api/kpi/:path*",  destination: `${EXPRESS_ORIGIN}/api/kpi/:path*`  },
{ source: "/api/os/:path*",   destination: `${EXPRESS_ORIGIN}/api/os/:path*`   },
```
```powershell
cd ai-studio-web; npm run dev -- -p 3000
curl.exe -s http://localhost:3000/api/os/stage-gates
curl.exe -s http://localhost:3000/api/health
```

### روز ۶ — فعال‌سازی ایجنت فارسی RAG (P1-4)
```powershell
cd c:\Users\Mohan\Documents\XStudio-AntiGravity
.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.txt .env     # سپس NVIDIA_API_KEY را بگذارید
python ingest.py            # ساخت ایندکس Chroma
python app.py               # رابط Gradio فارسی
```

### روز ۷ — استارت Content OS (Phase 21، گام ۱)
```powershell
New-Item -ItemType Directory -Force ai-studio-web\src\lib\content
# فایل‌های لازم: brief.ts, brandGuard.ts, contentPipeline.ts, promptTemplates.ts
# و اسکیمای cms_schemas.content_brief
```

---

## ۱۰) ریسک‌ها و تصمیم‌های باز (GAP — نیازمند انتخاب شما)

| # | پرسش تصمیم‌ساز | گزینه‌ها | اثر |
|---|---|---|---|
| **G1** | کدام بک‌اند بماند؟ | (الف) `web/` JSON-file و آرشیو `backend/` (ب) مهاجرت به Firestore با `backend/` (ج) مهاجرت به Postgres با `xos_services/` | تعیین‌کنندهٔ کل Phase 18–20 |
| **G2** | دیپلوی: استاتیک یا سروری؟ | (الف) Netlify استاتیک + Functions (ب) سرور Node خودمیزبان (ج) Vercel | سرنوشت `/api/ai` و چت |
| **G3** | ایجنت فارسی RAG ادغام شود یا مستقل بماند؟ | (الف) ادغام در `/api/ai` به‌عنوان provider دوم RAG (ب) حفظ به‌عنوان ابزار داخلی تیم | تکرار RAG را حذف یا نگه می‌دارد |
| **G4** | Firebase در دسترس است؟ | بله / خیر (تحریم) | تعیین G1 و G2 |
| **G5** | زبان پیش‌فرض تولید محتوا | فقط فارسی / دوزبانه FA+EN | حجم و هزینهٔ تولید |
| **G6** | مسیر `Scripts/` | حفظ (منبع RAG) یا انتقال با به‌روزرسانی `documentLoader.ts` | شکستن RAG در صورت جابه‌جایی |

**ریسک‌های شناسایی‌شده (CONFIRMED):**
1. **از دست رفتن داده (بالا):** `saveToDisk` حافظهٔ AI کل `store.json` را بازنویسی می‌کند (P0-1).
2. **نشت اعتبارنامه (بالا):** `passwordHash` کاربران + `defaultPasskey=xstudio2026` + Firebase API Key در مخزن (P2-1).
3. **قطعی سرویس (متوسط):** وابستگی به یک provider مدل بدون زنجیرهٔ failover در سمت Next.js (P0-3، §۸-۳).
4. **تحریم شبکه (بالا):** شکست `bing-rss` در `routes.test.ts` → Content OS باید بدون وب هم کار کند (فقط RAG).
5. **ابهام معماری (بالا):** سه بک‌اند و دو RAG موازی، بدون سند «منبع حقیقت» واحد.

---

## ۱۱) نتیجهٔ نهایی (Final Verdict)

### ✅ آنچه قطعی و اثبات‌شده است
- **موتورها کار می‌کنند:** **۱۲۹ تست خودکار** در سه بک‌اند پاس می‌شوند (۱۵ Python + ۷۰ Express + ۴۴ Firestore) — همه با اجرای واقعی در همین محیط.
- **۱۰ از ۱۴ سوئیت `ai-studio-web` پاس** هستند و **۱۳۹ assertion** موفق گزارش می‌کنند.
- **لایهٔ AI بلوغ‌یافته است، نه دمو:** Orchestrator + Query Router (۵ مسیر) + RAG + Web + Memory + Tools + Source Attribution + RBAC + Audit + Analytics.
- **زیرساخت رایگان مدل آماده و تست‌شده است:** Ollama لوکال (`qwen3:8b` با پاسخ ۲۰۰ OK) + NVIDIA Build با زنجیرهٔ failover و backoff نمایی در `config.py`.
- **بدنهٔ دانش غنی است:** ۸۴ سند حاکمیتی، ۱۳۴ سند / ۳٬۴۲۰ چانک ایندکس‌شده، ۸ هاب، چرخهٔ ۱۵فازی، ۱۲ موتور هوش، ۳۰ ایجنت، فرمول 5D، ۱۰ Stage Gate، فرمول QA چهاربعدی.
- **۷ اسکیل AI آفلاین** برای برند، طراحی، اسلاید، بنر و UI/UX در `.agents/skills/` نصب است.

### ❌ آنچه مانع تحویل به تولید است
- **۴ باگ P0** — یکی دادهٔ پلتفرم را آلوده می‌کند و دو تای دیگر چت هوش مصنوعی را از کار می‌اندازند.
- **۵۱ فایل کامیت‌نشده** روی `main` و آخرین کامیت رسمی ۲۰۲۶-۰۹-۱۶ → وضعیت مخزن مبهم است.
- **۳۸٬۶۰۱ فایل tracked** که **۶۹٪** آن `node_modules` بی‌ارزش است (۵۴۵ MB).
- **نبود CI و runner تست** برای فرانت‌اند اصلی (تنها پروژهٔ بدون پوشش CI).
- **نبود نظام تولید محتوا** — بدنهٔ دانش عظیم است ولی هیچ لوله‌ای آن را به کپی منتشرشده تبدیل نمی‌کند.

### 🎯 توصیهٔ نهایی (سه جمله)
1. **ترتیب را عوض نکنید:** ابتدا **Phase 17 (تثبیت)** در ۳–۵ روز — همهٔ ۴ باگ P0 را می‌بندد و پایهٔ اعتماد برای بقیهٔ فازها را می‌سازد. سپس Phase 18 (کلاینت واحد + Auth) و Phase 20 (تصمیم Persistence). **تنها پس از آن** سراغ Phase 21 (Copywriting) بروید.
2. **برای کدنویسی:** ستون فقرات روی `qwen3:8b` لوکال (رایگان/آفلاین/تأییدشده)؛ کارهای سنگین با `openai/gpt-oss-120b:free` یا `moonshotai/kimi-k3`؛ و فقط برای تسک‌های پیچیدهٔ چندساعته `z-ai/glm-5.2` با هزینهٔ چند سنت. این ترکیب کیفیت نزدیک به Claude Opus را با هزینهٔ عملی صفر می‌دهد — بدون وابستگی به سرویس تحریم‌پذیر.
3. **برای محتوا:** Content OS را روی همان RAG موجود بسازید و حلقهٔ مرحلهٔ ۹ (Analytics → Knowledge Capture) را ببندید — این تنها راهی است که ارزش برند به‌جای خطی، **مرکب** رشد کند: `Value = (Strategy × Execution × Knowledge × Technology) ÷ Complexity`.

### 📌 سه اولویت فردا صبح (اگر فقط یک ساعت وقت دارید)
```powershell
# ۱. مسیر حافظه را جدا کنید (P0-1) — در inMemoryStore.ts
# ۲. .env.local را با AI_MODEL=qwen3:8b بسازید (P0-3)
# ۳. این سه سوئیت را سبز کنید:
cd c:\Users\Mohan\Documents\XStudio-AntiGravity\ai-studio-web
node_modules\.bin\tsx.cmd tests\orchestrator.test.ts
node_modules\.bin\tsx.cmd tests\phase14\memoryPersistence.test.ts
node_modules\.bin\tsx.cmd tests\phase16\workspaceProject.test.ts
```

---

### 📎 ضمیمه — دستورات تأیید سریع (Quick Verification)
```powershell
cd c:\Users\Mohan\Documents\XStudio-AntiGravity

# ۱) تست‌های پایتون
.venv\Scripts\python.exe -m pytest tests/ -q                     # انتظار: 15 passed

# ۲) تست‌های Express
cd web; node tests/api.test.js                                    # انتظار: 70 Passed, 0 Failed

# ۳) تست‌های Firestore Backend
cd ..\backend; npx vitest run                                     # انتظار: 44 passed

# ۴) تست‌های فرانت‌اند (هر کدام جدا، چون runner ندارد)
cd ..\ai-studio-web
node_modules\.bin\tsx.cmd tests\providerLayer.test.ts             # انتظار: 12/12
node_modules\.bin\tsx.cmd tests\phase13\governance.test.ts        # انتظار: 30/30
node_modules\.bin\tsx.cmd tests\orchestrator.test.ts              # پس از رفع P0-3 باید پاس شود

# ۵) سلامت مدل
curl.exe -s http://127.0.0.1:11434/api/tags

# ۶) بیلد
npm run build
```

---

## ۱۴) قرارداد متادیتا و تگ کارخانه محتوا (MTE v1) — ۲۰۲۶-۱۲-۰۵

**مسئله:** پیش از این کار، هر مرحله از کارخانهٔ محتوا متادیتای خودش را می‌ساخت
(`discovery` مقدار ثابت می‌نوشت، `content` تگ را حدس می‌زد، `publish` بستهٔ سئو را از صفر
می‌ساخت). نه «لازم/اختیاری» بودن فیلدها معلوم بود، نه پیش‌فرض‌ها، نه منبع پرشونده‌ها؛
بنابراین UI نمی‌توانست فرم قابل‌پرکردن بسازد و دو اجرا قابل مقایسه نبودند.

**راه‌حل:** یک قرارداد صریح مبتنی بر اسناد حاکم (`Scripts/COS.md` — Studio X v12).

| جزء | مسیر | توضیح |
|---|---|---|
| مرجع قرارداد | `xos_services/video_factory/metadata.py` | ۳۷ فیلد + تاکسونومی تگ + ورک‌فلو + دروازهٔ تصمیم (بدون وابستگی بیرونی) |
| سند | `xos_services/video_factory/METADATA_CONTRACT.md` | ماتریس فیلدها، جدول تگ‌ها، API و راهنمای گسترش |
| API | `GET /metadata-schema` · `POST /metadata/prefill` · `POST /metadata/validate` · `GET /runs/{id}/metadata` | روی همان prefix کارخانه: `/api/v1/video-factory` |
| موتور | `engine.py` | پروفایل در شروع اجرا حل می‌شود، بعد از مرحلهٔ محتوا غنی و بعد از انتشار در Knowledge Store ثبت می‌شود |
| UI | `ai-studio-web/src/components/cms/MetadataOptions.tsx` | فرم schema‑محور: نشان «لازم/اختیاری/قفل‌شده/پرشونده»، ویرایشگر تگ، نمایش پنج پرسش |
| فرانت mirror | `ai-studio-web/src/lib/content/metadataSchema.json` + `metadataSchema.ts` | نسخهٔ تولیدشده (تست، واگرایی را لو می‌دهد) |

**ورک‌فلو ۷ گام (COS):** `contract → discovery → prefill → review → decision gate → publish → learn`

**مدل فیلد:** هر فیلد `required/optional` + `default` + `prefill` (منبع پرشونده) +
`editable/locked` + `cos_layer` + قواعد اعتبارسنجی دارد. فیلدهای قفل‌شده (برند، پلتفرم،
زبان، منبع شعر، نسخه، عامل سازنده، دستهٔ یوتیوب، پرچم AI) در برابر بازنویسی اپراتور
محافظت می‌شوند و هشدار می‌گیرند.

**تگ:** تاکسونومی ۶ گروهی (موضوع/قالب/منبع/حال‌وهوا/پلتفرم/برند)، ۵ تا ۱۵ تگ،
سقف ۴۸۰ کاراکتر، حذف تکراری، و تگ‌های قفل‌شدهٔ «منبع» و «برند» که هرگز حذف نمی‌شوند.

**دروازهٔ تصمیم:** پنج پرسش COS.md (درست؟ مفید؟ پایدار؟ هماهنگ با ارزش‌ها؟ یادگیری؟)
با امتیاز ۰ تا ۱؛ امتیاز ≥ ۰٫۸ بدون خطا ⇒ «تأییدشده».

**اعتبارسنجی:** `pytest tests/test_video_factory_metadata.py` ⇒ ۱۶ پاس؛
`npm test -- --only=metadata` ⇒ ۸ پاس؛ کل suite فرانت‌اند ۱۸/۱۸ سبز؛ کل suite پایتون ۶۳ پاس.

**همگام‌سازی نسخهٔ فرانت‌اند:**
`python xos_services/video_factory/metadata.py --export ai-studio-web/src/lib/content/metadataSchema.json`

---

*این گزارش بر پایهٔ اجرای واقعی ۹ دستور ممیزی، کاوش ساختار ۳۸٬۶۰۱ فایل، خواندن مستقیم ۳۰+ فایل کد و اندازه‌گیری عینی خروجی تست‌ها تهیه شده است. هر عدد و ادعا با دستورات ضمیمه قابل بازتولید است. موارد غیرقابل‌تأیید با برچسب `GAP` یا «نیازمند بررسی» مشخص شده‌اند.*


---

## ۱۲) به‌روزرسانی — اجرای فاز ۱۷ (تثبیت) و بازیابی فضای‌کار

> این بخش پس از ممیزی اولیه اضافه شده است و «وضعیت فعلی» مخزن را مستند می‌کند.

### ۱۲-۱) اصلاحات انجام‌شده در فاز ۱۷ (CONFIRMED — در working tree حاضر است)

| ID | فایل | تغییر |
|---|---|---|
| **P0-1** | `ai-studio-web/src/lib/memory/inMemoryStore.ts` | مسیر ذخیرهٔ حافظه از `web/data/store.json` (دیتابیس زندهٔ پلتفرم) به `.ai-memory/memories.json` منتقل شد؛ قابل بازنویسی با `AI_MEMORY_STORE_PATH`. کلید آلودهٔ `memories` از `web/data/store.json` حذف شد (اکنون فقط `users/leads/projects/...` دارد). |
| **P0-3** | `qwenLocalProvider.ts` + `.env.local` + `start-all.bat` | مدل پیش‌فرض به `qwen3:8b` (مطابق Ollama نصب‌شده) همگام شد؛ `.env.local` با `AI_PROVIDER/AI_ENDPOINT/AI_MODEL/AI_TIMEOUT_MS` ساخته شد. |
| **P1-6** | `ai-studio-web/next.config.ts` | rewrites گمشدهٔ `/api/auth`, `/api/kpi`, `/api/os` + پروکسی بک‌اند FastAPI (`/api/v1/*`, `/health`) اضافه شد؛ کلید `STATIC_EXPORT` برای خروجی استاتیک. |
| **P0-4** | `ai-studio-web/scripts/run-tests.mjs` + `package.json` | runner یکپارچهٔ تست با درگاه‌های `--deterministic` / `--integration` / `--all` و حافظهٔ موقت ایزوله برای هر سوئیت؛ اسکریپت‌های `test`, `test:integration`, `test:all`, `test:extras`. |
| **P1-5** | `.github/workflows/ci-node.yml` | CI برای سه پروژهٔ Node (`web`, `backend`, `ai-studio-web`) — پیش‌تر فقط CI پایتون و اندروید وجود داشت. |
| — | `.gitignore` | افزودن `.ai-memory/`, `*.log`, `*.db`, `xos_migration.db`. |

### ۱۲-۲) نتیجهٔ تست‌ها (بازاجرا پس از بازیابی — همه سبز)

| سوئیت | دستور | نتیجه |
|---|---|---|
| پایتون | `.venv\Scripts\python.exe -m pytest tests/ -q` | ✅ **15 passed** |
| Express Web | `cd web; node tests/api.test.js` | ✅ **70 Passed, 0 Failed** |
| Firestore Backend | `cd backend; npx vitest run` | ✅ **44 passed (8 files)** |
| AI Studio (تعیّنی) | `cd ai-studio-web; npm test` | ✅ **12/12 passed** |

### ۱۲-۳) رخداد: عقب‌نشینی فضای‌کار (Rollback) و بازیابی کامل

یک «Cline checkpoint restore» در میانهٔ کار، فضای‌کار را به HEAD عقب برد و **۹۲۲ فایل untracked** را حذف کرد، در حالی که تغییرات tracked باقی ماند → وضعیت ناسازگار.

- **نشانهٔ عینی:** `web/server/db.js` (تغییر‌یافته) به `./xosArchitecture` نیاز داشت که حذف شده بود؛ در نتیجه `node tests/api.test.js` با `MODULE_NOT_FOUND` کرش می‌کرد. فایل‌های گمشدهٔ مهم: `xos_services/*.py` (main/router/…)، `web/server/xosArchitecture.js`، `web/server/middleware/*`، `web/server/routes/authRoutes.js|osRoutes.js`، `main.py`، `service_config.py`، `deep_analysis.md`، `docs/*`، `Skill/NEW/*`.
- **بازیابی انجام‌شده:**
  1. همهٔ **۱۲٬۸۲۰ فایل untracked** از checkpoint commit `7746b446` (تاریخ ۲۰۲۶-۰۹-۲۹ ۲۰:۴۲) با `git restore --source=7746b446` بازگردانده شد.
  2. **۷۱۶ فایل tracked زیر `Skill/`** که restore سطح-دایرکتوری حذف کرده بود، با `git checkout HEAD -- Skill` بازگردانده شد.
  3. نتیجهٔ نهایی: **۰ فایل گمشده، ۰ حذف**. (توجه: `Skill/NEW/qdrant-master/tests/e2e_tests/test_data/storage.tar.xz` یک شیء Git-LFS است که روی سرور ۴۰۴ می‌دهد و فقط به‌صورت pointer بازیابی شد — بی‌اثر بر پروژه.)
- **وضعیت نهایی `git status`:** ۶۷ ورودی = ۳۰ فایل tracked تغییر‌یافته + ۳۷ فایل untracked (فایل‌های بازیابی‌شده/جدید).

### ۱۲-۴) پاکسازی بهداشت مخزن (P0-2) — ✅ انجام شد

| دسته | فایل tracked (قبل) | اقدام |
|---|---|---|
| `web/node_modules` | ۲۶٬۵۴۰ | `git rm -r --cached` |
| `backend/node_modules` | ۹٬۴۶۷ | `git rm -r --cached` |
| `.venv` | ۸۹۲ | `git rm -r --cached` |
| `backend/dist` | ۱۳۶ | `git rm -r --cached` |
| `remix-x-studio/.gradle` | ۱۴ | `git rm -r --cached` |
| `chroma_data` + `web/chroma_data` | ۶ | `git rm -r --cached` |
| `*.pyc` | ۴۰۴ | `git rm --cached` |
| `*.log` | ۲۳ | `git rm --cached` |

- **نتیجه:** فایل‌های tracked از **۵۱٬۴۱۳ → ۱۴٬۳۳۵** کاهش یافت (حذف ۳۷٬۰۷۸ فایل زائد).
- **کامیت:** `a8102d35 chore(repo): stop tracking dependencies & build artifacts (P0-2)`.
- فایل‌ها روی دیسک دست‌نخورده ماندند (فقط از index حذف شدند)؛ تست‌ها پس از پاکسازی هنوز سبز هستند (۱۵ Python + ۷۰ Express).
- `.gitignore` تکمیل شد: افزودن `dist/` و `chroma_data/`.
- **نکته:** حجم پوشهٔ `.git` (≈۳۲۵MB) کاهش نیافت چون تاریخچهٔ قدیمی هنوز node_modules را در خود دارد؛ برای کوچک‌سازی واقعی باید `git filter-repo` اجرا شود (اختیاری/پرخطر).
- **باقی‌ماندهٔ اختیاری:** `Skill/NEW` با ۱۲٬۷۳۶ فایل (مخازن مرجع third-party) همچنان tracked است — در صورت تمایل: `git rm -r --cached Skill/NEW`.

### ۱۲-۵) گام‌های بعدی (به ترتیب)

1. **اجرای درگاه یکپارچگی:** `cd ai-studio-web; npm run test:integration` (با درگاه `hermes3:3b` به‌صورت پیش‌فرض، سریع‌تر روی GPU ۶GB).
2. سپس **فاز ۱۸ (کلاینت واحد + Auth)** و **فاز ۲۰ (تصمیم Persistence)** طبق §۶.
3. اختیاری: کوچک‌سازی تاریخچهٔ git با `git filter-repo --path web/node_modules --path backend/node_modules --invert-paths`.

---

## ۱۳) بستن کامل R1 (فاز ۱۷) — دو کانال نشتِ باقی‌مانده و hermetic شدن کامل

> **تاریخ:** ۲۰۲۶-۱۰-۰۲ • **دامنه:** R1-1 (`routes.test.ts`) · R1-2 (ایزوله‌سازی دیتابیس) · R1-3 (پاک‌سازی مخزن و کامیت)

### ۱۳-۱) 🔴 یافتهٔ جدید ۱ — `auditService` همان باگ P0-1 را در ماژول دیگری تکرار می‌کرد

پس از رفع P0-1، فایل `web/data/store.json` **هنوز** پس از هر اجرای تست آلوده می‌شد. علت ریشه‌ای:

| مورد | شاهد (CONFIRMED) |
|---|---|
| **فایل** | `ai-studio-web/src/lib/audit/auditService.ts` خط ۸۶ (پیش از اصلاح) |
| **کد** | `return path.resolve(process.cwd(), '../web/data/store.json');` |
| **نوع باگ** | نه فقط نوشتن، بلکه **read-modify-write کل دیتابیس زندهٔ پلتفرم** (شامل `users` با هش bcrypt) → پرخطرتر از P0-1 |
| **اثبات** | دو رکورد audit با timestamp `2026-10-02T01:26:59` و actor `usr-admin` (`Memory: [SUCCESS]` و `Settings: [SUCCESS]`) که دقیقاً از `tests/phase14/memoryPersistence.test.ts:107` و `tests/phase13/governance.test.ts:50` می‌آیند |

**اصلاح:** مسیر اختصاصی `AI_AUDIT_STORE_PATH ?? <app>/.ai-memory/audit.json` + `mkdirSync({recursive:true})` + استقلال از وجود فایل. همچنین `scripts/run-tests.mjs` برای هر سوئیت یک `AI_AUDIT_STORE_PATH` موقت می‌سازد (کنار `AI_MEMORY_STORE_PATH`).

### ۱۳-۲) 🔴 یافتهٔ جدید ۲ — رگرسیون پنهان در حذف اعتبارنامه‌ها

حذف کلید `users` از `save()` (بخشی از P2-1) در نگاه اول درست بود، **اما `POST /api/auth/register` را ناپایدار می‌کرد** (کاربر ثبت‌شده پس از ری‌استارت از بین می‌رفت)، چون `loadPersistedData()` هرگز `users` را بازنمی‌گرداند.

**اصلاح بدون رگرسیون:** اعتبارنامه‌ها به فایل **جداگانه و gitignored** منتقل شدند:

| مورد | مقدار |
|---|---|
| مسیر پیش‌فرض | `<dir(store.json)>/users.json` — یعنی در تست‌ها خودکار hermetic می‌شود |
| بازنویسی | `DB_USERS_FILE_PATH` |
| شکل فایل | `{ "users": [ … ] }` |
| بارگذاری | `loadPersistedData()` → `this.data.users` (پس `ensureUsersSeeded()` دیگر دوباره seed نمی‌کند) |
| `.gitignore` | `web/data/users.json` |

نتیجه: `web/data/store.json` **صفر** هش رمز دارد (۲۷ خط حذف شد) و ثبت‌نام کاربران همچنان ماندگار است.

### ۱۳-۳) R1-1 — تبدیل شکست شبکه به `DEGRADED` + provider دوم + زنجیرهٔ failover

| فایل | تغییر |
|---|---|
| `src/lib/ai/webSearch.ts` | افزودن `degraded?: boolean` و `failureKind` (`none` / `external-blocked` / `invalid-request` / `no-provider`) + `buildDefaultWebSearchProvider()` |
| `src/lib/ai/htmlSearchUtils.ts` | **جدید** — `sanitiseUrl` و `cleanSnippet` مشترک (حذف کد تکراری بین providerها) |
| `src/lib/ai/duckDuckGoProvider.ts` | **جدید** — provider دوم رایگان و بدون کلید (`lite.duckduckgo.com`) با unwrap کردن ریدایرکت `uddg` |
| `src/lib/ai/webSearchChain.ts` | **جدید** — `ChainWebSearchProvider`: اولین provider موفق برنده؛ اگر همه مسدود بودند `degraded: true`؛ provider خطاکننده زنجیره را قطع نمی‌کند؛ `invalid-request` بلافاصله برگردانده می‌شود |
| `src/lib/ai/bingRssProvider.ts` | هر خطای خارجی → `degraded: true, failureKind: 'external-blocked'` |
| `tests/routes.test.ts` | شمارش `PASS / DEGRADED / WARN / FAIL` + ۵ تست قطعی زنجیره با `MockWebSearchProvider` |
| `tests/webSearch.test.ts` | هم‌خوان‌سازی assert نام provider پیش‌فرض با `web-chain` |

**نتیجهٔ عینی:** `routes.test.ts` → `Passed=37 | Degraded=2 | Failed=0` با کد خروجی ۰ (پیش‌تر: `29 | 2`).

### ۱۳-۴) R1-2 — hermetic شدن دیتابیس پلتفرم

`web/server/db.js` حالا کلید **از قبل موجود** `config.database.filePath` (یعنی `DB_FILE_PATH`) را محترم می‌شمارد (پیش‌تر آن را کامل نادیده می‌گرفت). `web/tests/api.test.js` یک دایرکتوری موقت می‌سازد، `DB_FILE_PATH` را به آن می‌دهد و در پایان پاک می‌کند.

**اثبات:** `git diff --stat web/data/store.json` پیش و پس از ۷۰ تست Express **و** ۱۲ سوئیت فرانت‌اند کاملاً یکسان ماند (`1 insertion, 27 deletions` — همان حذف عمدی `users`).

### ۱۳-۵) R1-3 — وضعیت مخزن

- `Skill/NEW/` (۵۳٬۲۰۷ فایل third-party روی دیسک) به `.gitignore` اضافه شد → از `git status` ناپدید شد.
- `.env.txt` و `INTEGRATION_GUIDE.md` که کلید NVIDIA و Firebase را در خود داشتند **tracked** باقی مانده‌اند → **هنوز باز است (P2-1)** و نیازمند تصمیم: untrack + چرخش کلید.
- ⚠️ **باقی‌ماندهٔ P2-1:** کلیدهای لو رفته در **تاریخچهٔ git** باقی‌اند؛ چرخش کلید و/یا `git filter-repo` لازم است.

### ۱۳-۶) جدول تأیید نهایی (پس از R1)

| سوئیت | دستور | نتیجه |
|---|---|---|
| پایتون | `.venv\Scripts\python.exe -m pytest tests/ -q` | ✅ ۱۵/۱۵ |
| Express Web | `cd web; node tests/api.test.js` | ✅ ۷۰/۷۰ · **دیتابیس زنده دست‌نخورده** |
| Firestore Backend | `cd backend; npx vitest run` | ✅ ۴۴/۴۴ |
| AI Studio (تعیّنی) | `cd ai-studio-web; npm test` | ✅ ۱۲/۱۲ |
| AI Studio (ادغام) | `npm run test:integration` | ✅ ۲/۲ (پیش‌تر ۱/۲) |



