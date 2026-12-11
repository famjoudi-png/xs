# Production Hardening Runbook

## 1) Readiness vs liveness
- `GET /api/health` — liveness فقط (process بالاست).
- `GET /api/health/ready` — readiness واقعی: خوانایی/parse بودن `store.json` و در صورت وجود `users.json`، تعداد collectionها، وضعیت `PERSIAN_RAG_ENDPOINT`.
- خروجی `200 ready` یا `503 not_ready`؛ هیچ تماس شبکه‌ای به سرویس‌های بیرونی ندارد تا تست و مانیتورینگ deterministic بماند.

## 2) Production JWT guard
`web/server/productionGuards.js` هنگام boot اگر `NODE_ENV=production` باشد بررسی می‌کند:
- `JWT_SECRET` حتماً ست باشد؛
- مقدار پیش‌فرض مخزن نباشد؛
- حداقل ۳۲ کاراکتر باشد.

در غیر این صورت سرور با پیام واضح متوقف می‌شود. Development و test این guard را skip می‌کنند.

## 3) Backup امن
اسکریپت: `tools/backup-platform.ps1`

```powershell
# پیش‌فرض: artifacts/backups + نگهداری ۱۴ روز
pwsh tools/backup-platform.ps1

# نگهداری ۳۰ روز
pwsh tools/backup-platform.ps1 -RetainDays 30
```

ویژگی‌ها:
- `web/data/store.json` و در صورت وجود `web/data/users.json` را کپی می‌کند؛
- قبل از کپی، JSON را validate می‌کند؛
- `manifest.json` با SHA256 و timestamp می‌سازد؛
- فقط پوشه‌های `platform-*` قدیمی‌تر از retention را حذف می‌کند و مسیر مقصد محدود به `artifacts/backups` است.

### زمان‌بندی در ویندوز
```powershell
schtasks /create /tn "XStudio Platform Backup" /sc daily /st 03:00 `
  /tr "pwsh -NoProfile -File C:\Users\Mohan\Documents\XStudio\XStudio-AntiGravity\tools\backup-platform.ps1"
```

> پوشهٔ `artifacts/` در `.gitignore` است؛ backupها وارد git نمی‌شوند. دسترسی فایل `users.json` در backup را محدود به همان حساب سرویس نگه دارید.

## 4) چک‌لیست قبل از production
- `NODE_ENV=production` و `JWT_SECRET` قوی (۳۲+ کاراکتر)
- `GET /api/health/ready` پاسخ ۲۰۰
- backup آزمایشی + بازیابی روی یک کپی آزمایشی
- `npm test` در web و ai-studio-web و `pytest tests/ -q` سبز
- برای «هِژی»: `GET /api/v1/rag/health` و `index_present=true`
- هیچ secret یا service-account در مسیر tracked قرار ندارد
