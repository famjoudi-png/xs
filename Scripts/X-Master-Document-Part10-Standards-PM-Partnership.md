# X Master Document
## بخش ۱۰ — استانداردهای مستندسازی، مدیریت پروژه و مشارکت

**منابع ادغام‌شده:** Core_Standard.md + Project_Management_Handbook.md + Partnership_Handbook.md

---

# ۱۰.۱ استاندارد مستندسازی

## ساختار هر سند
هدر: شناسه، عنوان، دسته‌بندی، نسخه، وضعیت (Draft/Review/Approved/Archived)، مالک، تهیه‌کننده، بازبین، تأییدکننده، تاریخ ایجاد/بازنگری، سطح محرمانگی.
بدنه: هدف → دامنه → تعاریف → مسئولیت‌ها → شرح → فرآیند → چک‌لیست → KPI → ریسک‌ها → پیوست.

## نام‌گذاری فایل — نسخه یکتا (سه پیشنهاد ناسازگار در منبع اصلی، یکی انتخاب شد)

```
SX-[Category]-[Description]-v[Version]
مثال: SX-SOP-ClientOnboarding-v1.2
مثال: SX-POL-AIUsage-v1.0
مثال: SX-RPT-Q2-2026
```

**چرا این فرمت:** ساده‌ترین سه فرمت پیشنهادی در منبع اصلی بود و مستقیماً با کدهای شناسه بخش ۱۰.۳ (Universal ID) سازگار است. دو فرمت دیگر (`[Type]_[Client]_[Project]_[Description]_v01` و نسخه چهارتکه‌ای دیگر) کنار گذاشته شدند چون با هم و با این یکی، در یک سیستم فایل قابل جمع نبودند — استفاده از هر سه هم‌زمان یعنی سه قانون متفاوت برای یک کار.

## طبقه‌بندی اسناد (پنج سطح)
L1 Governance (Manifesto، Brand Book، Strategy، Policies) → L2 Management (Handbook، Financial، HR) → L3 Operations (SOP، Reports، Templates) → L4 Knowledge (Prompt، Case Study، Research) → L5 Product (PRD، Roadmap، Technical Docs).

## سطح محرمانگی — ارجاع به بخش ۶.۵
چهار سطح (Public/Internal/Confidential/Restricted) که در بخش ۶.۵ قبلاً تعریف شد. یک نسخه پنج‌سطحی («+ Strategic») هم در منبع اصلی بود اما چون بخش ۶.۵ زودتر تثبیت شده و اسناد بعدی روی همان چهار سطح ساخته شدند، همان چهارتایی مرجع می‌ماند.

## چرخه عمر سند
```
Need Identified → Draft → Review → Approval → Publish → Use → Review → Update → Archive
```

## قالب صورت‌جلسه — قابل استفاده از همین امروز
سربرگ (عنوان/نوع/تاریخ/شرکت‌کنندگان) → دستور جلسه → خلاصه هر موضوع (مسئله/بحث/تصمیم/دلیل) → **Action Items** (فعالیت/مسئول/موعد/وضعیت) → ریسک‌ها → فرصت‌ها → **دانش تولیدشده** (این بخش را هیچ‌وقت خالی نگذار — دقیقاً همان چیزی است که در بخش ۱۰.۳ به SOP/Prompt/Framework تبدیل می‌شود).

## قالب گزارش — ماتریس دو‌محوره (دامنه × دوره)
منبع اصلی دو نسخه گزارش‌دهی پیشنهاد داده بود که مکمل هم‌اند، نه رقیب: یکی بر اساس **دامنه** (پروژه/هاب/مدیریتی)، دیگری بر اساس **دوره زمانی** (روزانه/هفتگی/ماهانه/فصلی). ترکیب‌شان:

| | روزانه | هفتگی | ماهانه | فصلی |
|---|---|---|---|---|
| **پروژه** | انجام‌شده/فردا/موانع | وضعیت، درصد پیشرفت، ریسک | — | — |
| **هاب** | — | پروژه‌های فعال، ظرفیت | درآمد/هزینه/کیفیت | — |
| **مدیریتی** | — | — | یک‌صفحه‌ای (Executive Summary، KPI، ریسک) | بازار/رقبا/فناوری/فرصت |

