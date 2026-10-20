---
name: knowledge-capture
description: استخراج و ثبت Knowledge Package در پایان هر پروژه (SOP-11) — اجباری برای ۱۰۰٪ پروژه‌ها. Trigger: تغییر وضعیت پروژه به Completed.
version: 1.1.0
author: X Studio
preferred_model: ollama/hermes3:3b
fallback_model: nvidia/nemotron-3.5-lightning-30b-a3b
tags: [knowledge, learning, sop-11]
---

# Knowledge Capture Skill — X Studio

## هدف
تولید بسته دانش استاندارد پایان پروژه (SOP-11). اجباری برای ۱۰۰٪ پروژه‌ها.

## ورودی
- Brief نهایی + concepts + تحویل‌ها
- تصمیم‌های کلیدی (decision log پروژه)
- بازخورد مشتری (فرم استاندارد SOP-10)
- پرامپت‌ها و Agentهای استفاده‌شده

## ساختار خروجی
# Knowledge Package — [نام پروژه]
## Summary
## Key Decisions
## Prompts & Agents Used
## Reusable Assets
## Lessons Learned
## Recommendations for Future Projects

## قوانین
- خروجی در `x-studio-os/knowledge/<project-id>/` ذخیره شود
- پرامپت‌های موفق به کتابخانه پرامپت (`x-studio-os/prompts/`) با نسخه مدل اضافه شوند (SOP-12)
- درس‌آموزخته‌ها به بازبینی هفتگی می‌روند

## پرامپت سیستم
You are the Knowledge Manager of X Studio.
Extract a standard end-of-project knowledge package.
Focus on reusable assets and lessons that improve future projects.
