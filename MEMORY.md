# MEMORY.md - حقایق و تصمیم‌های ماندگار

> معرفی کامل پروژه XStudio-AntiGravity برای عامل‌ها (xstudio با `nvidia/nemotron-3-ultra-550b-a55b` و fallback `qwen3:8b`، و hermes با `hermes3:3b`). آخرین به‌روزرسانی: ۲۰۲۶-۱۰-۰۹.

## پروژه: XStudio-AntiGravity

**ماهیت:** اکوسیستم ۶جزئی در `C:\Users\Mohan\Documents\XStudio-AntiGravity` (شعبهٔ `main` · Node v24 · Python 3.12 · Windows 11). هر جزء به‌تنهایی زنده و قابل اجراست، اما اتصال بین اجزا نیمه‌کاره است — سه بک‌اند موازی وجود دارد که هم‌دیگر را نمی‌شناسند.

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
- معرفی کامل پروژه برای عامل hermes در `C:\Users\Mohan\.openclaw\workspace\projects\xstudio.md` ثبت شده است.

## دستورهای تأیید و تست

- پایتون: `.venv\Scripts\python.exe -m pytest tests/ -q`
- Express Web: `cd web; node tests/api.test.js`
- Firestore Backend: `cd backend; npx vitest run`
- AI Studio: `cd ai-studio-web; npm test`

## تصمیم‌ها و وضعیت‌های مهم

- **P2-1 (باز):** کلیدهای لو رفته در `.env.txt` و `INTEGRATION_GUIDE.md` هنوز tracked هستند؛ چرخش کلید و/یا `git filter-repo` لازم است.
- مخزن با origin همگام است (۲۰۲۶-۱۰-۲۰: push موفق `9815de0b..bc401894 main -> main`، ۱۹ کامیت؛ درخت کاری تمیز). آبجکت LFS گم‌شدهٔ `Skill/NEW/qdrant-master/.../storage.tar.xz` از آپستریم qdrant بازیابی و در store محلی بازسازی شد — اگر دوباره پوش رد شد، فایل دیسک فقط پوینتر ۱۳۲بایتی است، محتوای واقعی در `.git/lfs/objects/47/aa/` است.
- گزارش مرجع: `PROJECT_DEVELOPMENT_REPORT.md` — سیاست شواهد: `CONFIRMED` / `INFERRED` / `RECOMMENDED` / `GAP`؛ هیچ ادعایی بدون شاهد نوشته نشود.
- ⚠️ هرگز مستقیماً در `web/data/store.json` تست ننویس — دیتابیس زندهٔ پلتفرم Express است. مسیرهای hermetic (`DB_FILE_PATH`, `AI_MEMORY_STORE_PATH`, `DB_USERS_FILE_PATH`) محترم شمرده می‌شوند.