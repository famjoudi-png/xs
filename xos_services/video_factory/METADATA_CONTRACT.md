# قرارداد متادیتا و تگ کارخانه محتوا (MTE v1)

> **اسناد حاکم:** `Scripts/COS.md` (Studio X v12 — Conscious Organization OS) و
> `PROJECT_DEVELOPMENT_REPORT.md` (معماری پنج‌لایهٔ X OS و سطل‌های متادیتای Knowledge Store).
> **مرجع کد:** `xos_services/video_factory/metadata.py` · **نسخهٔ قرارداد:** `mte-v1`

---

## ۰) چرا این قرارداد لازم است

پیش از این سند، هر مرحله از کارخانهٔ محتوا متادیتای خودش را می‌ساخت: مرحلهٔ کشف
`target_audience` و `funnel_layer` را ثابت می‌نوشت، مرحلهٔ محتوا فهرست تگ را حدس
می‌زد و مرحلهٔ انتشار بستهٔ سئو را از صفر می‌ساخت. هیچ‌جا معلوم نبود کدام فیلد **لازم**
است، کدام **اختیاری**، **پیش‌فرض** هرکدام چیست و مقدار **پرشونده** از کجا می‌آید.
نتیجه: فرم UI نمی‌توانست «قابل پرکردن» باشد و دو اجرا قابل مقایسه نبودند.

این قرارداد همان دانش ضمنی را صریح می‌کند:

| مفهوم | معنا در قرارداد |
|---|---|
| `required` | فیلد بدون آن اجرا نامعتبر است؛ دروازهٔ تصمیم آن را «درست؟» می‌سنجد |
| `optional` | اختیاری؛ خالی ماندنش هشدار (نه خطا) می‌سازد |
| `default` | مقدار پایهٔ تضمین‌شده؛ هیچ فیلد لازمی بدون پیش‌فرض نیست |
| `prefill` | مسیر پرشونده در زمینهٔ اجرا (مثلاً `content.verse_reference`) |
| `editable` | اپراتور می‌تواند مقدار را عوض کند |
| `locked` | مقدار حفاظت‌شده؛ بازنویسی اپراتور نادیده گرفته و هشدار داده می‌شود |

---

## ۱) ورک‌فلو پیشنهادی (۷ گام)

سه جریان دائمی COS.md (کار / دانش / اطلاعات) و موتورهای Consciousness Layer
(Identity، Knowledge، Decision، Experience، Evolution) به یک خط لولهٔ قابل اجرا تبدیل شده‌اند:

| # | گام | جریان | موتور COS | مرحله | دروازه |
|---|---|---|---|---|---|
| 1 | بارگذاری قرارداد متادیتا | work | Identity Engine | — | — |
| 2 | کشف ایده و کلیدواژه | knowledge | Knowledge Engine | discovery | — |
| 3 | پیش‌پرش خودکار فیلدها و تگ‌ها | information | Experience Engine | content | — |
| 4 | بازبینی انسانی فیلدهای پرشونده | work | Collaboration | content | — |
| 5 | دروازهٔ تصمیم (پنج پرسش) | decision | Decision Engine | publish | approved |
| 6 | تولید بستهٔ انتشار | work | Purpose Engine | publish | — |
| 7 | ثبت یادگیری و تکامل | knowledge | Evolution Engine | — | — |

**چرا این ترتیب؟** گام ۱ و ۲ «ادراک» (COS: اصل سوم — ادراک) را کامل می‌کنند، گام ۳ و ۴
«جریان کار» را می‌سازند، گام ۵ «جریان تصمیم» است، گام ۶ خروجی عملیاتی می‌دهد و گام ۷
«جریان دانش» را به Knowledge Store برمی‌گرداند تا اجرای بعدی از تجربهٔ قبلی سود ببرد.

---

## ۲) مدل فیلدها (ماتریس کامل)

