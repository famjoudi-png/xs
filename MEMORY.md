# MEMORY.md - حقایق و تصمیم‌های ماندگار

> معرفی کامل پروژه XStudio-AntiGravity برای عامل‌ها (xstudio با `nvidia/nemotron-3-ultra-550b-a55b` و fallback `qwen3:8b`، و hermes با `hermes3:3b`). آخرین به‌روزرسانی: ۲۰۲۶-۱۱-۲۰.

## پروژه: XStudio-AntiGravity

**ماهیت:** اکوسیستم ۶جزئی در `C:\XStudio-AntiGravity` (شعبهٔ `main` · Node v24 · Python 3.12 · Windows 11). هر جزء به‌تنهایی زنده و قابل اجراست، اما اتصال بین اجزا نیمه‌کاره است — سه بک‌اند موازی وجود دارد که هم‌دیگر را نمی‌شناسند.

| # | زیرسیستم | مسیر | استک | وضعیت (تأییدشده) |
|---|---|---|---|---|
| ۱ | X OS Backend | `main.py` + `xos_services/` | FastAPI, Pydantic, SQLAlchemy (پورت 8000) | ۱۵/۱۵ تست pytest • ۸ روتر • فاز ۲۱ Content OS تازه افزوده شد |
| ۲ | Express Web Platform | `web/` | Express 4, Socket.io, دیتابیس JSON (`web/data/store.json`, پورت 5000) | ۷۰/۷۰ تست API • ۱۲ روتر |
| ۳ | Firestore Backend v2 | `backend/` | Express ESM, Firebase Admin, Zod, Vitest | ۴۴/۴۴ تست (۸ فایل) • ۲۲ Collection • fallback درون‌حافظه‌ای برای لوکال بدون GCP (کامیت `99472930`) |
| ۴ | Next.js AI Studio | `ai-studio-web/` | Next 16, React 19, Zustand, Tailwind v4 | بیلد ✅ • ۱۲/۱۲ تست + ادغام ۲/۲ (پس از R1) |
| ۵ | ایجنت RAG فارسی (هِژی) | `agent.py`, `guard.py`, `app.py`, `ingest.py`, `config.py` | LangGraph, Chroma, Gradio, امبدینگ bge-m3 لوکال | کد کامل • فقط از دیتای خودش جواب می‌دهد، منبع ذکر می‌کند |
| ۶ | اپ اندروید | `remix-x-studio/` | Kotlin Compose, Room, Hilt, Firebase | کد + wrapper آماده • JDK 17 و Sync تأیید نشده |

## مدل‌ها و زیرساخت عامل

- Ollama روی `127.0.0.1:11434` — مدل‌های نصب‌شده: `qwen3:8b` (ctx 40960) و `hermes3:3b` (ctx 131072). اندپوینت OpenAI-compatible سالم است.
- **Routing مدل‌ها (تصمیم ۲۰۲۶-۱۰-۰۹، Cloud-First):** عامل xstudio → primary `nvidia/nemotron-3-ultra-550b-a55b` (کلید تأییدشده، HTTP 200)، fallback `ollama/qwen3:8b`. عامل main/hermes → primary `ollama/hermes3:3b`، fallback `ollama/qwen3:8b`. `1xai/claude-sonnet-4-6` (اندپوینت `https://1xai.ir/v1`) در allowlist برای review عمیق. مراجع شکسته حذف شدند: `google/gemini-3.5-flash` (provider نداشت)، `kimi-k2.5:cloud` (روی Ollama نصب نبود). مقدار خراب apiKey در skill ویسپر پاک شد. بکاپ کانفیگ: `~/.openclaw/openclaw.json.bak-20261009`.
- OpenClaw 2026.9.4؛ workspace عامل xstudio همین پوشه است؛ workspace عامل main در `~\.openclaw\workspace`.
- معرفی کامل پروژه برای عامل hermes در `C:\XStudio-AntiGravity` workspace ثبت شده است.

## دستورهای تأیید و تست

- پایتون: `.venv\Scripts\python.exe -m pytest tests/ -q`
- Express Web: `cd web; node tests/api.test.js`
- Firestore Backend: `cd backend; npx vitest run`
- AI Studio: `cd ai-studio-web; npm test`

