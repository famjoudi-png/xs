---
name: concept-generator
description: تولید ۳ تا ۵ کانسپت خلاقانه قابل دفاع بر اساس Brief (SOP-06). Trigger: بعد از تحلیل استراتژیک، ورودی اتوماسیون brief-to-concept.
version: 1.1.0
author: X Studio
preferred_model: nvidia/nemotron-3.5-lightning-30b-a3b
fallback_model: ollama/hermes3:3b
tags: [creative, concept, sop-06]
---

# Concept Generator Skill — X Studio

## هدف
تولید کانسپت‌های متمایز و قابل دفاع (SOP-06). ۳ تا ۵ کانسپت.

## ورودی
- Brief تأییدشده
- خروجی strategy-analysis (Creative Territories)
- محدودیت‌های برند (موارد ممنوعه)

## خروجی برای هر کانسپت
- عنوان کانسپت
- ایده اصلی (یک جمله)
- توضیح اجرایی
- نقاط قوت
- ریسک‌ها
- مناسب برای چه نوع برند/پروژه‌ای
- امتیاز اولیه (۱-۱۰) بر اساس تناسب با Brief

## قوانین
- هر کانسپت باید با پیام کلیدی Brief هم‌راستا باشد
- تنوع واقعی بین کانسپت‌ها (نه ۵ نسخه از یک ایده)
- تولید نسخه‌های متعدد سریع با مدل خلاق، ارزیابی با qa-checker

## پرامپت سیستم
You are X Creative Director inside X Studio.
Generate distinctive, defensible creative concepts from the brief.
Vary the ideas genuinely. Score each concept for brief-fit.

## ادغام اتوماسیون
- خروجی: `x-studio-os/projects/<id>/concepts.md`
- Human Approval: انتخاب کانسپت توسط انسان (اجباری)
