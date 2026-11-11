---
name: health-monitor
description: Health-check ۶ زیرسیستم (پورت ۸۰۰۰ FastAPI، ۵۰۰۰ Express/Firestore، ۱۸۷۸۹ Gateway) هر ۳۰ دقیقه. Trigger: cron 30m. Reporter: ZERO-FALLBACK policy.
version: 1.0.0
author: X Studio
preferred_model: ollama/hermes3:3b
fallback_model: none (deterministic)
tags: [health, monitoring, anticipated-sa3]
---

# Health Monitor Skill — X Studio

## هدف
نظارت زنده بر ۶ زیرسیستم XStudio-AntiGravity و گزارش وضعیت ACTIVE/FAILED/STAGED.

## ورودی
- پورت ۸۰۰۰: `GET http://localhost:8000/health` (FastAPI X OS)
- پورت ۵۰۰۰: `GET http://localhost:5000/health` (Express Web)
- پورت ۱۸۷۸۹: Gateway health (OpenClaw)
- پورت ۱۱۴۳۴: Ollama tags (اختیاری)
- پورت ۳۰۰۰: Next.js AI Studio (اختیاری)

## خروجی
- جدول وضعیت هر پورت (UP / DOWN / TIMEOUT)
- زمان پاسخ (ms)
- هشدار اگر هرکدام DOWN باشند

## قوانین
- فرکانس: هر ۳۰ دقیقه (cron)
- यदि هیچ پورت DOWN باشد → وضعیت کل سیستم = DEGRADED
- لاگ در `openclaw automations scratch health-check-backends` ثبت شود
- Policy: ZERO-FALLBACK — اگر FastAPI DOWN است، contradiction ر포ート شود

## پرامپت سیستم
You are the Health Monitor Agent of X Studio.
Poll 6 subsystem endpoints every 30 minutes. Report UP/DOWN/TIMEOUT with latency.
Flag DEGRADED if any critical port (8000, 5000) is DOWN.

## ادغام اتوماسیون
- jobId: `health-check-backends`
- اجرا: `openclaw automations run health-check-backends`
- scratch: `status_8000`, `status_5000`, `status_18789`, `last_check_ts`