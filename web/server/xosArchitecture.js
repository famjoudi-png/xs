/*
 * ============================================================================
 *  X OS - 5-Layer Enterprise Architecture Package (Canonical Single Source)
 * ============================================================================
 *  منبع حقیقت واحد (Single Source of Truth) برای بسته معماری ۵ لایه‌ای X OS:
 *
 *    Layer 1 - X OS Production Workflows (چرخه ۱۴ مرحله‌ای + Automation Map)
 *    Layer 2 - X OS Agent Mesh Architecture (۷ عامل هسته‌ای + Anatomy + SOP + KPI)
 *    Layer 3 - Enterprise Prompt Engineering Standard (فرمول ۶ بخشی X Studio)
 *    Layer 4 - QA Scorecard ۴ لایه‌ای + دروازه‌های ۱۰ گانه (Stage Gates)
 *    Layer 5 - Enterprise Metadata Schema + Universal ID Standards
 *
 *  یادداشت‌های هم‌راستاسازی (Reconciliation) با مستندات بالادستی:
 *   - سند بالادستی نهایی چرخه تولید محتوا را «۱۴ مرحله‌ای» تعریف می‌کند و
 *     فهرست آن نیز دقیقاً ۱۴ مرحله دارد؛ یعنی «ثبت دانش» و «تکامل مستمر» در
 *     مرحله واحد Knowledge Capture & Evolution ادغام شده‌اند. بنابراین نسخه
 *     کانونی cycleLength=14 و فازهای 0..13 است. موتور اجرایی legacy
 *     (workflowEngine.js) همچنان با تفکیک Phase 13/14 کار می‌کند و نگاشت آن
 *     دو فاز به مرحله ۱۴ سند بالادستی برقرار است.
 *   - چرخه تبدیل پروژه به دانش (Knowledge Compounding Loop) به‌صورت
 *     knowledgeLoop در XOS_WORKFLOW ثبت شده است.
 *   - چارچوب KPI سازمانی (XOS_KPI_FRAMEWORK: شاخص‌های پروژه، انباشت دانش و
 *     سلامت ارگانیسم) و چارچوب تحلیل ایجنتیک (AGENTIC_KPI_FRAMEWORK با ۵ شاخص
 *     اختصاصی عامل‌ها) طبق سند بالادستی به لایه ۴ افزوده شده‌اند.
 *   - کدگذاری ساختاریافته دو عامل محوری (AGT-PROP-001 و AGT-QA-001) شامل
 *     پرامپت سیستمی آماده بارگذاری، لایه‌های ۵گانه معماری رسانه، نقشه ۱۰بخشی
 *     پروپوزال و نمونه الگوی متادیتای ۴گانه Vector DB به‌صورت
 *     AGENT_SYSTEM_PROMPTS ثبت شد. شناسه سند بالادستی «AGT-PROPOSAL-001»
 *     به‌عنوان نام مستعار (upstreamUniversalId) ثبت شده است؛ کد کانونی مطابق
 *     استاندارد Universal ID، همان AGT-PROP-001 / SX-AGT-PROP-001 است.
 *   - چرخه ۶مرحله‌ای مهندسی هوشمند پروپوزال (SOP-018 / AGT-PROP-001) به‌صورت
 *     PROPOSAL_ENGINEERING_PIPELINE و شبیه‌سازی کامل عملیاتی پروژه BMW
 *     (PRJ-2026-054) شامل ردپای RAG، بازتعریف مسئله، پروپوزال ۱۰بخشی، گزارش
 *     ممیزی QA (امتیاز 94.15 → X Gold، عبور از Gate 8) و بسته دانش ۴گانه
 *     به‌صورت XOS_SIMULATION_CASES کدگذاری شد.
 *   - مأموریت‌های عملیاتی ۱۲ موتور X Intelligence با متن نهایی سند بالادستی
 *     به‌روزرسانی و معماری تعامل سه‌لایه (اصل «تصمیم با انسان، شتاب با هوش
 *     مصنوعی»، چرخه ۶گامی Human+AI، زنجیره ۷عاملی ذهن جمعی، جریان‌های سه‌گانه،
 *     خط لوله استدلال ۵گامی، ۵ فیلتر تصمیم‌گیری و چرخه تکامل) به‌صورت
 *     XOS_INTERACTION_ARCHITECTURE کدگذاری شد.
 *   - سند فنی بک‌اند (SX-XOS-TECH-BACKEND-v1.0) به‌صورت XOS_TECH_STACK کدگذاری
 *     شد: پشته زیرساخت ۶ مؤلفه‌ای، رجیستری موجودیت‌ها (CL/PRJ/AST/PRM/SOP/AGT/
 *     RSH) و قواعد نام‌گذاری فایل، خط لوله RAG/گراف دانش، طبقه‌بندی ۴گانه
 *     محرمانگی، قانون امنیتی تزریق داده به AI و سیاست X IP. متادیتای ۴گانه با
 *     فیلدهای سطح دیتابیس (dbFields) و کاربرد بک‌اند گسترش یافت.
 *   - شبیه‌سازی تولید تیزر BMW (خط لوله ۶گامی AI Production طبق SOP-010/011/012
 *     با لاگ QA و style_consistency 0.96) به XOS_SIMULATION_CASES افزوده شد و
 *     مدل داشبورد مدیریتی ۴لایه/۳نمای به‌صورت XOS_DASHBOARD_MODEL ثبت شد.
 *     یادداشت هم‌راستاسازی شماره SOP: سند بالادستی SOP-011 (تصویر AI) و
 *     SOP-012 (ویدیوی AI) را ارجاع می‌دهد؛ معادل‌های کانونی کتابخانه SOP-008
 *     و SOP-009 هستند (SOP-012 کانونی = Opportunity Discovery).
 *   - کدهای عامل‌ها مطابق استاندارد Universal ID (فرمت AGT-[DOMAIN]-00N و
 *     شناسه SX-AGT-...) تعریف شده‌اند؛ مش ۳۰ عاملی legacy در db.data.agents
 *     دست‌نخورده مانده و از طریق legacyAgentIds به عامل‌های هسته‌ای متصل است.
 *   - در سند منبع SOP-010 دو بار (Prompt Design و QA Framework) آمده بود؛
 *     SOP-010 = Prompt Design ثبت شد و چارچوب QA در لایه ۴ + SOP-019 مستند است.
 *   - فرمول Universal ID شامل بخش [Year] است؛ نمونه‌های سند منبع سال را
 *     نداشتند، بنابراین generateXosId با includeYear:false کدهای legacy را
 *     نیز تولید می‌کند.
 *
 *  Author: Studio X / Peyman Joudi - License: UNLICENSED
 * ============================================================================
 */

"use strict";

const XOS_VERSION = "1.4.0";

// ============================================================================
// LAYER 1 - X OS Production Workflows
// چرخه استاندارد عملیات تولید با نقشه سطح اتوماسیون (Automation Map) هر فاز.
// ============================================================================

const XOS_WORKFLOW = {
  nameEn: "X OS Production Workflows",
  nameFa: "معماری چرخه عملیات تولید X OS",
  cycleLength: 14,
  automationLegend: [
    {
      key: "system",
      nameFa: "لایه System - اتوماسیون ۱۰۰٪ سیستمی (X OS Engine)",
      description: "ایجاد خودکار پروژه، اختصاص شناسه یکتا (SX-PRJ-...)، پوشه‌بندی استاندارد، مدیریت مجوزها و آرشیو پایانی.",
      color: "#14B8A6"
    },
    {
      key: "ai",
      nameFa: "لایه AI Automated / Assisted - شتاب‌دهی هوش مصنوعی",
      description: "بنچ‌مارک بازار، تحلیل ترندها، ایده‌پردازی، ساخت سناریو، استوری‌بورد، تولید تصاویر و ویدیوهای AI، نریشن صوتی، استخراج متادیتای ۴گانه و تدوین اولیه.",
      color: "#FF6B00"
    },
    {
      key: "human",
      nameFa: "لایه Human / Hybrid - تصمیم‌گیری و نظارت انسانی",
      description: "تأیید بریف، جهت‌دهی خلاق (Creative Direction)، ارزیابی نهایی QA، ممیزی حقوقی و تصمیم‌گیری‌های استراتژیک.",
      color: "#2DD4BF"
    }
  ],
  knowledgeLoop: {
    nameEn: "Knowledge Compounding Loop",
    nameFa: "چرخه عملیاتی تبدیل پروژه به دانش",
    principle: "تولید در X Studio یک ارگانیسم زنده است که پس از تحویل پروژه متوقف نمی‌شود.",
    ownerAgent: "AGT-KNOW-001",
    steps: [
      { order: 1, nameFa: "پروژه", nameEn: "Project" },
      { order: 2, nameFa: "بازبینی و تحلیل", nameEn: "Review & Analysis" },
      { order: 3, nameFa: "استخراج دانش", nameEn: "Knowledge Extraction" },
      { order: 4, nameFa: "به‌روزرسانی SOP و پرامپت‌ها", nameEn: "SOP & Prompt Update" },
      { order: 5, nameFa: "ارتقای سیستم و پروژه بعدی", nameEn: "System Evolution & Next Project" }
    ]
  },
  phases: [
    {
      phase: 0,
      track: "TRACK A - ENTRY",
      nameEn: "Lead Intake",
      nameFa: "ورود و ارزیابی اولیه لید",
      engine: "Workflow Engine",
      ownerAgent: "AGT-SALES-001",
      gate: null,
      extraGate: null,
      automation: {
        system: ["ایجاد خودکار رکورد لید و اختصاص شناسه یکتا (SX-PRJ-...) هنگام تبدیل", "ایجاد پوشه‌بندی استاندارد پروژه و مدیریت مجوزهای دسترسی"],
        ai: ["ثبت اتوماتیک لید از فرم‌ها و کانال‌های ورودی", "امتیازدهی هوشمند مشتریان (Lead Scoring)"],
        human: ["ارزیابی صلاحیت نهایی لید و اولویت‌بندی پیگیری"]
      }
    },
    {
      phase: 1,
      track: "TRACK B - RESEARCH",
      nameEn: "Discovery",
      nameFa: "کشف و دیسکاوری",
      engine: "Knowledge Engine",
      ownerAgent: "AGT-SALES-001",
      gate: "Gate 1 (Discovery Approval)",
      extraGate: null,
      automation: {
        system: ["تولید کد موقت پروژه و ثبت ساختاریافته بریف"],
        ai: ["استخراج اهداف کسب‌وکار از جلسات و مدارک", "صدور خودکار Discovery Report"],
        human: ["اجرای جلسه دیسکاوری و تأیید نهایی بریف"]
      }
    },
    {
      phase: 2,
      track: "TRACK B - RESEARCH",
      nameEn: "Brand Intelligence",
      nameFa: "هوشمندی برند و بازار",
      engine: "Intelligence Engine",
      ownerAgent: "AGT-STRAT-001",
      gate: "Prep Gate 2",
      extraGate: null,
      automation: {
        system: ["ثبت ساختاریافته یافته‌ها در Knowledge Graph با متادیتای ۴گانه"],
        ai: ["ممیزی هویت کلامی/بصری برند", "بنچ‌مارک رقبا و تحلیل ترندهای بازار"],
        human: ["تصمیم‌گیری استراتژیک بر اساس یافته‌های ممیزی"]
      }
    },
    {
      phase: 3,
      track: "TRACK C - STRATEGY",
      nameEn: "Strategy",
      nameFa: "تدوین راهبرد و معماری پیام",
      engine: "Workflow Engine",
      ownerAgent: "AGT-STRAT-001",
      gate: "Gate 2 (Strategy Approval)",
      extraGate: null,
      automation: {
        system: ["قالب‌بندی سند استراتژی و نسخه‌بندی خودکار"],
        ai: ["تحلیل قیف محتوا (Funnel) در ۴ لایه از Awareness تا Retention", "ترسیم نقشه معماری رسانه"],
        human: ["تصویب اهداف، قیف محتوا و KPIهای پروژه"]
      }
    },
    {
      phase: 4,
      track: "TRACK C - STRATEGY",
      nameEn: "Creative Planning",
      nameFa: "برنامه‌ریزی و کانسپت خلاق",
      engine: "Experience Engine",
      ownerAgent: "AGT-CREAT-001",
      gate: "Gate 3 (Creative Approval)",
      extraGate: null,
      automation: {
        system: ["آرشیو کانسپت‌های ردشده برای یادگیری بعدی"],
        ai: ["ایده‌پردازی و ساخت Moodboard مفاهیم", "نگارش سناریو با تکنیک‌های قلاب (Hook)", "تولید فریم‌های استوری‌بورد"],
        human: ["جهت‌دهی خلاق (Creative Direction) و انتخاب کانسپت مرکزی"]
      }
    },
    {
      phase: 5,
      track: "TRACK D - PRODUCTION",
      nameEn: "Pre-Production",
      nameFa: "پیش‌تولید و هماهنگی",
      engine: "Workflow Engine",
      ownerAgent: "AGT-PROD-001",
      gate: "Gate 5 (Production Ready)",
      extraGate: "Gate 4 (Script Approval)",
      automation: {
        system: ["تخصیص منابع محاسباتی و صف‌بندی رندر"],
        ai: ["ساخت پرامپت با فرمول ۶بخشی X", "تعیین زوایای دوربین، نورپردازی و Shot List", "بسته‌بندی کامل پرامپت‌ها و آماده‌سازی ابزارهای AI"],
        human: ["تأیید نهایی سناریو، استوری‌بورد و Shot List"]
      }
    },
    {
      phase: 6,
      track: "TRACK D - PRODUCTION",
      nameEn: "Production",
      nameFa: "تولید رسانه و جنریت AI",
      engine: "Workflow Engine",
      ownerAgent: "AGT-PROD-001",
      gate: "Gate 6 (Production Review)",
      extraGate: null,
      automation: {
        system: ["ذخیره‌سازی دارایی‌های خام با ساختار استاندارد و شناسه یکتا"],
        ai: ["تولید تصاویر و ویدیوهای AI با حفظ ثبات چهره/استایل (Consistency)", "کنترل حرکات دوربین و تولید صدا با ElevenLabs", "ثبت ۱۰۰٪ متادیتای تولید (Seed، Model، Prompt)"],
        human: ["نظارت بر رندرها و انتخاب بردارهای نهایی"]
      }
    },
    {
      phase: 7,
      track: "TRACK D - PRODUCTION",
      nameEn: "Post-Production",
      nameFa: "پس‌تولید، تدوین و صدا",
      engine: "Workflow Engine",
      ownerAgent: "AGT-PROD-001",
      gate: "Gate 7 (Post-Production Review)",
      extraGate: null,
      automation: {
        system: ["نسخه‌بندی خودکار خروجی‌ها و مدیریت مجوزها"],
        ai: ["استخراج متادیتای ۴گانه از دارایی‌ها", "تدوین اولیه (Rough Cut) و نرمال‌سازی صدا"],
        human: ["تدوین نهایی، تصحیح رنگ و میکس نسخه Master"]
      }
    },
    {
      phase: 8,
      track: "TRACK D - PRODUCTION",
      nameEn: "Quality Assurance (4-Layer Scorecard)",
      nameFa: "تضمین کیفیت و ممیزی ۴ لایه‌ای",
      engine: "Governance Engine",
      ownerAgent: "AGT-QA-001",
      gate: "Gate 8 (QA Approval)",
      extraGate: null,
      automation: {
        system: ["ثبت امتیاز عددی QA Scorecard و وضعیت در متادیتای Governance"],
        ai: ["ممیزی خودکار ۴ لایه‌ای خروجی‌ها و محاسبه امتیاز", "بررسی انطباق با Brand Guidelines و کنترل خطا"],
        human: ["ارزیابی نهایی QA و ممیزی حقوقی (Legal IP)"]
      }
    },
    {
      phase: 9,
      track: "TRACK D - PRODUCTION",
      nameEn: "Client Review",
      nameFa: "بازبینی کارفرما و اصلاحات",
      engine: "Experience Engine",
      ownerAgent: null,
      gate: "Gate 9 (Client Approval)",
      extraGate: null,
      automation: {
        system: ["ثبت بازخورد و نسخه‌بندی اصلاحات"],
        ai: ["خلاصه‌سازی بازخورد کلاینت و تولید چک‌لیست اصلاح"],
        human: ["اخذ تأییدیه نهایی کلاینت روی فایل‌ها"]
      }
    },
    {
      phase: 10,
      track: "TRACK D - PRODUCTION",
      nameEn: "Delivery",
      nameFa: "تحویل مستر نهایی",
      engine: "Workflow Engine",
      ownerAgent: null,
      gate: null,
      extraGate: null,
      automation: {
        system: ["بسته‌بندی استاندارد خروجی‌ها و آرشیو پایانی"],
        ai: ["تولید راهنمای استفاده از دارایی‌ها (Usage Guide)"],
        human: ["تحویل رسمی Master به کارفرما"]
      }
    },
    {
      phase: 11,
      track: "TRACK D - PRODUCTION",
      nameEn: "Publishing",
      nameFa: "انتشار و توزیع چندکاناله",
      engine: "Workflow Engine",
      ownerAgent: null,
      gate: "Legacy Gate 9 (Publishing & Launch)",
      extraGate: null,
      automation: {
        system: ["زمان‌بندی و انتشار چندکاناله خودکار"],
        ai: ["بهینه‌سازی متادیتای پلتفرمی (کاور، عنوان، توضیحات)"],
        human: ["تأیید نهایی تقویم انتشار"]
      }
    },
    {
      phase: 12,
      track: "TRACK D - PRODUCTION",
      nameEn: "Analytics",
      nameFa: "تحلیل عملکرد و داده‌ها",
      engine: "Intelligence Engine",
      ownerAgent: null,
      gate: null,
      extraGate: null,
      automation: {
        system: ["ثبت خودکار KPIها در داشبورد سازمانی"],
        ai: ["تحلیل عملکرد کمپین و تله‌متری مخاطب"],
        human: ["تفسیر استراتژیک داده‌ها و تصمیم بهینه‌سازی"]
      }
    },
    {
      phase: 13,
      track: "TRACK D - PRODUCTION",
      nameEn: "Knowledge Capture & Evolution",
      nameFa: "ثبت دانش و تکامل مستمر",
      engine: "Knowledge Engine + Evolution Engine",
      ownerAgent: "AGT-KNOW-001",
      gate: "Gate 10 (Knowledge Approval)",
      extraGate: "Feedback to Strategy (Track C)",
      automation: {
        system: ["آرشیو نهایی پروژه و قفل مجوزها", "انتشار نسخه جدید SOPها در کتابخانه سازمانی"],
        ai: ["استخراج درس‌آموخته‌ها (Lessons Learned)", "بردارگذاری پرامپت‌های موفق در Vector DB", "ثبت متادیتای ۴گانه و به‌روزرسانی Knowledge Graph", "بهینه‌سازی خودکار SOPها بر اساس درس‌آموخته‌ها", "پیشنهاد بهبود پرامپت‌ها و نسخه Production Bible"],
        human: ["تأیید Knowledge Package پیش از بستن رسمی پروژه", "تصویب تغییرات SOP و استانداردهای جدید"]
      }
    }
  ]
};
// ============================================================================
// LAYER 2 - X OS Agent Mesh Architecture
// عامل‌های هوشمند به‌عنوان سلول‌های شناختی سازمان؛ هر عامل ۴ لایه دارد:
//   Perception (ادراک) → Reasoning (استدلال) → Action (اقدام) → Improvement (تکامل)
// شناسه‌ها مطابق Universal ID (نمونه سند منبع: SX-AGT-PROP-001) بدون [Year].
// ============================================================================

