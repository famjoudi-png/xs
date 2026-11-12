---
name: test
description: ثابت کردن کار کردن کد. Prinzip «Tests are proof». فعال برای اجرایpytest/ vitest/ E2E در لایه‌های XStudio.
argument-hint: "[لایه/تست]"
metadata:
  author: addyosmani/agent-skills
  version: "1.0.0"
---

# /test — اثبات کار کردن

اجرا و Failure-zero کردن تست‌ها پیش از هر commit.

## چه زمانی استفاده کنم

- پس از /build به هر فیچر
- قبل از commit / merge
- برای لایه‌ها: Python (.venv pytest)، Express (node tests/api.test.js)، Firestore (npx vitest run)، AI Studio (npm test)

##quick Start

۱. `.venv\Scripts\python.exe -m pytest tests/ -q` (FastAPI:8000)
۲. `cd web; node tests/api.test.js` (Express:5000)
۳. `cd backend; npx vitest run` (Firestore)
۴. `cd ai-studio-web; npm test` (Next.js)

## مراجع

- integrates/vendor/addyosmani-agent-skills/skills/test-driven-development/SKILL.md
