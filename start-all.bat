@echo off
REM ============================================================
REM  X Studio — Start All Services (persisted port layout)
REM    Main site (Next.js)   -> http://localhost:4000
REM    Backend  (Express)    -> http://localhost:5000
REM    AI Gateway (LiteLLM)  -> http://localhost:4001  (-> Ollama :11434)
REM  Code references: ai-studio-web route.ts, web aiProvider.js,
REM  web config.js, next.config EXPRESS_ORIGIN — keep in sync.
REM ============================================================
setlocal
set ROOT=%~dp0

echo [1/3] Starting LiteLLM on :4001 ...
start "XStudio-LiteLLM-4001" /min cmd /c "litellm --config C:\xstudio\litellm\config.yaml --port 4001"

echo [2/3] Starting Express backend on :5000 ...
start "XStudio-Express-5000" /min cmd /c "cd /d %ROOT%web && set PORT=5000&& node server/server.js"

echo [3/3] Starting Next.js main site on :4000 ...
start "XStudio-Next-4000" /min cmd /c "cd /d %ROOT%ai-studio-web && set PORT=4000&& npm start"

echo.
echo  Main site : http://localhost:4000
echo  Backend   : http://localhost:5000
echo  AI GW     : http://localhost:4001
endlocal