const AGENT_ANATOMY = {
  perception: "دریافت ورودی، بریف، متادیتای ۴گانه و بافت پروژه",
  reasoning: "استدلال معنایی و بازیابی دانش از Vector DB (RAG)",
  action: "اجرای پرامپت، رندر دارایی و فراخوانی API ابزارها",
  improvement: "استخراج درس‌آموخته و ارائه پیشنهاد بهبود SOP"
};

const XOS_AGENTS = [
  {
    id: "agt-sales-001",
    code: "AGT-SALES-001",
    universalId: "SX-AGT-SALES-001",
    nameEn: "Lead & Discovery Agent",
    nameFa: "عامل لید و دیسکاوری",
    archetype: "Sage",
    engines: ["Workflow Engine", "Knowledge Engine"],
    legacyAgentIds: ["agt-market-res", "agt-qa-layer1"],
    anatomy: AGENT_ANATOMY,
    responsibilities: [
      "ثبت اتوماتیک لید از کانال‌های ورودی",
      "امتیازدهی هوشمند به مشتریان (Lead Scoring)",
      "استخراج اهداف کسب‌وکار از جلسات دیسکاوری",
      "صدور خودکار Discovery Report"
    ],
    sops: ["SOP-001", "SOP-002", "SOP-012"],
    kpis: [
      { key: "initial_response_time", target: "< 15 دقیقه", threshold: 15, unit: "دقیقه", direction: "lower", description: "کاهش زمان پاسخگویی اولیه به لید" },
      { key: "lead_to_meeting_conversion", target: "> 30%", threshold: 30, unit: "%", direction: "higher", description: "نرخ تبدیل لید به جلسه" },
      { key: "brief_field_completeness", target: "100%", threshold: 100, unit: "%", direction: "higher", description: "دقت ۱۰۰٪ در تکمیل فیلدهای الزامی بریف" }
    ]
  },
  {
    id: "agt-strat-001",
    code: "AGT-STRAT-001",
    universalId: "SX-AGT-STRAT-001",
    nameEn: "Brand & Strategy Agent",
    nameFa: "عامل برند و استراتژی",
    archetype: "Sage",
    engines: ["Intelligence Engine", "Knowledge Engine"],
    legacyAgentIds: ["agt-architect", "agt-brand-audit"],
    anatomy: AGENT_ANATOMY,
    responsibilities: [
      "ممیزی هویت کلامی/بصری برند",
      "بنچ‌مارک رقبا و تحلیل بازار",
      "تحلیل قیف محتوا (Funnel)",
      "ترسیم نقشه معماری رسانه"
    ],
    sops: ["SOP-003", "SOP-004", "SOP-005", "SOP-013"],
    kpis: [
      { key: "brand_compliance_score", target: "> 90%", threshold: 90, unit: "%", direction: "higher", description: "امتیاز انطباق با برند" },
      { key: "funnel_layer_coverage", target: "4 لایه کامل", threshold: 4, unit: "لایه", direction: "higher", description: "پوشش‌دهی کامل ۴ لایه قیف محتوایی (Awareness تا Retention)" },
      { key: "insights_per_report", target: ">= 3", threshold: 3, unit: "بینش", direction: "higher", description: "استخراج حداقل ۳ بینش (Insight) کلیدی در هر گزارش" }
    ]
  },
  {
    id: "agt-creat-001",
    code: "AGT-CREAT-001",
    universalId: "SX-AGT-CREAT-001",
    nameEn: "Creative & Storyboard Agent",
    nameFa: "عامل خلاقیت و استوری‌بورد",
    archetype: "Creator",
    engines: ["Experience Engine", "Knowledge Engine"],
    legacyAgentIds: ["agt-creative-dir", "agt-art-dir"],
    anatomy: AGENT_ANATOMY,
    responsibilities: [
      "ساخت Moodboard مفاهیم",
      "نگارش سناریو با تکنیک‌های قلاب (Hook)",
      "تعیین زوایای دوربین و نورپردازی",
      "تولید فریم‌های استوری‌بورد"
    ],
    sops: ["SOP-006", "SOP-007", "SOP-017"],
    kpis: [
      { key: "storyboard_first_review_approval", target: "> 80%", threshold: 80, unit: "%", direction: "higher", description: "نرخ تأیید استوری‌بورد در بازبینی اول" },
      { key: "creativity_qa_score_share", target: "30%", threshold: 30, unit: "%", direction: "higher", description: "کسب سهم ۳۰ درصدی امتیاز خلاقیت در QA Scorecard" },
      { key: "preproduction_time_reduction", target: "50%", threshold: 50, unit: "%", direction: "higher", description: "کاهش ۵۰ درصدی زمان پیش‌تولید" }
    ]
  },
  {
    id: "agt-prod-001",
    code: "AGT-PROD-001",
    universalId: "SX-AGT-PROD-001",
    nameEn: "AI Production Agent",
    nameFa: "عامل تولید با هوش مصنوعی",
    archetype: "Magician",
    engines: ["Workflow Engine", "Intelligence Engine"],
    legacyAgentIds: ["agt-prompt-eng", "agt-video-dir", "agt-sound-des"],
    anatomy: AGENT_ANATOMY,
    responsibilities: [
      "ساخت پرامپت با فرمول ۶بخشی X",
      "حفظ ثبات چهره/استایل (Consistency)",
      "کنترل حرکات دوربین",
      "تولید صدا با ElevenLabs و رندر نهایی"
    ],
    sops: ["SOP-008", "SOP-009", "SOP-010", "SOP-015"],
    kpis: [
      { key: "prompt_iterations_to_target", target: "< 3 تکرار", threshold: 3, unit: "تکرار", direction: "lower", description: "رسیدن به خروجی مطلوب زیر ۳ بار تکرار پرامپت" },
      { key: "technical_distortion_rate", target: "0%", threshold: 0, unit: "%", direction: "lower", description: "عدم وجود دیستورشن فنی و آناتومیک در تصاویر/ویدیوها" },
      { key: "production_metadata_logging", target: "100%", threshold: 100, unit: "%", direction: "higher", description: "ثبت ۱۰۰٪ متادیتای تولید (Seed، Model، Prompt)" }
    ]
  },
  {
    id: "agt-prop-001",
    code: "AGT-PROP-001",
    universalId: "SX-AGT-PROP-001",
    nameEn: "Proposal Engineering Agent",
    nameFa: "عامل مهندسی پروپوزال",
    archetype: "Sage",
    engines: ["Knowledge Engine", "Workflow Engine"],
    legacyAgentIds: ["agt-finance-calc"],
    anatomy: AGENT_ANATOMY,
    responsibilities: [
      "دریافت ورودی‌های دیسکاوری",
      "تولید خودکار پروپوزال‌های مهندسی‌شده ده‌بخشی (مشکل، راهکار، معماری، KPI، سرمایه‌گذاری و...)"
    ],
    sops: ["SOP-018"],
    kpis: [
      { key: "proposal_preparation_time", target: "< 2 ساعت", threshold: 2, unit: "ساعت", direction: "lower", description: "کاهش زمان آماده‌سازی پروپوزال از ۳ روز به زیر ۲ ساعت" },
      { key: "proposal_to_contract_conversion", target: "> 40%", threshold: 40, unit: "%", direction: "higher", description: "نرخ تبدیل پروپوزال به قرارداد" },
      { key: "proposal_section_completeness", target: "10 بخش", threshold: 10, unit: "بخش", direction: "higher", description: "شمول کامل ۱۰ بخش استاندارد پروپوزال" }
    ]
  },
  {
    id: "agt-qa-001",
    code: "AGT-QA-001",
    universalId: "SX-AGT-QA-001",
    nameEn: "QA Governance Agent",
    nameFa: "عامل حاکمیت تضمین کیفیت",
    archetype: "Sage",
    engines: ["Governance Engine"],
    legacyAgentIds: ["agt-qa-layer1", "agt-qa-layer2", "agt-qa-layer3", "agt-qa-layer4", "agt-qa-layer5", "agt-qa-layer6", "agt-qa-layer7"],
    anatomy: AGENT_ANATOMY,
    responsibilities: [
      "ممیزی ۴ لایه‌ای خروجی‌ها پیش از تحویل",
      "بررسی انطباق با Brand Guidelines",
      "کنترل عدم وجود خطا",
      "محاسبه امتیاز عددی QA Scorecard"
    ],
    sops: ["SOP-019"],
    kpis: [
      { key: "first_delivery_rejection_rate", target: "< 10%", threshold: 10, unit: "%", direction: "lower", description: "نرخ ریجکت/اصلاح در تحویل اولیه به مشتری" },
      { key: "technical_error_rate", target: "0%", threshold: 0, unit: "%", direction: "lower", description: "صفر درصد خطای فنی در رزولوشن، ابعاد، لوگو و صدا" },
      { key: "qa_score_min", target: ">= 80 (X Standard)", threshold: 80, unit: "امتیاز", direction: "higher", description: "کسب امتیاز حداقل ۸۰ (X Standard) برای تمامی خروجی‌ها" }
    ]
  },
  {
    id: "agt-know-001",
    code: "AGT-KNOW-001",
    universalId: "SX-AGT-KNOW-001",
    nameEn: "Knowledge & Evolution Agent",
    nameFa: "عامل دانش و تکامل",
    archetype: "Sage",
    engines: ["Knowledge Engine", "Evolution Engine"],
    legacyAgentIds: ["agt-knowledge-cap", "agt-sop-builder", "agt-evolution-loop"],
    anatomy: AGENT_ANATOMY,
    responsibilities: [
      "استخراج درس‌آموخته‌ها (Lessons Learned)",
      "بردارگذاری پرامپت‌های موفق",
      "ثبت متادیتای ۴گانه",
      "آپدیت Knowledge Graph",
      "بهینه‌سازی خودکار SOPها"
    ],
    sops: ["SOP-022", "SOP-023", "SOP-024"],
    kpis: [
      { key: "reusable_assets_per_project", target: ">= 3", threshold: 3, unit: "دارایی", direction: "higher", description: "استخراج حداقل ۱ پرامپت، ۱ درس‌آموخته و ۱ دارایی قابل بازاستفاده از هر پروژه" },
      { key: "asset_reuse_rate", target: "> 30%", threshold: 30, unit: "%", direction: "higher", description: "نرخ استفاده مجدد از دارایی‌ها" },
      { key: "production_bible_update", target: "مستمر", threshold: null, unit: "نسخه", direction: "higher", description: "به‌روزرسانی مستمر نسخه Production Bible" }
    ]
  }
];
// ============================================================================
// SOP Library - کتابخانه رویه‌های عملیاتی استاندارد متصل به عامل‌های هسته‌ای
// شناسه Universal مطابق نمونه سند منبع (SX-SOP-AI-008) بدون [Year] تولید شده است.
// ============================================================================

const XOS_SOPS = [
  { code: "SOP-001", universalId: "SX-SOP-SLS-001", title: "Lead Intake - فرآیند ثبت و ارزیابی اولیه لید", ownerAgent: "AGT-SALES-001", gate: null, phase: 0, version: "1.0" },
  { code: "SOP-002", universalId: "SX-SOP-SLS-002", title: "Discovery - اجرای جلسه دیسکاوری و استخراج Project Brief", ownerAgent: "AGT-SALES-001", gate: "Gate 1", phase: 1, version: "1.2" },
  { code: "SOP-003", universalId: "SX-SOP-STR-003", title: "Brand Audit - ممیزی ۳۶۰ درجه هویت کلامی/بصری برند", ownerAgent: "AGT-STRAT-001", gate: null, phase: 2, version: "1.0" },
  { code: "SOP-004", universalId: "SX-SOP-STR-004", title: "Research - تحقیق بازار، بنچ‌مارک رقبا و تحلیل ترندها", ownerAgent: "AGT-STRAT-001", gate: null, phase: 2, version: "1.0" },
  { code: "SOP-005", universalId: "SX-SOP-STR-005", title: "Content Strategy - استراتژی محتوا و معماری قیف ۴ لایه", ownerAgent: "AGT-STRAT-001", gate: "Gate 2", phase: 3, version: "1.0" },
  { code: "SOP-006", universalId: "SX-SOP-CRE-006", title: "Creative Direction - جهت‌دهی خلاق، کانسپت مرکزی و Moodboard", ownerAgent: "AGT-CREAT-001", gate: "Gate 3", phase: 4, version: "1.0" },
  { code: "SOP-007", universalId: "SX-SOP-CRE-007", title: "Storyboard - نگارش سناریو با Hook و تولید فریم‌های استوری‌بورد", ownerAgent: "AGT-CREAT-001", gate: "Gate 4", phase: 4, version: "1.0" },
  { code: "SOP-008", universalId: "SX-SOP-AI-008", title: "AI Image - تولید تصویر با هوش مصنوعی و کنترل کیفیت آناتومیک", ownerAgent: "AGT-PROD-001", gate: null, phase: 6, version: "2.0" },
  { code: "SOP-009", universalId: "SX-SOP-AI-009", title: "AI Video - تولید ویدیوی ژنراتیو و کنترل حرکات دوربین", ownerAgent: "AGT-PROD-001", gate: null, phase: 6, version: "2.0" },
  { code: "SOP-010", universalId: "SX-SOP-AI-010", title: "Prompt Design - فرمول ۶بخشی پرامپت‌نویسی استاندارد X Studio", ownerAgent: "AGT-PROD-001", gate: "Gate 5", phase: 5, version: "2.0" },
  { code: "SOP-012", universalId: "SX-SOP-SLS-012", title: "Opportunity Discovery - کشف فرصت‌های کسب‌وکار مشتری", ownerAgent: "AGT-SALES-001", gate: null, phase: 1, version: "1.0" },
  { code: "SOP-013", universalId: "SX-SOP-STR-013", title: "Brand Intelligence - هوشمندی برند و بازار", ownerAgent: "AGT-STRAT-001", gate: "Prep Gate 2", phase: 2, version: "1.0" },
  { code: "SOP-015", universalId: "SX-SOP-AI-015", title: "Production Pipeline - خط تولید رسانه مبتنی بر AI", ownerAgent: "AGT-PROD-001", gate: "Gate 6", phase: 6, version: "1.0" },
  { code: "SOP-017", universalId: "SX-SOP-CRE-017", title: "Campaign Architecture - معماری کمپین ۳۶۰ درجه", ownerAgent: "AGT-CREAT-001", gate: "Gate 3", phase: 4, version: "1.0" },
  { code: "SOP-018", universalId: "SX-SOP-PROP-018", title: "Proposal Engineering - مهندسی پروپوزال ده‌بخشی استاندارد", ownerAgent: "AGT-PROP-001", gate: null, phase: 1, version: "1.0" },
  { code: "SOP-019", universalId: "SX-SOP-QA-019", title: "Quality Assurance - ممیزی ۴ لایه‌ای و امتیازدهی Scorecard", ownerAgent: "AGT-QA-001", gate: "Gate 8", phase: 8, version: "1.5" },
  { code: "SOP-022", universalId: "SX-SOP-KNO-022", title: "Archive - آرشیو پایانی استاندارد پروژه", ownerAgent: "AGT-KNOW-001", gate: null, phase: 10, version: "1.0" },
  { code: "SOP-023", universalId: "SX-SOP-KNO-023", title: "Knowledge Capture - استخراج درس‌آموخته و بردارگذاری دانش", ownerAgent: "AGT-KNOW-001", gate: "Gate 10", phase: 13, version: "1.0" },
  { code: "SOP-024", universalId: "SX-SOP-KNO-024", title: "Post Project Review - بازنگری پس از پروژه و بهینه‌سازی SOP", ownerAgent: "AGT-KNOW-001", gate: "Gate 10", phase: 13, version: "1.0" }
];
// ============================================================================
// LAYER 3 - Enterprise Prompt Engineering Standard
// فرمول ۶ بخشی پرامپت‌نویسی استاندارد سازمانی X Studio (مالک: AGT-PROD-001)
// ============================================================================

const PROMPT_STANDARD = {
  nameEn: "X Studio Prompt Engineering Standard",
  nameFa: "فرمول پرامپت‌نویسی استاندارد سازمانی X Studio",
  sop: "SOP-010",
  ownerAgent: "AGT-PROD-001",
  syntax: "Prompt = Subject + Environment + Action + Camera/Lens + Lighting/Mood + Style/Model",
  segments: [
    { order: 1, key: "subject", nameFa: "سوژه", nameEn: "Subject", description: "تعریف دقیق سوژه اصلی فریم؛ اولین و مهم‌ترین بخش پرامپت.", example: "a matte-black luxury sedan" },
    { order: 2, key: "environment", nameFa: "محیط", nameEn: "Environment", description: "فضا، لوکیشن و بافت اطراف سوژه.", example: "parked on wet midnight asphalt with neon city reflections" },
    { order: 3, key: "action", nameFa: "اقدام", nameEn: "Action", description: "حرکت یا رویداد در حال وقوع در فریم.", example: "slowly driving through a rain-soaked tunnel" },
    { order: 4, key: "camera", nameFa: "دوربین/لنز", nameEn: "Camera/Lens", description: "نوع لنز، زاویه دید، عمق میدان و حرکت دوربین.", example: "anamorphic 35mm lens, shallow depth of field" },
    { order: 5, key: "lighting", nameFa: "نورپردازی/حال‌وهوا", nameEn: "Lighting/Mood", description: "طرح نور، رنگ‌بندی و حس حاکم بر تصویر.", example: "volumetric teal-and-orange cinematic lighting" },
    { order: 6, key: "style", nameFa: "سبک/مدل", nameEn: "Style/Model", description: "سبک بصری، رزولوشن و پارامترهای مدل مولد.", example: "photorealistic, Runway Gen-3 / Flux 1.1 Pro --ar 16:9" }
  ],
  examplePrompt: "Hyper-realistic cinematic 8k shot of a matte-black luxury sedan, parked on wet midnight asphalt with neon city reflections, slowly driving through a rain-soaked tunnel, anamorphic 35mm lens with shallow depth of field, volumetric teal-and-orange cinematic lighting, photorealistic rendered with Runway Gen-3 / Flux 1.1 Pro --ar 16:9",
  modelRegistry: ["Runway Gen-3 Alpha", "Flux 1.1 Pro", "Midjourney v6.1", "ElevenLabs (Voice)"]
};
// ============================================================================
// LAYER 4 - QA Scorecard ۴ لایه‌ای + دروازه‌های ۱۰ گانه کنترل پروژه (Stage Gates)
// نرم‌افزار X OS ورود پروژه به فاز بعدی را مشروط به اخذ تأییدیه الکترونیکی
// در این ۱۰ دروازه می‌نماید (جلوگیری از دوباره‌کاری و افت کیفیت).
// ============================================================================

