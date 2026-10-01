# Video Factory — X Studio Content Factory Service

## ۱. هدف
 خط تولید ویدئو (Video Factory) بخشی از اکوسیستم **X Studio** است که با ترکیب هوش مصنوعی، استانداردسازی صنعتی و نظارت انسانی، فرایند ساخت ویدئوهای تبلیغاتی، محتوایی و سازمانی را مقیاس‌پذیر می‌کند.

## ۲. لایه‌های SLA
| سطح (Level) | پاسخگویی (Response Time) | تحویل (Delivery) | اصلاحات (Revisions) | تیم اجرایی | کنترل کیفیت (QA) |
|-------------|------------------------|------------------|---------------------|-----------|----------------|
| **Essential** | ۲۴–۴۸ ساعت کاری | ۳–۵ روز کاری | ۱ | AI Artist + تدوین‌گر | ۲ لایه (فنی و بصری) |
| **Professional** | ۴–۲۴ ساعت کاری | ۵–۱۰ روز کاری | ۲ | Creative Director + تیم کامل | ۴ لایه (فنی، خلاق، برند, کسب‌وکار) |
| **Enterprise** | ۲–۴ ساعت (فوری) | جدول اختصاصی | انعطاف‌پذیر | تیم اختصاصی + Customer Success Manager | ۴ لایه + داشبورد زنده |

## ۳. بسته‌های محصول (Product Packages)

| کد بسته | سطح SLA | خروجی‌ها |
|--------|----------|----------|
| **X_LAUNCH** | Essential | جلسه کشف، هویت بصری اینستاگرام، ۹–۱۲ تصویر AI، ۲ کاروسل، ۱۲ استوری + تقویم انتشار |
| **X_VIDEO_ESSENTIAL** | Essential | Essentials + سناریو/استوری‌بورد، ۴ ویدئو کوتاه AI، ۴ تیزر، کاور |
| **X_VIDEO_PRO** | Professional | استراتژی کامل، ۸–۱۲ ویدئو حرفه‌ای، موشن‌دیزاین، نریشن، گزارش تحلیلی |
| **X_AI_CONTENT_FACTORY** | Enterprise | استقرار کامل کارخانه محتوا + Production Bible + کتابخانه دارایی + SOP + آموزش تیم |

## ۴. فرمول.evaluate هزینه (Cost Estimation Formula)

$$\text{هزینه کل} = \left( \text{قیمت پایه سطح SLA} \times \text{ضریب پیچیدگی} \right) + \text{هزینه پردازش AI} + \text{خدمات مکمل}$$

- قیمت پایه سطح SLA = `base_cost_factor × ۱,۰۰۰,۰۰۰ ریال` (عدد نمونه)
- ضریب پیچیدگی: ۰.۵ تا ۵ (عدد کاربری)
- هزینه پردازش AI = هزینهtokens/render هندسی
- خدمات مکمل: spreadsheets, analytics, extra revisions, etc.

## ۵. قوانین و Origin SX-DOS
- هر سند (SOP، پرامپت، گزارش..) باید دارای شناسه `SX-DOS` باشد:
  - الگوی یکتا: `SX-[Type]_[Client]_[Project]_[Description]_v[XX]`
    (شکل کوتاه `[Type]-[Domain]-[ID]` مانند `AST-IMG-00041` هم پذیرفته می‌شود)
  - طبقه‌بندی L1–L5: L1 = حاکمیت, L2 = دانش, L3 = تولید, L4 = بازبینی, L5 = محصول
- خروجی هر پروژه همزمان ۴ را ایجاد می‌کند:
  1. ارزش برای مشتری (فایل ویدئویی استاندارد)
  2. دارایی قابل استفاده مجدد (Prompt/Asset Library)
  3. دانش جدید (Lessons Learned → SOP)
  4. بهبود سیستم (Agent upgrade / Production Bible)

## ۶. API‌های FastAPI
- `GET /api/v1/video-factory/tiers` — لیست تیرهای SLA
- `POST /api/v1/video-factory/estimate` — برآورد هزینه
- `GET /api/v1/video-factory/packages` — بسته‌های محصول
- `GET /api/v1/video-factory/revisions/{sla}` — سیاست اصلاحات

## ۷. نتیجه‌گیری
Video Factory همانև **سیستم تولید محتوا (Content Factory)** است که ارزش واقعی «قابل اجرا»، «قابل پرینت مجدد» و «به‌روزرسانی خودکار» را فراهم می‌کند. با رعایت پروتکل SX-DOS و ۴ خروجی هم‌زمان، Studio X تبدیل به شبکه هوشمند ایده به واقعیت می‌شود.

---

> **این مطلب برای تکمیل مودول‌های FastAPI، schemas و مستندات معماری استفاده شده است.**