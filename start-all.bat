@echo off
REM ============================================================
REM  X Studio — Start All Services (verified layout)
REM    Main site (Next.js)   -> http://localhost:3000
REM    Backend  (Express)    -> http://localhost:5000
REM    X OS API (FastAPI)    -> http://localhost:8000
REM    AI  (Ollama)          -> http://localhost:11434 (qwen3:8b)
REM  Code references kept in sync:
REM    ai-studio-web/next.config.ts       (EXPRESS_ORIGIN proxy)
REM    ai-studio-web/src/lib/ai/qwenLocalProvider.ts  (AI endpoint + model)
REM    web/server/server.js               (PORT env)
REM  NOTE: LiteLLM (:4001) is no longer required — the Next.js
REM        /api/ai route calls Ollama's OpenAI-compatible API directly.
REM ============================================================
REM  NOTE: no trailing backslash — every path below appends its own separator.
REM        `%ROOT%web` (no separator) resolved to "...XStudio-AntiGravityweb",
REM        so the Express and Next.js services silently never started.
set ROOT=C:\Users\Mohan\Documents\XStudio\XStudio-AntiGravity

REM  NOTE: this host runs sing-box with a WinINET system proxy (127.0.0.1:10809).
REM        Node/Python HTTP clients must bypass it for loopback traffic, otherwise
REM        internal calls (Express <-> FastAPI <-> Ollama) are answered with
REM        "503 Service Unavailable" and an empty body by the proxy.
set NO_PROXY=localhost,127.0.0.1,::1
set no_proxy=localhost,127.0.0.1,::1

echo [1/3] Starting Express backend on :5000 ...
start "" /min cmd /c "cd /d %ROOT%\web && set PORT=5000&& set NO_PROXY=%NO_PROXY%&& set no_proxy=%no_proxy%&& node server/server.js"

REM  NOTE: `main:app` is the canonical X OS app on :8000 — it is a superset of
REM        xos_services.main:app (contracts registry + HeyGen proxy + all
REM        routers). The Next.js proxy and the factory scripts both call it.
echo [2/3] Starting FastAPI X OS on :8000 ...
start "" /min cmd /c "cd /d %ROOT% && set NO_PROXY=%NO_PROXY%&& set no_proxy=%no_proxy%&& python -m uvicorn main:app --host 127.0.0.1 --port 8000"

REM  NOTE: `npm start` needs the *server* build, which now lives in
REM        ai-studio-web/.next-server/ (see ai-studio-web/next.config.ts).
REM        A STATIC_EXPORT build (Scripts/build-netlify.mjs) writes to
REM        ai-studio-web/out/ and uses .next/ for its own artifacts, so it can
REM        no longer overwrite the server build and break `next start`.
echo [3/3] Starting Next.js main site on :3000 ...
start "" /min cmd /c "cd /d %ROOT%\ai-studio-web && set PORT=3000&& npm start"

echo.
echo  Main site : http://localhost:3000   (all routes: /, /chat, /dashboard, /os, /cms, /erp ...)
echo  Backend   : http://localhost:5000
echo  X OS API  : http://localhost:8000/docs  (FastAPI — /api/v1/video-factory/*)
echo  AI model  : Ollama :11434 (qwen3:8b)
