# X Studio — Workspace Sync State

> این سند قرارداد همگام‌سازی بین دو ایجنت (Cline/Core و Hermes) است.
> هر ایجنت پیش از commit یا deploy باید این سند را بخواند.

## ۱) مسیرها

| نقش | مسیر | توضیح |
|---|---|---|
| **Canonical (منبع حقیقت)** | `C:\Users\Mohan\Documents\XStudio\XStudio-AntiGravity` | روی SSD، git دارد، سرویس‌ها از اینجا اجرا می‌شوند |
| **Mirror (سندباکس ابزارها)** | `D:\XStudio-AntiGravity` | همان محتوا، برای ابزار/تست سریع؛ git مستقل با همان history |
| اسکریپت همگام‌سازی | `tools\sync-workspaces.ps1` | در هر دو مسیر |

## ۲) قاعدهٔ مالکیت (برای جلوگیری از بازنویسی کار یکدیگر)

**Core / Cline owns** — فایل‌هایی که هرگز نباید Hermes آن‌ها را بازنویسی کند:
`main.py`, `agent.py`, `config.py`, `.env*`, `package.json`, `start-all.bat`, `run-build.bat`,
`web/server/**` (به‌ویژه `services/ragService.js`, `services/scrapingService.js`,
`services/browserService.js`, `services/workflowIntegration.js`, `services/strategicService.js`
و `routes/scrapingRoutes.js`, `routes/browserRoutes.js`, `routes/ragRoutes.js`,
`routes/workflowRoutes.js`, `routes/strategicRoutes.js`),
`web/public/scraping.html`, `web/public/js/scraping.js`, `web/public/os.html`, `web/public/js/os.js`,
`xos_services/scraper/**`, `xos_services/main.py` (ثبت scraper router)، `memory/**`, `hooks/**`, `.github/**`.

**Hermes / factory owns** — فایل‌هایی که Core نباید آن‌ها را بازنویسی کند:
`xos_services/video_factory/**` (شامل `discovery.py`, `engine.py`, `router.py`, `schemas.py`),
`xos_services/knowledge_router.py`,
`Scripts\content_agent.py`, `Scripts\discovery_agent.py`, `Scripts\video_agent.py`,
`Scripts\audio_agent.py`, `Scripts\publish_agent.py`, `Scripts\media_render.py`,
`Scripts\assembly_agent.py`, `Scripts\run_factory.py`, `Scripts\data\molana_ghazals.json`,
`outputs/**`, `storage/**`, `web/data/factory/**`, `tests\_*.py`, `tests\factory_probe.py`.

> ⚠️ **افزودهٔ Core در ۲۰۲۶-۱۲-۰۵ (قرارداد متادیتا و تگ — MTE v1):**
> `xos_services/video_factory/metadata.py` + `xos_services/video_factory/METADATA_CONTRACT.md`
> و سه endpoint تازه در `video_factory/router.py` (`/metadata-schema`، `/metadata/prefill`،
> `/metadata/validate`) به‌همراه `metadata_profile` در `engine.py`/`schemas.py` **افزودهٔ Core است**
> و نباید بازنویسی/حذف شود؛ بقیهٔ فایل‌های `video_factory/**` همچنان مالکیت Hermes است.
> نسخهٔ تولیدشدهٔ فرانت‌اند با دستور زیر همگام می‌شود:
> `python xos_services/video_factory/metadata.py --export ai-studio-web/src/lib/content/metadataSchema.json`

## ۳) دستورات همگام‌سازی

```powershell
# از مسیر canonical اجرا شود
.\tools\sync-workspaces.ps1            # mirror -> canonical (core)  + canonical -> mirror (hermes)
.\tools\sync-workspaces.ps1 -Reverse   # canonical -> mirror (core)  + canonical -> mirror (hermes)
.\tools\sync-workspaces.ps1 -CoreOnly  # فقط مسیرهای مالک Core (فایل‌های Hermes دست‌نخورده)
.\tools\sync-workspaces.ps1 -DryRun    # فقط پیش‌نمایش
```

