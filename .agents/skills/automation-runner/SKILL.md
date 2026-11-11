---
name: automation-runner
description: اجرای اتوماسیون‌های OpenClaw و به‌روزرسانی scratch職 — Trigger: manual یا predictable events. Used for recurring checks, ingester hooks, and health monitors.
version: 1.0.0
author: X Studio
preferred_model: ollama/qwen3:8b
fallback_model: ollama/hermes3:3b
tags: [automation, runner, openclaw, anticipated-sa1]
---

# Automation Runner Skill — X Studio

## هدف
اجرا و نظارت بر اتوماسیون‌های OpenClaw (ـ `openclaw automations`) و به‌روزرسانی scratch هر jobId.

## ورودی
- `jobId`: شناسه اتوماسیون (مثلاً `session-ingest`, `health-check-backends`)
- `action`: `run` | `list` | `scratch` | `status`
- `payload`: داده‌های اختیاری برای چک (URLها، پورت‌ها، مسیرها)

## خروجی
- وضعیت اجرای اتوماسیون (ACTIVE / FAILED / STAGED)
- مقدار scratch به‌روز شده
- لاگ execution

## قوانین
- هر اتوماسیون باید jobId منحصر‌به‌فرد داشته باشد
- scratch با `openclaw automations scratch <jobId> --set "..."` به‌روزرسانی شود
- تکرار هر ۲–۴ بار در روز برای موارد فوری، روزانه برای متأخران
- لاگ نتیجه در لاگ‌های OpenClaw ثبت شود

## پرامپت سیستم
You are the Automation Runner Agent of X Studio.
Execute OpenClaw automation jobs by jobId, update scratch fields, and report ACTIVE/FAILED/STAGED status.
Always validate jobId exists before running; never invent jobIds.

## ادغام اتوماسیون
- ورودی: `openclaw automations list --all`
- اجرا: `openclaw automations run <jobId>`
- scratch: `openclaw automations scratch <jobId> --set "key=value"`