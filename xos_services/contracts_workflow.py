"""14-stage production lifecycle — mirrors XOS_WORKFLOW from
web/server/xosArchitecture.js (Node contract, phases 0..13).

Note: web/server/workflowEngine.js still models Phase 13/14 separately
("Knowledge Capture" + "Evolution"); the canonical architecture doc merges
them into phase 13 (Knowledge Capture & Evolution) — same mapping the Node
header comment declares.
"""

XOS_WORKFLOW = {
    "nameEn": "X OS Production Workflows",
    "nameFa": "معماری چرخه عملیات تولید X OS",
    "cycleLength": 14,
    "automationLegend": [
        {"key": "system",
         "nameFa": "لایه System — اتوماسیون ۱۰۰٪ سیستمی (X OS Engine)",
         "description": "ایجاد خودکار پروژه، اختصاص شناسه یکتا (SX-PRJ-...)، پوشه‌بندی استاندارد، مدیریت مجوزها و آرشیو پایانی.",
         "color": "#14B8A6"},
        {"key": "ai",
         "nameFa": "لایه AI Automated / Assisted — شتاب‌دهی هوش مصنوعی",
         "description": "بنچ‌مارک بازار، تحلیل ترندها، ایده‌پردازی، ساخت سناریو، استوری‌بورد، تولید تصاویر و ویدیوهای AI، نریشن صوتی، استخراج متادیتای ۴گانه و تدوین اولیه.",
         "color": "#FF6B00"},
        {"key": "human",
         "nameFa": "لایه Human / Hybrid — تصمیم‌گیری و نظارت انسانی",
         "description": "تأیید بریف، جهت‌دهی خلاق (Creative Direction)، ارزیابی نهایی QA، ممیزی حقوقی و تصمیم‌گیری‌های استراتژیک.",
         "color": "#2DD4BF"},
    ],
    "knowledgeLoop": {
        "nameEn": "Knowledge Compounding Loop",
        "nameFa": "چرخه عملیاتی تبدیل پروژه به دانش",
        "principle": "تولید در X Studio یک ارگانیسم زنده است که پس از تحویل پروژه متوقف نمی‌شود.",
        "ownerAgent": "AGT-KNOW-001",
        "steps": [
            {"order": 1, "nameFa": "پروژه", "nameEn": "Project"},
            {"order": 2, "nameFa": "بازبینی و تحلیل", "nameEn": "Review & Analysis"},
            {"order": 3, "nameFa": "استخراج دانش", "nameEn": "Knowledge Extraction"},
            {"order": 4, "nameFa": "به‌روزرسانی SOP و پرامپت‌ها", "nameEn": "SOP & Prompt Update"},
            {"order": 5, "nameFa": "ارتقای سیستم و پروژه بعدی", "nameEn": "System Evolution & Next Project"},
        ],
    },
    "phases": [
        {"phase": 0, "track": "TRACK A — ENTRY", "nameEn": "Lead Intake",
         "nameFa": "ورود و ارزیابی اولیه لید", "engine": "Workflow Engine",
         "ownerAgent": "AGT-SALES-001", "gate": None, "extraGate": None,
         "automation": {
             "system": ["ایجاد خودکار رکورد لید و اختصاص شناسه یکتا (SX-PRJ-...) هنگام تبدیل",
                        "ایجاد پوشه‌بندی استاندارد پروژه و مدیریت مجوزهای دسترسی"],
             "ai": ["ثبت اتوماتیک لید از فرم‌ها و کانال‌های ورودی", "امتیازدهی هوشمند مشتریان (Lead Scoring)"],
             "human": ["ارزیابی صلاحیت نهایی لید و اولویت‌بندی پیگیری"]}},
        {"phase": 1, "track": "TRACK B — RESEARCH", "nameEn": "Discovery",
         "nameFa": "کشف و دیسکاوری", "engine": "Knowledge Engine",
         "ownerAgent": "AGT-SALES-001", "gate": "Gate 1 (Discovery Approval)", "extraGate": None,
         "automation": {
             "system": ["تولید کد موقت پروژه و ثبت ساختاریافته بریف"],
             "ai": ["استخراج اهداف کسب‌وکار از جلسات و مدارک", "صدور خودکار Discovery Report"],
             "human": ["اجرای جلسه دیسکاوری و تأیید نهایی بریف"]}},
        {"phase": 2, "track": "TRACK B — RESEARCH", "nameEn": "Brand Intelligence",
         "nameFa": "هوشمندی برند و بازار", "engine": "Intelligence Engine",
         "ownerAgent": "AGT-STRAT-001", "gate": "Prep Gate 2", "extraGate": None,
         "automation": {
             "system": ["ثبت ساختاریافته یافته‌ها در Knowledge Graph با متادیتای ۴گانه"],
             "ai": ["ممیزی هویت کلامی/بصری برند", "بنچ‌مارک رقبا و تحلیل ترندهای بازار"],
             "human": ["تصمیم‌گیری استراتژیک بر اساس یافته‌های ممیزی"]}},
        {"phase": 3, "track": "TRACK C — STRATEGY", "nameEn": "Strategy",
         "nameFa": "تدوین راهبرد و معماری پیام", "engine": "Workflow Engine",
         "ownerAgent": "AGT-STRAT-001", "gate": "Gate 2 (Strategy Approval)", "extraGate": None,
         "automation": {
             "system": ["قالب‌بندی سند استراتژی و نسخه‌بندی خودکار"],
             "ai": ["تحلیل قیف محتوا (Funnel) در ۴ لایه از Awareness تا Retention",
                    "ترسیم نقشه معماری رسانه"],
             "human": ["تصویب اهداف، قیف محتوا و KPIهای پروژه"]}},
        {"phase": 4, "track": "TRACK C — STRATEGY", "nameEn": "Creative Planning",
         "nameFa": "برنامه‌ریزی و کانسپت خلاق", "engine": "Experience Engine",
         "ownerAgent": "AGT-CREAT-001", "gate": "Gate 3 (Creative Approval)", "extraGate": None,
         "automation": {
             "system": ["آرشیو کانسپت‌های ردشده برای یادگیری بعدی"],
             "ai": ["ایده‌پردازی و ساخت Moodboard مفاهیم", "نگارش سناریو با تکنیک قلاب (Hook)",
                    "تولید فریم‌های استوری‌بورد"],
             "human": ["جهت‌دهی خلاق (Creative Direction) و انتخاب کانسپت مرکزی"]}},
        {"phase": 5, "track": "TRACK D — PRODUCTION", "nameEn": "Pre-Production",
         "nameFa": "پیش‌تولید و هماهنگی", "engine": "Workflow Engine",
         "ownerAgent": "AGT-PROD-001", "gate": "Gate 5 (Production Ready)",
         "extraGate": "Gate 4 (Script Approval)",
         "automation": {
             "system": ["تخصیص منابع محاسباتی و صف‌بندی رندر"],
             "ai": ["ساخت پرامپت با فرمول ۶بخشی X", "تعیین زوایای دوربین، نورپردازی و Shot List",
                    "بسته‌بندی کامل پرامپت‌ها و آماده‌سازی ابزارهای AI"],
             "human": ["تأیید نهایی سناریو، استوری‌بورد و Shot List"]}},
        {"phase": 6, "track": "TRACK D — PRODUCTION", "nameEn": "Production",
         "nameFa": "تولید رسانه و جنریت AI", "engine": "Workflow Engine",
         "ownerAgent": "AGT-PROD-001", "gate": "Gate 6 (Production Review)", "extraGate": None,
         "automation": {
             "system": ["ذخیره‌سازی دارایی‌های خام با ساختار استاندارد و شناسه یکتا"],
             "ai": ["تولید تصاویر و ویدیوهای AI با حفظ ثبات چهره/استایل (Consistency)",
                    "کنترل حرکات دوربین و تولید صدا با ElevenLabs",
                    "ثبت ۱۰۰٪ متادیتای تولید (Seed، Model، Prompt)"],
             "human": ["نظارت بر رندرها و انتخاب بردارهای نهایی"]}},
        {"phase": 7, "track": "TRACK D — PRODUCTION", "nameEn": "Post-Production",
         "nameFa": "پس‌تولید، تدوین و صدا", "engine": "Workflow Engine",
         "ownerAgent": "AGT-PROD-001", "gate": "Gate 7 (Post-Production Review)", "extraGate": None,
         "automation": {
             "system": ["نسخه‌بندی خودکار خروجی‌ها و مدیریت مجوزها"],
             "ai": ["استخراج متادیتای ۴گانه از دارایی‌ها", "تدوین اولیه (Rough Cut) و نرمال‌سازی صدا"],
             "human": ["تدوین نهایی، تصحیح رنگ و میکس نسخه Master"]}},
        {"phase": 8, "track": "TRACK D — PRODUCTION",
         "nameEn": "Quality Assurance (4-Layer Scorecard)",
         "nameFa": "تضمین کیفیت و ممیزی ۴ لایه‌ای", "engine": "Governance Engine",
         "ownerAgent": "AGT-QA-001", "gate": "Gate 8 (QA Approval)", "extraGate": None,
         "automation": {
             "system": ["ثبت امتیاز عددی QA Scorecard و وضعیت در متادیتای Governance"],
             "ai": ["ممیزی خودکار ۴ لایه‌ای خروجی‌ها و محاسبه امتیاز",
                    "بررسی انطباق با Brand Guidelines و کنترل خطا"],
             "human": ["ارزیابی نهایی QA و ممیزی حقوقی (Legal IP)"]}},
        {"phase": 9, "track": "TRACK D — PRODUCTION", "nameEn": "Client Review",
         "nameFa": "بازبینی کارفرما و اصلاحات", "engine": "Experience Engine",
         "ownerAgent": None, "gate": "Gate 9 (Client Acceptance)", "extraGate": None,
         "automation": {
             "system": ["ثبت بازخورد و نسخه‌بندی اصلاحات"],
             "ai": ["خلاصه‌سازی بازخورد کلاینت و تولید چک‌لیست اصلاح"],
             "human": ["اخذ تأییدیه نهایی کلاینت روی فایل‌ها"]}},
        {"phase": 10, "track": "TRACK D — PRODUCTION", "nameEn": "Delivery",
         "nameFa": "تحویل مستر نهایی", "engine": "Workflow Engine",
         "ownerAgent": None, "gate": None, "extraGate": None,
         "automation": {
             "system": ["بسته‌بندی استاندارد خروجی‌ها و آرشیو پایانی"],
             "ai": ["تولید راهنمای استفاده از دارایی‌ها (Usage Guide)"],
             "human": ["تحویل رسمی Master به کارفرما"]}},
        {"phase": 11, "track": "TRACK D — PRODUCTION", "nameEn": "Publishing",
         "nameFa": "انتشار و توزیع چندکاناله", "engine": "Workflow Engine",
         "ownerAgent": None, "gate": "Legacy Gate 9 (Publishing & Launch)", "extraGate": None,
         "automation": {
             "system": ["زمان‌بندی و انتشار چندکاناله خودکار"],
             "ai": ["بهینه‌سازی متادیتای پلتفرمی (کاور، عنوان، توضیحات)"],
             "human": ["تأیید نهایی تقویم انتشار"]}},
        {"phase": 12, "track": "TRACK D — PRODUCTION", "nameEn": "Analytics",
         "nameFa": "تحلیل عملکرد و داده‌ها", "engine": "Intelligence Engine",
         "ownerAgent": None, "gate": None, "extraGate": None,
         "automation": {
             "system": ["ثبت خودکار KPIها در داشبورد سازمانی"],
             "ai": ["تحلیل عملکرد کمپین و تله‌متری مخاطب"],
             "human": ["تفسیر استراتژیک داده‌ها و تصمیم بهینه‌سازی"]}},
        {"phase": 13, "track": "TRACK D — PRODUCTION", "nameEn": "Knowledge Capture & Evolution",
         "nameFa": "ثبت دانش و تکامل مستمر", "engine": "Knowledge Engine + Evolution Engine",
         "ownerAgent": "AGT-KNOW-001", "gate": "Gate 10 (Knowledge Approval)",
         "extraGate": "Feedback to Strategy (Track C)",
         "automation": {
             "system": ["آرشیو نهایی پروژه و قفل مجوزها",
                        "انتشار نسخه جدید SOPها در کتابخانه سازمانی"],
             "ai": ["استخراج درس‌آموخته‌ها (Lessons Learned)",
                    "بردارگذاری پرامپت‌های موفق در Vector DB",
                    "ثبت متادیتای ۴گانه و به‌روزرسانی Knowledge Graph",
                    "بهینه‌سازی خودکار SOPها بر اساس درس‌آموخته‌ها",
                    "پیشنهاد بهبود پرامپت‌ها و نسخه Production Bible"],
             "human": ["تأیید Knowledge Package پیش از بستن رسمی پروژه",
                       "تصویب تغییرات SOP و استانداردهای جدید"]}},
    ],
}