| گروه | کلید | برچسب | نوع | وضعیت | پیش‌فرض | منبع پیش‌پرش | قفل | لایهٔ COS |
|---|---|---|---|---|---|---|---|---|
| identity | `brand_name` | نام برند | text | لازم | XStudio-AntiGravity | `brand.brand_name` | بله | identity |
| identity | `channel_name` | نام کانال | text | اختیاری | کانال XStudio-AntiGravity | `brand.channel_name` | خیر | identity |
| identity | `purpose_statement` | بیانیهٔ هدف | textarea | اختیاری | اشاعهٔ ادبیات کلاسیک ایرانی با تولید خودکار و قابل ردیابی محتوا | `brand.purpose` | خیر | purpose |
| identity | `core_values` | ارزش‌های محوری | multiselect | اختیاری | زیبایی‌شناسی، صداقت، اصالت | `brand.values` | خیر | values |
| contextual | `target_audience` | مخاطب هدف | text | لازم | علاقه‌مندان به ادبیات کلاسیک ایرانی | `brand.audience` | خیر | operations |
| contextual | `target_platform` | پلتفرم هدف | select | لازم | youtube | `platform.target_platform` | بله | operations |
| contextual | `funnel_layer` | لایهٔ قیف | select | لازم | publish | `run.funnel_layer` | خیر | operations |
| contextual | `business_goal` | هدف کسب‌وکار | text | اختیاری | افزایش دیده‌شدن محتوای ادبی کلاسیک ایرانی | `brand.business_goal` | خیر | purpose |
| contextual | `language` | زبان | select | لازم | fa | `content.language` | بله | operations |
| contextual | `content_theme` | موضوع محتوا | text | اختیاری | — | `run.keywords[0]` | خیر | knowledge |
| contextual | `keywords` | کلیدواژه‌ها | tags | اختیاری | — | `run.keywords` | خیر | knowledge |
| knowledge | `content_type` | نوع محتوا | select | اختیاری | ghazal | `content.content_type` | خیر | knowledge |
| knowledge | `source_corpus` | منبع اصلی | text | لازم | دیوان شمس | `content.source_corpus` | بله | knowledge |
| knowledge | `verse_reference` | ارجاع غزل | text | اختیاری | — | `content.verse_reference` | خیر | knowledge |
| knowledge | `end_card_slogan` | شعار پایانی | text | اختیاری | — | `content.verse[0]` | خیر | purpose |
| knowledge | `rights_note` | یادداشت حقوق | textarea | اختیاری | متن شعر: پروانهٔ عمومی (دیوان شمس)؛ تصویر و موسیقی: تولیدشده توسط کارخانهٔ محتوا | `content.rights_note` | خیر | values |
| knowledge | `reuse_score` | امتیاز قابلیت استفادهٔ مجدد | number | اختیاری | 0.8 | `knowledge.reuse_score` | خیر | knowledge |
| knowledge | `knowledge_layer` | لایهٔ دانش | select | اختیاری | Insight | `—` | خیر | knowledge |
| operational | `creator_agent` | عامل سازنده | text | لازم | publish-agent | `—` | بله | intelligence |
| operational | `version` | نسخه | text | لازم | v1.0 | `—` | بله | intelligence |
| operational | `pipeline_stage` | مرحلهٔ خط لوله | select | لازم | publish | `—` | بله | operations |
| operational | `ai_model` | مدل تولید | text | اختیاری | ollama/hermes3:3b | `content.ai_model` | خیر | intelligence |
| operational | `render_preset` | پیش‌تنظیم خروجی | select | اختیاری | 720p | `content.render_preset` | خیر | operations |
| operational | `duration_estimate_sec` | مدت تخمینی (ثانیه) | number | اختیاری | 30 | `content.duration_estimate` | خیر | operations |
| operational | `run_id` | شناسهٔ اجرا | text | اختیاری | — | `run.id` | بله | intelligence |
| governance | `confidentiality_level` | سطح محرمانگی | select | لازم | Public | `—` | خیر | values |
| governance | `approval_status` | وضعیت تأیید | select | لازم | Pending | `—` | خیر | values |
| governance | `ai_generated_flag` | پرچم تولید با AI | bool | لازم | True | `—` | بله | values |
| governance | `human_reviewed` | بازبینی انسانی شده | bool | اختیاری | False | `—` | خیر | values |
| governance | `qa_score` | امتیاز کیفیت | number | اختیاری | — | `quality.gate_score` | خیر | learning |
| governance | `decision_gate` | نتیجهٔ دروازهٔ تصمیم | select | اختیاری | pending | `quality.gate_status` | خیر | values |
| publish | `title` | عنوان | text | لازم | غزل مولانا — کارخانهٔ محتوای X Studio | `content.title_suggested` | خیر | purpose |
| publish | `description` | توضیحات | textarea | لازم | غزل مولانا — کارخانهٔ محتوای X Studio  غزلی از دیوان شمس با موسیقی ایرانی و تصویرسازی اختصاصی. | `content.description` | خیر | purpose |
| publish | `category_id` | دستهٔ یوتیوب | select | لازم | 10\|Music | `—` | بله | operations |
| publish | `privacy_status` | وضعیت انتشار | select | لازم | public | `—` | خیر | values |
| publish | `made_for_kids` | ساخته‌شده برای کودکان | bool | لازم | False | `—` | بله | values |
| publish | `publish_at` | زمان انتشار | text | اختیاری | — | `run.publish_at` | خیر | operations |