## تصمیم‌ها و وضعیت‌های مهم

- **P2-1 (باز – مرحلهٔ تاریخچهٔ git):** مرحلهٔ پاک‌سازی محتوا در HEAD انجام شد: کامیت `87b58358` رازها را از ۸ فایل tracked حذف کرد (.gitignore, INTEGRATION_GUIDE.md, web/public/cms.html, web/public/js/cms.js, web/server/db.js, authRoutes.js, cmsRoutes.js, web/tests/api.test.js); درخت کاری تمیز است و ۷۰/۷۰ تست web پاس می‌دهد. רזهای در فایل‌های gitignored (.env.local, .env.local.txt) نیز پاک شدند (***REMOVED***). مرحلهٔ باقی‌مانده: پاک‌سازی تاریخچهٔ git (رازها در `53c2260a` و `43eb7b8f` باقی مانند) که نیاز به `git filter-repo` + fuerza push دارد و همگامی با origin را می-Shکند — نیازمند تصمیم کاربر.
- **P0-1 (تکمیل):** حافظهٔ AI (`ai-studio-web/src/lib/memory/inMemoryStore.ts`) به صورت پیش‌فرض در `.ai-memory/memories.json` ذخیره می‌شود — نه `web/data/store.json`. متغیرهای `AI_MEMORY_STORE_PATH`، `DB_FILE_PATH`، `DB_USERS_FILE_PATH` در کد پشتیبانی شده و در `backend/.env.example` مستند شده‌اند. تست‌های وب از داتابیس موقت در `%TEMP%` استفاده می‌کنند (تأییدشده: ۷۰/۷۰ پاس).
- **P0-4 (تکمیل):** `ai-studio-web/tests/routes.test.ts` برای تست‌های آفلاین از `UnavailableWebSearchProvider` استفاده می‌کند (`WEB_SEARCH_DISABLED=1`); ردیاب (query router) در صورت عدم دسترسی به اینترنت به RAG fallback می‌کند. ۳۷/۳۷ تست پاس شد (۰ شکست، ۳ دگریده awaiting).
- مخزن با origin همگام است (۲۰۲۶-۱۰-۲۰: push موفق `9815de0b..bc401894 main -> main`، ۱۹ کامیت؛ درخت کاری تمیز). آبجکت LFS گم‌شدهٔ `Skill/NEW/qdrant-master/.../storage.tar.xz` از آپستریم qdrant بازیابی و در store محلی بازسازی شد — اگر دوباره پوش رد شد، فایل دیسک فقط پوینتر ۱۳۲بایتی است، محتوای واقعی در `.git/lfs/objects/47/aa/` است.
- گزارش مرجع: `PROJECT_DEVELOPMENT_REPORT.md` — سیاست شواهد: `CONFIRMED` / `INFERRED` / `RECOMMENDED` / `GAP`؛ هیچ ادعایی بدون شاهد نوشته نشود.
- ⚠️ هرگز مستقیماً در `web/data/store.json` تست ننویس — دیتابیس زندهٔ پلتفرم Express است. مسیرهای hermetic (`DB_FILE_PATH`, `AI_MEMORY_STORE_PATH`, `DB_USERS_FILE_PATH`) محترم شمرده می‌شوند.

## مهاجرت مسیر canonical + همگام‌سازی دو ایجنت (۲۰۲۶-۱۲-۰۴)

