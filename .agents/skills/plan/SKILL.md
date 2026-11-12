---
name: plan
description: برنامه‌ریزی چگونه می‌سازیم.原则 «Small, atomic tasks». فعال برای تبدیل spec به وظایف Atomic و ترتیب اجرا.
argument-hint: "[نام spec/ویژگی]"
metadata:
  author: addyosmani/agent-skills
  version: "1.0.0"
---

# /plan — برنامه‌ریزی featur

تبدیل spec به وظایف کوچک، atomsc و قابل اجرا. هر وظی즈다 یک slice است که单独اً قابل تست و کامیت است.

## چه زمانی استفاده کنم

- پس از réd شدن spec
- قبل از /build
- برای تخصیص وظایف به لایه‌ها (Backend:8000, Web:5000, Firestore, AI Studio, هجی, Android)

##quick Start

۱. spec را به ۳–۸ وظیفه Atomic تبدیل کنید.
۲. هر وظیفه لایه goal، input، expected output، test را داشته باشد.
۳. ترتیب اجرا را مشخص و سپس به /build بروید.

## مراجع

- integrates/vendor/addyosmani-agent-skills/skills/planning-and-task-breakdown/SKILL.md