- فایل‌های بازنویسی‌شده پیش از overwrite در `<مقصد>\.sync-backup\<timestamp>\` نگه‌داری می‌شوند.
- لاگ هر اجرا: `<canonical>\.sync-backup\sync-<timestamp>.log`
- در فاز Hermes اگر فایل مقصد **تازه‌تر** باشد (ویرایش هم‌زمان Hermes) overwrite نمی‌شود ⇒ `SKIP (destination newer)`.
- **قانون:** بعد از هر دستهٔ کار، یک‌بار `-Reverse` (اگر در canonical کار کرده‌ای) یا یک‌بار بدون `-Reverse`
  (اگر در mirror کار کرده‌ای) اجرا کن. اگر فقط مالکیت Core را تغییر داده‌ای، `-CoreOnly` امن‌تر است.

## ۴) نقشهٔ سرویس‌ها (اجرا از canonical)

| سرویس | پورت | دستور |
|---|---|---|
| Express (Crawlee/Playwright/RAG/Workflow/Strategic) | 5000 | `cd web; $env:PORT=5000; node server/server.js` |
| FastAPI X OS | 8000 | `python -m uvicorn xos_services.main:app --host 127.0.0.1 --port 8000` |
| Next.js (AI Studio) | 3000 | `cd ai-studio-web; npm run dev -- -p 3000` (پس از `npm install`) |
| Static bundle (همان صفحهٔ نخست، بدون Node) | 8099 | `node Scripts/serve-local.mjs 8099` (پس از `node Scripts/build-netlify.mjs`) — پورت ۸۰۸۰ روی این ماشین اشغال است (Adobe Connect) |
| Ollama | 11434 | سرویس محلی (`qwen3:8b`, `hermes3:3b`, `bge-m3:latest` — نصب و تأییدشده) |

> ⚠️ **پراکسی سیستمی:** روی این ماشین sing-box با پراکسی WinINET (`127.0.0.1:10809`) فعال است و کلاینت‌های
> HTTP به loopback را از پراکسی رد می‌کنند ⇒ پاسخ `503` با بدنهٔ خالی. همیشه `NO_PROXY=localhost,127.0.0.1,::1`
> را ست کن (`start-all.bat` این کار را می‌کند) و در Python از `httpx.AsyncClient(trust_env=False)` استفاده کن.

مسیرهای API جدید:
- `POST /api/scraping/url` · `/api/scraping/batch` · `GET /api/scraping/jobs[/:jobId]`
- `POST /api/browser/screenshot` · `/api/browser/pdf` · `/api/browser/automate`
- `POST /api/rag/ingest` · `/api/rag/retrieve` · `/api/rag/generate` · `DELETE /api/rag/document/:docId` · `GET /api/rag/stats`
- `POST /api/workflow/scrape` · `GET /api/workflow/project/:projectId` · `GET /api/workflow/preset/:phase` · `GET /api/workflow/:workflowId`
- `GET /api/strategic/intelligence` · `/agents` · `/audit` · `/evolution` · `POST /api/strategic/delegate`
- FastAPI: `POST /api/v1/scraper/url|batch|browser/*` (پروکسی به Express + ثبت در Knowledge base)
- **Changes dashboard:** `http://localhost:5000/changes.html` (همچنین از AI Studio: `http://localhost:3000/changes/`) —
  کامیت‌های زندهٔ C و D، پاریتی MD5 فایل‌های کلیدی و وضعیت آنلاین/آفلاین سرویس‌ها. دادهٔ JSON: `GET /api/changes`.

## ۵) تصمیم‌های فنی تثبیت‌شده (۱۲-۰۴-۲۰۲۶)

1. **مسیر canonical = C** (SSD). `start-all.bat` از قبل به همین مسیر اشاره می‌کند.
2. **RAG storage**: اگر سرور ChromaDB در دسترس باشد (`CHROMA_PORT` صریح، پیش‌فرض 8010 — چون 8000 پورت X OS است) استفاده می‌شود؛
   در غیر این‌صورت `LocalVectorStore` روی `web/data/rag_vectors.json` کار می‌کند. (chromadb JS نسخهٔ 1.10.5 حالت embedded ندارد.)
3. **Embedding**: `Ollama /api/embed` با مدل `bge-m3:latest` (نصب و تأییدشده، ۱۰۲۴ بعد)؛ fallback قطعیِ lexical (1024 بعد) با آستانهٔ 0.02.
   مدل‌های NVIDIA برای embedding (e5-v5، nv-embed-v1، llama-3.2-nv-embedqa) همگی EOL شده‌اند (410).
4. **Generation**: زنجیرهٔ `Ollama (qwen3:8b) → NVIDIA (GEN_MODEL + GEN_FALLBACKS) → LiteLLM`. مدل‌های `moonshotai/kimi-k3`،
   `openai/gpt-oss-120b`، `minimaxai/minimax-m3` نیز EOL هستند؛ فقط `nvidia/nemotron-3-ultra-550b-a55b` پاسخ می‌دهد.
5. **FastAPI**: روتر scraper در `xos_services/main.py` ثبت شد (اپ واقعی `:8000`)؛ `main.py` ریشه یک app دوم است.
6. **دانش**: `_ingest_to_knowledge` از `request.app.state.store` استفاده می‌کند (Store فرایندی است، نه سراسری).
7. **Crawlee روی ویندوز**: پیش از `require('crawlee')` در `web/server/services/scrapingService.js` ست می‌شود:
   `CRAWLEE_SYSTEM_INFO_V2=false` (جدول PowerShell قابل parse نیست)، `CRAWLEE_MEMORY_MBYTES=4096`،
   `CRAWLEE_PERSIST_STORAGE=false` (مسیر legacy `wmic.exe` در ویندوز ۱۱ حذف شده).
8. **Dedupe اسکرپ**: هر درخواست Crawlee `uniqueKey` یکتا دارد ⇒ اسکرپ تکراریِ همان URL خطای 404 نمی‌دهد.
9. **پراکسی**: `httpx.AsyncClient(trust_env=False)` در `xos_services/scraper/router.py` + `NO_PROXY` در `start-all.bat`.
10. **صفحهٔ نخست**: `ai-studio-web/next.config.ts` در شاخهٔ `STATIC_EXPORT=1` باید `output: "export"` باشد (نه `"standalone"`)،
    وگرنه `ai-studio-web/out/` ساخته نمی‌شود و Express به قالب قدیمی `web/public/index.html` fallback می‌کند.
    ساخت: `node Scripts/build-netlify.mjs` (خودش `src/app/api` را موقتاً کنار می‌گذارد چون export با Route Handler سازگار نیست).

## ۶) وضعیت اعتبارسنجی (۱۲-۰۴-۲۰۲۶، اجرا از canonical)

| Endpoint | نتیجه |
|---|---|
| `GET /api/rag/stats` | ✅ `embeddingProvider=ollama`، `embeddingModel=bge-m3` |
| `POST /api/scraping/url` (تازه + تکراری) | ✅ بدون 404/503 |
| `POST /api/scraping/batch` · `/api/browser/screenshot|pdf|automate` | ✅ |
| `POST /api/rag/ingest|retrieve|generate` | ✅ |
| `GET /api/workflow/preset/3` · `GET /api/strategic/intelligence` | ✅ |
| `POST /api/v1/scraper/url` (`save_to_knowledge=true`) · `/batch` | ✅ |
| `POST /api/v1/scraper/browser/screenshot?url=...` | ✅ (پارامتر `url` از query string خوانده می‌شود، نه body) |

## ۷) کارهای باز

- **Apify MCP** (`@apify/mcp-server`) هنوز نصب/سرویس نشده؛ به‌صورت سرور جدا (npx/Docker) و پراکسی `/api/mcp/*` یا به‌عنوان capability آژنت.
- سطح AI Tools در Next.js (`ai-studio-web`) هنوز به ماژول‌های scraping/RAG/workflow وصل نشده است (AI Studio روی `:3000` بالا آمده و به Express/FastAPI پراکسی می‌کند).
- ممیزی باقی‌ماندهٔ call-siteهای `httpx`/`requests` در `xos_services/` برای `trust_env=False` (فعلاً فقط scraper router پوشش داده شده).
- پاک‌سازی تاریخچهٔ git از رازها (`git filter-repo` + force push) — نیازمند تصمیم کاربر.
- **Cognitive router** (`xos_services/knowledge_router.py`) روی `/health` همچنان `disabled` است: `numpy` نصب شد ولی `chonkie` (و بقیهٔ
  `requirements-cognitive.txt`: crawl4ai، dspy، ragas، datasets) اختیاری و سنگین است و طبق طراحی برای بوت هستهٔ API لازم نیست
  ⇒ فقط در صورت نیاز واقعی به موتور chunking نصب شود.
