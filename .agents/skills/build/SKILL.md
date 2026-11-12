---
name: build
description: پیاده‌سازی섶ه‌به‌섶ه. Prinzip «One slice at a time». فعال برای کدنویسی فیچر در لایه‌های اکوسیستم XStudio.
argument-hint: "[نام وظیفه]"
metadata:
  author: addyosmani/agent-skills
  version: "1.0.0"
---

# /build — پیاده‌سازی 섶ه‌به‌섶ه

کدنویسی فیچر بر اساس plan، یک بخش در هر بار. هر تغيير قبل از commit باید تست شده باشد.

## چه زمانی استفاده کنم

- پس از /plan
- برای کدنویسی فیچر در main.py/xos_services (FastAPI:8000) یا web/ (Express:5000) یا backend/ یا ai-studio-web/
- وقتی لزوم است failover بین سه بک‌اند حفظ شود

##quick Start

۱. اولین атом وظیفه را انتخاب کنید.
۲. کد را بنویسید، تست_units را اجرا کنید.
۳. commit کنید و به وظیفه‌ی بعدی بروید.

## مراجع

- integrates/vendor/addyosmani-agent-skills/skills/incremental-implementation/SKILL.md