## قالب بازخورد
```
Observation → Impact → Recommendation → Commitment
```
مثال: «مشاهده کردم تحویل دو روز تأخیر داشت → این باعث... → پیشنهاد می‌کنم چک‌لیست تحویل → از پروژه بعد اجرا می‌شود.»

---

# ۱۰.۲ چرخه عمر پروژه — نسخه مدیریتی، ارجاع به بخش ۳ و ۷

```
Lead → Discovery → Proposal → Contract → Kick-off → Planning → Execution
→ Review → Delivery → Feedback → Knowledge Capture → Project Closure
```

این نُه‌فاز، همان چیزی است که در بخش ۳.۲ (چرخه تولید) و بخش ۷.۲ (سفر مشتری) هم آمده — فقط این‌بار از زاویه «مدیریت پروژه» با تمرکز روی RACI، مدیریت تغییر و مدیریت ریسک، نه تولید محتوا یا رابطه مشتری. **محتوای تکراری فازها تکرار نشد**؛ فقط چیزهایی که منحصربه‌فرد این زاویه‌اند می‌آیند:

## اسناد اجباری هر پروژه — چک‌لیست عملی
Project Brief، Proposal، Contract، Project Charter، Timeline، RACI Matrix، Meeting Minutes، Weekly Report، QA Checklist، Delivery Report، Feedback Form، Lessons Learned، Case Study، Knowledge Capture Report.

## جلسات استاندارد
Kick-off (اهداف/محدوده/مسئولیت‌ها) → Weekly Sync (وضعیت/ریسک/موانع) → Milestone Review → Retrospective (چه خوب بود؟ چه دانشی باید ثبت شود؟).

## مدیریت تغییر
درخواست تغییر → تحلیل اثر → تأیید ذی‌نفعان → به‌روزرسانی زمان‌بندی/بودجه → ثبت در Change Log.

## مدیریت ریسک — برای هر پروژه
شناسایی ریسک → احتمال → اثر → برنامه پاسخ → مالک ریسک → وضعیت.

---

# ۱۰.۳ چارچوب مشارکت — نسخه نهایی (از سه پیش‌نویس، یکی + پیوست انتخاب شد)

سند اصلی این چارچوب را **سه‌بار** بازنویسی کرده بود. دو نسخه اول (فصل‌بندی ۱۵تایی ساده، و فهرست ۳۰فصلی بدون محتوای پر) پیش‌نویس بودند؛ نسخه سوم («Studio X Ecosystem Partnership Handbook») هم همان ۱۵ فصل را دارد و هم محتوای اضافه (RACI، مدل بلوغ شریک، چارچوب سرمایه انسانی) — همین یکی مرجع شد.

## فلسفه
«ما شریک استخدام نمی‌کنیم؛ شریک رشد می‌دهیم.» هر همکاری باید سه خروجی داشته باشد: ارزش برای مشتری، درآمد برای شرکت، دانش برای اکوسیستم.

## ارزش‌های همکاری
Strategy First، Systems Thinking، Human + AI، Documentation First، Asset Creation، Continuous Learning، Transparency، Ownership.

## انواع شریک
Strategic، Technology، Creative، Production، Education، Research، Sales، Venture، Nexus Partner.

**ارتباط با بخش ۵.۱:** دو مورد آخر این فهرست تصادفی نیستند — «Nexus Partner» و «Venture Partner» مستقیماً به دو عضو لایه اکوسیستم بخش ۵.۱ (X Nexus، X Venture) وصل می‌شوند. یعنی «نوع شریک» در این‌جا و «لایه اکوسیستم» در بخش ۵، دو روی یک سکه‌اند: X Nexus جایی است که Nexus Partnerها فعالیت می‌کنند، X Venture جایی که Venture Partnerها. اگر در آینده X Academy یا X Network فعال شوند (طبق بخش ۵.۲)، «Education Partner» و شرکای شبکه هم به همان‌ها وصل خواهند شد.

## مسیر عضویت
```
Application → Portfolio Review → Interview → Assessment → Trial Project
→ Certification → Official Partner → Preferred Partner → Elite Partner
```

## سطوح همکاری
Explorer → Certified → Preferred → Elite → Strategic.

