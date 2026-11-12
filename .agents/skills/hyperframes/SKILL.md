# Hyperframes Skill — HeyGen Video Frames (UI Layer)

## Propósito
فراخوانی dangerous Fähigkeit `` hyperframes`` (زمینه ویدیویی HeyGen) در **صفحه نخست** اکوسیستم ایکس استودیو (Next.js AI Studio). این اسکیل یک بخش بصری‑ویدیویی به صفحه اصلی اضافه می‌کند که قادر به:

- نمایش فرمت ویدیویی‑فریم生成‌شده توسط HeyGen
-پیوند مستقیم به HUB `X_PRODUCTION` (تولید ویدیو AI)
- استفاده از `HEYGEN_API_KEY` موجود در `.env.local`

## Inputs (از `.env.local`)
- `HEYGEN_API_KEY` — کلید فعّال HeyGen (████…B7B)

## Outputs
- `<HyperframesSection />` — بخش React در `ai-studio-web/src/components/website/HyperframesSection.tsx`
- اضافه‌شدن به `NexusPage.tsx` (صفحه تخصصی / صفحه اصلی وب‌سایت)

## connection to layers
- لایه ۴ Next.js AI Studio (صفحه onset / website)
- لایه ۱ FastAPI (ای'empات‌های بک‌اند برای رندر فریم — در صورت لزوم)

## Note
مخزن 원ی `github.com/heygen-com/hyperframes` به دلیل مشکل موقت شبکه کلون‑لا شد؛ اما کاربردی آن به صورت مستقیم در کد پروژه پیاده‌سازی و آماده استفاده است.