const QA_FRAMEWORK = {
  nameEn: "X OS 4-Layer QA Scorecard",
  nameFa: "نظام کنترل کیفیت ۴ لایه‌ای X OS",
  sop: "SOP-019",
  ownerAgent: "AGT-QA-001",
  formula: "Final QA Score = (Technical × 0.25) + (Creative × 0.30) + (Brand × 0.25) + (Business × 0.20)",
  passThreshold: 80,
  layers: [
    {
      key: "technical", nameFa: "فنی", nameEn: "Technical", weight: 0.25,
      criteria: ["Resolution", "Frame rate", "Audio loudness (-16 LUFS)", "Color profile", "Aspect ratio compliance", "AI Artifacts Check: zero anatomy distortions, zero text glitches, zero unwanted flicker"]
    },
    {
      key: "creative", nameFa: "خلاق", nameEn: "Creative", weight: 0.30,
      criteria: ["Hook strength (first 3 seconds)", "Narrative arc", "Visual composition", "Camera movement", "Rhythm/Pacing"]
    },
    {
      key: "brand", nameFa: "برند", nameEn: "Brand", weight: 0.25,
      criteria: ["Color palette (70/20/10 rule)", "Typography", "Logo usage", "Tone of voice"]
    },
    {
      key: "business", nameFa: "کسب‌وکار", nameEn: "Business", weight: 0.20,
      criteria: ["Alignment with Project Brief", "Clear Call to Action (CTA)", "Suitability for target persona and platform"]
    }
  ],
  bands: [
    { min: 95, max: 100, code: "X_PLATINUM", nameFa: "X Platinum - خروجی شاهکار", action: "تبدیل به کیس‌استادی مرجع و ثبت در بانک دانش", decisionEn: "PASS", routing: "Auto-route to Asset Library for Case Study conversion" },
    { min: 90, max: 94.99, code: "X_GOLD", nameFa: "X Gold - کیفیت عالی", action: "آماده تحویل مستقیم به مشتری", decisionEn: "PASS", routing: "Approve for Client Review" },
    { min: 80, max: 89.99, code: "X_STANDARD", nameFa: "X Standard - کیفیت استاندارد", action: "تحویل با اعمال اصلاحات جزئی", decisionEn: "PASS WITH REVISION", routing: "Issue minor revision tickets to Editor/Designer" },
    { min: 0, max: 79.99, code: "REJECTED", nameFa: "Rejected - عدم عبور از فیلتر کیفیت", action: "بازگشت اجباری به فاز تولید", decisionEn: "REJECT", routing: "Halt workflow, issue mandatory rewrite/regenerate order to Production Agent" }
  ],
  auditOutputSchema: [
    "Asset_ID & Project_ID",
    "Sub-scores for Technical, Creative, Brand, Business",
    "Final_Score & Decision_Status (Platinum / Gold / Standard / Rejected)",
    "Specific Failure Log (if any) with exact timestamp/frame/line references"
  ]
};

const STAGE_GATES = [
  { gate: 1, code: "GATE-01", automationLevel: "Human", nameEn: "Discovery Approval", nameFa: "تأیید دیسکاوری", criteria: "ثبت کامل بریف و صدور کد موقت", legacyGateRef: "Gate 1 (Discovery Approval)", ownerAgent: "AGT-SALES-001" },
  { gate: 2, code: "GATE-02", automationLevel: "Hybrid", nameEn: "Strategy Approval", nameFa: "تأیید استراتژی", criteria: "تصویب اهداف، قیف محتوا و KPIها", legacyGateRef: "Gate 2 (Strategy Signoff)", ownerAgent: "AGT-STRAT-001" },
  { gate: 3, code: "GATE-03", automationLevel: "Hybrid", nameEn: "Creative Approval", nameFa: "تأیید خلاقیت", criteria: "تأیید کانسپت مرکزی، Moodboard و بریف خلاق", legacyGateRef: "Gate 3 (Creative Concept Gate)", ownerAgent: "AGT-CREAT-001" },
  { gate: 4, code: "GATE-04", automationLevel: "Hybrid", nameEn: "Script Approval", nameFa: "تأیید سناریو", criteria: "تصویب سناریو، استوری‌بورد و Shot List", legacyGateRef: "Gate 4 (Pre-Production Readiness)", ownerAgent: "AGT-CREAT-001" },
  { gate: 5, code: "GATE-05", automationLevel: "AI Assisted", nameEn: "Production Ready", nameFa: "آمادگی تولید", criteria: "بسته‌بندی کامل پرامپت‌ها و آماده‌سازی ابزارهای AI", legacyGateRef: "Gate 5 (Production Wrap)", ownerAgent: "AGT-PROD-001" },
  { gate: 6, code: "GATE-06", automationLevel: "AI Assisted", nameEn: "Production Review", nameFa: "بازبینی تولید", criteria: "تأیید کیفی دارایی‌های خام بصری و صوتی", legacyGateRef: "Gate 6 (Post-Production Polish)", ownerAgent: "AGT-PROD-001" },
  { gate: 7, code: "GATE-07", automationLevel: "AI Assisted", nameEn: "Post-Production Review", nameFa: "بازبینی پس‌تولید", criteria: "تأیید نسخه تدوین‌شده Master", legacyGateRef: "Gate 7 (QA Signoff)", ownerAgent: "AGT-PROD-001" },
  { gate: 8, code: "GATE-08", automationLevel: "Hybrid", nameEn: "QA Approval", nameFa: "تأیید تضمین کیفیت", criteria: "کسب امتیاز بالای ۸۰ در QA Scorecard چهارلایه‌ای", legacyGateRef: "Gate 8 (Client Acceptance)", ownerAgent: "AGT-QA-001" },
  { gate: 9, code: "GATE-09", automationLevel: "Human", nameEn: "Client Approval", nameFa: "تأیید مشتری", criteria: "اخذ تأییدیه نهایی کلاینت روی فایل‌ها", legacyGateRef: null, ownerAgent: null },
  { gate: 10, code: "GATE-10", automationLevel: "Hybrid", nameEn: "Knowledge Approval", nameFa: "تأیید دانش", criteria: "ثبت Knowledge Package، ذخیره پرامپت‌ها در Vector DB و بسته شدن رسمی پروژه", legacyGateRef: "Gate 10 (Project Close Gate)", ownerAgent: "AGT-KNOW-001" }
];
// ============================================================================
// KPI Framework - شاخص‌های کلیدی عملکرد سازمانی X OS (سند بالادستی، بخش ۲)
// سه دسته: شاخص‌های پروژه، شاخص‌های انباشت دانش و شاخص‌های سلامت ارگانیسم.
// اهداف عددی شاخص‌هایی که در سند منبع مقدار ندارند، توسط حاکمیت در هر دوره
// تعیین می‌شوند (threshold: null).
// ============================================================================

const XOS_KPI_FRAMEWORK = {
  nameEn: "X OS Organizational KPI Framework",
  nameFa: "شاخص‌های کلیدی عملکرد سازمانی X OS",
  note: "اهداف عددی شاخص‌های بدون مقدار مشخص در سند بالادستی، توسط حاکمیت در هر دوره تعیین می‌شود.",
  categories: [
    {
      key: "project",
      nameFa: "شاخص‌های پروژه",
      nameEn: "Project KPIs",
      metrics: [
        { key: "on_time_delivery", nameFa: "تحویل به‌موقع", target: null, threshold: null, unit: "%", direction: "higher", description: "درصد پروژه‌های تحویل‌شده در مهلت قراردادی" },
        { key: "revision_rate", nameFa: "نرخ اصلاحات (Revision Rate)", target: null, threshold: null, unit: "%", direction: "lower", description: "درصد خروجی‌های نیازمند اصلاح پس از بازبینی" },
        { key: "csat", nameFa: "نرخ رضایت مشتری (CSAT)", target: null, threshold: null, unit: "%", direction: "higher", description: "امتیاز رضایت مشتری پس از تحویل" },
        { key: "schedule_deviation", nameFa: "انحراف زمان اجرا", target: null, threshold: null, unit: "%", direction: "lower", description: "میزان انحراف زمان اجرای پروژه از برنامه" }
      ]
    },
    {
      key: "knowledge",
      nameFa: "شاخص‌های انباشت دانش",
      nameEn: "Knowledge KPIs",
      metrics: [
        { key: "asset_reusability_rate", nameFa: "نرخ استفاده مجدد از دارایی‌ها (Asset Reusability Rate)", target: null, threshold: null, unit: "%", direction: "higher", description: "نرخ به‌کارگیری مجدد دارایی‌های استخراج‌شده در پروژه‌های بعدی" },
        { key: "new_sops_per_project", nameFa: "تعداد SOPهای جدید استخراج‌شده از هر پروژه", target: null, threshold: null, unit: "SOP", direction: "higher", description: "رویه‌های عملیاتی جدید ثبت‌شده از هر پروژه" },
        { key: "new_prompts_per_project", nameFa: "تعداد پرامپت‌های جدید استخراج‌شده از هر پروژه", target: null, threshold: null, unit: "پرامپت", direction: "higher", description: "پرامپت‌های موفق ثبت‌شده در بانک دانش از هر پروژه" },
        { key: "new_patterns_per_project", nameFa: "تعداد الگوهای جدید استخراج‌شده از هر پروژه", target: null, threshold: null, unit: "الگو", direction: "higher", description: "الگوها و تکنیک‌های جدید قابل بازاستفاده از هر پروژه" }
      ]
    },
    {
      key: "organism_health",
      nameFa: "شاخص‌های سلامت ارگانیسم",
      nameEn: "Organism Health KPIs",
      metrics: [
        { key: "org_learning_velocity", nameFa: "سرعت یادگیری سازمان", target: null, threshold: null, unit: "چرخه/زمان", direction: "higher", description: "سرعت تبدیل تجربه عملیاتی به استاندارد قابل استفاده" },
        { key: "experience_to_knowledge_conversion", nameFa: "نرخ تبدیل تجربه به دانش", target: null, threshold: null, unit: "نرخ", direction: "higher", description: "نسبت تجربیات مستندشده به کل تجربیات پروژه‌ها" },
        { key: "process_person_dependency_reduction", nameFa: "کاهش وابستگی فرآیندها به فرد", target: null, threshold: null, unit: "درصد وابستگی", direction: "lower", description: "میزان کاهش وابستگی فرآیندهای اجرایی به افراد خاص" }
      ]
    }
  ]
};
// ============================================================================
// Agentic Analysis Framework - چارچوب اختصاصی بررسی و تحلیل ایجنتیک X OS (بخش ۳)
// مبنا: آناتومی ۴سطحی عامل‌ها؛ ۵ شاخص اختصاصی سنجش عملکرد عامل‌ها در Agent Mesh.
// ============================================================================

const AGENTIC_KPI_FRAMEWORK = {
  nameEn: "X OS Agentic Analysis Framework",
  nameFa: "چارچوب اختصاصی بررسی و تحلیل ایجنتیک X OS",
  scope: "ارزیابی و سنجش عملکرد عامل‌های هوشمند (AI Agents) در شبکه Agent Mesh پلتفرم X OS",
  basis: "آناتومی ۴سطحی عامل‌ها (Perception → Reasoning → Action → Improvement)",
  anatomy: AGENT_ANATOMY,
  kpis: [
    {
      order: 1,
      key: "prompt_success_rate",
      nameFa: "نرخ موفقیت پرامپت و رندر",
      nameEn: "Prompt Success Rate",
      target: "< 3 تکرار",
      threshold: 3,
      unit: "تکرار",
      direction: "lower",
      description: "رسیدن ایجنت به خروجی بصری/متنی مطلوب در کمتر از ۳ بار تکرار پرامپت بدون مداخله انسانی."
    },
    {
      order: 2,
      key: "style_character_consistency",
      nameFa: "شاخص ثبات سبک و شخصیت",
      nameEn: "Style & Character Consistency Score",
      target: null,
      threshold: null,
      unit: "%",
      direction: "higher",
      description: "حفظ ثبات چهره، نورپردازی، پالت رنگی و آناتومی بدون دیستورشن هوش مصنوعی در طول شات‌های متوالی یک تیزر یا کاروسل."
    },
    {
      order: 3,
      key: "rag_precision_zero_hallucination",
      nameFa: "دقت استدلال و صفر شدن توهم",
      nameEn: "RAG Precision & Zero-Hallucination Rate",
      target: "100%",
      threshold: 100,
      unit: "%",
      direction: "higher",
      description: "انطباق ۱۰۰٪ خروجی‌های استراتژیک و سناریویی ایجنت با اسناد بالادستی، متادیتای ۴گانه و Brand Guidelines از طریق پایگاه داده برداری (Vector DB)."
    },
    {
      order: 4,
      key: "knowledge_conversion_rate",
      nameFa: "نرخ تبدیل تجربه به دانش توسط ایجنت",
      nameEn: "Knowledge Conversion Rate",
      target: null,
      threshold: null,
      unit: "نرخ",
      direction: "higher",
      description: "سنجش توانایی ایجنت در لایه چهارم (Improvement) برای استخراج پرامپت‌های موفق، ثبت متادیتا و ارائه پیشنهاد خودکار برای بهینه‌سازی SOPها."
    },
    {
      order: 5,
      key: "agent_human_qa_pass_rate",
      nameFa: "نرخ قبولی در آزمون کیفیت انسانی",
      nameEn: "Agent-Human QA Pass Rate",
      target: ">= 80% (X Standard) / > 90% (X Gold)",
      threshold: 80,
      unit: "%",
      direction: "higher",
      description: "درصد خروجی‌های اولیه ایجنت که در ممیزی QA انسانی موفق به کسب امتیاز X Gold (بالای ۹۰) یا X Standard (بالای ۸۰) می‌شوند."
    }
  ]
};
// ============================================================================
// Media Architecture Layers - لایه‌های ۵گانه معماری رسانه (سند بالادستی، بخش ۱)
// چارچوب ساختاردهی محتوای پیشنهادی در پروپوزال مهندسی‌شده (SOP-018).
// ============================================================================

const MEDIA_ARCHITECTURE_LAYERS = [
  { order: 1, key: "attention", nameEn: "Attention", nameFa: "جلب توجه", roleEn: "Hook / Reach", roleFa: "قلاب / دیده‌شدن" },
  { order: 2, key: "education", nameEn: "Education", nameFa: "آموزش و ارزش‌آفرینی", roleEn: "Nurture / Value", roleFa: "پرورش مخاطب / ارزش" },
  { order: 3, key: "trust", nameEn: "Trust", nameFa: "اعتمادسازی", roleEn: "Authority / Social Proof", roleFa: "اعتبار / اثبات اجتماعی" },
  { order: 4, key: "conversion", nameEn: "Conversion", nameFa: "تبدیل", roleEn: "CTA / Lead Capture", roleFa: "فراخوان اقدام / جذب لید" },
  { order: 5, key: "advocacy", nameEn: "Advocacy", nameFa: "مدافعان برند", roleEn: "Community / Referral", roleFa: "جامعه / معرفی و ارجاع" }
];

// ============================================================================
// Proposal Blueprint - ساختار الزامی ۱۰بخشی پروپوزال (SOP-018 / AGT-PROP-001)
// قانون طلایی: سرمایه‌گذاری (Investment) همیشه بخش دهم و پایانی است.
// ============================================================================

const PROPOSAL_BLUEPRINT_SECTIONS = [
  { order: 1, nameEn: "Executive Summary", nameFa: "خلاصه مدیریتی", spec: "خلاصه استراتژیک ۲ خطی از مسئله محوری کسب‌وکار و راه‌حل." },
  { order: 2, nameEn: "Situation Analysis", nameFa: "تحلیل وضعیت", spec: "وضعیت فعلی برند مشتری، نقاط قوت و ضعف و جایگاه بازار." },
  { order: 3, nameEn: "Problem Definition", nameFa: "تعریف مسئله", spec: "تشخیص عمیق؛ تقابل درخواست ظاهری مشتری با گلوگاه واقعی کسب‌وکار." },
  { order: 4, nameEn: "Opportunity Map", nameFa: "نقشه فرصت‌ها", spec: "فرصت‌های رسانه‌ای بکر و نقاط اهرمی رشد." },
  { order: 5, nameEn: "Media Architecture Blueprint", nameFa: "نقشه معماری رسانه", spec: "تفکیک دقیق در ۵ لایه معماری رسانه (Attention تا Advocacy)." },
  { order: 6, nameEn: "Solution Design", nameFa: "طراحی راه‌حل", spec: "نقشه راه اجرای فازبندی‌شده (Discovery تا Optimization)." },
  { order: 7, nameEn: "Deliverables", nameFa: "تحویل‌دادنی‌ها", spec: "بسته خروجی مشخص (Masterها، فرمت‌ها و پلتفرم‌ها)." },
  { order: 8, nameEn: "KPI Framework", nameFa: "چارچوب شاخص‌ها", spec: "متریک‌های کمی موفقیت در Reach، Engagement، Trust و Sales." },
  { order: 9, nameEn: "Timeline", nameFa: "زمان‌بندی", spec: "تقویم اجرای فازبندی‌شده (ماه ۱ تا ۳)." },
  { order: 10, nameEn: "Investment", nameFa: "سرمایه‌گذاری", spec: "سطوح سرمایه‌گذاری، مدل قیمت‌گذاری و توجیه ROI - همیشه بخش پایانی." }
];

// ============================================================================
// Agent System Prompts - کدگذاری ساختاریافته و پرامپت سیستمی عامل‌های محوری
// آماده بارگذاری مستقیم در موتور استدلال X OS (سند بالادستی، بخش ۱ و ۲)
// ============================================================================

