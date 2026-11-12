---
name: ship
description: تحویل به تولید. Prinzip «Faster is safer». فعال برای آماده‌سازی و ریلیز فیچر در اکوسیستم XStudio.
argument-hint: "[فیچر/نسخه]"
metadata:
  author: addyosmani/agent-skills
  version: "1.0.0"
---

# /ship — تحویل به تولید

آماده‌سازی و انتشار فیچر پس از عبور از /test و /review.

## چه زمانی استفاده کنم

- وقتی فیچر تست و بررسی شده است
- برای دیپلوی FastAPI:8000، Express:5000، AI Studio، یا اندروید
- قبل از فعال‌سازی در لایه تولید

##quick Start

۱. تایید /test و /review برای تمام لایه‌های toucher شده.
۲. 빌드 را اجرا (ai-studio-web build،FastAPI health،Express ۷۰/۷۰ تست).
۳. نسخه را تگ و پیوسته کنید.

## مراجع

- integrates/vendor/addyosmani-agent-skills/skills/shipping-and-launch/SKILL.md
