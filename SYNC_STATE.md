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

## ۳) دستورات همگام‌سازی

```powershell
# از مسیر canonical اجرا شود
.\tools\sync-workspaces.ps1            # mirror -> canonical (core)  + canonical -> mirror (hermes)
.\tools\sync-workspaces.ps1 -Reverse   # canonical -> mirror (core)  + canonical -> mirror (hermes)
.\tools\sync-workspaces.ps1 -DryRun    # فقط پیش‌نمایش
```

- فایل‌های بازنویسی‌شده پیش از overwrite در `<مقصد>\.sync-backup\<timestamp>\` نگه‌داری می‌شوند.
- لاگ هر اجرا: `<canonical>\.sync-backup\sync-<timestamp>.log`
- **قانون:** بعد از هر دستهٔ کار، یک‌بار `-Reverse` (اگر در canonical کار کرده‌ای) یا یک‌بار بدون `-Reverse`
  (اگر در mirror کار کرده‌ای) اجرا کن.

## ۴) نقشهٔ سرویس‌ها (اجرا از canonical)

| سرویس | پورت | دستور |
|---|---|---|
| Express (Crawlee/Playwright/RAG/Workflow/Strategic) | 5000 | `cd web; $env:PORT=5000; node server/server.js` |
| FastAPI X OS | 8000 | `python -m uvicorn xos_services.main:app --host 127.0.0.1 --port 8000` |
| Next.js (AI Studio) | 3000 | `cd ai-studio-web; npm start` |
| Ollama | 11434 | سرویس محلی (`qwen3:8b`, `hermes3:3b`, `bge-m3` در حال دانلود) |

مسیرهای API جدید:
- `POST /api/scraping/url` · `/api/scraping/batch` · `GET /api/scraping/jobs[/:jobId]`
- `POST /api/browser/screenshot` · `/api/browser/pdf` · `/api/browser/automate`
- `POST /api/rag/ingest` · `/api/rag/retrieve` · `/api/rag/generate` · `DELETE /api/rag/document/:docId` · `GET /api/rag/stats`
- `POST /api/workflow/scrape` · `GET /api/workflow/project/:projectId` · `GET /api/workflow/preset/:phase` · `GET /api/workflow/:workflowId`
- `GET /api/strategic/intelligence` · `/agents` · `/audit` · `/evolution` · `POST /api/strategic/delegate`
- FastAPI: `POST /api/v1/scraper/url|batch|browser/*` (پروکسی به Express + ثبت در Knowledge base)

## ۵) تصمیم‌های فنی تثبیت‌شده (۱۲-۰۴-۲۰۲۶)

1. **مسیر canonical = C** (SSD). `start-all.bat` از قبل به همین مسیر اشاره می‌کند.
2. **RAG storage**: اگر سرور ChromaDB در دسترس باشد (`CHROMA_PORT` صریح، پیش‌فرض 8010 — چون 8000 پورت X OS است) استفاده می‌شود؛
   در غیر این‌صورت `LocalVectorStore` روی `web/data/rag_vectors.json` کار می‌کند. (chromadb JS نسخهٔ 1.10.5 حالت embedded ندارد.)
3. **Embedding**: `Ollama /api/embed` با مدل `bge-m3` (در حال دانلود)؛ تا آن زمان fallback قطعیِ lexical (1024 بعد) با آستانهٔ 0.02.
   مدل‌های NVIDIA برای embedding (e5-v5، nv-embed-v1، llama-3.2-nv-embedqa) همگی EOL شده‌اند (410).
4. **Generation**: زنجیرهٔ `Ollama (qwen3:8b) → NVIDIA (GEN_MODEL + GEN_FALLBACKS) → LiteLLM`. مدل‌های `moonshotai/kimi-k3`،
   `openai/gpt-oss-120b`، `minimaxai/minimax-m3` نیز EOL هستند؛ فقط `nvidia/nemotron-3-ultra-550b-a55b` پاسخ می‌دهد.
5. **FastAPI**: روتر scraper در `xos_services/main.py` ثبت شد (اپ واقعی `:8000`)؛ `main.py` ریشه یک app دوم است.
6. **دانش**: `_ingest_to_knowledge` از `request.app.state.store` استفاده می‌کند (Store فرایندی است، نه سراسری).

## ۶) کارهای باز

- نصب Chromium متناسب با Playwright 1.62.1 (`npx playwright install chromium`) — در حال انجام.
- دانلود `bge-m3` برای Ollama — در حال انجام.
- **Apify MCP** (`@apify/mcp-server`) هنوز نصب/سرویس نشده؛ به‌صورت سرور جدا (npx/Docker) و پراکسی `/api/mcp/*` یا به‌عنوان capability آژنت.
- سطح AI Tools در Next.js (`ai-studio-web`) هنوز به ماژول‌های جدید وصل نشده است.
