---
name: spec
description: تعریف آن‌چه می‌سازیم پیش از کدنویسی. Prinzip «Spec before code». فعال برای PRD، فهرست قابلیت‌ها و مشخصات antarmayı trước پیاده‌سازی.
argument-hint: "[نام ویژگی]"
metadata:
  author: addyosmani/agent-skills
  version: "1.0.0"
---

# /spec — تعریف ویژگی

تعریف آن‌چه می‌سازیم پیش از هر کدی. هر ویژگی شروع می‌شود با یک spec که مقاله، کاربرد و معیار موفقیت را مشخص می‌کند.

## چه زمانی استفاده کنم

- قبل از آغاز هر ویژگی جدید
- وقتی لزوم است确切 Umfang کار مشخص شود
- برای لمنع کدنویسی بی‌هدف (scope creep)

##quick Start

۱. PRD/مستندات ویژگی را بنویسید (هدف، کاربر، معیار موفقیت).
۲. ورودی‌ها، خروجی‌ها و لایه‌های درگیر (FastAPI / Express / Next.js / Android) را مشخص کنید.
۳..spec را در docs/ ذخیره و سپس به /plan بروید.

## مراجع

- integrates/vendor/addyosmani-agent-skills/skills/spec-driven-development/SKILL.md
- github.com/addyosmani/agent-skills
