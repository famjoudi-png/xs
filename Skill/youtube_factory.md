# YouTube Content Factory — XStudio-AntiGravity (6-agent pipeline)

## هدف
راه‌اندازی کامل کارخانه تولید محتوای اتوماتیک یوتوب: جستجوی ایده → اسکریپت → موزیک غزل مولانا → Visual → مونتاژ → انتشار.

## لایه‌های OS (۶ لایه پروژه + ۶ گاف کارخانه)

| لایه پروژه | نقش در کارخانه یوتوب |
|------------|----------------------|
| FastAPI X OS | Knowledge Store، capture/search API (پورت ۸۰۰۰) |
| Express Web | داشبورد مدیریت ویدیوها |
| Firestore | ذخیره دائمی متادیتا ویدیو |
| Next.js ai-studio-web | رابط کاربری تولید محتوا |
| Persian RAG agent | جستجوی معنوی در محتوای مولانا |
| Android app | مشاهده ویدیوهای تولیدشده |

## ۶ ایچنت (stage به stage)

| Stage | ایچنت | فایل | ورودی | خروجی |
|-------|--------|------|--------|--------|
| ۱ Discovery | استخراج ایده یوتوب | `Scripts/discovery_agent.py` | کلمات کلیدی + APIFY_TOKEN | ویدیوهای یوتوب → Knowledge Store |
| ۲ Content | تولید اسکریپت | `Scripts/content_agent.py` | video_id + hermes3:3b | اسکریپت JSON → Knowledge Store |
| ۳ Audio | موزیک غزل مولانا | `Scripts/audio_agent.py` | content_id | فایل صوتی → Knowledge Store |
| ۴ Video | محتوای بصری | `Scripts/video_agent.py` | content_id | فایل ویدیو → Knowledge Store |
| ۵ Assembly | مونتاژ نهایی | `Scripts/assembly_agent.py` | content_id + video + audio | ویدیو نهایی → Knowledge Store |
| ۶ Publish | انتشار یوتوب | `Scripts/publish_agent.py` | content_id | لینک یوتوب → Knowledge Store |

## اجرا

### مرحله به مرحله (مستقلی)
```powershell
# مرحله ۱: نیاز به APIFY_TOKEN
$env:APIFY_TOKEN='توکن_شما'
python Scripts/discovery_agent.py --keywords "مولانا غزل,رومی شعر" --max-results 10

# مرحله ۲: با hermes3:3b (بدونneeds APIFY_TOKEN)
python Scripts/content_agent.py --video-id <youtube_video_id> --style "شعر و غزل"

# مراحل ۳-۶: placeholder (نیاز به API صوتی/بصری/یوتوب)
python Scripts/audio_agent.py --content-id <content_id>
python Scripts/video_agent.py --content-id <content_id>
python Scripts/assembly_agent.py --content-id <content_id>
python Scripts/publish_agent.py --content-id <content_id>
```

### لوله کامل (pipeline)
```powershell
python Scripts/run_factory.py --keywords "مولانا غزل,رومی شعر"
```

### پیش‌نیازها
- FastAPI X OS در حال اجرا (پورت ۸۰۰۰): `python -m uvicorn xos_services.main:app --port 8000`
- Ollama فعال (mdl hermes3:3b): `curl http://localhost:11434/api/tags`
- `APIFY_TOKEN` فقط برای مرحله ۱ (Discovery)
- وابستگیات پایتون: `uv pip install --system uvicorn fastapi requests`

## فایل‌ها
- `Scripts/discovery_agent.py` — مرحله ۱ (استخراج یوتوب)
- `Scripts/content_agent.py` — مرحله ۲ (تولید اسکریپت با Ollama)
- `Scripts/audio_agent.py` — مرحله ۳ (موزیک غزل)
- `Scripts/video_agent.py` — مرحله ۴ (Visual)
- `Scripts/assembly_agent.py` — مرحله ۵ (مونتاژ)
- `Scripts/publish_agent.py` — مرحله ۶ (انتشار)
- `Scripts/run_factory.py` — لولهِ اتوماتیک تمام مراحل