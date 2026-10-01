"""HRM 5D performance model + 5-tier partnership ladder.

Source of truth (weights, dimension names, tier names — verbatim):
  Scripts/Partnership Handbook.md
    «مدل ارزیابی عملکرد (5D)» — هر فرد از ۱۰۰ امتیاز:
      Delivery ۳۰٪ | Collaboration ۲۰٪ | Innovation ۱۵٪
      | Knowledge Contribution ۲۰٪ | Growth ۱۵٪
    «سطحوح همکاری» (فصل ۷): Level 1 Explorer … Level 5 Strategic
  Scripts/X-Master-Document-Part10-Standards-PM-Partnership.md (بخش ۱۰.۳):
    «سطوح همکاری: Explorer → Certified → Preferred → Elite → Strategic.»
    «مسیر عضویت: Application → Portfolio Review → Interview → Assessment →
     Trial Project → Certification → Official Partner → Preferred Partner →
     Elite Partner.»

IMPORTANT — numeric tier thresholds:
  Neither source defines numeric cutoffs (Handbook chapter 7 only says each
  level owns its «دسترسی، درآمد، پروژه، امتیاز، آموزش، اختیارات»). The
  cutoffs below are *derived defaults* (documented in
  TIER_THRESHOLD_PROVENANCE) aligned with the QA band anchors the org
  already uses (80 = X Standard pass, 90 = X Gold, 95 = X Platinum).
  Governance may override them without code changes via this module.
"""

# percent weights as printed in the Handbook (sum = 100).
FIVE_D_WEIGHT_PERCENT = {
    "delivery": 30,
    "collaboration": 20,
    "innovation": 15,
    "knowledge_contribution": 20,
    "growth": 15,
}

FIVE_D_DIMENSIONS = [
    {"order": 1, "key": "delivery", "nameEn": "Delivery", "nameFa": "تحویل و کیفیت اجرا",
     "weight": 30},
    {"order": 2, "key": "collaboration", "nameEn": "Collaboration", "nameFa": "همکاری و فرهنگ",
     "weight": 20},
    {"order": 3, "key": "innovation", "nameEn": "Innovation", "nameFa": "نوآوری و حل مسئله",
     "weight": 15},
    {"order": 4, "key": "knowledge_contribution", "nameEn": "Knowledge Contribution",
     "nameFa": "مشارکت دانشی", "weight": 20},
    {"order": 5, "key": "growth", "nameEn": "Growth", "nameFa": "یادگیری و توسعه فردی",
     "weight": 15},
]

FIVE_D_FORMULA = ("5D Score = (Delivery × 0.30) + (Collaboration × 0.20) "
                  "+ (Innovation × 0.15) + (Knowledge Contribution × 0.20) "
                  "+ (Growth × 0.15)")

# 5-tier ladder — names/levels from Handbook ch.7 + Part10 §10.3.
PARTNERSHIP_TIERS = [
    {"level": 1, "code": "EXPLORER", "nameEn": "Explorer", "nameFa": "کاوشگر",
     "minScore": 0, "maxScore": 59.99,
     "summary": "ورود، Trial Project و مسیر Certification — دسترسی آزمایشی زیر نظر Mentor."},
    {"level": 2, "code": "CERTIFIED", "nameEn": "Certified", "nameFa": "گواهی‌شده",
     "minScore": 60, "maxScore": 74.99,
     "summary": "عبور از Assessment/Certification — پروژه‌های استاندارد با SOPهای سازمانی."},
    {"level": 3, "code": "PREFERRED", "nameEn": "Preferred", "nameFa": "ترجیحی",
     "minScore": 75, "maxScore": 84.99,
     "summary": "Official Partner — اولویت انتخاب پروژه، دسترسی گسترده‌تر به منابع دانش."},
    {"level": 4, "code": "ELITE", "nameEn": "Elite", "nameFa": "نخبه",
     "minScore": 85, "maxScore": 94.99,
     "summary": "کیفیت پایدار بالای ۸۵ — سهم درآمدی و اختیارات تصمیم‌گیری افزایش می‌یابد."},
    {"level": 5, "code": "STRATEGIC", "nameEn": "Strategic", "nameFa": "راهبردی",
     "minScore": 95, "maxScore": 100,
     "summary": "هم‌تراز با X Platinum — مالکیت مشترک محورها، Venture/Equity Partnership."},
]

TIER_THRESHOLD_PROVENANCE = (
    "Derived defaults — Partnership Handbook فصل ۷ و X-Master Part10 بخش ۱۰.۳ "
    "پنج سطح را فقط به‌صورت متنی تعریف می‌کنند (بدون آستانه عددی). مقادیر عددی "
    "زیر از پله‌های کیفی سازمان (X Standard=80 / X Gold=90 / X Platinum=95) "
    "استخراج شده‌اند و توسط حاکمیت قابل بازبینی‌اند."
)

# Membership path (Part10 §10.3) — exposed for UI funnels.
PARTNERSHIP_MEMBERSHIP_PATH = [
    "Application", "Portfolio Review", "Interview", "Assessment", "Trial Project",
    "Certification", "Official Partner", "Preferred Partner", "Elite Partner",
]

# Entitlement dimensions each level differentiates (Handbook ch.7).
PARTNERSHIP_ENTITLEMENTS = ["دسترسی", "درآمد", "پروژه", "امتیاز", "آموزش", "اختیارات"]
