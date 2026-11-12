---
name: review
description: بررسی کیفیت کد پیش از merge. Prinzip «Improve code health». فعال برای pentagon-proje review (امنیت، typed، test، مستندات).
argument-hint: "[مسیر تغییر]"
metadata:
  author: addyosmani/agent-skills
  version: "1.0.0"
---

# /review — بررسی پیش از merge

بررسی کیفیت، امنیت، تایپ و مستندات تغییرات قبل از commit نهایی.

## چه زمانی استفاده کنم

- قبل از هر commit/merge روی main
- وقتی لزوم است secret-scan انجام شود (رازها در .env_local되지 않도록)
- برای تایید Failover بین سه بک‌اند

##quick Start

۱. تغییرات را در git diff بررسی کنید.
۲. secret-scan اجرا کنید (رمز/کلید API نباشد در کد).
۳. تست‌های مربوطه را اجرا کنید (بخش /test).
۴. commit کنید.

## مراجع

- integrates/vendor/addyosmani-agent-skills/skills/code-review-and-quality/SKILL.md
