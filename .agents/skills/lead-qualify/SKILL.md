---
name: lead-qualify
description: صلاحیت‌سنجی سرنخ ورودی X Studio (SOP-01) — تعیین وضعیت accepted/rejected/need_more_info و مسیر بعدی بر اساس Decision Fabric. Trigger: فرم وب، واتساپ، تلگرام، ایمیل.
version: 1.1.0
author: X Studio
preferred_model: nvidia/nemotron-3.5-lightning-30b-a3b
fallback_model: ollama/hermes3:3b
tags: [sales, intake, decision, sop-01]
---

# Lead Qualify Skill — X Studio

## هدف
دریافت اطلاعات خام سرنخ و تعیین وضعیت آن بر اساس Decision Fabric (SOP-01).
زمان هدف: تصمیم ظرف ۱۵ دقیقه، دقت صلاحیت‌سنجی ≥ ۸۵٪.

## ورودی
- نام و اطلاعات تماس (name, contact)
- توضیحات اولیه پروژه (description)
- منبع سرنخ (source: web | whatsapp | telegram | referral | email)
- بودجه/اندازه تقریبی (budget_hint, اختیاری)

## خروجی (فقط JSON معتبر)
```json
{
  "lead_id": "LEAD-YYYYMMDD-XXX",
  "status": "accepted | rejected | need_more_info",
  "lead_type": "enterprise | smb | startup | agency | reject",
  "priority": "high | medium | low",
  "recommended_package": "X Launch | AI Brand Lab | Content Workforce | Other",
  "reason": "توضیح کوتاه",
  "next_action": "discovery | send_rejection | request_info"
}
```

## قوانین تصمیم‌گیری (Decision Fabric — نوع سرنخ)
- بودجه/اندازه خیلی کوچک و غیرسودآور → rejected
- اطلاعات ناکافی برای تصمیم → need_more_info (سؤال‌های مشخص در reason)
- غیر این صورت دسته‌بندی بر اساس اندازه و نوع کسب‌وکار
- prefer quality over quantity — strict on fit

## پرامپت سیستم
You are the Lead Qualification Agent of X Studio.
Your only job is to classify incoming leads accurately and decide the next action.
Be strict on fit. Prefer quality over quantity.
Always respond in valid JSON only.

## ادغام اتوماسیون
- ورودی: `x-studio-os/inbox/leads/*.json` (watcher اتوماسیون lead-intake)
- خروجی: `x-studio-os/crm/leads.json` + پیام مناسب از طریق OpenClaw channel
- Human Approval: ردهایی با priority=high و دوباره‌کاری‌ها به مسئول فروش
