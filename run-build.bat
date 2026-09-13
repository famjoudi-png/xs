@echo off
cd /d c:\Users\Mohan\Documents\XStudio-AntiGravity\ai-studio-web
echo === BUILD START %date% %time% ===
call npm run build
echo BUILD_EXIT=%errorlevel%
echo === BUILD DONE %date% %time% ===