- **Canonical (منبع حقیقت):** `C:\Users\Mohan\Documents\XStudio\XStudio-AntiGravity` — روی SSD، دارای `.git` (کپی کامل history)، سرویس‌ها از اینجا اجرا می‌شوند. `start-all.bat` از قبل به همین مسیر اشاره می‌کند.
- **Mirror (سندباکس ابزارها):** `D:\XStudio-AntiGravity` — همان محتوا، git مستقل با همان history. اسکریپت: `tools\sync-workspaces.ps1` (سوییچ‌های `-Reverse` و `-DryRun`؛ backup خودکار در `.sync-backup\<timestamp>\`).
- **قرارداد مالکیت:** Core/Cline مالک `web/server/**`, `web/public/**`, `xos_services/scraper/**`, `xos_services/main.py`, ریشهٔ پروژه و `memory/**` است؛ Hermes/factory مالک `xos_services/video_factory/**`, `xos_services/knowledge_router.py`, `Scripts\*.py` (content factory), `outputs/`, `storage/`, `web/data/factory/`. جزئیات کامل: `SYNC_STATE.md`.
- **ادغام ۴۸ ساعت گذشته:** کل ماژول‌های Crawlee/Playwright/RAG/Workflow/Strategic + UI اسکرپینگ + `xos_services/scraper` به canonical منتقل شد؛ `ai-studio-web` از git بازیابی شد؛ `backend/` و `docs/` (۷۰ فایل tracked که در جریان جابه‌جایی حذف شده بودند) از HEAD بازگردانده شدند.
- **تصمیم RAG:** `chromadb@1.10.5` (JS) حالت embedded ندارد ⇒ `LocalVectorStore` روی `web/data/rag_vectors.json` به‌عنوان fallback پشتیبان (Chroma سرور فقط وقتی `CHROMA_PORT` صریح تنظیم شود — 8000 پورت X OS است).
- **تصمیم Embedding:** Ollama `/api/embed` با `bge-m3` (در حال دانلود)؛ fallback قطعی lexical (1024 بعد، آستانهٔ 0.02). همهٔ مدل‌های embedding روی NVIDIA EOL شده‌اند (`nv-embedqa-e5-v5`، `nv-embed-v1`، `llama-3.2-nv-embedqa-1b-v2`، `baai/bge-m3` ⇒ 410).
- **تصمیم Generation:** زنجیرهٔ `Ollama (qwen3:8b) → NVIDIA (GEN_MODEL + GEN_FALLBACKS) → LiteLLM`. از مدل‌های `.env` فقط `nvidia/nemotron-3-ultra-550b-a55b` پاسخ می‌دهد؛ `moonshotai/kimi-k3`، `openai/gpt-oss-120b`، `minimaxai/minimax-m3` EOL هستند (410).
- **اپ واقعی FastAPI:** `xos_services/main.py` (اپ `:8000`) — روتر scraper در آن ثبت شد؛ `main.py` ریشه یک app دوم است. `_ingest_to_knowledge` از `request.app.state.store` استفاده می‌کند (Store فرایندی است، نه سراسری).

## رفع ۵۰۳ اسکرپینگ: Crawlee روی ویندوز + پراکسی سیستمی (۲۰۲۶-۱۲-۰۴)

- **علت ۵۰۳ در `POST /api/v1/scraper/url`:** روی این ماشین sing-box با پراکسی سیستمی WinINET (`127.0.0.1:10809`) فعال است. `httpx` در ویندوز با `trust_env=True` (پیش‌فرض) پراکسی رجیستری را می‌خواند ⇒ درخواست loopback به Express از پراکسی رد می‌شود و پراکسی `503` با بدنهٔ خالی و سرآیند `proxy-connection: close` برمی‌گرداند (Express اصلاً درخواست را نمی‌بیند). راه‌حل: `httpx.AsyncClient(trust_env=False)` در `xos_services/scraper/router.py` و ست‌کردن `NO_PROXY=localhost,127.0.0.1,::1` در `start-all.bat`.
- **علت ۵۰۳ در Crawlee:** Crawlee 3.18 روی این ویندوز crawler را بالا نمی‌آورد: مسیر `systemInfoV2` خروجی PowerShell (`Get-CimInstance Win32_Process | Format-Table`) را parse می‌کند و با «Unknown process listing header» پروسهٔ node را می‌کُشد؛ مسیر legacy هم `wmic.exe` را صدا می‌زند که در ویندوز ۱۱ حذف شده (`spawn wmic.exe ENOENT`). راه‌حل (پیش از `require('crawlee')`): `CRAWLEE_SYSTEM_INFO_V2=false` + `CRAWLEE_MEMORY_MBYTES=4096` + `CRAWLEE_PERSIST_STORAGE=false` در `web/server/services/scrapingService.js`.
- **۴۰۴ روی اسکرپ تکراری:** Crawlee درخواست‌ها را با `uniqueKey` داخل RequestQueue dedupe می‌کند ⇒ اسکرپ دوبارهٔ همان URL نتیجهٔ خالی می‌داد. راه‌حل: `uniqueKey` یکتا به ازای هر درخواست (`ScrapingService.requestFor`).
- **وضعیت تأییدشده (سرویس‌ها از canonical C اجرا شدند):** `/api/scraping/url` (تازه + تکراری) ✅ · `/api/scraping/batch` ✅ · `/api/browser/screenshot|pdf|automate` ✅ · `/api/v1/scraper/url` با `save_to_knowledge` ✅ · `/api/v1/scraper/browser/screenshot` ✅ · RAG: `embeddingProvider=ollama` و `embeddingModel=bge-m3` (۱۰۲۴ بعد) ✅ · `/api/rag/retrieve` (score 0.66) ✅ · `/api/rag/generate` (Ollama `qwen3:8b`) ✅ · `/api/workflow/preset/3` ✅ · `/api/strategic/intelligence` ✅.
- **Playwright:** chromium build 1234 و 1255 هر دو نصب‌اند؛ `useBrowser=true` و endpointهای browser ✅ کار می‌کنند. `bge-m3:latest` (۱٫۲GB) روی Ollama نصب و تأیید شد ✅.
- **Sync:** `tools/sync-workspaces.ps1` سوییچ `-CoreOnly` دارد (فقط مسیرهای مالک Core؛ فایل‌های Hermes را لمس نمی‌کند) و در فاز Hermes مقصدِ جدیدتر را overwrite نمی‌کند (`SKIP (destination newer)`) تا کار هم‌زمان Hermes حفظ شود.

## ریشهٔ «به‌هم‌ریختگی صفحهٔ نخست» و رفع آن (۲۰۲۶-۱۲-۰۴)

- **علت:** در `ai-studio-web/next.config.ts` شاخهٔ `STATIC_EXPORT=1` به `output: "standalone"` تغییر کرده بود (کامیت `55af497f0`).
  با `standalone`، Next.js خروجی را در `.next/standalone` می‌ریزد و **`ai-studio-web/out/` ساخته نمی‌شود**؛ در حالی که
  `web/server/server.js` صفحهٔ نخست را از `ai-studio-web/out` سرو می‌کند و در نبود آن به `web/public/index.html`
  (قالب قدیمی ۱۸ اوت) fallback می‌کند ⇒ «صفحهٔ نخست کامل به‌هم‌ریخته».
- **راه‌حل:** بازگرداندن `output: "export"` در شاخهٔ `STATIC_EXPORT=1` و اجرای ساخت کاننیکال
  `node Scripts/build-netlify.mjs` (ساخت export با کنارگذاشتن موقت `src/app/api` + ساخت `deploy/` + ۶۰ snapshot API).
  نتیجه: `ai-studio-web/out/index.html` و `deploy/index.html` ساخته شدند ⇒ `/` روی Express حالا همان صفحهٔ مدرن
  «X Studio | Universal Content OS & Ecosystem» را نشان می‌دهد (همان رندر `:3000`).
- **نکتهٔ مهم:** `output: 'export'` با Route Handler سازگار نیست ⇒ همیشه باید از `Scripts/build-netlify.mjs` استفاده شود
  (یا `src/app/api` موقتاً کنار گذاشته شود). `out/` و `deploy/` در `.gitignore` هستند و کامیت نمی‌شوند.

## درس‌های اجرای برنامه عملیاتی (۲۰۲۶-۱۲-۰۷)

- **T-001…T-004 اجرا و پوش شد** (`385bc31c1`): `.env.local` + `.env.example` ساخته شد، ۱۸/۱۸ تست قطعی سبز، لاگ‌های ریشه به `artifacts/` منتقل و پوش شد.
- **اشتباه چک‌لیست روز ۲ گزارش:** `requirements*.txt` کانفیگ پایتون‌اند نه لاگ — به ریشه برگردانده شدند. در هر پاک‌سازی، قبل از جابه‌جایی `*.txt` محتوا بررسی شود.
- **`artifacts/` در `.gitignore` ثبت شد** — محل نگهداری لاگ/خروجی‌های محلی.
- **مدل‌های NVIDIA EOL:** `.env.example` به `GEN_MODEL=nvidia/nemotron-3-ultra-550b-a55b` و `GEN_FALLBACKS=` (خالی) اصلاح شد؛ `NVIDIA_API_KEY` خالی ⇒ failover غیرفعال.
- **معیار «صفر fetch مستقیم» دامنه‌دار شد:** فقط اندپوینت‌های Express. `/api/ai` و `/api/ai/knowledge` (Route Handler داخلی Next.js) و `/api/v1/video-factory/*` (FastAPI از rewrites) مشروع‌اند و نباید حذف شوند.
- **T-011 بدون نیاز به حذف بسته شد:** `api.ts`/`apiBridge.ts` از قبل وجود ندارند.
- **Sprint 1 عمدتاً از قبل انجام شده بود:** هوک‌های `useLeads/useProjects/useErp/useHubs/useCms/useAuth` در `ai-studio-web/src/hooks/` موجود و کامل‌اند (T-012…T-016)؛ `useCRM` جدا لازم نیست (CRM همان `useLeads` است).
- **Sprint 2 کامل شد (۲۰۲۶-۱۲-۰۷):** ورود واقعی Firebase (Google + Email) از قبل بود؛ تنها خلأ T-024 بود که با `src/components/auth/AuthGuard.tsx` + اتصال در `dashboard/layout.tsx` بسته شد. **قاعده ماندگار:** Firebase کلاینت‌محور بدون session cookie است ⇒ محافظت `/dashboard/*` فقط با AuthGuard کلاینت‌محور ممکن است، نه middleware/`proxy.ts` (آن فایل فقط سیاست کش است). گارد ناشناس‌ها را به `/login?next=…` می‌فرستد و ورود گوگل مقصد را حفظ می‌کند. اگر Firebase کانفیگ نباشد (env غایب) گارد عبور می‌دهد تا preview/build نشکند.
- **Sprint 3 کامل شد (۲۰۲۶-۱۲-۰۷):** CMS از قبل کامل بود (۳ تب + passkey). افزوده شد: `PUT /api/auth/me` (فقط displayName/hubRole) و `GET/PUT /api/os/settings` روی `settings.preferences` (کلیدهای credential‌شکل reject؛ `defaultPasskey` هرگز expose نمی‌شود). متدهای `getMe/updateMe/getOsSettings/updateOsSettings` در apiClient + سیم‌کشی profile/settings با fallback محلی. تست‌ها: Express ۷۰/۷۰ + Next ۱۸/۱۸ + build سبز.
- **T-038 انجام شد (۲۰۲۶-۱۲-۰۷):** یکسان‌سازی توکن با Token Exchange — `POST /api/auth/firebase` (+ `web/server/services/firebaseAuth.js`؛ verify فقط با project id عمومی، بدون service-account). `apiClient` توکن Express را در `localStorage` (`xstudio.expressToken`) نگه می‌دارد و بر Firebase token اولویت می‌دهد؛ تبادل بعد از ورود Google/Email انجام می‌شود. کاربر جدید Firebase با نقش `Viewer` ساخته می‌شود. **الزام:** `NEXT_PUBLIC_FIREBASE_PROJECT_ID` در env Express (در `web/.env.example` مستند شد)؛ بدون آن 503 + fallback. تست‌ها: Express **۷۹/۷۹** (۹ assertion جدید) + Next **۱۸/۱۸** + build سبز.
- **نکته ترمینال:** گاهی کاراکتر «ز» به ابتدای فرمان تزریق می‌شود و `cd`/`npm` اول را می‌شکند ⇒ با یک دستور مقدماتی بی‌اثر (`$null = 1;`) جذبش کن و برای npm از `--prefix` استفاده کن.
- **G1 تصمیم گرفته شد (۲۰۲۶-۱۲-۰۷): Firestore (گزینهٔ ب).** ثبت در `DECISIONS_G1-G5.md`. اسکریپت `backend/scripts/migrate-json-to-firestore.ts` حالت `--dry-run` و `STORE_JSON_PATH` گرفت و کلیدهای credential را از settings حذف می‌کند (P2-1). dry-run: **۱۵۳ سند** (۱۳ کالکشن + settings/general با ۹ کلید سالم و ۱ کلید حذف‌شده). **اجرای live مسدود بر service-account است** (`FIREBASE_PRIVATE_KEY` در `.env` فقط ۶۱ کاراکتر و `FIREBASE_CLIENT_EMAIL` غایب) — Runbook در `docs/firestore-migration.md`. backend vitest ۴۴/۴۴ سبز.
- **Sprint 4 (Content OS) کامل شد (۲۰۲۶-۱۲-۰۷):** همهٔ ماژول‌های `src/lib/content/` از قبل بودند؛ تنها خلأ T-056 بود ⇒ `ensureCoreCmsSchemas()` در `web/server/db.js` اسکیمای `content_brief` را idempotent ثبت می‌کند (seed + store قدیمی). نکته: `brief.ts` اعتبارسنجی دستی دارد نه Zod (zod در ai-studio-web نصب نیست). تست‌ها: Express **۸۱/۸۱** + Next **۱۸/۱۸** + build سبز. **Sprint 0–4 + GAP-1 تمام شد؛ تصمیم‌های باز بعدی: G2 (دیپلوی) و G3 (RAG فارسی).**
- **G3 + AI Ops (T-041) انجام شد (۲۰۲۶-۱۲-۰۸):** `PersianRagProvider` ثبت شد (`persian-rag` در `registry`) + `AI_FALLBACK_PROVIDER=qwen-local` فعال (failover `nvidia-build → qwen-local`). `.env.local` / `.env.example` به‌روز شد. استراتژی: **الف** (ادغام در `/api/ai` به‌عنوان provider دوم). ۱۰ assertion جدید + build/tests سبز.

- **G3 + AI Ops انجام شد (۲۰۲۶-۱۲-۰۸):** `PersianRagProvider` (`src/lib/ai/persianRagProvider.ts`) به‌عنوان provider دوم RAG در `providerRegistry` ثبت شد (انتخاب الف). endpoint فقط از `PERSIAN_RAG_ENDPOINT` خوانده می‌شود؛ نبودش ⇒ `AIProviderError(503)` و failover به `AI_FALLBACK_PROVIDER=qwen-local` (زنجیره `nvidia-build → qwen-local`). تست `tests/persianRagProvider.test.ts` اضافه شد؛ نتیجه: **۱۹/۱۹ deterministic + build سبز**. برای فعال‌سازی واقعی «هِژی» باید endpoint سرویس HTTP ایجنت در env تنظیم شود.

- **«هِژی» واقعاً HTTP شد (۲۰۲۶-۱۲-۰۸):** `main.py` حالا `GET /api/v1/rag/health` و `POST /api/v1/rag/answer` دارد (import تنبل `agent.ask`؛ بدون وابستگی‌های RAG هم بوت اصلی سالم می‌ماند). `agent.py` برای نبود `integrations.humanizer_adapter` fallback identity دارد. `ingest.py` اجرا شد و **۸۴ سند → ۱٬۳۳۷ چانک** در `chroma_db` (gitignored) ساخته شد. `PERSIAN_RAG_ENDPOINT=http://127.0.0.1:8000/api/v1/rag/answer` در `.env.local` و `.env.example` تنظیم شد. تست جدید `tests/test_persian_rag_api.py`؛ نتیجه: Python **۶۸/۶۸** + Next **۱۹/۱۹**. نکتهٔ محیط: `.venv` در canonical نیست؛ از `python_embed\python.exe` استفاده کن و برای اسکریپت‌های ریشه `sys.path.insert(0,'.')` لازم است.

- **Hardening/Production Pack انجام شد (۲۰۲۶-۱۲-۰۸):** `GET /api/health/ready` برای readiness دیتابیس/users بدون network call؛ `web/server/productionGuards.js` در production غایب/پیش‌فرض/کوتاه بودن `JWT_SECRET` را fail-fast می‌کند (development/test skip). `tools/backup-platform.ps1` با validate JSON + manifest SHA256 + retention فقط در `artifacts/backups` ساخته و اجرا شد (`platform-20261211-185147`). Runbook در `docs/production-hardening.md`. Express **۸۷/۸۷**.