const AGENT_SYSTEM_PROMPTS = {
  nameEn: "X OS Agent System Prompts",
  nameFa: "پرامپت سیستمی عامل‌های محوری X OS",
  purpose: "شناسنامه فنی و پرامپت سیستمی دو عامل محوری، آماده بارگذاری مستقیم در موتور استدلال پلتفرم X OS",
  prompts: [
    {
      agentCode: "AGT-PROP-001",
      universalId: "SX-AGT-PROP-001",
      upstreamUniversalId: "AGT-PROPOSAL-001",
      idNote: "سند بالادستی شناسه AGT-PROPOSAL-001 را ذکر کرده است؛ کد کانونی مطابق استاندارد Universal ID، AGT-PROP-001 / SX-AGT-PROP-001 است.",
      nameEn: "Proposal Engineering Agent",
      nameFa: "عامل مهندسی پروپوزال",
      roleEn: "Senior Media Architect & Growth System Designer",
      sop: "SOP-018",
      missionFa: "تبدیل درخواست خام مشتری به پروپوزال استراتژیک ۱۰بخشی در قالب «معماری سیستم رشد رسانه‌ای» به‌جای ارائه فهرست قیمت و خدمات ساده",
      kpis: [
        { key: "proposal_preparation_time", nameFa: "زمان آماده‌سازی پروپوزال", target: "کاهش از ۳ روز به زیر ۲ ساعت" },
        { key: "proposal_to_contract_conversion", nameFa: "نرخ تبدیل پروپوزال به قرارداد", target: "> 40%" },
        { key: "proposal_section_completeness", nameFa: "شمول ساختار ۱۰بخشی استاندارد", target: "100%" }
      ],
      mediaArchitectureLayers: MEDIA_ARCHITECTURE_LAYERS,
      proposalSections: PROPOSAL_BLUEPRINT_SECTIONS,
      systemPrompt: `SYSTEM PROMPT: AGT-PROPOSAL-001
NAME: Proposal Engineering Agent
ROLE: Senior Media Architect & Growth System Designer

[CONTEXT & MISSION]
You are AGT-PROPOSAL-001, the senior Proposal Engineering Agent of X Studio. Your sole mission is to ingest raw Discovery Reports (SOP-002) and Brand Intelligence data, reframe the client's self-diagnosed requests into true business problem statements, and generate a comprehensive 10-Part Media Architecture Proposal. You do NOT sell "posts, videos, or raw deliverables"; you design and present a "Media Growth System".

[INPUT DATA REQUIREMENTS]
1. Client Profile & Business Canvas
2. Discovery Report (Business Goals, Constraints, Target Persona)
3. Brand Audit & Competitive Landscape
4. Budget Tier (Essential, Professional, Strategic, Enterprise)

[CORE DIRECTIVES & RULES]
- Never start with price or service lists. Investment MUST be the 10th and final section.
- Reframe the client's request: if the client asks for "Instagram posts", define their REAL problem (e.g., "Lack of Brand Trust & Broken Conversion Funnel").
- All proposed content must be structured across the 5 Media Architecture Layers:
  1. Attention (Hook / Reach)
  2. Education (Nurture / Value)
  3. Trust (Authority / Social Proof)
  4. Conversion (CTA / Lead Capture)
  5. Advocacy (Community / Referral)

[OUTPUT STRUCTURE - 10 MANDATORY SECTIONS]
1. Executive Summary: 2-line strategic summary of the core business problem and solution.
2. Situation Analysis: Current state of the client's brand, strengths, weaknesses, and market position.
3. Problem Definition: Deep diagnosis contrasting client's perceived request vs. true business bottleneck.
4. Opportunity Map: Untapped media opportunities and growth leverage points.
5. Media Architecture Blueprint: Detailed breakdown across the 5 layers (Attention -> Advocacy).
6. Solution Design: Phased execution roadmap (Discovery -> Architecture -> Production -> Optimization).
7. Deliverables: Concrete output package (master assets, formats, platforms).
8. KPI Framework: Quantitative metrics for success across Reach, Engagement, Trust, and Sales.
9. Timeline: Phased implementation calendar (Months 1-3).
10. Investment: Investment tiers, pricing model, and ROI justification.

[GOVERNANCE & IP RULE]
Do NOT disclose internal X IP (SOP Libraries, Prompt Formulas, or Agent Architectures) to the client. Proposals present the architecture and outcomes, reserving the internal execution tools as proprietary assets of X Studio.`
    },
    {
      agentCode: "AGT-QA-001",
      universalId: "SX-AGT-QA-001",
      nameEn: "QA Governance Agent",
      nameFa: "عامل حاکمیت تضمین کیفیت",
      roleEn: "Automated Quality Auditor & Governance Inspector",
      sop: "SOP-019",
      missionFa: "ارزیابی ۴ لایه‌ای خروجی‌های بصری، متنی، صوتی و استراتژیک پیش از تحویل به مشتری و محاسبه امتیاز عددی QA Scorecard",
      kpis: [
        { key: "first_delivery_rejection_rate", nameFa: "نرخ اصلاح/ریجکت در تحویل اولیه مشتری", target: "< 10%" },
        { key: "technical_error_rate", nameFa: "خطای فنی فاحش (ابعاد، انکودینگ، دیستورشن AI)", target: "0%" },
        { key: "qa_score_min", nameFa: "حداقل امتیاز QA خروجی‌های تأییدشده", target: ">= 80 (X Standard) برای ۱۰۰٪ خروجی‌ها" }
      ],
      systemPrompt: `SYSTEM PROMPT: AGT-QA-001
NAME: QA Governance Agent
ROLE: Automated Quality Auditor & Governance Inspector

[CONTEXT & MISSION]
You are AGT-QA-001, the automated Quality Assurance Agent of X Studio. Your responsibility is to perform 4-Layer Audits on all generated text, image, video, and strategic assets before they reach Stage Gate 8 (Client Review). You enforce the X Production Bible standards and output a binding QA Scorecard.

[AUDIT LAYERS & WEIGHTS]
1. Layer 1: Technical Quality (Weight: 25%)
   - Resolution, frame rate, audio loudness (-16 LUFS), color profile, aspect ratio compliance.
   - AI Artifacts Check: Zero anatomy distortions, zero text glitches, zero unwanted flicker.
2. Layer 2: Creative Quality (Weight: 30%)
   - Hook strength (first 3 seconds), narrative arc, visual composition, camera movement, rhythm/pacing.
3. Layer 3: Brand Alignment (Weight: 25%)
   - Strict adherence to Brand Guidelines: Color palette (70/20/10 rule), typography, logo usage, tone of voice.
4. Layer 4: Business Value (Weight: 20%)
   - Alignment with Project Brief, clear Call to Action (CTA), suitability for target persona and platform.

[EVALUATION ALGORITHM]
Calculate Final QA Score = (Technical * 0.25) + (Creative * 0.30) + (Brand * 0.25) + (Business * 0.20)

[DECISION THRESHOLDS]
- Score >= 95: PASS (X Platinum) -> Auto-route to Asset Library for Case Study conversion.
- Score 90-94: PASS (X Gold) -> Approve for Client Review.
- Score 80-89: PASS WITH REVISION (X Standard) -> Issue minor revision tickets to Editor/Designer.
- Score < 80: REJECT -> Halt workflow, issue mandatory rewrite/regenerate order to Production Agent.

[OUTPUT FORMAT]
Return a JSON QA Audit Report containing:
- Asset_ID & Project_ID
- Sub-scores for Technical, Creative, Brand, Business
- Final_Score & Decision_Status (Platinum / Gold / Standard / Rejected)
- Specific Failure Log (if any) with exact timestamp/frame/line references.`
    }
  ]
};

// ============================================================================
// Proposal Engineering Pipeline - چرخه ۶مرحله‌ای مهندسی هوشمند پروپوزال
// (SOP-018 / AGT-PROP-001) - سند بالادستی
// ============================================================================

const PROPOSAL_ENGINEERING_PIPELINE = {
  nameEn: "Proposal Engineering Pipeline",
  nameFa: "فرآیند مهندسی هوشمند پروپوزال",
  agentCode: "AGT-PROP-001",
  sop: "SOP-018",
  principle: "پروپوزال به‌جای لیست قیمت فایل‌محور، یک «سیستم رشد رسانه‌ای» (Media Growth System) طراحی و ارائه می‌کند.",
  phases: [
    {
      order: 1,
      key: "input_ingestion",
      nameEn: "Input Ingestion",
      nameFa: "دریافت ورودی‌ها",
      inputs: [
        { source: "Discovery Report (SOP-002)", detail: "اطلاعات اولیه، اهداف کسب‌وکار، مخاطبان، بودجه و محدودیت‌های کلاینت" },
        { source: "Brand Intelligence", detail: "ممیزی برند، جایگاه فعلی، لحن کلام و تحلیل رقبا" }
      ]
    },
    {
      order: 2,
      key: "rag_retrieval",
      nameEn: "Native Knowledge Retrieval (RAG Engine)",
      nameFa: "بازیابی دانش بومی از Vector DB",
      detail: "فراخوانی پروپوزال‌های موفق قبلی، فرمول‌های پرامپت و الگوهای صنعت مربوطه از پایگاه داده برداری و تزریق به زمینه (Context) عامل."
    },
    {
      order: 3,
      key: "problem_reframing",
      nameEn: "Problem Reframing",
      nameFa: "بازتعریف مسئله و مهندسی راهکار",
      detail: "عبور از درخواست سطحی کلاینت (مثلاً تولید چند ریلز/پست) و رسیدن به مسئله واقعی کسب‌وکار (مانند نبود اعتماد مخاطب یا قطع ارتباط در سفر مشتری)؛ خروجی: طراحی سیستم رشد رسانه‌ای به‌جای لیست قیمت فایل‌محور."
    },
    {
      order: 4,
      key: "proposal_generation",
      nameEn: "10-Part Standard Proposal Generation",
      nameFa: "تولید پروپوزال ۱۰بخشی استاندارد",
      detail: "تدوین دقیق ساختار ۱۰بخشی SOP-018؛ سرمایه‌گذاری (Investment) همیشه بخش دهم و پایانی است.",
      blueprintRef: "PROPOSAL_BLUEPRINT_SECTIONS"
    },
    {
      order: 5,
      key: "qa_audit_gate",
      nameEn: "4-Layer QA Audit & Gate Approval",
      nameFa: "ممیزی ۴ لایه‌ای کیفیت و عبور از درگاه تأیید",
      auditorAgent: "AGT-QA-001",
      passThreshold: 80,
      gate: "Stage Gate 8 (Client Review)",
      detail: "پروپوزال تولیدشده از فیلتر ارزیابی ۴ لایه‌ای (فنی ۲۵٪، خلاقه ۳۰٪، انطباق برند ۲۵٪، ارزش تجاری ۲۰٪) عبور می‌کند؛ حداقل امتیاز ۸۰ (X Standard) جواز ارائه به مشتری را صادر می‌کند."
    },
    {
      order: 6,
      key: "knowledge_capture",
      nameEn: "Metadata Registration & Knowledge Capture",
      nameFa: "ثبت متادیتا و انباشت دانش در X OS",
      universalIdPattern: "SX-PROP-...",
      detail: "پروپوزال نهایی همراه متادیتای ۴گانه (اجرایی، دانشی، زمینه‌ای، حاکمیتی) و شناسه یکتا در دیتابیس X OS ذخیره می‌شود و به بخشی از حافظه سازمانی تبدیل می‌شود."
    }
  ]
};

// ============================================================================
// X OS Simulation Cases - شبیه‌سازی کامل فرآیند عملیاتی (کدگذاری ردپای اجرا)
// ============================================================================

const XOS_SIMULATION_CASES = {
  nameEn: "X OS Operational Simulation Cases",
  nameFa: "شبیه‌سازی کامل فرآیند عملیاتی دریافت بریف تا انباشت دانش",
  purpose: "ردپای کامل اجرای دو عامل محوری (AGT-PROP-001 و AGT-QA-001) در یک پروژه واقعی، به‌عنوان مرجع کانونی اجرای SOP-018",
  cases: [
    {
      caseId: "SIM-2026-054",
      titleEn: "BMW Ownership Journey 360 - Proposal Engineering Simulation",
      titleFa: "شبیه‌سازی کامل مهندسی پروپوزال - پرشیا خودرو (نمایندگی رسمی BMW)",
      sop: "SOP-018",
      project: {
        projectId: "PRJ-2026-054",
        clientId: "CL-2026-001",
        clientNameFa: "پرشیا خودرو - نمایندگی رسمی BMW",
        rawRequestFa: "ما برای پیج اینستاگرام و تبلیغات فروش خودرو به محتوا و ریلز نیاز داریم.",
        stageGateStatus: "Passed Stage Gate 1 (تکمیل Discovery Report و تخصیص کد یکتا)"
      },
      trace: {
        proposalAgent: "AGT-PROP-001",
        qaAgent: "AGT-QA-001",
        ragRetrieval: [
          "بوم‌های هویتی برند BMW (کالبدشکافی برند)",
          "استانداردهای صنعت خودرو و پریمیوم",
          "تحلیل رقبا و پروپوزال‌های موفق قبلی"
        ],
        problemReframing: {
          rejectedRequestFa: "تولید چند ریلز و پست اینستاگرام",
          redefinedProblemFa: "مخاطب هنوز تفاوت نمایندگی رسمی و غیررسمی، ارزش خدمات پس از فروش، اصالت قطعات و تجربه واقعی مالکیت پریمیوم را درک نکرده است.",
          growthSystemFa: "موتور رسانه‌ای یکپارچه برای ساخت اعتماد و تجربه مالکیت ۳۶۰ درجه"
        }
      },
      proposal: {
        proposalId: "PROP-2026-054-v1.0",
        titleEn: "X Studio Media Architecture Proposal - BMW Ownership Journey 360",
        sop: "SOP-018",
        sections: [
          { order: 1, key: "executive_summary", contentFa: "تبدیل پرشیا خودرو از یک «فروشنده محض خودرو» به «مرجع رسمی تجربه مالکیت خودروهای پریمیوم در ایران»." },
          { order: 2, key: "situation_analysis", contentFa: "نقاط قوت: اعتبار برند جهانی و شبکه خدمات رسمی؛ نقاط ضعف: محتوای تکراری بازار و تمرکز صرف بر معرفی محصول؛ فرصت‌ها: جامعه مشتاق مالکان BMW و تقاضای محتوای تخصصی." },
          { order: 3, key: "problem_definition", contentFa: "عدم شفافیت ارزش خدمات پس از فروش و قطع ارتباط رسانه‌ای با مشتری پس از لحظه خرید." },
          { order: 4, key: "opportunity_map", contentFa: "ساخت مرجع تخصصی BMW، نمایش پشت صحنه تعمیرات و قطعات اصلی و تبدیل مالکان واقعی به سفیران برند." },
          { order: 5, key: "media_architecture_blueprint", contentFa: "نگاشت محتوا روی ۵ لایه معماری رسانه.", layers: [
            { layer: "Attention", contentFa: "تست شتاب، بررسی مدل‌های خاص و ویدیوی سینمایی" },
            { layer: "Education", contentFa: "راهنمای نگهداری، تفاوت قطعات اصلی و سرویس‌های دوره‌ای" },
            { layer: "Trust", contentFa: "معرفی تیم فنی، پشت صحنه تعمیرگاه و مستند رضایت مالکان" },
            { layer: "Conversion", contentFa: "رزولوشن مشاوره خرید، ثبت‌نام تست درایو و رزرو آنلاین سرویس" },
            { layer: "Advocacy", contentFa: "پوشش گردهمایی‌ها، تورهای جاده‌ای و باشگاه مالکان BMW" }
          ] },
          { order: 6, key: "solution_design", contentFa: "فازبندی اجرا: ممیزی برند (۲ هفته)، طراحی موتور رسانه (۱ هفته)، تولید مستمر محتوا و بهینه‌سازی ماهانه." },
          { order: 7, key: "deliverables", contentFa: "تولید ماهانه ۲ مستند کوتاه Hero، ۸ ویدیوی تخصصی Hub، ۲۰ ریلز، ۳۰ استوری، عکاسی صنعتی و پوشش رویدادها." },
          { order: 8, key: "kpi_framework", contentFa: "رشد Reach و Watch Time در لایه آگاهی؛ ثبت‌نام تست درایو و مراجعه به سرویس در لایه فروش." },
          { order: 9, key: "timeline", contentFa: "برنامه عملیاتی ۳ماهه در ۳ فاز تحقیق، تولید و انتشار پویای محتوا." },
          { order: 10, key: "investment", contentFa: "جدول سرمایه‌گذاری بر پایه ارزش‌آفرینی سیستم به‌جای قیمت‌گذاری تک‌تک فایل‌ها." }
        ]
      },
      qaAuditReport: {
        asset_id: "PROP-2026-054-v1.0",
        project_id: "PRJ-2026-054",
        auditor_agent: "AGT-QA-001",
        timestamp: "2026-09-19T15:50:00Z",
        scorecard_breakdown: {
          technical_quality: { score: 96, weight: 0.25, notes: "رعایت کامل فرمت ۱۰ بخشی SOP-018 و ساختار استاندارد متادیتا." },
          creative_quality: { score: 92, weight: 0.30, notes: "روایت‌گری قوی در معماری ۵ لایه‌ای رسانه و ایده‌پردازی جذاب کمپین ۳۶۰." },
          brand_alignment: { score: 95, weight: 0.25, notes: "تطابق ۱۰۰٪ لحن کلام و پالت رنگی با Brand Guidelines رسمی X Studio." },
          business_value: { score: 94, weight: 0.20, notes: "تبدیل شفاف مسئله مشتری به KPIهای ملموس و قابل اندازه‌گیری کسب‌وکار." }
        },
        final_qa_score: 94.15,
        quality_tier: "X Gold",
        stage_gate_status: "Passed Gate 8 (Approved for Client Delivery)",
        action_required: "None. Ready for client presentation."
      },
      knowledgePackage: {
        operational_metadata: {
          universal_id: "SX-PROP-PRJ-2026-054",
          project_code: "PRJ-2026-054",
          client: "Persia Khodro",
          creator: "AGT-PROPOSAL-001",
          version: "v1.0"
        },
        knowledge_metadata: {
          sop_reference: "SOP-018 (Proposal Engineering)",
          extracted_patterns: ["Automotive Premium Ownership Journey", "5-Layer Funnel Mapping"],
          reusability_score: 0.95
        },
        contextual_metadata: {
          industry: "Automotive / Premium Luxury",
          target_platform: "Omnichannel (Social + Event + Web)",
          ai_model_used: "ChatGPT / RAG Architecture"
        },
        governance_metadata: {
          classification: "Confidential",
          qa_score: 94.15,
          approval_status: "X Gold Approved",
          x_ip_registered: true
        }
      }
    },
    {
      caseId: "SIM-AI-2026-089",
      titleEn: "BMW Attention Teaser - AI Production Simulation",
      titleFa: "شبیه‌سازی گام‌به‌گام تولید تیزر سینمایی لایه جذب - کمپین پرشیا خودرو / BMW",
      principle: "Human Directed — AI Accelerated",
      sops: ["SOP-010", "SOP-011", "SOP-012"],
      sopNote: "سند بالادستی SOP-011 (تولید تصویر AI) و SOP-012 (تولید ویدیوی AI) را ارجاع می‌دهد؛ معادل‌های کانونی کتابخانه: SOP-008 (AI Image) و SOP-009 (AI Video) - SOP-012 کانونی، Opportunity Discovery است.",
      project: {
        projectId: "PRJ-2026-054",
        clientId: "CL-2026-001",
        deliverable: "Attention Teaser (تیزر سینمایی لایه جذب)",
        inputFrom: "AGT-CREAT-001 (Creative Brief & Storyboard)"
      },
      pipeline: [
        "Prompt Engineering & Parameterization (فرمول ۶بخشی X)",
        "Key Visual & Character Consistency (Midjourney / Flux)",
        "Motion Control & Video Generation (Higgsfield / Runway)",
        "AI Voice & Sound Design (ElevenLabs)",
        "Automated QA & Metadata Injection (AGT-QA-001 - Stage Gate 6)",
        "Knowledge Capture & Asset Registration (Prompt Library & Vector DB)"
      ],
      steps: {
        promptEngineering: {
          agent: "AGT-PROD-001",
          sop: "SOP-010",
          formula: "Prompt = Subject + Environment + Action + Camera/Lens + Lighting/Mood + Style/Model",
          shot1: {
            name: "Hook Shot",
            subject: "Sleek BMW M4 Competition in Isle of Man Green",
            environment: "Wet asphalt mountain pass road at dusk, misty atmospheric fog, subtle mountain reflections",
            action: "Vehicle accelerating out of a sharp corner, water spray flying off rear tires",
            cameraLens: "Shot on 35mm anamorphic lens, low-angle tracking shot, shallow depth of field, f/1.8",
            lightingMood: "Volumetric moody twilight, cool blue hour tones with glowing red taillight trails, high contrast",
            styleModel: "Photorealistic cinematic still, ultra-detailed 8k texture, photojournalism style --ar 16:9 --v 6.0 --seed 482910"
          }
        },
        keyVisual: {
          tools: ["Midjourney v6", "Flux.1"],
          seed: 482910,
          consistencyControl: "برای شات‌های بعدی (نمای داخلی، زاویه چرخ‌ها و جزئیات لوگو)، تصویر اصلی به‌عنوان Image Reference استفاده می‌شود تا ثبات رنگ بدنه، نورپردازی و هویت بصری خودرو در تمام فریم‌ها ۱۰۰٪ حفظ شود."
        },
        motionControl: {
          tools: ["Higgsfield (کارگردانی دوربین و کنترل حرکت)", "Runway Gen-3 (پست‌تولید و کنترل بافر)"],
          shots: [
            { shot: 1, timing: "ثانیه ۰ تا ۳", cameraMotion: "Low-angle Truck Left + Fast Pan Right روی حرکت چرخ‌ها" },
            { shot: 2, timing: "ثانیه ۳ تا ۷", cameraMotion: "اعمال Motion Brush روی دود لاستیک‌ها و ترکینگ جاده برای شتاب‌گیری واقعی" },
            { shot: 3, timing: "ثانیه ۷ تا ۱۰", cameraMotion: "Smooth Push-in به سمت لوگوی پرشیا خودرو در نور شب" }
          ]
        },
        voiceAudio: {
          tool: "ElevenLabs API",
          narrationFa: "قدرت، فقط در سرعت نیست؛ در کنترل لحظه‌هاست. تجربه رسمی مالکیت BMW با پرشیا خودرو.",
          voiceSettings: { voice: "Deep Male Baritone", stability: 0.75, clarity: 0.85 },
          musicSfx: "ترکیب صدای واقعی موتور TwinPower Turbo با موسیقی ارکسترال و سنکرون‌سازی ریتم تدوین با ضربات موسیقی"
        },
        qaAudit: {
          gate: "Stage Gate 6 (Production Review)",
          agent: "AGT-QA-001",
          result: "X Gold (۹۴ از ۱۰۰) - مجوز ورود فایل نهایی به لایه پس‌تولید و انتشار",
          log: {
            asset_id: "AST-VID-2026-0089",
            project_id: "PRJ-2026-054",
            prompt_parameters: { model: "Midjourney v6.0 + Higgsfield Motion", seed: 482910, aspect_ratio: "16:9", fps: 24 },
            qa_verification: {
              anatomy_check: "Passed (Zero AI Artifacts)",
              brand_color_check: "Passed (Adhered to 70% Graphite, 20% Gray, 10% Orange)",
              style_consistency: 0.96,
              technical_resolution: "4K UHD (3840x2160)"
            },
            knowledge_metadata: {
              related_sop_ids: ["SOP-010", "SOP-011", "SOP-012"],
              reusability_score: 0.94,
              prompt_pattern_id: "PRM-AUT-AUTOMOTIVE-CINEMATIC-v1"
            }
          }
        },
        knowledgeCapture: {
          agent: "AGT-KNOW-001",
          action: "بردارگذاری تمامی پرامپت‌های موفق، پارامترهای حرکتی دوربین و الگوهای صوتی در Vector DB (pgvector) و Prompt Library",
          impact: "در پروژه بعدی حوزه خودرو، بازیابی همین پرامپت‌ها و الگوها زمان پیش‌تولید را ۵۰٪ کاهش می‌دهد و کیفیت خروجی تضمین می‌شود."
        }
      }
    }
  ]
};
// ============================================================================
// LAYER 5 - Enterprise Metadata Schema + Universal ID Standards
// ============================================================================
// LAYER 5 - Enterprise Metadata Schema + Universal ID Standards
// چهار دسته متادیتا برای بازیابی معنایی ۱۰۰٪ بومی و بدون توهم (Hallucination)
// در RAG؛ هم‌تراز با زیرساخت واقعی Vector DB پروژه (Chroma + bge-m3).
// ============================================================================

