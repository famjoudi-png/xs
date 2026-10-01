# اطلاع‌نگاشت «نقشه راه ۹۰ روزه Studio X»

جلد محتوایی: از پیشنهاد (Offer) تا اولین درآمد پایدار — ۳ گلوگاه، ۳ فاز، ۱ زنجیره ارزش.

## فایل‌ها

| فایل | کاربرد | ابعاد |
|---|---|---|
| `index.html` | نسخهٔ اصلی و چاپی (ستون عمودی، ۶ بخش) | ۱۲۴۰px عرض، ارتفاع آزاد |
| `story.html` | نسخهٔ استوری اینستاگرام (محتوای فشرده) | ۱۰۸۰×۱۹۲۰ |
| `infographic.css` | تمام استایل‌ها، توکن‌های رنگ، چاپ A3 | — |

## هم‌راستایی با هویت بصری

| موضوع | مقدار | منبع |
|---|---|---|
| خاکستری گرافیتی (۷۰٪) | `#212121` | پالت بریف |
| طوسی سرد (۲۰٪) | `#9E9E9E` | پالت بریف |
| نارنجی سوخته (۱۰٪) | `#FF6B00` | توکن رسمی `--accent-orange` در `web/public/css/variables.css` |
| فونت فارسی | `IRANSansX` | `Scripts/Brand Guidelines.md` §۸ |
| فونت لاتین/اعداد | `Space Grotesk` | `--font-latin` در `variables.css` |

> نکته: بریف هگز نارنجی را مشخص نکرده بود؛ برای جلوگیری از انحراف برند، از توکن رسمی برند
> (`#FF6B00` — همان Copper/Burnt Orange) استفاده شد. حداکثر یک Accent در هر صفحه، طبق
> «قوانین استفاده» در Brand Guidelines.

## فونت‌ها

طبق کنوانسیون خود مخزن (`web/public/index.html` و `web/public/css/app.css`)، صفحه دو خانوادهٔ
فونت را از Google Fonts بارگذاری می‌کند:

- **Vazirmatn** — فونت فارسی (شامل ارقام فارسی)
- **Space Grotesk** — اعداد و متن لاتین

`IRANSansX` به‌عنوان فونت اول برند در استک تعریف شده و در صورت فراهم‌شدن فایل‌ها فعال می‌شود
(بخش `@font-face` در ابتدای `infographic.css`):

```
web/public/assets/fonts/IRANSansX-Regular.woff2
web/public/assets/fonts/IRANSansX-Bold.woff2
```

در نبود این فایل‌ها، چیدمان به‌هم نمی‌ریزد و به `Vazirmatn → Tahoma` برمی‌گردد.

## مشاهده

```bash
# از ریشهٔ مخزن
node web/server/server.js        # سپس: http://localhost:3000/infographics/90-day-roadmap/index.html
# یا بدون سرور: فایل index.html را مستقیم در مرورگر باز کنید
```

## خروجی PNG

```bash
cd web
node scripts/capture-infographic.js          # هر دو نسخه → public/assets/infographics/90-day-roadmap/
node scripts/capture-infographic.js index    # فقط نسخهٔ عمودی
node scripts/capture-infographic.js story    # فقط استوری ۱۰۸۰×۱۹۲۰
```

اگر Chromium در دسترس نبود: `npx puppeteer browsers install chrome` یا چاپ دستی از مرورگر
(Print → Save as PDF، اندازهٔ A3 portrait).

## ساختار محتوا (۶ بخش)

۱. هدر: عنوان، زیرعنوان، شعار «از ایده تا اجرا»
۲. سه گلوگاه حیاتی — استعارهٔ قیف: PMF / موتور فروش / موتور دانش
۳. فازبندی ۹۰ روزه — روز ۱–۳۰ شالوده‌سازی، ۳۱–۶۰ توسعه فروش، ۶۱–۹۰ سیستم‌سازی
۴. زنجیرهٔ علّی خلق ارزش — استعارهٔ حلقه‌های زنجیر: پروژه ← درآمد ← دانش ← قابلیت ← مزیت رقابتی ← ارزش پایدار
۵. اهداف ۹۰ روز — ۳ تا ۵ مشتری فعال، خط لولهٔ فروش، ۳ Case Study، ۱۰ SOP + مخزن پرامپت
۶. خط قرمز طلایی — توقف Media OS / Agent Mesh / Academy / Venture تا تثبیت فروش و دانش

قانون چگالی: هر کارت حداکثر ۱۲ تا ۱۵ کلمه؛ هر بخش یک پیام.
