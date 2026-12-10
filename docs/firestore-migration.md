# مهاجرت JSON → Firestore (G1 = گزینهٔ ب) — Runbook اجرا

> **وضعیت (۲۰۲۶-۱۲-۰۷):** ابزار مهاجرت آماده و dry-run تأیید شد؛ اجرای live نیازمند service-account معتبر است.
> **اسکریپت:** `backend/scripts/migrate-json-to-firestore.ts`

## نتیجهٔ dry-run تأییدشده (اجرا روی `web/data/store.json`)

| کالکشن مقصد | رکورد |
|---|---|
| leads | ۲ |
| projects | ۲ |
| hubs | ۸ |
| services | ۵ |
| agents | ۳۰ |
| cms_schemas | ۲ |
| cms_records | ۲ |
| erp_invoices | ۳ |
| erp_team | ۴ |
| erp_vendors | ۰ |
| erp_okrs | ۲ |
| knowledge_docs | ۸۴ |
| audit_logs | ۸ |
| settings/general | ۱ سند (۹ کلید سالم، **۱ کلید credential حذف شد**) |
| **جمع** | **۱۵۳** |

## قواعد امنیتی (P2-1)
- `defaultPasskey` و هر کلید با الگوی `passkey|password|secret|token` **از سند settings حذف می‌شود** و به Firestore نمی‌رود.
- رکوردهای کاربران (`users.json` با `passwordHash`) **اصلاً در نقشهٔ مهاجرت نیستند** — جابه‌جایی حساب‌ها موضوع جدا و دستی است.
- هیچ‌گاه روی `store.json` زنده تست/مهاجرت آزمایشی اجرا نکن؛ از `STORE_JSON_PATH` برای نسخهٔ پشتیبان استفاده کن.

## گام‌های اجرای live (نیازمند دسترسی ادمین Firebase)

۱. **ساخت service-account** در پروژهٔ `high-wave-3mbw7`:
   - Firebase Console → Project Settings → Service Accounts → Generate New Private Key
   - نقش لازم: `Cloud Datastore User` (یا Owner برای محیط dev)
   - فایل JSON را **خارج از مخزن** نگه دار (مثلاً `%USERPROFILE%\.secrets\xstudio-sa.json`) — هرگز commit نشود.

۲. **تنظیم env در `backend/.env`** (الگو در `backend/.env.example`):
   ```env
   FIREBASE_PROJECT_ID=high-wave-3mbw7
   FIREBASE_CLIENT_EMAIL=<service-account-email>
   FIREBASE_PRIVATE_KEY="-----BEGIN PRIVATE KEY-----\n...\n-----END PRIVATE KEY-----"
   # یا به‌جای دو مورد بالا:
   GOOGLE_APPLICATION_CREDENTIALS=C:\Users\Mohan\.secrets\xstudio-sa.json
   ```
   > وضعیت فعلی `.env`: `FIREBASE_PRIVATE_KEY` فقط ۶۱ کاراکتر و `FIREBASE_CLIENT_EMAIL` غایب است ⇒ اجرای live با این مقادیر شکست می‌خورد.

۳. **پشتیبان‌گیری از دیتابیس زنده:**
   ```powershell
   Copy-Item web/data/store.json "$env:TEMP/store-backup-$(Get-Date -Format yyyyMMdd-HHmmss).json"
   ```

۴. **Dry-run روی نسخهٔ پشتیبان:**
   ```powershell
   cd backend
   $env:STORE_JSON_PATH = "$env:TEMP/store-backup-<timestamp>.json"
   npx tsx scripts/migrate-json-to-firestore.ts --dry-run
   ```

۵. **اجرای live (idempotent — `merge: true`):**
   ```powershell
   npx tsx scripts/migrate-json-to-firestore.ts
   ```
   خروجی مورد انتظار: `Total records migrated: 153`

۶. **راستی‌آزمایی:** شمارش سندها در Firestore Console با جدول dry-run تطبیق داده شود؛ سند `settings/general` نباید هیچ کلید credential داشته باشد.

۷. **قطع تناقض هم‌پورتی (الزام G1):** هنگام فعال‌سازی `backend/` در کنار `web/`، پورت‌ها را جدا کن:
   ```env
   # backend/.env
   PORT=5001
   ```
   سپس `NEXT_PUBLIC_API_URL`/`EXPRESS_ORIGIN` متناسب به‌روز شود (وابسته به G2 — استراتژی دیپلوی).

۸. **پس از پایدارشدن:** `web/data/store.json` به‌عنوان آرشیو read-only باقی بماند؛ نوشتن جدید فقط از مسیر Firestore.

## Rollback
- چون نوشتن با `merge: true` و روی idهای همان رکوردهاست، اجرای مجدد امن است.
- برای بازگشت: `web/` با همان `store.json` (دست‌نخورده) بالا می‌آید؛ اسناد تازه در Firestore با پیشوند `_migratedAt` قابل شناسایی و حذف‌اند.
