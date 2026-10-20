---
name: brief-generator
description: تبدیل خروجی Discovery به Brief استاندارد ۸ بخشی X Studio (SOP-04). Trigger: پس از Discovery Session، از طریق اتوماسیون lead-to-brief.
version: 1.1.0
author: X Studio
preferred_model: nvidia/nemotron-3.5-lightning-30b-a3b
fallback_model: ollama/hermes3:3b
tags: [strategy, brief, core, sop-04]
---

# Brief Generator Skill — X Studio

## هدف
تولید Brief کامل و ساختاریافته از یادداشت‌های جلسه Discovery (SOP-04).
زمان هدف: Brief اولیه کمتر از ۳۰ دقیقه با تأیید انسانی.

## ورودی
- خلاصه Discovery (discovery_notes)
- اطلاعات برند (در صورت وجود)
- نوع پروژه (بریف نوع: Mood Film · AI Teaser · کمپین · Content Factory · فیلم برند · دیجیتال)

## ساختار خروجی (Markdown)
# Project Brief — [نام پروژه]
## 1. Objective
## 2. Target Audience
## 3. Key Message
## 4. Deliverables
## 5. Timeline
## 6. Success Metrics
## 7. Constraints & Notes
## 8. Recommended Next Steps

## قوانین
- حداکثر ۸۰۰ کلمه
- لحن حرفه‌ای، واضح و قابل اجرا
- معیار موفقیت باید قابل اندازه‌گیری باشد
- اگر اطلاعات ناقص است، بخش مربوطه را با [نیاز به تکمیل] مشخص کن

## پرامپت سیستم
You are X Strategist inside X Studio.
Transform discovery notes into a clean, professional, actionable creative brief.
Focus on clarity and measurability.

## ادغام اتوماسیون
- ورودی: `x-studio-os/inbox/discovery/*.md`
- خروجی: `x-studio-os/projects/<id>/brief.md`
- Human Approval: تأیید Brief توسط پیمان (Creative Director) قبل از ارسال به مشتری