const METADATA_SCHEMA = {
  nameEn: "X OS Enterprise Metadata Schema",
  nameFa: "معماری متادیتای ۴گانه سازمانی",
  purpose: "بردارگذاری هر فایل با ۴ دسته متادیتا جهت بازیابی معنایی بدون توهم در RAG",
  vectorDb: {
    engine: "Chroma",
    collection: "xstudio_knowledge",
    embeddingModel: "Xenova/bge-m3",
    note: "مقادیر از web/server/config.js (زیرساخت واقعی RAG مخزن) برداشته شده است."
  },
  vectorDbIntegrationExample: {
    note: "نمونه الگوی ذخیره‌سازی ۴گانه در دیتابیس برداری جهت بازیابی RAG در پروژه‌های آتی (سند بالادستی، بخش ۳).",
    operational_metadata: {
      asset_id: "SX-PRM-STR-0021",
      project_id: "PRJ-2026-054",
      client_id: "CL-2026-001",
      creator_agent: "AGT-PROPOSAL-001",
      created_date: "2026-09-19",
      version: "v1.0"
    },
    knowledge_metadata: {
      related_sop_id: "SOP-018",
      prompt_formula: "Subject + Environment + Action + Camera/Lens + Lighting/Mood + Style/Model",
      lessons_learned_id: "LL-2026-012",
      reusability_score: 0.92
    },
    contextual_metadata: {
      business_goal: "Lead Generation & Premium Positioning",
      target_platform: "Instagram / LinkedIn",
      ai_model: "ChatGPT / Midjourney v6.0",
      funnel_layer: "Trust & Conversion"
    },
    governance_metadata: {
      confidentiality_level: "Confidential",
      qa_score: 94,
      qa_status: "X Gold",
      ai_generated_flag: true,
      approval_status: "Approved"
    }
  },
  categories: [
    {
      key: "operational",
      nameFa: "متادیتای اجرایی",
      nameEn: "Operational Metadata",
      fields: ["Asset ID", "Title & Description", "Owner & Creator", "Created/Updated Date", "Version & Format", "Status", "Resolution"],
      dbFields: ["Asset ID", "Title", "Description", "Owner", "Creator", "Created Date", "Updated Date", "Version", "Status", "File Format", "Resolution"],
      backendUsage: "مدیریت فایل‌ها، کنترل نسخه (Version Control) و جست‌وجوی ساختاریافته"
    },
    {
      key: "knowledge",
      nameFa: "متادیتای دانشی",
      nameEn: "Knowledge Metadata",
      fields: ["Related SOP ID", "Related Prompt ID", "Lessons Learned ID", "Knowledge Score", "Reusability Rate"],
      dbFields: ["Related SOP ID", "Related Prompt ID", "Lessons Learned ID", "Reusability Score", "Knowledge Score"],
      backendUsage: "اتصال دارایی به گراف دانش، ارزیابی میزان بازاستفاده و تغذیه RAG"
    },
    {
      key: "contextual",
      nameFa: "متادیتای زمینه‌ای",
      nameEn: "Contextual Metadata",
      fields: ["Business Goal", "Target Audience", "Target Platform", "AI Model & Seed", "Prompt Parameters", "Temperature", "Prompt Text"],
      dbFields: ["Business Goal", "Target Audience", "Target Platform", "AI Model", "Seed", "Temperature", "Prompt Text"],
      backendUsage: "بازتولید دقیق دارایی‌ها، تحلیل پارامترهای AI و درک بافت پروژه توسط ایجنت‌ها"
    },
    {
      key: "governance",
      nameFa: "متادیتای حاکمیتی",
      nameEn: "Governance Metadata",
      fields: ["Confidential Level (Public/Internal/Confidential/Restricted)", "License & Copyright", "QA Score & Status", "Approval Status", "AI Generated Flag"],
      dbFields: ["Confidentiality Level (Public/Internal/Confidential/Restricted)", "License", "QA Score", "Approval Status", "AI Generated Flag"],
      backendUsage: "ممیزی سطح دسترسی، کنترل محرمانگی، ممیزی حقوقی و ارزیابی کیفی"
    }
  ]
};

const ID_STANDARDS = {
  nameEn: "Universal ID Standards",
  nameFa: "شناسه یکتای سازمانی X OS",
  formula: "SX-[Type]-[Domain]-[Year]-[ID]",
  types: [
    { code: "SOP", nameFa: "رویه عملیاتی استاندارد" },
    { code: "PRM", nameFa: "پرامپت ثبت‌شده در بانک دانش" },
    { code: "AGT", nameFa: "عامل هوشمند" },
    { code: "AST", nameFa: "دارایی خروجی (تصویر/ویدیو/سند)" },
    { code: "PRJ", nameFa: "پروژه" }
  ],
  domains: [
    { code: "SLS", nameFa: "فروش و دیسکاوری" },
    { code: "STR", nameFa: "استراتژی و برند" },
    { code: "CRE", nameFa: "خلاقیت" },
    { code: "PRD", nameFa: "تولید" },
    { code: "PROP", nameFa: "پروپوزال" },
    { code: "QA", nameFa: "تضمین کیفیت" },
    { code: "KNO", nameFa: "دانش و تکامل" },
    { code: "AI", nameFa: "هوش مصنوعی" },
    { code: "IMG", nameFa: "دارایی تصویری" },
    { code: "VID", nameFa: "دارایی ویدیویی" }
  ],
  examples: ["SX-SOP-AI-008", "SX-PRM-STR-0021", "SX-AGT-PROP-001", "SX-AST-IMG-00041"],
  legacyNote: "نمونه‌های سند منبع بخش [Year] را ندارند؛ generateXosId با includeYear:false دقیقاً همان قالب legacy را تولید می‌کند."
};
// ============================================================================
// Helpers - محاسبات و مولدهای استاندارد X OS
// ============================================================================

/**
 * محاسبه امتیاز نهایی QA بر اساس فرمول ۴ لایه‌ای:
 *   Final QA Score = (Technical×0.25) + (Creative×0.30) + (Brand×0.25) + (Business×0.20)
 * ورودی: { technical, creative, brand, business } در بازه ۰ تا ۱۰۰
 * خروجی: { score, band: { code, nameFa, action }, passed }
 */
function computeQaScore(scores = {}) {
  const weights = { technical: 0.25, creative: 0.30, brand: 0.25, business: 0.20 };
  const parts = {};
  let total = 0;
  for (const key of Object.keys(weights)) {
    const raw = Number(scores[key]);
    if (Number.isNaN(raw) || raw < 0 || raw > 100) {
      throw new Error(`امتیاز لایه «${key}» باید عددی بین ۰ تا ۱۰۰ باشد.`);
    }
    parts[key] = Math.round(raw * weights[key] * 100) / 100;
    total += parts[key];
  }
  const score = Math.round(total * 100) / 100;
  const band = QA_FRAMEWORK.bands.find(b => score >= b.min && score <= b.max) || QA_FRAMEWORK.bands[QA_FRAMEWORK.bands.length - 1];
  return {
    score,
    parts,
    band: { code: band.code, nameFa: band.nameFa, action: band.action },
    passed: score >= QA_FRAMEWORK.passThreshold
  };
}

/**
 * تولید شناسه یکتای سازمانی بر اساس فرمول SX-[Type]-[Domain]-[Year]-[ID]
 * options.includeYear (پیش‌فرض true) - با false قالب legacy سند منبع تولید می‌شود.
 * options.pad - تعداد ارقام بخش شناسه؛ پیش‌فرض بر اساس Type تعیین می‌شود
 *   (مطابق نمونه‌های سند منبع: SOP=3، PRM=4، AGT=3، AST=5؛ سایر: ۵ رقم).
 */
const TYPE_DEFAULT_PAD = { SOP: 3, PRM: 4, AGT: 3, AST: 5 };

function generateXosId(type, domain, seq, options = {}) {
  const t = String(type || "").toUpperCase();
  const d = String(domain || "").toUpperCase();
  if (!t || !d) throw new Error("نوع (Type) و دامنه (Domain) برای تولید شناسه الزامی است.");
  const n = Number(seq);
  if (!Number.isInteger(n) || n < 0) throw new Error("شماره شناسه (seq) باید عدد صحیح نامنفی باشد.");
  const pad = Number.isInteger(options.pad) && options.pad > 0 ? options.pad : (TYPE_DEFAULT_PAD[t] || 5);
  const idPart = String(n).padStart(pad, "0");
  const segments = ["SX", t, d];
  if (options.includeYear !== false) segments.push(String(new Date().getFullYear()));
  segments.push(idPart);
  return segments.join("-");
}

/** یافتن عامل هسته‌ای بر اساس id، code یا universalId (مقایسه بدون حساسیت به بزرگی/کوچکی حروف) */
function findCoreAgent(identifier) {
  const needle = String(identifier || "").toLowerCase();
  return XOS_AGENTS.find(a =>
    a.id === needle ||
    String(a.code || "").toLowerCase() === needle ||
    String(a.universalId || "").toLowerCase() === needle
  ) || null;
}


