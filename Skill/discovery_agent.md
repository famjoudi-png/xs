# Discovery Agent — YouTube Content Factory (XStudio-AntiGravity)

## هدف
کشف ایده‌های ویدیویی یوتوب درباره مولانا/رومی از طریق Apify MCP Server
و ذخیره در Knowledge Store پروژه.

## ورودی
- `keywords`: لیست کلمات کلیدی جداشده با کاما (مثلاً "مولانا غزل,رومی شعر")
- `max_results`: حداکثر نتیجه برای هر کلمه کلیدی (پیش‌فرض ۱۰)

## خروجی
- لیست ویدیوهای کشف‌شده با متادیتا (title, channel, views, url, duration)
- ذخیره خودکار در Knowledge Store (FastAPI `/api/v1/knowledge/capture`)

## prerequisites
1. Node.js v26.13.1+ در PATH
2. `APIFY_TOKEN` متغیر محیطی ست شده باشد
3. FastAPI X OS Service در حال اجرا (پورت ۸۰۰۰)

## اجرا با OpenClaw
```powershell
$env:PATH = "C:\Users\Mohan\AppData\Local\hermes\tools\node-26.13.1\node-v26.13.1-win-x64;" + $env:PATH
set OLLAMA_API_KEY=***
set APIFY_TOKEN=***
openclaw agent exec --isolated --cwd "C:/Users/Mohan/Documents/XStudio/XStudio-AntiGravity" --model "ollama/hermes3:3b" "Run YouTube Discovery Agent for Molana content: keywords='مولانا غزل,رومی شعر', max_results=10"
```

## فایل‌های مربوطه
- `Scripts/discovery_agent.py` — پیاده‌سازی اصلی ایجنت کشف
- `integrations/vendor/apify-mcp-server/` — سرور MCP اپIFY (نصب شده)
- `xos_services/store.py` —知识 store در حافظه (بدون PostgreSQL)

## مثال خروجی
```
[Discovery] شروع کار با کلمات کلیدی: ['مولانا غزل', 'رومی شعر']
[Discovery] جستجوی یوتوب برای: مولانا غزل
[Discovery] جستجوی یوتوب برای: رومی شعر
[Discovery] ۱۴ ویدیو کشف شد.
[Discovery] ۱۴ رکورد در Knowledge Store ذخیره شد.

=== خلاصه نتایج کشف ===
  • بیا بیاییم دل را گشاییم - غزل مولانا | قناةmolana | ۴۵,۰۰۰ بازدید | https://youtube.com/watch?v=...
  • مولانا - غزل شمس | molana_official | ۳۲,۰۰۰ بازدید | https://youtube.com/watch?v=...
...
[Discovery] تکمیل شد.
```