# 📊 XStudio-AntiGravity — گزارش جامع اقدامات (Project Actions Report)

> **هدف این سند:** انتقال تجربه کامل ممیزی، نصب، رفع اشکال و راه‌اندازی پروژه به هر AI / توسعه‌دهنده دیگری برای الهام‌گیری و ادامه کار.
> **تاریخ:** 2026-09-05 • **محیط:** Windows 11 • PowerShell 7.6.5 • Node v24.19.0

---

## ۱) نقشه پروژه (Workspace Structure)

```
XStudio-AntiGravity/
├── web/                      → پلتفرم وب Studio X (Node/Express + استاتیک)
│   ├── server/               → server.js, db.js, agentMesh.js, workflowEngine.js + ۸ router
│   ├── public/               → index.html, os.html, cms.html, erp.html, js/api.js
│   ├── tests/api.test.js     → ۱۵ تست API
│   ├── netlify.toml          → کانفیگ دیپلوی Netlify
│   └── package.json          → express, cors, firebase, firebase-admin, playwright, puppeteer
├── remix-x-studio/           → اپ اندروید Kotlin/Jetpack Compose (Gradle KTS)
│   ├── app/build.gradle.kts  → compileSdk 34, minSdk 24, Firebase, Hilt, Room, Retrofit
│   ├── gradle/libs.versions.toml → نسخه‌های متمرکز (AGP 8.4.2, Kotlin 1.9.24, FB BOM 33.1.2)
│   ├── app/google-services.json → کانفیگ Firebase اندروید ✅
│   ├── .github/workflows/android.yml → CI/CD: JDK 17 Zulu → test → assembleDebug → APK
│   └── firebase-applet-config.json → Firebase Web App (projectId: high-wave-3mbw7)
├── Skill/ui-ux-pro-max-skill-main/ → پکیج اسکیل UI/UX برای دستیارهای هوش مصنوعی
├── MD/                        → ~۹۰ سند معماری و حاکمیت سازمانی (L0 تا L8)
└── ScreenShot/                → تصاویر
```

**مفهوم کلیدی:** دو محصولِ جدا با یک داکس‌بیس مشترک — ۱) اپ اندروید «Remix X Studio» (CMS Admin + شبکه چندکاربره Firestore) و ۲) پلتفرم وب «X Studio Universal» (CMS هدلس + ERP + AI Mesh).

---

## ۲) ممیزی محیط (Environment Audit)

| مؤلفه | وضعیت | جزئیات |
|---|---|---|
| Firebase CLI | ✅ نصب | v15.29.0 @ `C:\Users\Mohan\AppData\Roaming\npm` (npm global) |
| Node.js | ✅ | v24.19.0 |
| JDK | ✅ (با هشدار) | JAVA_HOME = Adoptium JDK 25.0.4 + JBR اندروید استودیو 25.0.2 — ⚠️ AGP 8.4.2 رسماً JDK 17 می‌خواهد |
| Android SDK | ✅ | `%LOCALAPPDATA%\Android\Sdk` (build-tools 36, platforms موجود) |
| Gradle CLI | ❌ نصب نبود | و wrapper پروژه (`gradlew.bat`) هم غایب بود → CI می‌شکست |
| Firebase SDK وب | ✅ (در طول جلسات نصب شد) | `firebase@12.18.0`, `firebase-admin@14.3.0` در web |

---

## ۳) اقدامات انجام‌شده (گام‌به‌گام)

### گام ۱ — بررسی Firebase
- `firebase --version` → 15.29.0 ✅ + مسیر نصب مشخص شد.
- جستجوی `firebase` در همه `package.json`ها و `node_modules` → SDK وب در ابتدا غایب بود، بعداً نصب شد.
- یافته: `web/firebase-debug.log` نشان می‌داد `firebase init` به‌خاطر خطای شبکه (`TLS socket disconnected` — تحریم) ناتمام مانده. **درس:** در شبکه ایران، ابزارهای گوگل/گیت‌هاب قابل‌قطع‌اند؛ همیشه fallback آفلاین داشته باش.

### گام ۲ — ممیزی Build/Deploy هر دو پروژه
**وب (web):**
- `netlify.toml` بررسی شد: publish=`public`، build command=`node tests/api.test.js`، ریدایرکت‌های `/os`, `/cms`, `/erp` و هدرهای امنیتی (X-Frame-Options و...) ✅
- تست‌ها اجرا شد: **۱۵/۱۵ PASS** (Leads، Projects 15-فاز، Agents، CMS Passkey مثبت/منفی، ERP Finance، Knowledge Search با ۲۶ سند) ✅
- سرور از فایل `server/server.js` اجرا می‌شود (پورت پیش‌فرض 3000، `process.env.PORT || 3000`).

