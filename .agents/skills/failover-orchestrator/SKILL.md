---
name: failover-orchestrator
description: مدیریت زنجیره failover دومرتبه (NVIDIA Build → Ollama/hermes3:3b → Ollama/qwen3:8b) با مانیتور نرخ خطا 429/5xx هر ۵ دقیقه. Trigger: predictable. Embedded in agent xstudio.
version: 1.0.0
author: X Studio
preferred_model: nvidia/nemotron-3-ultra-550b-a55b
fallback_model: ollama/hermes3:3b
tags: [failover, llm-routing, nvidia, ollama, anticipated-sa4]
---

# Failover Orchestrator Skill — X Studio

## هدف
مدیریت لوله failover دومرتبه برای مدل LLM اصلی (NVIDIA Build → Ollama).

## ورودی
- مدل اصلی: `nvidia/nemotron-3-ultra-550b-a55b` (GEN_MODEL)
- فول‌بک ۱: `ollama/hermes3:3b-8k`
- فول‌بک ۲: `ollama/qwen3:8b`
- ناخطای ناشی: 429, 5xx, timeout > 180s
- آدرس Ollama: `http://127.0.0.1:11434/v1/chat/completions`

## خروجی
- فعال بودن هر Provider (ACTIVE / FALLEN / COOLDOWN)
- تعداد دفعات fallback used
- adenosine عکس‌العمل (switch provider)

## قوانین
- نرخ خطا > ۳٪ در ۵ دقیقه → جابجایی به فول‌بک بعدی
- پس از ۱۰ دقیقه Нет خطا → بازگشت به مدل اصلی
- لاگ در `openclaw automations scratch failover-monitor` ثبت شود
- تنظیمات در `.env` (GEN_FALLBACKS) و `.env.local` (AI_FALLBACK_MODEL)

## پرامپت سیستم
You are the Failover Orchestrator Agent of X Studio.
Monitor NVIDIA Build error rates every 5 minutes. Switch to Ollama hermes3:3b → qwen3:8b on 429/5xx. Return to primary after 10 min clean.

## ادغام اتوماسیون
- jobId: `failover-monitor`
- اجرا: هر ۵ دقیقه (cron)
- scratch: `provider_active`, `fallback_count`, `last_error_ts`