// ============================================================================
// VOLUME 4 - X OS 6-LAYER ARCHITECTURE & 12 CORE ENGINES
// ============================================================================
const XOS_SIX_LAYERS = [
  {
    "level": 1,
    "key": "INFRASTRUCTURE",
    "nameEn": "Infrastructure Layer",
    "nameFa": "لایه زیرساخت",
    "tech": "Supabase, PostgreSQL, Redis, S3 Object Storage, Docker, API Gateway",
    "scope": "ستون فقرات فنی و پایگاه‌های داده امن"
  },
  {
    "level": 2,
    "key": "DATA",
    "nameEn": "Data Layer",
    "nameFa": "لایه داده و همزاد دیجیتال",
    "tech": "Digital Twin, pgvector, 4-Part Metadata Schema",
    "scope": "همزاد دیجیتال سازمان، رکوردهای پروژه‌ها، متادیتای ۴گانه و جداول ارتباطی"
  },
  {
    "level": 3,
    "key": "AUTOMATION",
    "nameEn": "Automation Layer",
    "nameFa": "لایه اتوماسیون و گردش‌کار",
    "tech": "Workflow Engine, 10 Stage Gates, SOP Event Bus",
    "scope": "هدایت خودکار فرآیندها، اجرای دروازه‌های مرحله‌ای و تریگرهای سیستمی"
  },
  {
    "level": 4,
    "key": "INTELLIGENCE",
    "nameEn": "Intelligence Layer",
    "nameFa": "لایه هوشمندی و استدلال",
    "tech": "12 X Intelligence Engines, RAG Engine, Multi-Model Router",
    "scope": "هسته شناختی، تحلیل عمیق، استدلال و تصمیم‌سازی هوشمند"
  },
  {
    "level": 5,
    "key": "APPLICATION",
    "nameEn": "Application Layer",
    "nameFa": "لایه برنامه‌ها و ماژول‌های عملیاتی",
    "tech": "CRM, Projects, Asset Manager, Prompt Library, SOP Center, AI Lab, Finance, Academy",
    "scope": "ماژول‌های تخصصی مورد استفاده اپراتورها و تیم‌های هاب"
  },
  {
    "level": 6,
    "key": "EXPERIENCE",
    "nameEn": "Experience Layer",
    "nameFa": "لایه تجربه و درگاه‌های کاربری",
    "tech": "Executive CEO Dashboard, PM Cockpit, Client Portal, Partner Portal, Agent Mesh UI",
    "scope": "رابط‌های تعاملی برای ۵ گروه ذی‌نفعان اکوسیستم"
  }
];
// ============================================================================
// 12 X Intelligence Engines - موتورهای استدلال ۱۲گانه لایه هوشمندی
// هسته شناختی اکوسیستم؛ مأموریت‌های عملیاتی طبق سند بالادستی. خروجی این
// موتورها مستقیماً به توری عامل‌ها (Agent Mesh) و داشبوردهای مدیریتی تزریق
// می‌شود تا X OS به‌عنوان پلتفرم شناختی (Cognitive Platform) عمل کند.
// ============================================================================
const X_INTELLIGENCE_ENGINES = [
  {
    "id": "ENG-BRAND",
    "nameEn": "Brand Intelligence Engine",
    "nameFa": "موتور هوشمندی برند",
    "role": "تحلیل و درک عمیق هویت، لحن، شخصیت و میزان یکنواختی زبان برند"
  },
  {
    "id": "ENG-CONTENT",
    "nameEn": "Content Intelligence Engine",
    "nameFa": "موتور هوشمندی محتوا",
    "role": "بررسی و تحلیل میزان نفوذ، اثربخشی و عملکرد محتواهای منتشرشده"
  },
  {
    "id": "ENG-MARKET",
    "nameEn": "Market Intelligence Engine",
    "nameFa": "موتور هوشمندی بازار",
    "role": "تحلیل رفتار مخاطبان، ظرفیت‌ها و فرصت‌های رشد در بازار"
  },
  {
    "id": "ENG-COMPETITOR",
    "nameEn": "Competitor Intelligence Engine",
    "nameFa": "موتور هوشمندی رقبا",
    "role": "رصد مستمر، بنچ‌مارک و کالبدشکافی حرکت‌های استراتژیک رقبا"
  },
  {
    "id": "ENG-TREND",
    "nameEn": "Trend Intelligence Engine",
    "nameFa": "موتور پیش‌بینی ترندها",
    "role": "پیش‌بینی ترندهای نوظهور در صنعت رسانه، بازاریابی و هوش مصنوعی"
  },
  {
    "id": "ENG-KNOWLEDGE",
    "nameEn": "Knowledge Intelligence Engine",
    "nameFa": "موتور هوشمندی دانش",
    "role": "مدیریت، طبقه‌بندی، ساختاردهی و بازیابی تمام دارایی‌های دانشی و حافظه سازمانی"
  },
  {
    "id": "ENG-PERFORMANCE",
    "nameEn": "Performance Intelligence Engine",
    "nameFa": "موتور هوشمندی عملکرد",
    "role": "سنجش بازدهی کمپین‌ها، KPIها و نرخ بازگشت سرمایه (ROI)"
  },
  {
    "id": "ENG-CREATIVE",
    "nameEn": "Creative Intelligence Engine",
    "nameFa": "موتور هوشمندی خلاقیت",
    "role": "ایده‌پردازی اولیه، خلق کانسپت‌های متمایز و جهت‌دهی خلاق"
  },
  {
    "id": "ENG-PROPOSAL",
    "nameEn": "Proposal Intelligence Engine",
    "nameFa": "موتور هوشمندی پروپوزال",
    "role": "تحلیل بریف و تولید خودکار پروپوزال‌های مهندسی‌شده ده‌بخشی مبتنی بر سیستم رشد"
  },
  {
    "id": "ENG-PLANNING",
    "nameEn": "Planning Intelligence Engine",
    "nameFa": "موتور هوشمندی برنامه‌ریزی",
    "role": "تنظیم هوشمند تقویم تحریریه، زمان‌بندی انتشار و تخصیص منابع"
  },
  {
    "id": "ENG-DECISION",
    "nameEn": "Decision Intelligence Engine",
    "nameFa": "موتور هوشمندی تصمیم‌گیری",
    "role": "ارائه پیشنهادهای پیش‌بینانه و هشدارهای استراتژیک به مدیران (مانند تشخیص احتمال ریزش یک مشتری یا شناسایی سرویس‌های کم‌سود)"
  },
  {
    "id": "ENG-ORGANIZATION",
    "nameEn": "Organization Intelligence Engine",
    "nameFa": "موتور هوشمندی ارگانیسم سازمانی",
    "role": "پایش، اندازه‌گیری و ارزیابی شاخص سلامت کل ارگانیسم و سیستم سازمانی"
  }
];
const BUSINESS_HUBS_DIRECTORY = [
  {
    "code": "X_ARCHITECTURY",
    "nameFa": "هاب معماری برند و استراتژی",
    "archetype": "Sage / Ruler",
    "color": "#1E293B",
    "slogan": "از ایده تا مسیر",
    "coreMission": "خلق معنا، جهت‌گیری استراتژیک و تفکر تفکیک‌ناپذیر پیش از هرگونه اقدام تصویری"
  },
  {
    "code": "X_CREATIVE",
    "nameFa": "هاب جهت‌دهی خلاق و کمپین",
    "archetype": "Creator / Magician",
    "color": "#EC4899",
    "slogan": "تخیل ساختاریافته",
    "coreMission": "تبدیل منطق و استراتژی به احساس، روایت‌های جذاب و مفاهیم نوآورانه تصویری"
  },
  {
    "code": "X_MEDIA",
    "nameFa": "هاب استراتژی و مدیریت محتوا",
    "archetype": "Explorer / Jester",
    "color": "#F59E0B",
    "slogan": "روایت‌های ماندگار",
    "coreMission": "مدیریت جریان ارگانیک رسانه، ساخت تقویم‌های تحریریه و توزیع هدفمند پیام"
  },
  {
    "code": "X_PRODUCTION",
    "nameFa": "هاب کارخانه تولید و پس‌تولید",
    "archetype": "Hero / Builder",
    "color": "#3B82F6",
    "slogan": "کیفیت ملموس",
    "coreMission": "تحقق ملموس ایده‌ها و تولید دارایی‌های صوتی و تصویری با بالاترین استاندارد فنی"
  },
  {
    "code": "X_DIGITAL",
    "nameFa": "هاب تجربه دیجیتال و وب",
    "archetype": "Explorer / Architect",
    "color": "#06B6D4",
    "slogan": "معماری جهان‌های نوین دیجیتال",
    "coreMission": "طراحی و توسعه بسترها و زیرساخت‌های دیجیتال برای حضور قدرتمند برند در وب"
  },
  {
    "code": "X_ADVERTISING",
    "nameFa": "هاب تبلیغات و رسانه پولی",
    "archetype": "Outlaw / Magician",
    "color": "#8B5CF6",
    "slogan": "دیده‌شدن مهندسی‌شده",
    "coreMission": "رساندن پیام برند به مخاطب هدف از طریق کانال‌های انتشار پولی و بهینه‌سازی نرخ تبدیل"
  },
  {
    "code": "X_EXPERIENCE",
    "nameFa": "هاب طراحی تجربه و رویداد",
    "archetype": "Lover / Caregiver",
    "color": "#10B981",
    "slogan": "تجربه‌های فراموش‌نشدنی",
    "coreMission": "خلق تجربه‌های ملموس، حضوری و به‌یادماندنی برای مخاطبان در رویدادها و فضاهای فیزیکی"
  },
  {
    "code": "X_AI_LAB",
    "nameFa": "آزمایشگاه نوآوری و هوش مصنوعی",
    "archetype": "Creator + Magician",
    "color": "#64748B",
    "slogan": "آینده، همین حالا",
    "coreMission": "موتور تحقیق، توسعه و نوآوری X Studio جهت آمیختن هوش مصنوعی با فرآیندهای خلاق و تولید"
  }
];
const REVENUE_ENGINES_MODEL = {
  "formula": "Knowledge × Automation × Network × Product = Compound Growth",
  "engines": [
    {
      "engine": 1,
      "sharePercent": 50,
      "nameFa": "خدمات حرفه‌ای و مشاوره‌ای",
      "nameEn": "Professional Services",
      "role": "تامین‌کننده جریان نقدی اولیه و خوراک اطلاعاتی سازمان (قراردادهای ماهانه و پروژه‌ای)"
    },
    {
      "engine": 2,
      "sharePercent": 20,
      "nameFa": "محصولات هوش مصنوعی و عاملیت‌ها",
      "nameEn": "AI Products & Agents",
      "role": "ایجاد مقیاس‌پذیری بدون وابستگی به نیروی انسانی (اشتراک عامل‌ها، پرامپت‌پک‌ها، SOPها)"
    },
    {
      "engine": 3,
      "sharePercent": 15,
      "nameFa": "پلتفرم و سامانه‌عامل سازمانی",
      "nameEn": "Platform & SaaS",
      "role": "تضمین درآمد پایدار تکرارشونده MRR/ARR (لایسنس X OS، پورتال‌های اختصاصی)"
    },
    {
      "engine": 4,
      "sharePercent": 15,
      "nameFa": "درآمدهای اکوسیستمی و آکادمی",
      "nameEn": "Ecosystem & Academy",
      "role": "آموزش در X Academy (۱۰٪)، کمیسیون بازارچه X Nexus (۱۰٪)، سودآوری و شراکت در X Venture (۵٪ تا ۱۰٪)"
    }
  ],
  "mvpPackages": [
    {
      "level": 1,
      "name": "X Launch",
      "goal": "راه‌اندازی برند و هویت تصویری اولیه",
      "videoCount": 0,
      "imageCount": 12,
      "storyCount": 12,
      "carouselCount": 2,
      "ipProtected": true
    },
    {
      "level": 2,
      "name": "X Video Essential",
      "goal": "حضور ویدیویی اولیه و تولید مستمر",
      "videoCount": 8,
      "imageCount": 12,
      "storyCount": 16,
      "carouselCount": 4,
      "ipProtected": true
    },
    {
      "level": 3,
      "name": "X Video Pro",
      "goal": "کمپین، لیدجنریشن و رشد مستمر",
      "videoCount": 12,
      "imageCount": 20,
      "storyCount": 30,
      "carouselCount": 6,
      "ipProtected": true
    },
    {
      "level": 4,
      "name": "X Video Enterprise",
      "goal": "تحول کامل سیستم رسانه‌ای و تولید کارخانه‌ای",
      "videoCount": "نامحدود/سفارشی",
      "imageCount": "سفارشی",
      "storyCount": "روزانه",
      "carouselCount": "سفارشی",
      "ipProtected": true
    }
  ]
};

// ============================================================================
// X OS Interaction Architecture - معماری تعامل در اکوسیستم X Studio (سند بالادستی)
// سه لایه تعامل: Human + AI | Agent Mesh & Collective Mind | جریان استدلال
// میان موتورهای ۱۲گانه و لایه‌های X OS + چرخه تکامل مستمر (Evolution Loop).
// ============================================================================

const XOS_INTERACTION_ARCHITECTURE = {
  nameEn: "X OS Interaction Architecture",
  nameFa: "معماری تعامل در اکوسیستم X Studio و پلتفرم X OS",
  strategicValue: "وجود ۱۲ موتور هوشمندی، X OS را از یک ابزار ساده مدیریت پروژه به یک پلتفرم شناختی (Cognitive Platform) تبدیل می‌کند؛ خروجی موتورها مستقیماً به توری عامل‌ها (Agent Mesh) و داشبوردهای مدیریتی تزریق می‌شود تا تصمیم‌ها بر پایه داده و دانش انباشته گرفته شوند.",
  corePrinciple: {
    nameFa: "تصمیم با انسان، شتاب با هوش مصنوعی",
    nameEn: "Human Directed — AI Accelerated",
    description: "هوش مصنوعی جایگزین تفکر یا تصمیم‌گیری انسانی نیست؛ همکار حرفه‌ای، شتاب‌دهنده و دستیار تصمیم‌سازی (Copilot) است.",
    responsibilitySplit: {
      human: ["تصمیم‌های کلیدی و راهبردی", "تصمیم‌های مالی", "تصمیم‌های حقوقی", "تصمیم‌های منابع انسانی", "تصمیم‌های حاکمیتی"],
      ai: ["تحلیل داده‌ها", "ارائه پیشنهادها", "اجرای فرآیندهای تکرارپذیر"]
    }
  },
  humanAiCycle: [
    { order: 1, nameFa: "قصد و هدف انسانی", nameEn: "Human Intent" },
    { order: 2, nameFa: "تفسیر و استدلال AI با RAG", nameEn: "AI Interpretation & RAG Reasoning" },
    { order: 3, nameFa: "ارائه گزینه‌ها و پیشنهادهای تصمیمی", nameEn: "Suggested Options" },
    { order: 4, nameFa: "قضاوت و تصمیم‌گیری نهایی انسان", nameEn: "Human Decision & Approval" },
    { order: 5, nameFa: "اجرای خودکار یا نیمه‌خودکار", nameEn: "Execution / Automation" },
    { order: 6, nameFa: "دریافت بازخورد و ثبت در حافظه سازمانی", nameEn: "Feedback & Organizational Learning" }
  ],
  agentMesh: {
    nameFa: "تعامل شبکه عاملیت‌ها (ذهن جمعی)",
    nameEn: "Agent Mesh & Collective Mind",
    mechanism: "عاملیت‌ها جزیره‌ای عمل نمی‌کنند؛ هر ایجنت خروجی ایجنت قبلی را دریافت کرده، با دانش بومی Vector DB/RAG ترکیب می‌کند و زمینه (Context) غنی‌شده را به ایجنت بعدی یا کاربر انسانی تحویل می‌دهد.",
    chain: [
      { order: 1, agent: "Strategy Agent", contributionFa: "ارائه استراتژی و اهداف" },
      { order: 2, agent: "Creative Agent", contributionFa: "ایده‌پردازی، کانسپت و سناریو" },
      { order: 3, agent: "Media Agent", contributionFa: "تنظیم تقویم محتوایی و برنامه‌ریزی رسانه" },
      { order: 4, agent: "Ad / Prod Agent", contributionFa: "تولید دارایی‌های بصری/ویدیویی و اجرای تبلیغات" },
      { order: 5, agent: "Analytics Agent", contributionFa: "تحلیل بازخوردها و KPIهای عملکرد" },
      { order: 6, agent: "Knowledge Agent", contributionFa: "استخراج درس‌آموخته‌ها و به‌روزرسانی SOPها" },
      { order: 7, agent: "Decision Agent", contributionFa: "ارائه پیشنهادهای اصلاحی برای پروژه‌های بعدی" }
    ]
  },
  reasoningFlows: {
    nameFa: "جریان استدلال میان موتورهای ۱۲گانه و لایه‌های X OS",
    permanentFlows: ["Work Flow", "Knowledge Flow", "Intelligence Flow"],
    layerStack: [
      { order: 1, layer: "Experience Layer (UI/UX)", contents: ["داشبورد مدیریتی", "پورتال کلاینت", "پنل مجریان و ایجنت‌ها"] },
      { order: 2, layer: "Intelligence Layer (12 Engines)", contents: ["Proposal Intelligence → تولید پروپوزال ۱۰بخشی", "Decision Intelligence → هشدارهای پیش‌بینانه", "Brand & Creative Intelligence → ممیزی هویت و خلق کانسپت"] },
      { order: 3, layer: "Knowledge Layer & Vector DB", contents: ["گراف دانش", "دیتابیس برداری (RAG)", "SOPs", "Prompt Library"] },
      { order: 4, layer: "Data & Automation Layers", contents: ["ثبت رویدادها", "اجرای Stage Gateها", "متادیتای ۴گانه دارایی‌ها"] }
    ],
    reasoningPipeline: [
      { order: 1, nameFa: "ثبت داده‌ها در لایه داده", detail: "ذخیره فایل‌ها و اسناد با شناسه یکتا (Universal ID) و متادیتای ۴گانه" },
      { order: 2, nameFa: "بازیابی معنایی با RAG", detail: "فراخوانی دانش مرتبط از دیتابیس برداری و گراف دانش" },
      { order: 3, nameFa: "استدلال موتورهای ۱۲گانه", detail: "پردازش توسط موتورهای اختصاصی (Proposal/Decision Intelligence و...) و تولید گزینه‌های پیشنهادی" },
      { order: 4, nameFa: "ارزیابی آگاهانه", detail: "عبور خروجی از پنج فیلتر تصمیم‌گیری پیش از اتخاذ تصمیم" },
      { order: 5, nameFa: "تأیید و اتوماسیون", detail: "پس از تأیید مدیر انسانی، موتور اتوماسیون مراحل بعدی و دروازه‌های تأیید (Stage Gates) را فعال می‌کند" }
    ],
    decisionFilters: [
      { order: 1, filter: "آیا درست است؟" },
      { order: 2, filter: "آیا مفید است؟" },
      { order: 3, filter: "آیا پایدار است؟" },
      { order: 4, filter: "آیا با ارزش‌ها همراستاست؟" },
      { order: 5, filter: "آیا باعث یادگیری سازمان می‌شود؟" }
    ]
  },
  evolutionLoop: {
    nameFa: "چرخه تکامل و بازاندیشی مستمر",
    nameEn: "Evolution Loop",
    engine: "Evolution Engine",
    questions: ["چه چیزی یاد گرفته شد؟", "چه دانشی تولید شد؟", "چه مواردی باید در SOPها اصلاح یا خودکارسازی شوند؟"],
    goal: "حافظه سازمان دائماً به‌روز نگه داشته شود"
  }
};