**اندروید (remix-x-studio):**
- `google-services.json` موجود ✅ — پلاگین google-services در گریدل فعال ✅
- **خلأ ۱:** نبودِ `local.properties` → ساخته شد:
  ```properties
  sdk.dir=C\:\\Users\\Mohan\\AppData\\Local\\Android\\Sdk
  ```
- **خلأ ۲:** نبودِ Gradle Wrapper (`gradlew`/`gradlew.bat`/`gradle-wrapper.jar`) → CI روی `./gradlew testDebugUnitTest` و `./gradlew assembleDebug` شکست می‌خورد. (باز هم قابل رفع با Sync در Android Studio یا `gradle wrapper --gradle-version 8.7`)
- **خلأ ۳:** `GEMINI_API_KEY` در `buildConfigField` خالی است — باید از CI secret تزریق شود.
- **خلأ ۴:** `firebase-crashlytics` در کاتالوگ هست ولی پیاده‌سازی‌اش کامنت است؛ پلاگین crashlytics در root plugins تعریف شده ولی اعمال نمی‌شود — ناهماهنگی جزئی.

### گام ۳ — بازبینی امنیتی و نصب آفلاین اسکیل‌ها
هدف: نصب اسکیل `ui-ux-pro-max` برای Antigravity از مسیر لوکال، **بدون هیچ دانلود شبکه‌ای**.

**بازبینی امنیتی** (با regex روی کل پکیج):
- `eval|new Function` → فقط موارد بی‌خطر (نام کلاس تست، داکیومنت Tailwind)
- `child_process` → فقط `extract.ts` (Expand-Archive/unzip)، `update.ts` (npm -g)، `build.mjs` — مشروع
- خروجی ساخت CLI با tsc ناقص ماند (شبکه قطع بود) → **تصمیم امن:** تقلید دقیقِ رفتار آفلاینِ خود CLI با کپی مستقیم از assetهای باندل‌شده:

منطق نصب (استخراج‌شده از `cli/src/utils/template.ts` و `assets/templates/platforms/agent.json`):
1. `SKILL.md` ارکستراتور با frontmatter + جایگذاری `{{SCRIPT_PATH}} = .agents/skills/ui-ux-pro-max/scripts/search.py`
2. کپی `assets/data` و `assets/scripts` کنار اسکیل
3. کپی ۶ زیراسکیل هم‌سطح (sub-skills)

نتیجه در `.agents/skills/`:
```
ui-ux-pro-max  (SKILL.md + data + scripts)  ← ارکستراتور
brand, design, design-system, ui-styling, banner-design, slides
```
✅ تأیید نهایی: هر ۷ اسکیل + فایل SKILL.md با frontmatter صحیح.

### گام ۴ — راه‌اندازی پیش‌نمایش لوکال‌هاست
چالش‌های محیطی و راه‌حل‌ها (تجربه‌ای مهم!):
1. ترمینال ادغام‌شده گاهی حرف «ز» به ابتدای فرمان تزریق می‌کرد (مشکل RTL) → **راه‌حل:** نوشتن اسکریپت `.ps1` با ابزار ویرایش فایل و اجرای `& script.ps1` (نوشتن فایل از مسیر مطمئن‌تر از تایپ در ترمینال است).
2. `Start-Process` در این محیط هنگ می‌کرد → **راه‌حل:** `cmd /c "... start /b cmd /c \"node server.js > log 2>&1\""`
3. خروجی ترمینال قابل‌دریافت نبود → **راه‌حل:** ریدایرکت خروجی به فایل لاگ و پایش با ابزار خواندن فایل.
4. اشتباه مسیر: `node server.js` باید از `web/server/` اجرا شود نه `web/` (چون فایل در `server/server.js` است).

**نتیجه نهایی:**
```
🚀 Studio X Universal Web Platform is running!
📍 http://localhost:3000/        ← وب‌پورتال
💻 http://localhost:3000/os      ← Web OS
📝 http://localhost:3000/cms     ← Headless CMS
📊 http://localhost:3000/erp     ← Enterprise ERP
🔌 http://localhost:3000/api/health → {"status":"ok","uptime":...}
[XStudio DB] ۸۳ سند حاکمیتی در Knowledge Graph ایندکس شد.
```

---

## ۴) الگوهای قابل استفاده مجدد (Reusable Patterns — برای الهام AI)

