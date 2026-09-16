@echo off
REM ============================================================
REM  X Studio — Start All Services (verified layout)
REM    Main site (Next.js)   -> http://localhost:3000
REM    Backend  (Express)    -> http://localhost:5000
REM    AI  (Ollama)          -> http://localhost:11434 (qwen2.5:3b-instruct)
REM  Code references kept in sync:
REM    ai-studio-web/next.config.ts       (EXPRESS_ORIGIN proxy)
REM    ai-studio-web/src/lib/ai/qwenLocalProvider.ts  (AI endpoint + model)
REM    web/server/server.js               (PORT env)
REM  NOTE: LiteLLM (:4001) is no longer required — the Next.js
REM        /api/ai route calls Ollama's OpenAI-compatible API directly.
REM ============================================================
setlocal
set ROOT=%~dp0

echo [1/2] Starting Express backend on :5000 ...
start "XStudio-Express-5000" /min cmd /c "cd /d %ROOT%web && set PORT=5000&& node server/server.js"

echo [2/2] Starting Next.js main site on :3000 ...
start "XStudio-Next-3000" /min cmd /c "cd /d %ROOT%ai-studio-web && set PORT=3000&& npm start"

echo.
echo  Main site : http://localhost:3000   (all routes: /, /chat, /dashboard, /os, /cms, /erp ...)
echo  Backend   : http://localhost:5000
echo  AI model  : Ollama :11434 (qwen2.5:3b-instruct)
endlocal