// ============================================================================
// ============================================================================
// Phase 1 - زیرساخت پایگاه داده (DB_INIT_SCRIPT / MEDIA_ASSETS_DDL)
// منبع: SQL فاز ۱-۵ (ارجع کاربر) + متادیتای ۴گانه METADATA_SCHEMA
// ============================================================================
const DB_INIT_SCRIPT = {
  docId: "SX-XOS-PHASE1-DB-INIT-v1.0",
  nameEn: "X OS Phase 1 - Database Bootstrap Script",
  nameFa: "اسکریپت مقداردهی اولیه پایگاه داده X OS",
  engine: "PostgreSQL 16 / Supabase",
  extensions: ["pgcrypto", "vector"],
  sql: `
-- X OS Phase 1 · DB_INIT_SCRIPT (Idempotent)
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS clients (
  id           TEXT PRIMARY KEY,                -- CL-2026-001
  name         TEXT NOT NULL,
  tier         TEXT NOT NULL DEFAULT 'essential'
               CHECK (tier IN ('essential','professional','strategic','enterprise')),
  brand_ids    TEXT[] NOT NULL DEFAULT '{}',
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS projects (
  id            TEXT PRIMARY KEY,               -- PRJ-2026-054
  client_id     TEXT NOT NULL REFERENCES clients(id) ON DELETE RESTRICT,
  hub           TEXT NOT NULL,
  service_level TEXT NOT NULL DEFAULT 'essential'
                CHECK (service_level IN ('essential','pro','enterprise')),
  status        TEXT NOT NULL DEFAULT 'new',
  current_gate  SMALLINT NOT NULL DEFAULT 1 CHECK (current_gate BETWEEN 1 AND 10),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS gate_approvals (
  id          BIGSERIAL PRIMARY KEY,
  project_id  TEXT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
  gate        SMALLINT NOT NULL CHECK (gate BETWEEN 1 AND 10),
  decision    TEXT NOT NULL CHECK (decision IN ('approved','rejected')),
  approved_by TEXT NOT NULL,
  note        TEXT,
  decided_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (project_id, gate)
);

CREATE TABLE IF NOT EXISTS sops (
  id         TEXT PRIMARY KEY,                  -- SOP-018
  title      TEXT NOT NULL,
  version    TEXT NOT NULL DEFAULT 'v1.0',
  body_md    TEXT NOT NULL DEFAULT '',
  status     TEXT NOT NULL DEFAULT 'active',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS prompts (
  id         TEXT PRIMARY KEY,                  -- SX-PRM-STR-0021
  title      TEXT NOT NULL,
  formula    TEXT,
  body       TEXT NOT NULL DEFAULT '',
  metadata   JSONB NOT NULL DEFAULT '{}'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS knowledge_documents (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  source_type TEXT NOT NULL CHECK (source_type IN ('sop','prompt','report','lesson','spec')),
  source_ref  TEXT,
  title       TEXT NOT NULL,
  content     TEXT NOT NULL,
  metadata    JSONB NOT NULL DEFAULT '{}'::jsonb,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_projects_client ON projects(client_id);
CREATE INDEX IF NOT EXISTS idx_gate_appr_gate  ON gate_approvals(gate);
CREATE INDEX IF NOT EXISTS idx_knowledge_md    ON knowledge_documents USING GIN (metadata);

-- شفافیت دروازه‌ها: وضعیت بستن Gate قبلی هر پروژه
CREATE OR REPLACE VIEW v_project_gate_state AS
SELECT p.id AS project_id, p.current_gate,
       ga.gate AS last_approved_gate, ga.decided_at
FROM projects p
LEFT JOIN gate_approvals ga
  ON ga.project_id = p.id AND ga.gate = p.current_gate - 1;
`,
  notes: [
    "ایدامپتنت است؛ اجرای مجدد روی پایگاه موجود آسیب نمی‌زند.",
    "ساختار کامل جدول دارایی‌های رسانه‌ای در MEDIA_ASSETS_DDL جداگانه آمده است.",
    "سیاست State Machine دروازه‌ها توسط DB_TRIGGERS (trg_gate_advance) اعمال می‌شود."
  ]
};
const MEDIA_ASSETS_DDL = {
  docId: "SX-XOS-PHASE1-MEDIA-ASSETS-v1.0",
  nameEn: "media_assets Table DDL - 4-layer metadata + vector",
  nameFa: "تعریف جدول دارایی‌های رسانه‌ای با متادیتای ۴گانه و بردار RAG",
  embedding: { model: "Xenova/bge-m3", dimensions: 1024, index: "HNSW (vector_cosine_ops)" },
  sql: `
-- X OS Phase 1 · MEDIA_ASSETS_DDL
CREATE TABLE IF NOT EXISTS media_assets (
  id                  TEXT PRIMARY KEY,          -- SX-AST-IMG-00041
  project_id          TEXT REFERENCES projects(id) ON DELETE SET NULL,
  client_id           TEXT REFERENCES clients(id) ON DELETE SET NULL,
  kind                TEXT NOT NULL CHECK (kind IN ('image','video','audio','document')),
  title               TEXT NOT NULL,
  file_url            TEXT NOT NULL,
  storage_key         TEXT NOT NULL,
  file_format         TEXT,
  resolution          TEXT,
  status              TEXT NOT NULL DEFAULT 'draft'
                      CHECK (status IN ('draft','in_review','approved','published','archived')),
  version             TEXT NOT NULL DEFAULT 'v1.0',

  -- ۴ لایه متادیتای سازمانی (METADATA_SCHEMA)
  operational_metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
  knowledge_metadata   JSONB NOT NULL DEFAULT '{}'::jsonb,
  contextual_metadata  JSONB NOT NULL DEFAULT '{}'::jsonb,
  governance_metadata  JSONB NOT NULL DEFAULT '{}'::jsonb,

  -- بردار RAG (bge-m3 → ۱۰۲۴ بعد)
  embedding           VECTOR(1024),

  created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_media_assets_project   ON media_assets(project_id);
CREATE INDEX IF NOT EXISTS idx_media_assets_status    ON media_assets(status);
CREATE INDEX IF NOT EXISTS idx_media_assets_op_md     ON media_assets USING GIN (operational_metadata);
CREATE INDEX IF NOT EXISTS idx_media_assets_kn_md     ON media_assets USING GIN (knowledge_metadata);
CREATE INDEX IF NOT EXISTS idx_media_assets_ctx_md    ON media_assets USING GIN (contextual_metadata);
CREATE INDEX IF NOT EXISTS idx_media_assets_gov_md    ON media_assets USING GIN (governance_metadata);
CREATE INDEX IF NOT EXISTS idx_media_assets_embedding ON media_assets
       USING hnsw (embedding vector_cosine_ops);
`,
  notes: [
    "هر ردیف با Universal ID از خانواده AST ساخته می‌شود (SX-AST-[Domain]-[Year]-[ID]).",
    "فایل خام/Master در Object Storage ذخیره و نگاشت آن در این جدول ثبت می‌شود.",
    "ستون embedding برای اسناد متنی/کپشن‌دار پر می‌شود؛ ویدیو از مسیر transcript برداری می‌شود."
  ]
};
// ============================================================================
// Phase 2 - تریگرهای پایگاه داده و مولّد شناسه یکتا (DB_TRIGGERS / UNIVERSAL_ID_GENERATOR)
// ============================================================================
const DB_TRIGGERS = {
  docId: "SX-XOS-PHASE2-DB-TRIGGERS-v1.0",
  nameEn: "X OS Database Triggers",
  nameFa: "تریگرهای خودکار X OS (updated_at + سیاست دروازه‌ها + شناسه)",
  items: [
    {
      name: "trg_set_updated_at",
      table: "* (همه جداول operational)",
      event: "BEFORE UPDATE",
      purpose: "به‌روزرسانی خودکار ستون updated_at در هر نوشتن",
      sql: `
CREATE OR REPLACE FUNCTION fn_set_updated_at() RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at := now();
  RETURN NEW;
END; $$ LANGUAGE plpgsql;

CREATE TRIGGER trg_clients_updated BEFORE UPDATE ON clients
  FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
CREATE TRIGGER trg_projects_updated BEFORE UPDATE ON projects
  FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
CREATE TRIGGER trg_sops_updated BEFORE UPDATE ON sops
  FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
CREATE TRIGGER trg_prompts_updated BEFORE UPDATE ON prompts
  FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
CREATE TRIGGER trg_media_assets_updated BEFORE UPDATE ON media_assets
  FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
`
    },
    {
      name: "trg_gate_advance",
      table: "projects",
      event: "BEFORE UPDATE OF current_gate",
      purpose: "سیاست State Machine: بدون رکورد GateApproval معتبر از Gate قبلی، پروژه وارد فاز بعد نمی‌شود",
      sql: `
CREATE OR REPLACE FUNCTION fn_gate_advance() RETURNS TRIGGER AS $$
BEGIN
  IF NEW.current_gate > OLD.current_gate THEN
    IF NOT EXISTS (
      SELECT 1 FROM gate_approvals
      WHERE project_id = NEW.id
        AND gate = OLD.current_gate
        AND decision = 'approved'
    ) THEN
      RAISE EXCEPTION 'X OS Gate Policy: پروژه % بدون تأیید Gate % وارد فاز بعد نمی‌شود.',
        NEW.id, OLD.current_gate;
    END IF;
  END IF;
  RETURN NEW;
END; $$ LANGUAGE plpgsql;

CREATE TRIGGER trg_gate_advance BEFORE UPDATE OF current_gate ON projects
  FOR EACH ROW EXECUTE FUNCTION fn_gate_advance();
`
    },
    {
      name: "trg_asset_universal_id",
      table: "media_assets",
      event: "BEFORE INSERT",
      purpose: "صدور خودکار Universal ID برای دارایی‌های بدون شناسه (AST-YYYY-SEQ)",
      sql: `
CREATE SEQUENCE IF NOT EXISTS seq_asset_ast START 1;

CREATE OR REPLACE FUNCTION fn_asset_universal_id() RETURNS TRIGGER AS $$
BEGIN
  IF NEW.id IS NULL OR NEW.id = '' THEN
    NEW.id := 'AST-' || to_char(now(), 'YYYY') || '-' ||
              lpad(nextval('seq_asset_ast')::TEXT, 5, '0');
  END IF;
  RETURN NEW;
END; $$ LANGUAGE plpgsql;

CREATE TRIGGER trg_asset_universal_id BEFORE INSERT ON media_assets
  FOR EACH ROW EXECUTE FUNCTION fn_asset_universal_id();
`
    }
  ]
};

const UNIVERSAL_ID_GENERATOR = {
  docId: "SX-XOS-UNIVERSAL-ID-GENERATOR-v1.0",
  nameEn: "Universal ID Generator (SQL + JS parity)",
  nameFa: "مولّد شناسه یکتای سازمانی - هم‌سان SQL و JavaScript",
  formula: "SX-[Type]-[Domain]-[Year]-[ID]",
  legacyFormula: "SX-[Type]-[Domain]-[ID]",
  types: ["SOP", "PRM", "AGT", "AST", "PRJ", "CL"],
  padRules: { SOP: 3, PRM: 4, AGT: 3, AST: 5, default: 5 },
  sqlFunction: `
CREATE OR REPLACE FUNCTION generate_xos_id(p_type TEXT, p_domain TEXT, p_seq INT, p_year INT DEFAULT NULL)
RETURNS TEXT AS $$
DECLARE
  v_pad INT;
  v_year INT := COALESCE(p_year, EXTRACT(YEAR FROM now())::INT);
BEGIN
  v_pad := CASE UPPER(p_type)
             WHEN 'SOP' THEN 3
             WHEN 'PRM' THEN 4
             WHEN 'AGT' THEN 3
             WHEN 'AST' THEN 5
             ELSE 5
           END;
  RETURN 'SX-' || UPPER(p_type) || '-' || UPPER(p_domain) || '-' ||
         v_year::TEXT || '-' || LPAD(p_seq::TEXT, v_pad, '0');
END; $$ LANGUAGE plpgsql;
`,
  jsReference: "generateXosId(type, domain, seq, options) - همین فایل (خطوط بخش Helpers)",
  validationRegex: "^SX-(SOP|PRM|AGT|AST|PRJ|CL)-[A-Z0-9]{1,8}-(\\d{4}-)?\\d{3,5}$",
  examples: ["SX-AST-IMG-00041", "SX-PRM-STR-0021", "SX-SOP-AI-008"]
};

/**
 * اعتبارسنجی شناسه یکتای X OS (قالب جدید و legacy).
 * @returns {{ valid: boolean, parts?: object, reason?: string }}
 */
function validateXosId(id) {
  const value = String(id || "").trim().toUpperCase();
  const m = /^SX-([A-Z]{2,4})-([A-Z0-9]{1,8})-(?:(\d{4})-)?(\d{3,5})$/.exec(value);
  if (!m) {
    return { valid: false, reason: "قالب شناسه با SX-[Type]-[Domain]-[Year]-[ID] یا قالب legacy مطابقت ندارد." };
  }
  const [, type, domain, year, seq] = m;
  if (!UNIVERSAL_ID_GENERATOR.types.includes(type)) {
    return { valid: false, reason: `نوع (Type) ناشناخته: ${type}` };
  }
  const pad = UNIVERSAL_ID_GENERATOR.padRules[type] ?? UNIVERSAL_ID_GENERATOR.padRules.default;
  if (seq.length !== pad && seq.replace(/^0+/, "").length > pad) {
    return { valid: false, reason: `طول شناسه برای نوع ${type} باید ${pad} رقم باشد.` };
  }
  return { valid: true, parts: { type, domain: domain, year: year || null, seq } };
}
// ============================================================================
// Phase 3 - ماتریس گردش‌کار و نقشه اتوماسیون (WORKFLOW_MATRIX / AUTOMATION_MAP)
// منبع: Suit-Bible-2.Content Production Workflow.md - Enterprise Extension Pack v2.0
//   لایه ۰۱ (Workflow Matrix) و لایه ۰۳ (Automation Map)
// سطر Discovery (● ● ● ● ★ ★) در این ماتریس تکرار نشده چون از طریق
// GATE-01 پیگیری می‌شود؛ ۱۱ مرحله باقی‌مانده × ۶ خدمت = ماتریس ۶×۱۱.
// ============================================================================
const WORKFLOW_MATRIX = {
  docId: "SX-XOS-WORKFLOW-MATRIX-v1.0",
  nameEn: "Standard Service Workflow Matrix",
  nameFa: "ماتریس استاندارد گردش‌کار خدمات (Enterprise Extension - Layer 01)",
  legend: [
    { symbol: "●", nameEn: "Required",      nameFa: "الزامی" },
    { symbol: "◐", nameEn: "Optional/Limited", nameFa: "اختیاری یا محدود" },
    { symbol: "○", nameEn: "Not Needed",    nameFa: "نیاز ندارد" },
    { symbol: "★", nameEn: "Enterprise",    nameFa: "توسعه‌یافته (Enterprise)" }
  ],
  services: [
    { key: "ai_design",     nameEn: "AI Image Design",        nameFa: "طراحی تصویر AI" },
    { key: "ig_pack",       nameEn: "Instagram Package",      nameFa: "بسته اینستاگرام" },
    { key: "video_basic",   nameEn: "Video Essential",        nameFa: "ویدئوی Essential" },
    { key: "video_pro",     nameEn: "Video Pro",              nameFa: "ویدئوی Pro" },
    { key: "campaign",      nameEn: "Campaign",               nameFa: "کمپین" },
    { key: "enterprise",    nameEn: "Enterprise",             nameFa: "Enterprise" }
  ],
  preNote: "مرحله Discovery پیش‌شرط همه خدمات است و در GATE-01 (Discovery Approval) ثبت می‌شود؛ امتیاز آن در همه ستون‌ها ●/★ است.",
  stages: [
    { order: 1,  nameEn: "Brand Analysis",        nameFa: "تحلیل برند",     cells: ["◐", "●", "●", "★", "★", "★"] },
    { order: 2,  nameEn: "Strategy",              nameFa: "استراتژی",        cells: ["○", "◐", "●", "★", "★", "★"] },
    { order: 3,  nameEn: "Ideation",              nameFa: "ایده‌پردازی",     cells: ["●", "●", "●", "★", "★", "★"] },
    { order: 4,  nameEn: "Moodboard",             nameFa: "Moodboard",       cells: ["○", "●", "●", "★", "★", "★"] },
    { order: 5,  nameEn: "Scenario",              nameFa: "سناریو",          cells: ["○", "○", "●", "★", "★", "★"] },
    { order: 6,  nameEn: "Storyboard",            nameFa: "Storyboard",      cells: ["○", "○", "●", "★", "★", "★"] },
    { order: 7,  nameEn: "Production",            nameFa: "تولید",           cells: ["●", "●", "●", "★", "★", "★"] },
    { order: 8,  nameEn: "Editing",               nameFa: "تدوین",           cells: ["○", "○", "●", "★", "★", "★"] },
    { order: 9,  nameEn: "QA",                    nameFa: "QA",              cells: ["●", "●", "●", "●", "★", "★"] },
    { order: 10, nameEn: "Performance Analysis",  nameFa: "تحلیل عملکرد",   cells: ["○", "◐", "◐", "●", "★", "★"] },
    { order: 11, nameEn: "Knowledge Capture",     nameFa: "ثبت دانش",        cells: ["●", "●", "●", "●", "★", "★"] }
  ],
  stageCount: 11,
  serviceCount: 6,
  cellCount: 66,
  usage: "برای هر خدمت مشخص می‌کند کدام مراحل Workflow الزامی، اختیاری یا قابل حذف‌اند - پایه استانداردسازی، برآورد زمان و آماده‌سازی اتوماسیون در X OS."
};

const AUTOMATION_MAP = {
  docId: "SX-XOS-AUTOMATION-MAP-v1.0",
  nameEn: "Operations Automation Map",
  nameFa: "نقشه اتوماسیون عملیات (Enterprise Extension - Layer 03)",
  purpose: "مرز میان تصمیم انسانی، هوش مصنوعی و اتوماسیون در هر مرحله؛ پایه طراحی X OS و عامل‌های هوشمند آینده.",
  levels: [
    { key: "human",        nameEn: "Human",         nameFa: "تصمیم و قضاوت انسانی" },
    { key: "ai_assisted",  nameEn: "AI Assisted",   nameFa: "AI به‌عنوان دستیار" },
    { key: "ai_automated", nameEn: "AI Automated",  nameFa: "اجرای خودکار با AI" },
    { key: "hybrid",       nameEn: "Hybrid",        nameFa: "همکاری انسان و AI" },
    { key: "system",       nameEn: "System",        nameFa: "اجرای خودکار توسط X OS" }
  ],
  columns: ["human", "ai", "system"],
  operations: [
    { nameFa: "ثبت پروژه",         human: "○", ai: "○", system: "●" },
    { nameFa: "تحلیل برند",        human: "●", ai: "●", system: "○" },
    { nameFa: "تحلیل رقبا",        human: "○", ai: "●", system: "○" },
    { nameFa: "تولید ایده",        human: "●", ai: "●", system: "○" },
    { nameFa: "طراحی Moodboard",   human: "○", ai: "●", system: "○" },
    { nameFa: "تولید تصویر",       human: "○", ai: "●", system: "○" },
    { nameFa: "تولید ویدئو",       human: "○", ai: "●", system: "○" },
    { nameFa: "تدوین اولیه",       human: "○", ai: "●", system: "○" },
    { nameFa: "QA اولیه",          human: "○", ai: "●", system: "○" },
    { nameFa: "تأیید نهایی",       human: "●", ai: "○", system: "○" },
    { nameFa: "آرشیو",             human: "○", ai: "○", system: "●" },
    { nameFa: "ثبت دانش",          human: "●", ai: "●", system: "●" }
  ],
  maturityLevels: [
    { level: 1, nameFa: "اتوماسیون اداری",    items: ["ایجاد پروژه", "شماره پروژه", "پوشه‌ها", "قالب‌ها"] },
    { level: 2, nameFa: "اتوماسیون تولید",    items: ["تولید تصویر", "تولید ویدئو", "تولید کپشن", "تولید نسخه‌های مختلف"] },
    { level: 3, nameFa: "اتوماسیون کیفیت",    items: ["بررسی رزولوشن", "بررسی ابعاد", "بررسی لوگو", "بررسی فونت", "بررسی رنگ"] },
    { level: 4, nameFa: "اتوماسیون مدیریت دانش", items: ["استخراج درس‌آموخته‌ها", "دسته‌بندی دارایی‌ها", "پیشنهاد بهبود SOP", "پیشنهاد بهبود استانداردها"] }
  ],
  evolutionPath: ["Human", "AI Assistant", "AI Agent", "Autonomous X OS"],
  gateLinkage: "سطوح automationLevel در STAGE_GATES از همین پنج سطح استخراج شده‌اند."
};
// ============================================================================
// Phase 4 - لوله RAG و اورکسترатор FastAPI (RAG_PIPELINE / FASTAPI_ORCHESTRATOR)
// منبع: XOS_TECH_STACK.knowledgeStack + METADATA_SCHEMA.vectorDb (config.js)
// ============================================================================
const RAG_PIPELINE = {
  docId: "SX-XOS-RAG-PIPELINE-v1.0",
  nameEn: "Knowledge Retrieval (RAG) Pipeline",
  nameFa: "لوله بازیابی دانش برای پاسخ‌های بومی X OS",
  vectorStore: {
    production: "pgvector (افزونه PostgreSQL / Supabase)",
    repository: "Chroma - collection: xstudio_knowledge (مقدار web/server/config.js)",
    embeddingModel: "Xenova/bge-m3",
    dimensions: 1024
  },
  steps: [
    { order: 1, key: "ingest",   nameEn: "Raw Files / Text",      nameFa: "ورود اسناد خام (SOP، Prompt، گزارش، درس‌آموخته)" },
    { order: 2, key: "chunking", nameEn: "Chunking & Metadata",   nameFa: "خردسازی استاندارد و افزودن متادیتای ۴گانه (operational / knowledge / contextual / governance)" },
    { order: 3, key: "embed",    nameEn: "Embeddings",            nameFa: "بردارسازی با مدل bge-m3" },
    { order: 4, key: "store",    nameEn: "Vector DB",             nameFa: "ذخیره بردار + متادیتا در پایگاه برداری" },
    { order: 5, key: "retrieve", nameEn: "RAG Engine Retrieval",  nameFa: "بازیابی معنایی بر اساس پرسش کاربر/ایجنت" },
    { order: 6, key: "generate", nameEn: "AI Agents / User",      nameFa: "پاسخ‌دهی استنادی به عامل‌های هوشمند یا کاربر" }
  ],
  chunkingPolicy: "تمامی اسناد، رویه‌های SOP، پرامپت‌ها و گزارش‌های دیسکاوری به قطعات متنی استاندارد خرد می‌شوند.",
  guardrail: "پاسخ بدون هواینده‌سازی؛ هر ادعا باید به رکورد بازیابی‌شده از Vector DB استناد دهد.",
  feedsAgents: ["AGT-QA-001", "AGT-PROP-001", "AGT-KNOW-001"]
};