1. **ممیزی لایه‌ای:** ابتدا محیط (ابزارها/ورژن‌ها) → سپس ساختار پروژه → بعد فایل‌های build/CI → در آخر اجرا.
2. **امنیت قبل از نصب:** هر پکیج محلی را قبل از اجرا با جستجوی الگوهای خطر (`eval`, `child_process`, دانلود باینری، `process.env` sweep) بررسی کن؛ سپس مسیر **آفلاین/باندل‌شده** را به دانلود شبکه ترجیح بده.
3. **بازتولید رفتار ابزار به‌جای رفع باگ ابزار:** وقتی CLI نصب‌کننده روی شبکه گیر می‌کند، منطقش را از سورس بخوان و همان عملیات کپی را دستی انجام بده.
4. **مقاوم‌سازی ترمینال:** در محیط‌های ناپایدار، هر عملیات را «فایل‌محور» کن (اسکریپت ps1 + لاگ فایل) تا قابل پایش با read_file باشد.
5. **چک‌لیست Build اندروید:** `google-services.json` + `local.properties` + wrapper + JDK سازگار + secretهای API — پنج‌گانه‌ای که نباید جا بماند.
6. **CI را با چشم سرویس‌محور بخوان:** هر مرحله workflow (setup-java, gradlew, upload-artifact) را با واقعیت مخزن تطبیق بده تا شکست‌های پنهان پیدا شوند.

---

### گام ۵ — ادغام پلتفرم مدرن Next.js 16 از Open code (شهریور ۱۴۰۵)
با تأیید کاربر، پلتفرم ۳۰ صفحه‌ای مدرن `ai-studio-web` از مسیر `C:\Users\Mohan\Open code` به مخزن اصلی الحاق و با هسته Express ادغام شد:
1. **انتقال سورس و بیلد استاتیک (`frontend/`):** کپی ۳۲۳ فایل شامل سورس کامپوننت‌های React 19، ریمیکسر و چت هوش مصنوعی، خط‌لوله گیت‌های دهگانه (G1-G10)، استورهای Zustand، و بیلد استاتیک کامل `out/`.
2. **پل ارتباطی API (`frontend/src/lib/apiBridge.ts`):** کلاینت تایپ‌اسکریپت برای فراخوانی بلادرنگ روت‌های Express (`/api/projects`, `/api/leads`, `/api/knowledge`, `/api/agents`, `/api/erp`).
3. **ارتقای سرور Express (`web/server/server.js`):** مسیریابی هوشمند برای سرو همزمان صفحات مدرن Next.js (مانند `/`, `/hubs`, `/nexus`, `/dashboard`, `/chat`, `/remixer`) و حفظ پورتال‌های سازمانی قبلی (`/os`, `/cms`, `/erp`) در کنار درگاه APIها (`/api/*`).
4. **تست و راستی‌آزمایی:** ۱۵/۱۵ تست API پاس شد و کلیه روت‌های وب با کد ۲۰۰ OK پاسخ دادند.

---

## ۵) کارهای باقی‌مانده (Backlog پیشنهادی)

- [ ] تولید Gradle Wrapper (در Android Studio: Sync، یا `gradle wrapper --gradle-version 8.7`) و کامیت کردن آن → رفع شکست CI
- [ ] نصب JDK 17 (Zulu/Temurin) و تنظیم `org.gradle.java.home` در `gradle.properties`
- [ ] ساخت `netlify/functions` برای APIها یا مهاجرت به سرویس‌های فول‌استک
- [ ] تزریق `GEMINI_API_KEY` از secretها در CI (`secrets.GEMINI_API_KEY`)
- [ ] تصمیم درباره Crashlytics (فعال‌سازی کامل یا حذف پلاگین از root)
- [ ] افزودن `.gitignore` برای `local.properties` (نباید کامیت شود!)

---

## ۶) وضعیت نهایی در یک نگاه

| حوزه | وضعیت | جزئیات |
|---|---|---|
| پلتفرم فرانت‌اند | ✅ ادغام شد | Next.js 16 + React 19 + Tailwind v4 + Vazirmatn در `frontend/` (۳۰ صفحه) |
| بک‌اند و API Gateway | ✅ فعال | Express.js + گراف دانش ۸۶ سندی + مش ۳۰ ایجنت |
| Firebase CLI & SDK | ✅ نصب | CLI v15.29.0 + SDK وب |
| تست‌های وب | ✅ 15/15 PASS | تمام اندپوینت‌های پروژه‌ها، لیدها، CMS و ارزیابی |
| پیش‌نمایش لوکال | ✅ فعال روی پورت 3000 | سرو یکپارچه Next.js + Express + OS + CMS + ERP |
| اسکیل‌های AI | ✅ ۷ اسکیل | نصب آفلاین امن در `.agents/skills/` |
| Build اندروید | ⚠️ آماده‌سازی شد | کانفیگ و local.properties موجود؛ نیازمند wrapper و JDK 17 |

*به‌روزرسانی‌شده توسط Antigravity — مستند جامع معماری و اکوسیستم یکپارچه.*