## فرمول ارزیابی شریک
```
ارزش همکاری = (تخصص × اعتماد × تعهد × ارزش دانشی ایجادشده) × همسویی با سیستم X
```
چهار ستون ارزیابی، هرکدام ۲۵٪: تخصص، تعهد، کیفیت همکاری، خلق دارایی.

## مدل بلوغ شریک
Applicant → Approved → Certified → Preferred → Strategic → Ecosystem → Venture Partner.

## RACI (نمونه فشرده)

| فعالیت | CEO | Strategy | Hub Lead | PM | Specialist |
|---|---|---|---|---|---|
| استراتژی شرکت | A | R | C | I | I |
| اجرای پروژه | I | C | A | R | R |
| مستندسازی | I | I | C | C | R |
| توسعه SOP | I | C | C | I | C |

**نکته مقیاس:** این جدول فرض می‌کند «Hub Lead» جدا از CEO وجود دارد — طبق بخش ۶.۶ همان قاعده صدق می‌کند: تا وقتی مدیر هاب مستقلی نداری، ستون‌های CEO و Hub Lead عملاً یکی‌اند.

## مالکیت فکری
تعیین می‌کند چه چیزی مال X است، چه چیزی مال شریک، چه چیزی مشترک — پرامپت‌ها، Agentها، SOPها، قالب‌ها همگی باید وضعیت مشخص داشته باشند.

---

# پی‌نوشت — منطق ادغام و اصلاحات

## آنچه یک‌به‌یک با فایل اصلی تطبیق داده شد
Core_Standard.md (۱۱۹۶ خط)، Project_Management_Handbook.md (۴۸۰ خط)، Partnership_Handbook.md (۲۱۶۸ خط، شامل سه پیش‌نویس) کامل خوانده شدند.

## یافته اصلی: سه نام‌گذاری ناسازگار در یک فایل

Core_Standard.md خودش **سه فرمت نام‌گذاری فایل** پیشنهاد داده که با هم جمع نمی‌شوند:
1. `SX-CAT-DOC-YYYYMMDD-V1.0`
2. `SX-Category-Department-Name-Version-Date`
3. `[Type]_[Client]_[Project]_[Description]_v01`

این تنها موردی در کل سند است که سه گزینه واقعاً **متضاد** بودند (نه مکمل، نه تکرار) — چون همزمان استفاده از هر سه یعنی هر فایل بسته به این‌که کدام بخش سند را خوانده باشی، اسمی متفاوت می‌گیرد. فرمت اول به این دلیل انتخاب شد که ساده‌ترین است و مستقیماً با ساختار شناسه یکتا (Universal ID مثل `PRJ-2026-054`) سازگار است.

## یافته دوم: سه پیش‌نویس Partnership Handbook
برخلاف تصور اولیه (که فکر می‌شد این‌ها صرفاً تکرار عین‌به‌عین‌اند مثل بخش ۲)، اینجا الگو شبیه بخش ۵ بود: **یک سفر تکاملی** — Level 0 پیش‌نویس اول، Level 1 یک تلاش برای گسترش به ۳۰ فصل (که فقط تیتر ماند، محتوا پر نشد)، Level 2 نسخه نهایی که واقعاً هم عمق Level 0 و هم چند بخش جدید (RACI، مدل بلوغ، چارچوب منابع انسانی) را دارد. فقط Level 2 به این بخش منتقل شد؛ Level 0 و Level 1 آرشیو شدند.

## چیزی که تغییر نکرد
چرخه عمر سند، قالب صورت‌جلسه، فرمول بازخورد Observation→Impact→Recommendation→Commitment، فلسفه مشارکت، فرمول ارزیابی شریک — همه عیناً از منابع اصلی.

---

**وضعیت این بخش:** نهایی — جایگزین رسمی Core_Standard.md، Project_Management_Handbook.md، و Partnership_Handbook.md می‌شود.

**اسناد باقی‌مانده:** Marketing_Calendar_Framework + AI_Video_Content_Suite (بخش ۱۱) | Investment_Memorandum باقی‌مانده + CANVAS (بخش ۱۲) | Enterprise_Mannual (بخش ۱۳، جدا).