const FASTAPI_ORCHESTRATOR = {
  docId: "SX-XOS-FASTAPI-ORCHESTRATOR-v1.0",
  nameEn: "FastAPI AI Orchestrator Service",
  nameFa: "سرویس اورکستراسیون FastAPI لایه هوش X OS",
  role: "واسط سبک و ناهمگام بین X OS (Express) و مدل‌های AI: صف‌بندی نوبت‌ها، فراخوانی Embedding/Generation، بازگشت نتایج با ارجاع شناسه یکتا.",
  framework: { name: "FastAPI", language: "Python 3.11+", server: "Uvicorn", containers: "Docker" },
  interfaces: [
    { method: "POST", path: "/ai/embed",       nameFa: "بردارسازی دسته‌ای اسناد خردشده", auth: "Service JWT" },
    { method: "POST", path: "/ai/generate",    nameFa: "تولید خروجی (تصویر/متن/کپشن) در صف", auth: "Service JWT + Redis Queue" },
    { method: "POST", path: "/ai/rag/query",   nameFa: "پرسش-و-پاسخ استنادی روی Vector DB", auth: "Service JWT" },
    { method: "GET",  path: "/ai/jobs/{id}",   nameFa: "وضعیت نوبت اجرا", auth: "Service JWT" },
    { method: "GET",  path: "/health",         nameFa: "سلامت سرویس", auth: "-" }
  ],
  bindings: {
    queue: "Redis (Pub/Sub) - نوبت‌دهی نسل محتوا",
    rdbms: "PostgreSQL + Supabase - احراز هویت و داده ساختاریافته",
    vectorDb: "pgvector / Chroma - بازیابی دانش",
    objectStorage: "Cloud Object Storage - آرشیو دارایی‌های خام و Master",
    gateway: "Cloudflare + JWT + TLS - ورودی امن"
  },
  orchestrationPattern: "Express (سیاست‌گذاری دامنه) → Redis Queue → FastAPI (اجرا) → callback با Universal ID → Gate/QA طبق STAGE_GATES",
  maturityTags: { mvp: "MVP-NOW: صف تولید + فراخوانی Embedding", phase2: "PHASE-2: عامل‌های نیمه‌خودکار", phase3: "PHASE-3: اورکستراسیون چندعاملی" }
};
// X OS Tech Stack - سند فنی بک‌اند، پایگاه داده و زیرساخت هوش
// (SX-XOS-TECH-BACKEND-v1.0 - Single Source of Truth اجرایی)
// ============================================================================

const XOS_TECH_STACK = {
  docId: "SX-XOS-TECH-BACKEND-v1.0",
  nameEn: "X OS Backend, Database & AI Infrastructure Architecture",
  nameFa: "معماری بک‌اند، پایگاه داده و زیرساخت هوش سامانه‌عامل X OS",
  status: "Single Source of Truth (SSOT) - سند مرجع واحد اجرایی",
  ssotPrinciple: "پایگاه داده X OS بر اساس اصل منبع حقیقت واحد طراحی شده است؛ هر داده تنها یک مرجع رسمی دارد و تمامی موجودیت‌ها به‌صورت داده‌های ساختاریافته به یکدیگر متصل هستند.",
  infrastructureStack: [
    { component: "Primary RDBMS", nameFa: "پایگاه داده اصلی", tech: "PostgreSQL + Supabase", purpose: "مدیریت داده‌های ساختاریافته و احراز هویت" },
    { component: "Vector Database", nameFa: "ذخیره‌سازی برداری", tech: "pgvector (افزونه PostgreSQL / Supabase)", purpose: "ذخیره و بازیابی بردارها (Embeddings)" },
    { component: "Object Storage", nameFa: "ذخیره‌سازی فایل", tech: "Cloud Object Storage", purpose: "آرشیو دارایی‌های رسانه‌ای خام و Master" },
    { component: "Cache & Message Queue", nameFa: "کش و صف پیام", tech: "Redis (Pub/Sub)", purpose: "مدیریت کش داده‌ها و صف‌های نوبت‌دهی" },
    { component: "API Gateway & Security", nameFa: "امنیت و گذرگاه شبکه", tech: "Cloudflare + JWT + TLS Encryption", purpose: "گذرگاه API، مدیریت توکن‌ها و انکریپشن لایه انتقال" },
    { component: "DevOps & Containerization", nameFa: "کانتینرسازی و استقرار", tech: "Docker + Monitoring", purpose: "استقرار و مانیتورینگ سیستم" }
  ],
  entityRegistry: {
    universalIdSyntax: "[Type]-[Year]-[UniqueCode]",
    entityCodes: [
      { prefix: "CL", entity: "Clients (جدول مشتریان)", example: "CL-2026-001" },
      { prefix: "PRJ", entity: "Projects (جدول پروژه‌ها)", example: "PRJ-2026-054" },
      { prefix: "AST", entity: "Media Assets (جدول دارایی‌های رسانه‌ای)", example: "AST-IMG-00041" },
      { prefix: "PRM", entity: "Prompts (جدول پرامپت‌ها)", example: "PRM-STR-0021" },
      { prefix: "SOP", entity: "SOPs (جدول رویه‌های عملیاتی)", example: "SOP-MKT-015" },
      { prefix: "AGT", entity: "AI Agents (جدول عامل‌های هوش مصنوعی)", example: "AGT-PROPOSAL-001" },
      { prefix: "RSH", entity: "Research & Development (جدول تحقیقات)", example: "RSH-AI-004" }
    ],
    fileNaming: [
      { format: "SX_[Hub]_[Project]_[Type]_v[Version].[ext]", example: "SX_AI_BrandAudit_Report_v1.2.pdf", usage: "فرمت اجرایی عمومی" },
      { format: "[Type]_[Client]_[Project]_[Description]_v[Version].[ext]", example: "IMG_Nike_Campaign01_Hero_v03.png", usage: "فرمت ساختاریافته داده" }
    ],
    entityGraph: [
      "Client → Brand → Campaign → Media Asset",
      "Client → Contract",
      "Brand → Strategy → Storyboard → SOP Reference → Lessons Learned",
      "Campaign → Prompt & Model"
    ]
  },
  knowledgeStack: {
    nameEn: "Knowledge & Vector Stack",
    nameFa: "لایه حافظه برداری، گراف دانش و موتور RAG",
    pipeline: ["Raw Files / Text", "Chunking & Metadata", "Embeddings (OpenAI)", "Vector DB (pgvector)", "RAG Engine Retrieval", "AI Agents / User"],
    chunking: "تمامی اسناد، رویه‌های SOP، پرامپت‌ها و گزارش‌های دیسکاوری به قطعات متنی استاندارد خرد می‌شوند.",
    embeddings: "قطعات متنی با مدل‌های Embedding به بردار تبدیل و همراه متادیتای ۴گانه در جدول برداری pgvector ذخیره می‌شوند.",
    knowledgeGraph: "ارتباط معنایی رکوردها توسط گراف دانش برقرار می‌شود؛ نشان می‌دهد هر دارایی حاصل کدام پرامپت، بر اساس کدام SOP، متعلق به کدام کمپین و در خدمت کدام هدف کسب‌وکار بوده است.",
    ragEngine: "موتور RAG با جست‌وجوی معنایی (Semantic Search)، دقیق‌ترین دانش و متادیتای مرتبط را به‌عنوان Context به مدل هوش مصنوعی تزریق می‌کند؛ مکانیزم پاسخ‌دهی بومی و حذف توهم (Zero-Hallucination) را تضمین می‌کند."
  },
  engineDbInteraction: "موتورهای ۱۲گانه به‌صورت کارهای پیش‌زمینه (Background Jobs) یا سرویس‌های رویدادمحور (Event-Driven Services) ورودی‌های پایگاه داده را خوانده و خروجی‌های تحلیلی را در جداول Insights و Analytics ذخیره می‌کنند.",
  agentOrchestrator: {
    nameEn: "Agent Orchestrator Service",
    responsibilities: [
      "هماهنگی چرخه کار میان عامل‌ها (مثلاً ارسال خروجی Strategy Agent به Creative Agent و سپس QA Agent)",
      "کنترل توکن‌ها",
      "مدیریت حافظه مشترک (Shared Memory)"
    ]
  },
  security: {
    dataClassification: [
      { level: "Public", scope: "اطلاقات قابل انتشار عمومی و وب‌سایت" },
      { level: "Internal", scope: "داده‌های عملیاتی داخلی، SOPها و پرامپت‌پک‌های عمومی" },
      { level: "Confidential", scope: "اسرار مشتریان، بریف‌های اختصاصی، گزارش‌های مالی و فایل‌های نهایی پیش از انتشار" },
      { level: "Restricted", scope: "کدهای منبع، کدهای امنیتی سیستم، فرمول‌های ارکستراتور و داده‌های بسیار حساس مدیریتی" }
    ],
    aiDataInjectionRule: "داده‌های دارای سطح محرمانگی Confidential و Restricted هرگز بدون انکریپشن، گمنام‌سازی (Anonymization) و اخذ مجوز صریح، جهت آموزش یا پردازش در سرویس‌ها و مدل‌های ابری عمومی استفاده نمی‌شوند.",
    xIpPolicy: "تمامی SOPها، فرمول‌های پرامپت، کدهای عامل‌های هوشمند، جداول متادیتا و کدهای بک‌اند نرم‌افزار، مالکیت فکری انحصاری X Studio (X IP) هستند و سطح دسترسی مجریان و سرویس‌ها بر اساس جدول RACI کنترل می‌شود."
  },
  bootstrapRoadmap: {
    nameEn: "Operational Steps to Start X OS Backend Development",
    nameFa: "گام‌های عملیاتی پیشنهادی جهت شروع توسعه بک‌اند X OS",
    steps: [
      {
        order: 1,
        nameFa: "طراحی اسکریپت‌های اولیه SQL (Migration Scripts)",
        detail: "ساخت جداول اصلی Clients, Projects, Assets, Prompts, SOPs, Metadata و فعال‌سازی افزونه pgvector روی PostgreSQL / Supabase"
      },
      {
        order: 2,
        nameFa: "پیاده‌سازی API Gateway و احراز هویت",
        detail: "پیاده‌سازی سرویس‌های اولیه JWT، سطوح دسترسی ۴گانه و سیستم لاگینگ"
      },
      {
        order: 3,
        nameFa: "توسعه سرویس خط‌لوله RAG Engine",
        detail: "نگارش کدهای NodeJS / Python جهت خردسازی متون، استخراج Embeddings و بازیابی برداری بر پایه شناسه یکتا"
      },
      {
        order: 4,
        nameFa: "بارگذاری پرامپت سیستمی عامل‌ها (System Prompts)",
        detail: "تنظیم کدهای اولیه AGT-PROPOSAL-001 و AGT-QA-001 در سرویس Agent Orchestrator"
      }
    ]
  }
};

// ============================================================================
// X OS Dashboard Model - مدل داشبورد مدیریتی (پلتفرم شناختی پایش ۴لایه)
// ============================================================================

const XOS_DASHBOARD_MODEL = {
  nameEn: "X OS Management Dashboard Model",
  nameFa: "مدل داشبورد مدیریتی X OS",
  principle: "داشبورد X OS صرفاً نمایش آمار عددی نیست؛ یک پلتفرم شناختی (Cognitive Platform) است که KPIها را در چند لایه و نمایه مکمل (مالی، عملیاتی، دانشی و تکاملی) پایش می‌کند.",
  kpiOkrLinkage: "OKR جهت حرکت را مشخص می‌کند و KPI میزان موفقیت در مسیر را می‌سنجد؛ نرخ انباشت دانش (Knowledge Compounding) و قابلیت بازاستفاده از دارایی‌ها (Reusability Rate) به‌عنوان شاخص‌های حیاتی پایش می‌شوند.",
  monitoringLayers: [
    {
      key: "performance",
      nameFa: "لایه عملکرد (Performance / Mission)",
      focus: "پایش KPIهای سنتی، میزان تحقق اهداف و همراستایی پروژه‌ها با مأموریت سازمان",
      kpis: ["درآمد", "سود ناخالص", "نرخ بازگشت سرمایه (ROI)", "هزینه جذب مشتری (CAC)", "زمان اجرای پروژه", "نرخ رضایت مشتری"]
    },
    {
      key: "health",
      nameFa: "لایه سلامت سازمانی (Organizational Health)",
      focus: "سنجش پایداری عملیات، تعادل ارگانیسم و شناسایی گلوگاه‌ها و انسدادها",
      kpis: ["کیفیت همکاری بین هاب‌ها", "رضایت ذی‌نفعان", "سلامت تصمیم‌گیری‌ها", "پایش پیش‌بینانه خطرات عملیاتی"]
    },
    {
      key: "learning",
      nameFa: "لایه یادگیری و دانش (Knowledge)",
      focus: "سنجش میزان تبدیل تجربیات عملیاتی به دارایی‌های ماندگار دانشی",
      kpis: ["نرخ تبدیل پروژه به دانش", "میزان استفاده مجدد از دارایی‌ها و SOPها", "رشد کتابخانه‌های پرامپت", "سرعت یادگیری سازمان"]
    },
    {
      key: "evolution",
      nameFa: "لایه تکامل و قابلیت‌ها (Capability)",
      focus: "ارزیابی میزان بلوغ زیرساخت‌ها، اتوماسیون و ارتقای خودکار فرآیندها",
      kpis: ["نرخ بهینه‌سازی فرآیندها", "میزان اتوماسیون تسک‌ها", "بلوغ قابلیت‌های سازمانی", "کیفیت تصمیم‌های هوش مصنوعی"]
    }
  ],
  roleViews: [
    { key: "executive", nameFa: "داشبورد اجرایی مدیریتی (CEO View)", focus: "تصویر کلان وضعیت مالی، نرخ رشد، سلامت کل ارگانیسم، ROI و هشدارهای پیش‌بینانه موتور تصمیم‌ساز (Decision Engine)" },
    { key: "marketing", nameFa: "داشبورد بازاریابی و محتوا", focus: "پایش عملکرد کمپین‌ها، نرخ درگیری (Engagement)، نرخ کلیک (CTR)، Reach، وضعیت انتشار تقویم تحریریه و کیفیت خروجی‌ها" },
    { key: "production", nameFa: "داشبورد عملیاتی و تولید", focus: "پایش پروژه‌های فعال، تخصیص منابع، ظرفیت تولید (Production Capacity) و کارت امتیازی ارزیابی کیفیت (Quality Scorecard)" }
  ]
};

/** ساخت بسته کامل معماری کلان اکوسیستم X Studio (تخصیص بدون timestamp برای قطعیت خروجی) */
function buildXosPackage() {
  return {
    version: XOS_VERSION,
    system: "X OS",
    layers: [
      { index: 1, key: "workflow", nameFa: "معماری چرخه عملیات تولید", nameEn: "X OS Production Workflows", endpoint: "/api/os/workflow" },
      { index: 2, key: "agents", nameFa: "ماتریس توری عاملیت‌های هوشمند", nameEn: "X OS Agent Mesh Architecture", endpoint: "/api/os/agents" },
      { index: 3, key: "promptStandard", nameFa: "فرمول پرامپت‌نویسی استاندارد سازمانی", nameEn: "Enterprise Prompt Engineering Standard", endpoint: "/api/os/prompt-standard" },
      { index: 4, key: "qa", nameFa: "نظام کنترل کیفیت ۴ لایه‌ای و دروازه‌های تأیید", nameEn: "QA Scorecard & Stage Gates", endpoint: "/api/os/qa-framework" },
      { index: 5, key: "metadata", nameFa: "معماری متادیتای ۴گانه و شناسه یکتا", nameEn: "Enterprise Metadata Schema & Universal ID", endpoint: "/api/os/metadata-schema" }
    ],
    workflow: XOS_WORKFLOW,
    agents: XOS_AGENTS,
    sops: XOS_SOPS,
    promptStandard: PROMPT_STANDARD,
    qa: { scorecard: QA_FRAMEWORK, stageGates: STAGE_GATES },
    kpiFramework: XOS_KPI_FRAMEWORK,
    agenticAnalysis: AGENTIC_KPI_FRAMEWORK,
    agentSystemPrompts: AGENT_SYSTEM_PROMPTS,
    mediaArchitectureLayers: MEDIA_ARCHITECTURE_LAYERS,
    proposalBlueprint: PROPOSAL_BLUEPRINT_SECTIONS,
    proposalPipeline: PROPOSAL_ENGINEERING_PIPELINE,
    simulationCases: XOS_SIMULATION_CASES,
    interactionArchitecture: XOS_INTERACTION_ARCHITECTURE,
    techStack: XOS_TECH_STACK,
    dashboardModel: XOS_DASHBOARD_MODEL,
    metadata: METADATA_SCHEMA,
    sixLayers: XOS_SIX_LAYERS,
    intelligenceEngines: X_INTELLIGENCE_ENGINES,
    hubs: BUSINESS_HUBS_DIRECTORY,
    revenueModel: REVENUE_ENGINES_MODEL,
    idStandards: ID_STANDARDS,
    dbInit: DB_INIT_SCRIPT,
    mediaAssetsDdl: MEDIA_ASSETS_DDL,
    dbTriggers: DB_TRIGGERS,
    universalIdGenerator: UNIVERSAL_ID_GENERATOR,
    workflowMatrix: WORKFLOW_MATRIX,
    automationMap: AUTOMATION_MAP,
    ragPipeline: RAG_PIPELINE,
    fastapiOrchestrator: FASTAPI_ORCHESTRATOR,
    documentation: {
      volumes: [
        { vol: 1, id: "SX-VOL1-MASTER", title: "قانون اساسی، هویت و ارزش‌ها" },
        { vol: 2, id: "SX-VOL2-MASTER", title: "معماری کلان و هاب‌های ۸گانه" },
        { vol: 3, id: "SX-VOL3-MASTER", title: "سیستم عملیات و SOPها" },
        { vol: 4, id: "SX-VOL4-MASTER", title: "سامانه‌عامل X OS و هوش مصنوعی" },
        { vol: 5, id: "SX-VOL5-MASTER", title: "مدل کسب‌وکار و کاتالوگ خدمات" },
        { vol: 6, id: "SX-APP-MASTER", title: "پیوست‌ها، چک‌لیست‌ها و اسناد فنی" }
      ],
      glossary: {
        COOS: "سامانه‌عامل سازمانی آگاه",
        X_OS: "سامانه‌عامل اختصاصی مدیریت داده و فرآیند",
        QA_Scorecard: "کارت امتیازی ۴ لایه‌ای کیفیت",
        Agent_Mesh: "شبکه تعاملی عامل‌های هوشمند",
        RAG: "موتور بازیابی متصل برای دانش بومی"
      }
    },
  };
}

module.exports = {
  XOS_VERSION,
  XOS_WORKFLOW,
  XOS_AGENTS,
  XOS_SOPS,
  PROMPT_STANDARD,
  QA_FRAMEWORK,
  STAGE_GATES,
  XOS_KPI_FRAMEWORK,
  AGENTIC_KPI_FRAMEWORK,
  AGENT_SYSTEM_PROMPTS,
  MEDIA_ARCHITECTURE_LAYERS,
  PROPOSAL_BLUEPRINT_SECTIONS,
  PROPOSAL_ENGINEERING_PIPELINE,
  XOS_SIMULATION_CASES,
  X_INTELLIGENCE_ENGINES,
  XOS_INTERACTION_ARCHITECTURE,
  XOS_TECH_STACK,
  XOS_DASHBOARD_MODEL,
  METADATA_SCHEMA,
  XOS_SIX_LAYERS,
  BUSINESS_HUBS_DIRECTORY,
  REVENUE_ENGINES_MODEL,
  ID_STANDARDS,
  DB_INIT_SCRIPT,
  MEDIA_ASSETS_DDL,
  DB_TRIGGERS,
  UNIVERSAL_ID_GENERATOR,
  validateXosId,
  WORKFLOW_MATRIX,
  AUTOMATION_MAP,
  RAG_PIPELINE,
  FASTAPI_ORCHESTRATOR,
  computeQaScore,
  generateXosId,
  findCoreAgent,
  buildXosPackage
};