**قواعد تکمیل:**

1. هیچ فیلد لازمی `default` خالی ندارد (تست: `test_registry_is_consistent`).
2. فیلد قفل‌شده `editable=false` است و بازنویسی آن هشدار می‌گیرد.
3. پرشونده‌ها به‌ترتیب اولویت دارند: **زمینهٔ اجرا ← پیش‌فرض قرارداد**.
4. `description` اگر از زمینه نیاید، از عنوان + ارجاع غزل + شعار پایانی + تگ‌ها **ترکیب** می‌شود.

---

## ۳) تاکسونومی تگ

| گروه تگ | پیش‌فرض | حداکثر | قفل‌شده | قاعده |
|---|---|---|---|---|
| موضوع و شخصیت (`theme`) | مولانا، رومی | 4 | خیر | از کلیدواژه‌ها و نام غزل استخراج می‌شود. |
| قالب اثر (`form`) | غزل، شعر فارسی | 3 | خیر | قالب محتوا را مشخص می‌کند. |
| منبع (`source`) | دیوان شمس | 3 | بله | منبع رسمی شعر؛ همیشه درج می‌شود. |
| حال‌وهوا (`mood`) | موسیقی ایرانی | 3 | خیر | حس بصری/شنیداری ویدیو. |
| پلتفرم (`platform`) | — | 2 | خیر | پلتفرم انتشار هدف. |
| برند (`brand`) | XStudio AntiGravity، کارخانه محتوا | 3 | بله | تگ‌های برند قفل‌شده‌اند و حذف نمی‌شوند. |

**قواعد سراسری:** حداقل ۵ تگ، حداکثر ۱۵ تگ، سقف ۴۸۰ کاراکتر (بودجهٔ snippet یوتیوب)،
حذف `#` ابتدای تگ، یکسان‌سازی فاصله‌ها و حذف تکراری‌ها (مقایسهٔ بدون حساسیت به بزرگی/کوچکی حروف).
تگ‌های گروه‌های **قفل‌شده** (منبع و برند) هرگز حذف نمی‌شوند و همیشه اول فهرست می‌آیند.

---

## ۴) دروازهٔ تصمیم (پنج پرسش COS.md)

| پرسش | معیار |
|---|---|
| آیا درست است؟ | همهٔ فیلدهای لازم پر و معتبرند (نوع، بازه، طول، گزینهٔ مجاز) |
| آیا مفید است؟ | عنوان ≥ ۱۰ کاراکتر، توضیحات ≥ ۳۰ کاراکتر، حداقل ۵ تگ |
| آیا پایدار است؟ | منبع شعر، یادداشت حقوق و نسخه مشخص است |
| آیا با ارزش‌ها هماهنگ است؟ | فیلدهای قفل‌شده و تگ‌های برند دست‌نخورده‌اند |
| آیا باعث یادگیری سازمان می‌شود؟ | بازبینی انسانی یا امتیاز کیفیت ثبت شده است |

امتیاز = پاسخ‌های مثبت ÷ ۵. وضعیت: **تأییدشده** (امتیاز ≥ ۰٫۸ و بدون خطا)،
**ردشده** (خطا دارد)، **در انتظار بازبینی** (بینابین).

---

## ۵) API

| متد | مسیر | کار |
|---|---|---|
| GET | `/api/v1/video-factory/metadata-schema` | کل قرارداد: فیلدها، گروه‌ها، تاکسونومی تگ، ورک‌فلو، پرسش‌ها |
| POST | `/api/v1/video-factory/metadata/prefill` | پروفایل کاملِ پرشونده برای یک زمینه + دروازهٔ تصمیم |
| POST | `/api/v1/video-factory/metadata/validate` | اعتبارسنجی یک پروفایل و پاسخ به پنج پرسش |
| GET | `/api/v1/video-factory/runs/{id}/metadata` | پروفایل حل‌شدهٔ یک اجرا |
| POST | `/api/v1/video-factory/runs` | `metadata` (بازنویسی‌ها) و `tags` (تگ‌های افزوده) را می‌پذیرد |

