@echo off
REM ============================================================
REM  X Studio — Start All Services (verified layout)
REM    Main site (Next.js)   -> http://localhost:3000
REM    Backend  (Express)    -> http://localhost:5000
REM    AI  (Ollama)          -> http://localhost:11434 (qwen3:8b)
REM  Code references kept in sync:
REM    ai-studio-web/next.config.ts       (EXPRESS_ORIGIN proxy)
REM    ai-studio-web/src/lib/ai/qwenLocalProvider.ts  (AI endpoint + model)
REM    web/server/server.js               (PORT env)
REM  NOTE: LiteLLM (:4001) is no longer required — the Next.js
REM        /api/ai route calls Ollama's OpenAI-compatible API directly.
REM ============================================================
set ROOT=C:\Users\Mohan\Documents\XStudio\XStudio-AntiGravity

REM  NOTE: this host runs sing-box with a WinINET system proxy (127.0.0.1:10809).
REM        Node/Python HTTP clients must bypass it for loopback traffic, otherwise
REM        internal calls (Express <-> FastAPI <-> Ollama) are answered with
REM        "503 Service Unavailable" and an empty body by the proxy.
set NO_PROXY=localhost,127.0.0.1,::1
set no_proxy=localhost,127.0.0.1,::1

echo [1/2] Starting Express backend on :5000 ...
start "" /min cmd /c "cd /d %ROOT%web && set PORT=5000&& set NO_PROXY=%NO_PROXY%&& set no_proxy=%no_proxy%&& node server/server.js"

echo [2/2] Starting Next.js main site on :3000 ...
start "" /min cmd /c "cd /d %ROOT%ai-studio-web && set PORT=3000&& npm start"

echo.
echo  Main site : http://localhost:3000   (all routes: /, /chat, /dashboard, /os, /cms, /erp ...)
echo  Backend   : http://localhost:5000
echo  AI model  : Ollama :11434 (qwen3:8b)