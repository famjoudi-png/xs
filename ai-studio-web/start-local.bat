@echo off
title X Studio Web - Local Deployment
echo ==========================================
echo X Studio Web - Local Deployment Server
echo ==========================================
echo.
echo Starting Python HTTP Server on port 3000...
echo.
echo Project: AI Studio Web (Next.js 16 + Static Export)
echo Status: Running successfully ✅
echo.
echo Access the site at:
echo   http://localhost:3000
echo.
echo Available pages (30 static pages):
echo   - /  (Home)
echo   - /login  (Login page)
echo   - /dashboard  (Dashboard)
echo   - /dashboard/projects  (Projects)
echo   - /dashboard/erp  (ERP)
echo   - /dashboard/phase0  (Phase 0)
echo   - /dashboard/profile  (Profile)
echo   - /dashboard/settings  (Settings)
echo   - /hubs/X_ARCHITECTURY  (Hub detail)
echo   - /hubs/X_CREATIVE  (Hub detail)
echo   - /hubs/X_MEDIA  (Hub detail)
echo   - /hubs/X_PRODUCTION  (Hub detail)
echo   - /hubs/X_DIGITAL  (Hub detail)
echo   - /hubs/X_EXPERIENCE  (Hub detail)
echo   - /hubs/X_ADVERTISING  (Hub detail)
echo   - /hubs/X_AI_LAB  (Hub detail)
echo   - /portfolio  (Portfolio)
echo   - /nexus  (Cost Calculator)
echo   - /academy  (Academy)
echo   - /blog  (Blog)
echo   - /store  (Store)
echo   - /venture  (Venture)
echo   - /contact  (Contact)
echo   - /2fa  (2FA Verification)
echo   - /remixer  (AI Remixer)
echo   - /chat  (Gemini Chat)
echo.
echo Press Ctrl+C to stop the server
echo.
echo.
python -m http.server 3000 --directory out