نمونه:

```jsonc
POST /api/v1/video-factory/metadata/prefill
{
  "keywords": ["مولانا غزل"],
  "content": { "verse_reference": "دیوان شمس، غزل ۶۳۶" },
  "overrides": { "target_audience": "علاقه‌مندان به شعر نیلوفری" },
  "tags": ["تگ-ویژه"]
}
```

---

## ۶) یکپارچگی با Knowledge Store

پروفایل حل‌شده با `profile_to_buckets()` روی همان چهار سطل استاندارد X OS می‌نشیند.
چون قرارداد Knowledge Store (`xos_services/knowledge/schemas.py`) کلید ناشناخته را رد می‌کند،
نگاشت فقط فیلدهای مجاز هر سطل را تولید می‌کند و خودِ پروفایل کامل به‌عنوان محتوای سند ذخیره می‌شود:

| سطل | فیلدهای مجازِ پرشده از پروفایل |
|---|---|
| `operational` | `asset_id`، `project_id` (= `run_id`)، `client_id`، `creator_agent`، `created_date`، `version` |
| `knowledge` | `related_sop_id` (= منبع شعر)، `prompt_formula` (= شعار پایانی)، `lessons_learned_id` (= ارجاع غزل)، `reusability_score` |
| `contextual` | `business_goal`، `target_audience`، `target_platform`، `ai_model`، `funnel_layer`، `prompt_text` |
| `governance` | `confidentiality_level`، `license` (= یادداشت حقوق)، `qa_score` (۰ تا ۱۰۰)، `approval_status`، `ai_generated_flag` |

پس از مرحلهٔ انتشار، موتور این پروفایل را با `source_ref="metadata:<content_id>"`
در Knowledge Store ثبت می‌کند (گام «ثبت یادگیری») و دو فایل در پوشهٔ اجرا می‌نویسد:
`metadata_profile.json` و `publish_metadata.json`.

---

## ۷) گسترش‌پذیری (چطور قرارداد را بزرگ کنیم)

1. **فیلد تازه:** یک `_f(...)` به `METADATA_FIELDS` اضافه کنید (گروه، نوع، لازم/اختیاری،
   پیش‌فرض، منبع پیش‌پرش، قفل). UI و API خودکار آن را می‌گیرند.
2. **گروه تازه:** یک dict به `TAG_TAXONOMY["groups"]` اضافه کنید؛ برای گروه قفل‌شده
   `locked: true` بگذارید.
3. **گام تازه در ورک‌فلو:** یک dict به `METADATA_WORKFLOW` اضافه کنید (`order`، `flow`،
   `engine`، `stage`، `gate`).
4. **پرسش تازه در دروازه:** یک dict به `DECISION_QUESTIONS` و یک شرط متناظر در
   `validate_metadata()` اضافه کنید (امتیاز به‌صورت خودکار ÷ ۵ محاسبه می‌شود؛
   در صورت افزودن پرسش، `score` را اصلاح کنید).
5. **همگام‌سازی فرانت‌اند:** پس از تغییر رجیستری:
   ```powershell
   python xos_services/video_factory/metadata.py --export ai-studio-web/src/lib/content/metadataSchema.json
   ```
   و جدول‌های این سند را با `--markdown` بازتولید کنید.
   تست `tests/test_video_factory_metadata.py` هر نوع واگرایی را لو می‌دهد.

---

## ۸) تست‌ها

```powershell
python -m pytest tests/test_video_factory_metadata.py -q      # ۱۶ تست
cd ai-studio-web; npm test -- --only=metadata                  # ۸ تست
```

پوشش: یکتایی کلیدها، وجود پیش‌فرض برای فیلدهای لازم، محافظت فیلدهای قفل‌شده،
ادغام و سقف تگ‌ها، پاسخ به پنج پرسش، نگاشت معتبر به سطل‌های Knowledge Store،
رفت‌وبرگشت واقعی روی `/api/v1/knowledge/capture`، چهار endpoint جدید، پروفایل اجرا
و برابری نسخهٔ تولیدشدهٔ فرانت‌اند با رجیستری مرجع.
