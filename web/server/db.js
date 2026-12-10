// @ts-nocheck
const fs = require('fs');
const path = require('path');
const { buildXosPackage, generateXosId } = require('./xosArchitecture');
const config = require('./config');

class XStudioDatabase {
  constructor() {
    // MD docs live in the workspace-level `Scripts/` directory (88 files),
    // aligned with ai-studio-web's documentLoader.resolveMdDirectory().
    this.mdDirectory = path.resolve(__dirname, '../../Scripts');
    this.dataDirectory = path.resolve(__dirname, '../data');
    // Store location is overridable so ephemeral runs (automated tests, CI,
    // throwaway demos) can NEVER write into the tracked, live platform database
    // at `web/data/store.json`.
    //   DB_FILE_PATH=<path>   — relative paths resolve against `web/`;
    //                           absolute paths win (see path.resolve).
    // The default keeps resolving to exactly the same file as before.
    // See PROJECT_DEVELOPMENT_REPORT.md §5 (R1-2).
    const configuredPath = config.database && config.database.filePath;
    this.storageFile = configuredPath
      ? path.resolve(__dirname, '..', configuredPath)
      : path.join(this.dataDirectory, 'store.json');

    if (!fs.existsSync(this.dataDirectory)) {
      fs.mkdirSync(this.dataDirectory, { recursive: true });
    }
    // When DB_FILE_PATH points somewhere new, the parent directory may not exist.
    const storageDirectory = path.dirname(this.storageFile);
    if (!fs.existsSync(storageDirectory)) {
      fs.mkdirSync(storageDirectory, { recursive: true });
    }

    // Account records (bcrypt password hashes) are kept in a SEPARATE, gitignored
    // file next to the store instead of inside the tracked platform database —
    // credential material must never be committed. Persisting them here (rather
    // than dropping them) keeps `POST /api/auth/register` durable across restarts.
    // The path follows the store file, so hermetic test runs stay hermetic.
    // See PROJECT_DEVELOPMENT_REPORT.md §5 (P2-1).
    this.usersFile = process.env.DB_USERS_FILE_PATH
      ? path.resolve(__dirname, '..', process.env.DB_USERS_FILE_PATH)
      : path.join(storageDirectory, 'users.json');
    const usersDirectory = path.dirname(this.usersFile);
    if (!fs.existsSync(usersDirectory)) {
      fs.mkdirSync(usersDirectory, { recursive: true });
    }

    this.data = {
      leads: [],
      projects: [],
      hubs: [],
      services: [],
      agents: [],
      sops: [],
      prompts: [],
      documents: [],
      cms_schemas: [],
      cms_records: [],
      cms_media: [],
      contracts: [],
      satisfaction_surveys: [],
      invoices: [],
      team: [],
      nexus_partners: [],
      vendors: [],
      okrs: [],
      audit_logs: [],
      settings: {
        companyName: "Studio X",
        brandPromise: "From Idea to Impact | از ایده تا اجرا",
        founder: "Peyman Joudi / پیمان جودی",
        copyright: "Copyright © 2026 Studio X. All rights reserved.",
        // Overridable so the shared org passkey is never baked into the
        // committed JSON database. The fallback below is a DEV-ONLY default
        // for freshly created stores — set XSTUDIO_DEFAULT_PASSKEY in env,
        // or rotate settings.defaultPasskey in the live (untracked) store.json.
        // See PROJECT_DEVELOPMENT_REPORT.md §5 (P2-1).
        defaultPasskey: process.env.XSTUDIO_DEFAULT_PASSKEY || "dev-passkey",
        currency: "IRR / USD",
        activeLanguage: "fa",
        siteModules: {
          blog: true,
          portfolio: true,
          store: true,
          nexus: true,
          venture: true,
          academy: true,
          knowledge: true,
          network: true
        },
        sliders: [
          {
            id: "slide-1",
            title: "از ایده تا اجرا | From Idea to Impact",
            subtitle: "اکوسیستم رسانه و هوش مصنوعی استودیو ایکس",
            image: "/img/hero-bg.jpg",
            order: 1,
            active: true
          }
        ],
        heroImage: "/img/hero-bg.jpg"
      }
    };

    this.init();
  }

  init() {
    this.loadInitialSeeds();
    this.loadXosArchitecture();
    this.indexMarkdownDocuments();
    this.loadPersistedData();
  }

  // X OS 5-Layer Enterprise Architecture Package — canonical seed (re-seeded on
  // every boot; excluded from persistence, see save()).
  loadXosArchitecture() {
    this.data.xos = buildXosPackage();
  }

  // Universal ID generator — SX-[Type]-[Domain]-[Year]-[ID]
  generateUniversalId(type, domain, seq, options = {}) {
    return generateXosId(type, domain, seq, options);
  }

  loadInitialSeeds() {
    // 8 Hubs + Intelligence Layer + Ecosystem
    this.data.hubs = [
      {
        id: "hub-architectury",
        code: "X-ARC",
        nameFa: "معماری برند و راهبرد (X Architectury)",
        nameEn: "X Architectury",
        domain: "استراتژی و معماری کلان برند",
        description: "تحلیل برند، موقعیت‌یابی (Positioning)، نام‌گذاری، معماری هویت و استراتژی بازاریابی و محتوا.",
        services: ["Brand Strategy", "Market Positioning", "Naming & Architecture", "Content Strategy", "Marketing Architecture"],
        leadAgent: "Architect Agent",
        color: "#FF6B00",
        activeProjects: 4
      },
      {
        id: "hub-creative",
        code: "X-CRE",
        nameFa: "خلاقیت و کمپین (X Creative)",
        nameEn: "X Creative",
        domain: "ایده‌پردازی خلاق و جهت‌دهی هنری",
        description: "کارگردانی خلاقیت، طراحی کمپین‌های جامع ۳۶۰ درجه، هدایت هنری و کپی‌رایتینگ سطح یک.",
        services: ["Creative Direction", "360° Campaign Design", "Art Direction", "Copywriting & Storytelling"],
        leadAgent: "Creative Agent",
        color: "#00E5FF",
        activeProjects: 6
      },
      {
        id: "hub-media",
        code: "X-MED",
        nameFa: "رسانه و توزیع ارگانیک (X Media)",
        nameEn: "X Media",
        domain: "تولید محتوا و توزیع در شبکه‌های اجتماعی",
        description: "بازاریابی محتوایی، تقویم انتشار، پادکست، یوتیوب، اینستاگرام و مهندسی وایرال.",
        services: ["Content Marketing", "Social Media Management", "Podcast & Video Cast", "Content Distribution Engine"],
        leadAgent: "Media Agent",
        color: "#10B981",
        activeProjects: 8
      },
      {
        id: "hub-production",
        code: "X-PRO",
        nameFa: "تولید و پس‌تولید رسانه (X Production)",
        nameEn: "X Production",
        domain: "فیلم‌برداری، موشن، تدوین، CGI و صوت",
        description: "تولید تیزرهای سینمایی، مستند، موشن گرافیک دوبعدی و سه‌بعدی، تدوین پیشرفته و لایو استریم.",
        services: ["Cinematography & Photography", "Motion Graphics (2D/3D)", "High-End Video Editing", "CGI & Visual Effects", "Sound Design"],
        leadAgent: "Production Agent",
        color: "#F59E0B",
        activeProjects: 5
      },
      {
        id: "hub-digital",
        code: "X-DIG",
        nameFa: "تجربه دیجیتال و وب (X Digital)",
        nameEn: "X Digital",
        domain: "توسعه وب‌سایت، UI/UX، سئو و پلتفرم",
        description: "طراحی رابط و تجربه کاربری (UI/UX)، وب‌اپلیکیشن‌های پیشرفته، لندینگ پیج‌های تعاملی و سئو تخصصی.",
        services: ["Custom Web Applications", "Interactive Landing Pages", "UI/UX System Design", "Enterprise SEO Architecture"],
        leadAgent: "Tech Lead Agent",
        color: "#6366F1",
        activeProjects: 7
      },
      {
        id: "hub-experience",
        code: "X-EXP",
        nameFa: "رویداد و تجربه حضوری (X Experience)",
        nameEn: "X Experience",
        domain: "طراحی رویداد، نمایشگاه و تجربه تعاملی",
        description: "کارگردانی رویدادهای زنده، غرفه‌سازی و فضاسازی مفهومی، رویدادهای هایبرید و تعاملی.",
        services: ["Event Architecture & Production", "Exhibition & Booth Experience", "Hybrid Conferences", "Interactive Brand Spaces"],
        leadAgent: "Experience Agent",
        color: "#EC4899",
        activeProjects: 3
      },
      {
        id: "hub-advertising",
        code: "X-ADV",
        nameFa: "تبلیغات پولی و رشد (X Advertising)",
        nameEn: "X Advertising",
        domain: "خرید رسانه، پرفورمنس مارکتینگ و اینفلوئنسر",
        description: "کمپین‌های عملکردی دیجیتال، تبلیغات محیطی (OOH)، همکاری با اینفلوئنسرها و بهینه‌سازی نرخ تبدیل (CRO).",
        services: ["Performance Advertising", "Influencer Strategy & Matchmaking", "Media Buying & OOH", "Conversion Rate Optimization"],
        leadAgent: "Growth Agent",
        color: "#8B5CF6",
        activeProjects: 5
      },
      {
        id: "hub-ai-lab",
        code: "X-AIL",
        nameFa: "آزمایشگاه هوش مصنوعی (X AI Lab)",
        nameEn: "X AI Lab",
        domain: "تحقیق، نوآوری هوش مصنوعی و Media OS",
        description: "تولید فیلم و تصویر با هوش مصنوعی (Midjourney, Runway, Flux, Higgsfield)، توسعه ایجنت‌های تخصصی و هسته Media OS.",
        services: ["Generative AI Video & Visuals", "Custom AI Agent Mesh", "AI Workflow Automation", "Media OS Core Modules"],
        leadAgent: "AI Lead Agent",
        color: "#14B8A6",
        activeProjects: 9
      }
    ];

    // 5 Service Families Catalog
    this.data.services = [
      {
        id: "srv-fam-strategy",
        familyFa: "خدمات راهبردی و معماری",
        familyEn: "Strategy & Architecture Services",
        tagline: "معماری قبل از اجرا — جلوگیری از هدررفت منابع",
        packages: [
          { name: "Brand & Market Diagnostic", sla: "۱۰ روز کاری", deliverables: "گزارش وضعیت، ماتریس SWOT، نقشه فرصت‌ها" },
          { name: "Brand Architecture Blueprint", sla: "۱۴ روز کاری", deliverables: "سند هویت برند، جایگاه‌یابی، ماتریکس پیام" },
          { name: "Omnichannel Content Strategy", sla: "۷ روز کاری", deliverables: "تقویم محتوایی ۹۰ روزه، پیلارها و راهنمای لحن" }
        ]
      },
      {
        id: "srv-fam-creative",
        familyFa: "خدمات خلاقیت و هویت بصری",
        familyEn: "Creative & Identity Services",
        tagline: "تبدیل استراتژی به روایتی چشم‌نواز و فراموش‌نشدنی",
        packages: [
          { name: "Corporate Identity System", sla: "۱۴ روز کاری", deliverables: "لوگوتایپ، دیزاین سیستم، برَند بوک تعاملی" },
          { name: "360° Creative Campaign Kit", sla: "۱۲ روز کاری", deliverables: "کانسپت جامع، کی‌ویژوال‌ها، سناریوهای ویدئویی" },
          { name: "Editorial & Copywriting Suite", sla: "۵ روز کاری", deliverables: "متون لندینگ، کپی تبلیغاتی، شعار سازمانی" }
        ]
      },
      {
        id: "srv-fam-production",
        familyFa: "خدمات تولید رسانه و محتوا",
        familyEn: "Media Production Suite",
        tagline: "استاندارد سینمایی در ترکیب با سرعت ابزارهای نسل جدید",
        packages: [
          { name: "Commercial & Mood Film", sla: "۱۵ روز کاری", deliverables: "فیلم صنعتی/تبلیغاتی، تدوین مستر 4K، تصحیح رنگ و صدا" },
          { name: "High-Volume Social Video Engine", sla: "ماهانه", deliverables: "۲۰ ریلز/تیک‌تاک اختصاصی با تدوین داینامیک و کاور" },
          { name: "3D Motion & CGI Visuals", sla: "۱۰ روز کاری", deliverables: "رندرهای سه‌بعدی محصول، موشن گرافیک معرفی محصول" }
        ]
      },
      {
        id: "srv-fam-growth",
        familyFa: "خدمات رشد، توزیع و تعامل",
        familyEn: "Growth & Distribution Services",
        tagline: "رساندن پیام درست به مخاطب هدف با بالاترین بازدهی",
        packages: [
          { name: "Full-Funnel Paid Media Campaign", sla: "پیوسته", deliverables: "مدیریت ادز، تست A/B، داشبورد گزارش لحظه‌ای ROI" },
          { name: "Influencer Cohort Activation", sla: "۱۰ روز کاری", deliverables: "انتخاب هوشمند سفیران برند، نظارت بر سناریو و انتشار" },
          { name: "SEO & Growth Platform Setup", sla: "۲۱ روز کاری", deliverables: "سئو تکنیکال، معماری ساختار صفحات، کلاستر محتوا" }
        ]
      },
      {
        id: "srv-fam-intelligence",
        familyFa: "خدمات هوشمندی و هوش مصنوعی",
        familyEn: "AI & Intelligence Services",
        tagline: "تبدیل سازمان سنتی به ارگانیسم هوشمند و AI-Native",
        packages: [
          { name: "Custom AI Agent Workflow Deployment", sla: "۱۴ روز کاری", deliverables: "ایجنت‌های خودکار کپی‌رایت، تحلیل داده و گزارش‌گیری" },
          { name: "X OS Workspace Integration", sla: "۷ روز کاری", deliverables: "استقرار پنل سازمانی، اتصال به گراف دانش و آموزش تیم" },
          { name: "AI Video Suite Production", sla: "۵ روز کاری", deliverables: "تیزر کاملاً تولید شده با ابزارهای ژنراتیو سینمایی" }
        ]
      }
    ];

    // 30 Specialized AI Agents Mesh
    this.data.agents = [
      { id: "agt-ceo", name: "CEO / Orchestrator Agent", code: "AGT-01", role: "راهبری کلان و نظارت بر زنجیره خلق ارزش", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-architect", name: "Brand Architect Agent", code: "AGT-02", role: "تحلیل برند، ماتریکس جایگاه‌یابی و طراحی سیستم", engine: "Workflow Engine", status: "active", archetype: "Sage" },
      { id: "agt-creative-dir", name: "Creative Director Agent", code: "AGT-03", role: "توسعه کانسپت‌های خلاق و نظارت بر لحن و کی‌ویژوال", engine: "Experience Engine", status: "active", archetype: "Creator" },
      { id: "agt-copywriter", name: "Copywriting & Story Agent", code: "AGT-04", role: "نگارش داستان برند، سناریونویسی و میکروکپی‌های UI", engine: "Knowledge Engine", status: "active", archetype: "Creator" },
      { id: "agt-art-dir", name: "Art Direction Agent", code: "AGT-05", role: "پالت رنگ، استایل بصری و گایدلاین زیبایی‌شناسی", engine: "Knowledge Engine", status: "active", archetype: "Creator" },
      { id: "agt-prompt-eng", name: "Prompt Engineer Agent", code: "AGT-06", role: "طراحی و بهینه‌سازی پرامپت‌های Midjourney, Runway, Flux", engine: "Intelligence Engine", status: "active", archetype: "Magician" },
      { id: "agt-video-dir", name: "AI Video Production Agent", code: "AGT-07", role: "تولید سناریوهای ژنراتیو، هدایت استوری‌بورد و رندر", engine: "Workflow Engine", status: "active", archetype: "Magician" },
      { id: "agt-motion-des", name: "Motion & CGI Agent", code: "AGT-08", role: "تحلیل ریتم انیمیشن، ترنزیشن‌ها و موشن دیزاین", engine: "Workflow Engine", status: "active", archetype: "Creator" },
      { id: "agt-sound-des", name: "Audio & Voiceover Agent", code: "AGT-09", role: "مهندسی صدا، ساندترک و سینک وویس‌اورهای هوشمند", engine: "Workflow Engine", status: "idle", archetype: "Magician" },
      { id: "agt-web-arch", name: "Web & UX Systems Agent", code: "AGT-10", role: "معماری اطلاعات سایت، دیزاین سیستم و دسترسی‌پذیری", engine: "Workflow Engine", status: "active", archetype: "Sage" },
      { id: "agt-seo-growth", name: "SEO & Semantic Search Agent", code: "AGT-11", role: "تحقیق کلمات کلیدی معنایی، آنالیز SERP و اسکیما", engine: "Intelligence Engine", status: "active", archetype: "Sage" },
      { id: "agt-social-strat", name: "Social Distribution Agent", code: "AGT-12", role: "برنامه‌ریزی تقویم انتشار، تحلیل ترندها و وایرالیتی", engine: "Workflow Engine", status: "active", archetype: "Creator" },
      { id: "agt-ad-perf", name: "Performance Ad Agent", code: "AGT-13", role: "آنالیز بودجه، بهینه‌سازی CPC/CPA و هدف‌گذاری ادز", engine: "Intelligence Engine", status: "active", archetype: "Sage" },
      { id: "agt-market-res", name: "Market Intelligence Agent", code: "AGT-14", role: "رصد رقبا، استخراج ترندهای بازار و تحلیل مخاطب", engine: "Intelligence Engine", status: "active", archetype: "Sage" },
      { id: "agt-brand-audit", name: "Brand Diagnostic Agent", code: "AGT-15", role: "ممیزی ۳۶۰ درجه نقاط تماس برند و ارزیابی هویت", engine: "Intelligence Engine", status: "active", archetype: "Sage" },
      { id: "agt-qa-layer1", name: "QA Brief & Strategy Agent", code: "AGT-16", role: "اعتبارسنجی انطباق پروژه با بریف و اهداف اولیه", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-qa-layer2", name: "QA Brand Tone Agent", code: "AGT-17", role: "کنترل عدم مغایرت با کتابچه برند و اصول لحن", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-qa-layer3", name: "QA Visual Aesthetics Agent", code: "AGT-18", role: "کنترل کیفیت رندرها، کنتراست، فرمت‌ها و رزولوشن", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-qa-layer4", name: "QA Technical Specs Agent", code: "AGT-19", role: "چک‌کردن کدهای وب، زمان لود، فریم‌ریت و بیت‌ریت ویدئو", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-qa-layer5", name: "QA Copy & Grammar Agent", code: "AGT-20", role: "ویراستاری ادبی و فنی فارسی و انگلیسی", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-qa-layer6", name: "QA Legal & IP Agent", code: "AGT-21", role: "بررسی کپی‌رایت، لایسنس فونت‌ها، تصاویر و موسیقی", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-qa-layer7", name: "QA Final Polish Agent", code: "AGT-22", role: "تأییدیه نهایی قبل از بازگشایی Gate تحویل به مشتری", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-client-succ", name: "Client Experience Agent", code: "AGT-23", role: "تله‌متری فیدبک‌ها، سنجش NPS و رفع نقاط اصطکاک", engine: "Experience Engine", status: "active", archetype: "Sage" },
      { id: "agt-knowledge-cap", name: "Knowledge Extraction Agent", code: "AGT-24", role: "تبدیل خروجی پروژه‌ها به درس‌آموخته، SOP و پرامپت", engine: "Knowledge Engine", status: "active", archetype: "Sage" },
      { id: "agt-sop-builder", name: "SOP & Framework Agent", code: "AGT-25", role: "تدوین مستندات فرآیندی استاندارد و فرموله‌سازی", engine: "Knowledge Engine", status: "active", archetype: "Sage" },
      { id: "agt-finance-calc", name: "Financial Controller Agent", code: "AGT-26", role: "محاسبه حاشیه سود پروژه، مدیریت تسویه‌ها و فاکتورها", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-hr-resource", name: "Talent & Capacity Agent", code: "AGT-27", role: "مسیریابی هوشمند تسک‌ها به متخصصان و فریلنسرها", engine: "Workflow Engine", status: "active", archetype: "Sage" },
      { id: "agt-vendor-sla", name: "Vendor & Supply Agent", code: "AGT-28", role: "کنترل کیفیت و زمان‌بندی تأمین‌کنندگان خارجی", engine: "Governance Engine", status: "active", archetype: "Sage" },
      { id: "agt-okr-tracker", name: "Strategy & OKR Agent", code: "AGT-29", role: "سنجش همسویی تسک‌ها با اهداف سه‌ماهه سازمان", engine: "Intelligence Engine", status: "active", archetype: "Sage" },
      { id: "agt-evolution-loop", name: "Continuous Learning Agent", code: "AGT-30", role: "حلقه خودتکاملی سیستم و بازخورد به استراتژی‌های آینده", engine: "Evolution Engine", status: "active", archetype: "Sage" }
    ];

    // Seed Sample Leads
    this.data.leads = [
      {
        id: "lead-1001",
        code: "XST-LEAD-20260818-001",
        clientName: "پژواک تکنولوژی (Pezhwak Tech)",
        contactPerson: "مهندس رضوانی",
        email: "rezvani@pezhwak.ai",
        phone: "+989123456789",
        projectTitle: "طراحی هویت برند ۳۶۰ و ساخت وب‌اپلیکیشن معرفی پلتفرم AI",
        selectedHubs: ["X Architectury", "X Digital", "X AI Lab"],
        budgetTier: "Premium (۱۵۰ تا ۳۰۰ میلیون تومان)",
        urgency: "فوری (تحویل ۳۰ روزه)",
        status: "Qualified",
        score: 94,
        notes: "لید باکیفیت از طریق معرفی شبکه شرکای Studio X. آماده عقد قرارداد.",
        createdAt: "2026-08-18T05:00:00Z"
      },
      {
        id: "lead-1002",
        code: "XST-LEAD-20260818-002",
        clientName: "هلدینگ تجاری کارن (Karen Holding)",
        contactPerson: "خانم دکتر شمس",
        email: "shams@karengroup.com",
        phone: "+989129876543",
        projectTitle: "تولید فیلم سینمایی صنعتی و راه‌اندازی کمپین تبلیغاتی محیطی و دیجیتال",
        selectedHubs: ["X Creative", "X Production", "X Advertising"],
        budgetTier: "Enterprise (بالای ۵۰۰ میلیون تومان)",
        urgency: "معمولی (۶۰ روزه)",
        status: "Proposal Sent",
        score: 88,
        notes: "پروپوزال ارسال شده و در انتظار جلسه بازبینی Gate 1.",
        createdAt: "2026-08-17T14:30:00Z"
      }
    ];

    // Seed Sample 15-Phase Projects
    this.data.projects = [
      {
        id: "prj-8801",
        code: "XST-PRJ-20260818-8801",
        title: "ری‌برندینگ و استقرار Media OS برای هلدینگ آریا",
        client: "Aria Media Group",
        hubId: "hub-architectury",
        currentPhaseIndex: 4,
        currentPhaseName: "Phase 4 — Creative Planning",
        track: "TRACK C — STRATEGY",
        progress: 42,
        budget: "۳۲۰,۰۰۰,۰۰۰ تومان",
        assignedTeam: ["پیمان جودی (Lead)", "Brand Architect Agent", "Creative Director Agent"],
        stageGates: [
          { gate: 1, name: "Discovery Approval", status: "passed", approvedBy: "CEO", date: "2026-08-10" },
          { gate: 2, name: "Strategy & Intelligence Signoff", status: "passed", approvedBy: "Client & Lead", date: "2026-08-14" },
          { gate: 3, name: "Creative Concept Gate", status: "in-review", approvedBy: "Pending", date: "2026-08-19" },
          { gate: 4, name: "Pre-Production Readiness", status: "locked" },
          { gate: 5, name: "Production Wrap", status: "locked" },
          { gate: 6, name: "Post-Production Polish", status: "locked" },
          { gate: 7, name: "7-Layer QA Verification", status: "locked" },
          { gate: 8, name: "Client Acceptance", status: "locked" },
          { gate: 9, name: "Publishing & Launch", status: "locked" },
          { gate: 10, name: "Knowledge Capture & Retrospective", status: "locked" }
        ],
        tasks: [
          { id: "tsk-1", title: "تدوین پرسونای مخاطبان نسل Z", status: "done", assignee: "Research Agent" },
          { id: "tsk-2", title: "طراحی سه کانسپت هویت بصری مدرن", status: "in_progress", assignee: "Creative Director" },
          { id: "tsk-3", title: "آماده‌سازی فایل‌های اسکیما برای ادغام در CMS", status: "todo", assignee: "Tech Lead" }
        ],
        createdAt: "2026-08-01T08:00:00Z"
      },
      {
        id: "prj-8802",
        code: "XST-PRJ-20260818-8802",
        title: "مجموعه تیزرهای AI و پادکست اختصاصی آینده فناوری",
        client: "Nova Frontier Hub",
        hubId: "hub-ai-lab",
        currentPhaseIndex: 7,
        currentPhaseName: "Phase 7 — Post-Production & Sound Design",
        track: "TRACK D — PRODUCTION",
        progress: 68,
        budget: "۱۸۰,۰۰۰,۰۰۰ تومان",
        assignedTeam: ["AI Lead Agent", "Prompt Engineer Agent", "Motion & CGI Agent"],
        stageGates: [
          { gate: 1, name: "Discovery Approval", status: "passed", date: "2026-08-05" },
          { gate: 2, name: "Strategy Signoff", status: "passed", date: "2026-08-08" },
          { gate: 3, name: "Creative Concept Gate", status: "passed", date: "2026-08-11" },
          { gate: 4, name: "Pre-Production Readiness", status: "passed", date: "2026-08-13" },
          { gate: 5, name: "Production Wrap", status: "passed", date: "2026-08-16" },
          { gate: 6, name: "Post-Production Polish", status: "in-review", date: "2026-08-19" },
          { gate: 7, name: "7-Layer QA Verification", status: "pending" },
          { gate: 8, name: "Client Acceptance", status: "locked" },
          { gate: 9, name: "Publishing & Launch", status: "locked" },
          { gate: 10, name: "Knowledge Capture", status: "locked" }
        ],
        tasks: [
          { id: "tsk-10", title: "رندرهای ژنراتیو ویدئویی با مدل Runway Gen-3", status: "done", assignee: "Prompt Engineer" },
          { id: "tsk-11", title: "میکس و مسترینگ صداگذاری فضاساز", status: "in_progress", assignee: "Audio Agent" },
          { id: "tsk-12", title: "کنترل ۷ لایه تضمین کیفیت (QA)", status: "todo", assignee: "QA Mesh" }
        ],
        createdAt: "2026-08-03T10:00:00Z"
      }
    ];

    // Seed Sample OKRs
    this.data.okrs = [
      {
        id: "okr-2026-q3-1",
        objective: "استقرار کامل پلتفرم یکپارچه Studio X Universal Web OS و خودکارسازی چرخه ۱۵ فازی",
        progress: 85,
        quarter: "Q3 2026",
        keyResults: [
          { kr: "تکمیل و تست ۸ موتور اصلی X OS تحت وب", current: 8, target: 8, unit: "Engine", status: "completed" },
          { kr: "ثبت و نمایه‌سازی ۱۰۰٪ اسناد حاکمیتی و SOPها در گراف دانش", current: 86, target: 86, unit: "Doc", status: "completed" },
          { kr: "رسیدن به میانگین زمان تحویل پروژه کمتر از ۱۴ روز", current: 12, target: 14, unit: "Days", status: "on_track" }
        ]
      },
      {
        id: "okr-2026-q3-2",
        objective: "گسترش شبکه نکسوس متخصصان و جذب ۲۰ مشتری وفادار سطح سازمانی",
        progress: 72,
        quarter: "Q3 2026",
        keyResults: [
          { kr: "جذب و اعتبارسنجی ۵۰ همکار فریلنسر متخصص در دایرکتوری Nexus", current: 42, target: 50, unit: "Member", status: "on_track" },
          { kr: "رسیدن به درآمد ماهانه ۱ میلیارد تومان از سه ستون خدمات، پلتفرم و محصولات", current: 850, target: 1000, unit: "Million IRR", status: "on_track" },
          { kr: "کسب شاخص رضایت مشتری (NPS) بالاتر از ۹۰", current: 94, target: 90, unit: "Score", status: "completed" }
        ]
      }
    ];

    // Seed CMS Schemas & Records
    this.data.cms_schemas = [
      {
        id: "schema-article",
        title: "مقالات و یادداشت‌های تخصصی (Articles)",
        slug: "articles",
        fields: [
          { name: "title", label: "عنوان مقاله", type: "string", required: true },
          { name: "slug", label: "اسلاگ آدرس (Slug)", type: "string", required: true },
          { name: "summary", label: "خلاصه مدیریتی", type: "text", required: true },
          { name: "content", label: "متن کامل (Markdown)", type: "markdown", required: true },
          { name: "hub", label: "هاب مرتبط", type: "select", options: ["X Architectury", "X Creative", "X AI Lab", "X Digital"] },
          { name: "author", label: "نویسنده / ایجنت", type: "string", required: true },
          { name: "tags", label: "برچسب‌ها", type: "array" }
        ]
      },
      {
        id: "schema-case-study",
        title: "نمونه پروژه‌ها و کیس‌استادی‌ها (Case Studies)",
        slug: "case-studies",
        fields: [
          { name: "projectName", label: "نام پروژه", type: "string", required: true },
          { name: "client", label: "نام کارفرما", type: "string", required: true },
          { name: "challenge", label: "صورت مسئله و چالش", type: "text", required: true },
          { name: "solution", label: "راهکار معماری Studio X", type: "text", required: true },
          { name: "impact", label: "نتایج ملموس و ارزش خلق‌شده", type: "text", required: true },
          { name: "coverImage", label: "تصویر شاخص", type: "string" }
        ]
      }
    ];
    this.ensureCoreCmsSchemas(); // T-056: register content_brief on fresh seeds

    this.data.cms_records = [
      {
        id: "rec-art-1",
        schemaSlug: "articles",
        title: "معماری پیش از اجرا: چرا سازمان‌ها به Media Operating System نیاز دارند؟",
        slug: "architecture-before-execution-media-os",
        summary: "بررسی تفاوت آژانس‌های سنتی با اکوسیستم‌های یکپارچه دانش‌محور و نقش هوش مصنوعی در پایداری ارزش برند.",
        content: "# معماری پیش از اجرا\n\nسازمان‌های مدرن دیگر با خرید خدمات پراکنده نمی‌توانند رشد پایدار خلق کنند. آنها به یک سیستم‌عامل نیاز دارند که ارتباط میان استراتژی، خلاقیت و فناوری را برقرار سازد...",
        hub: "X Architectury",
        author: "پیمان جودی",
        status: "published",
        createdAt: "2026-08-15"
      },
      {
        id: "rec-art-2",
        schemaSlug: "articles",
        title: "راهنمای عملیاتی چرخه ۱۵ فازی تولید محتوا بر پایه هوش مصنوعی",
        slug: "ai-native-15-phase-workflow-guide",
        summary: "چگونه یک تیم ۲ تا ۴ نفره می‌تواند با مش ۳۰ ایجنت هوشمند، کیفیتی در سطح آژانس‌های بین‌المللی تولید کند.",
        content: "# چرخه ۱۵ فازی Studio X\n\nاز ورود لید تا ثبت درس‌آموخته‌ها، هر فاز دارای دروازه تضمین کیفیت (Stage Gate) است...",
        hub: "X AI Lab",
        author: "AI Lead Agent",
        status: "published",
        createdAt: "2026-08-16"
      }
    ];

    // Seed Sample Team & Freelancers
    this.data.team = [
      { id: "tm-1", name: "پیمان جودی (Peyman Joudi)", role: "بنیان‌گذار و معمار ارشد سیستم (Founder & Principal Architect)", hub: "Core", email: "peyman@xstudio.io", status: "Active" },
      { id: "tm-2", name: "مهندس سهرابی", role: "راهبر ارشد هوش مصنوعی و اتوماسیون (AI Systems Lead)", hub: "X AI Lab", email: "sohrabi@xstudio.io", status: "Active" },
      { id: "tm-3", name: "مریم باقری", role: "کارگردان هنری و دیزاین سیستم (Art Director)", hub: "X Creative", email: "bagheri@xstudio.io", status: "Active" },
      { id: "tm-4", name: "علیرضا کمالی", role: "مدیر تولید و استودیو رسانه (Head of Production)", hub: "X Production", email: "kamali@xstudio.io", status: "Active" }
    ];

    this.data.nexus_partners = [
      { id: "nx-1", name: "استودیو رندرینگ نورا (Nora CGI)", specialty: "3D Visuals & Hyper-realistic Render", rating: 4.9, completedProjects: 14, status: "Verified Partner" },
      { id: "nx-2", name: "تیم صدابرداری و دوبلاژ آوا (Ava Sound)", specialty: "Spatial Audio & Professional Voiceover", rating: 4.8, completedProjects: 9, status: "Verified Partner" },
      { id: "nx-3", name: "آزمایشگاه موشن گرافیک هگزا (Hexa Motion)", specialty: "2D/3D Kinetic Typography & Motion", rating: 5.0, completedProjects: 22, status: "Verified Partner" }
    ];

    // Seed Sample Financials & Invoices
    this.data.invoices = [
      { id: "inv-2026-001", client: "Aria Media Group", amount: 160000000, currency: "IRR", status: "Paid", description: "پیش‌پرداخت ۵۰٪ فازهای ۱ تا ۴ ری‌برندینگ", date: "2026-08-02" },
      { id: "inv-2026-002", client: "Nova Frontier Hub", amount: 90000000, currency: "IRR", status: "Paid", description: "قسط اول تولید تیزرهای هوش مصنوعی و پرامپت استودیو", date: "2026-08-04" },
      { id: "inv-2026-003", client: "Pezhwak Tech", amount: 75000000, currency: "IRR", status: "Pending", description: "پیش‌پرداخت قرارداد طراحی معماری برند و وب‌سایت", date: "2026-08-18" }
    ];

    // Seed foundational SOPs & Prompts
    this.data.sops = [
      { id: "sop-01", code: "SOP-DISC-01", title: "فرآیند اجرای جلسه دیسکاوری و استخراج Project Brief", hub: "X Architectury", gate: "Gate 1", duration: "۹۰ دقیقه", version: "1.2" },
      { id: "sop-02", code: "SOP-PRMT-01", title: "استاندارد فرمولاسیون پرامپت‌های سینمایی Midjourney و Flux", hub: "X AI Lab", gate: "Gate 4", duration: "مستمر", version: "2.0" },
      { id: "sop-03", code: "SOP-QA-7L", title: "چک‌لیست ۷ لایه تضمین کیفیت پیش از تحویل به کارفرما", hub: "Governance", gate: "Gate 7", duration: "۱ روز کاری", version: "1.5" },
      { id: "sop-04", code: "SOP-KNWL-10", title: "مستندسازی درس‌آموخته‌ها و تبدیل پروژه به دارایی فکری", hub: "Knowledge Engine", gate: "Gate 10", duration: "۲ ساعت", version: "1.0" }
    ];

    this.data.prompts = [
      { id: "pmt-01", title: "Cinematic Mood Film Architect", category: "Video / Concept", model: "Runway / Midjourney", promptText: "Hyper-realistic cinematic 8k shot, dark graphite architecture, sleek minimalist lighting, high contrast volumetric shadows, bursted orange neon accents --ar 16:9 --style raw" },
      { id: "pmt-02", title: "Brand Voice & Storytelling Synthesizer", category: "Copywriting", model: "Gemini / Claude", promptText: "Act as the Principal Storytelling Architect for Studio X. Analyze the attached brand brief and generate a 3-act narrative with Sage+Creator persona. Tone: 70% professional, 20% inspiring, 10% bold." },
      { id: "pmt-03", title: "7-Layer QA Automated Inspector", category: "Quality Assurance", model: "Gemini", promptText: "Inspect the deliverable against the 7 QA layers of Studio X (Brief, Brand Tone, Visuals, Tech, Grammar, Legal IP, Final Polish). Output compliance score and red flag bottlenecks." }
    ];
  }

  indexMarkdownDocuments() {
    try {
      if (!fs.existsSync(this.mdDirectory)) {
        console.warn(`[XStudio DB] Markdown directory not found at: ${this.mdDirectory} (expected Scripts/)`);
        return;
      }

      const files = fs.readdirSync(this.mdDirectory);
      this.data.documents = [];

      files.forEach((file) => {
        if (file.endsWith('.md')) {
          const filePath = path.join(this.mdDirectory, file);
          const stats = fs.statSync(filePath);
          const content = fs.readFileSync(filePath, 'utf-8');
          
          // Extract first heading as title
          const titleMatch = content.match(/^#\s+(.+)$/m);
          const title = titleMatch ? titleMatch[1].trim() : file.replace('.md', '');

          // Extract word count and estimated reading time
          const words = content.trim().split(/\s+/).length;
          const readingTimeMin = Math.ceil(words / 200);

          // Infer category
          let category = "General Governance";
          if (file.startsWith("L") || file.includes("Manual")) category = "Enterprise Architecture (L0-L8)";
          else if (file.includes("Master-Document")) category = "Master Documents (12 Parts)";
          else if (file.includes("Brand") || file.includes("Guidelines")) category = "Brand Identity";
          else if (file.includes("AI") || file.includes("Higssfield")) category = "AI Lab & Media OS";
          else if (file.includes("Workflow") || file.includes("Sop") || file.includes("Bible")) category = "Workflows & SOPs";
          else if (file.includes("Investment") || file.includes("CANVAS") || file.includes("Business")) category = "Business & Strategy";

          this.data.documents.push({
            id: `doc-${this.data.documents.length + 1}`,
            filename: file,
            title: title,
            category: category,
            sizeBytes: stats.size,
            wordCount: words,
            readingTimeMin: readingTimeMin,
            updatedAt: stats.mtime.toISOString(),
            contentSnippet: content.slice(0, 350) + "...",
            fullContent: content
          });
        }
      });

      console.log(`[XStudio DB] Successfully indexed ${this.data.documents.length} governance documents into Knowledge Graph.`);
    } catch (err) {
      console.error(`[XStudio DB] Error indexing Markdown documents:`, err);
    }
  }

  loadPersistedData() {
    try {
      // Account records live in a separate, gitignored file (see constructor).
      try {
        if (fs.existsSync(this.usersFile)) {
          const parsedUsers = JSON.parse(fs.readFileSync(this.usersFile, 'utf-8'));
          if (Array.isArray(parsedUsers?.users) && parsedUsers.users.length > 0) {
            this.data.users = parsedUsers.users;
          }
        }
      } catch (usersErr) {
        console.warn(`[XStudio DB] Could not load users file:`, usersErr.message);
      }

      if (fs.existsSync(this.storageFile)) {
        const fileContent = fs.readFileSync(this.storageFile, 'utf-8');
        const parsed = JSON.parse(fileContent);
        
        // Merge stored dynamic state
        if (parsed.leads && parsed.leads.length > 0) this.data.leads = parsed.leads;
        if (parsed.projects && parsed.projects.length > 0) this.data.projects = parsed.projects;
        if (parsed.cms_records && parsed.cms_records.length > 0) this.data.cms_records = parsed.cms_records;
        if (parsed.cms_schemas && parsed.cms_schemas.length > 0) this.data.cms_schemas = parsed.cms_schemas;
        if (parsed.invoices && parsed.invoices.length > 0) this.data.invoices = parsed.invoices;
        if (parsed.cms_media && parsed.cms_media.length > 0) this.data.cms_media = parsed.cms_media;
        if (parsed.contracts && parsed.contracts.length > 0) this.data.contracts = parsed.contracts;
        if (parsed.satisfaction_surveys && parsed.satisfaction_surveys.length > 0) this.data.satisfaction_surveys = parsed.satisfaction_surveys;
        if (parsed.audit_logs && parsed.audit_logs.length > 0) this.data.audit_logs = parsed.audit_logs;
        // Settings: shallow-merge so new defaults (modules, sliders) survive upgrades
        if (parsed.settings && typeof parsed.settings === 'object') {
          this.data.settings = { ...this.data.settings, ...parsed.settings };
        }
      }
      this.ensureCoreCmsSchemas(); // T-056: idempotent merge for pre-existing stores
    } catch (err) {
      console.warn(`[XStudio DB] Could not load persisted data file:`, err.message);
    }
  }

  /**
   * T-056 (Phase 21): guarantee the Content OS `content_brief` schema exists.
   * Idempotent — safe to call after seeding AND after loading a persisted
   * store that predates the schema. Field names mirror
   * `ai-studio-web/src/lib/content/brief.ts` (ContentBrief).
   */
  ensureCoreCmsSchemas() {
    if (!Array.isArray(this.data.cms_schemas)) this.data.cms_schemas = [];
    if (this.data.cms_schemas.some(s => s.slug === 'content_brief')) return;
    this.data.cms_schemas.push({
      id: 'schema-content-brief',
      title: 'بریف تولید محتوا (Content OS)',
      slug: 'content_brief',
      fields: [
        { name: 'hub', label: 'هاب', type: 'select', required: true, options: ['X Media', 'X Brand', 'X Academy', 'X Nexus', 'X Venture', 'X Store', 'X Network'] },
        { name: 'channel', label: 'کانال انتشار', type: 'select', required: true, options: ['وب', 'اینستاگرام', 'لینکدین', 'ایمیل', 'اسکریپت ویدیو', 'کیس استادی', 'پست بلاگ', 'پلی‌بوک داخلی'] },
        { name: 'objective', label: 'هدف محتوا', type: 'text', required: true },
        { name: 'audience', label: 'مخاطب هدف', type: 'string' },
        { name: 'wordLimit', label: 'حداکثر تعداد کلمه', type: 'number' },
        { name: 'tone', label: 'لحن', type: 'select', options: ['رسمی', 'محاوره‌ای', 'انگیزشی', 'آموزشی', 'فروشی'] },
        { name: 'kpi', label: 'KPI موفقیت', type: 'string' },
        { name: 'constraints', label: 'محدودیت‌ها', type: 'array' },
        { name: 'keywords', label: 'کلیدواژه‌های SEO', type: 'array' }
      ]
    });
  }

  save() {
    try {
      // Don't save full text of all 86 MD docs to keep store.json compact.
      // The X OS architecture package is canonical seed data — excluded from persistence.
      // `users` carries bcrypt password hashes: they are written to the separate
      // gitignored `users.json` below (never into this tracked DB file), so
      // credential material cannot be committed.
      // See PROJECT_DEVELOPMENT_REPORT.md §5 (P2-1).
      const { xos, users, ...persistedData } = this.data;
      void xos;
      void users;
      const serializableData = {
        ...persistedData,
        documents: this.data.documents.map(d => ({
          id: d.id,
          filename: d.filename,
          title: d.title,
          category: d.category,
          sizeBytes: d.sizeBytes,
          wordCount: d.wordCount,
          readingTimeMin: d.readingTimeMin,
          updatedAt: d.updatedAt
        }))
      };
      fs.writeFileSync(this.storageFile, JSON.stringify(serializableData, null, 2), 'utf-8');

      // Credentials are persisted to their own gitignored file, never to the
      // tracked platform database. See the constructor and §5 (P2-1).
      if (Array.isArray(this.data.users) && this.data.users.length > 0) {
        fs.writeFileSync(
          this.usersFile,
          JSON.stringify({ users: this.data.users }, null, 2),
          'utf-8'
        );
      }
    } catch (err) {
      console.error(`[XStudio DB] Error saving data store:`, err);
    }
  }

  logAudit(action, actor, details) {
    const logEntry = {
      id: `audit-${Date.now()}-${Math.floor(Math.random() * 1000)}`,
      timestamp: new Date().toISOString(),
      action,
      actor: actor || "System / Admin",
      details,
      status: "Verified"
    };
    this.data.audit_logs.unshift(logEntry);
    if (this.data.audit_logs.length > 100) this.data.audit_logs.pop();
    this.save();
    return logEntry;
  }

  // Cursor & IDE Integration Data Package
  generateCursorDataExport() {
    return {
      manifest: {
        system: "Studio X Universal Content OS",
        version: "2.0.0",
        author: "Peyman Joudi / Studio X",
        exportedAt: new Date().toISOString(),
        singleSourceOfTruth: "Enterprise Information Architecture v1.0",
        stats: {
          governanceDocsCount: this.data.documents.length,
          hubsCount: this.data.hubs.length,
          aiAgentsCount: this.data.agents.length,
          serviceFamiliesCount: this.data.services.length,
          activeProjectsCount: this.data.projects.length,
          sopsCount: this.data.sops.length,
          promptsCount: this.data.prompts.length
        }
      },
      hubs: this.data.hubs,
      serviceCatalog: this.data.services,
      agentMesh: this.data.agents,
      workflowStages: [
        { phase: 0, track: "A — ENTRY", name: "Lead Intake", engine: "Workflow Engine", gate: null },
        { phase: 1, track: "B — RESEARCH", name: "Discovery", engine: "Knowledge Engine", gate: "Gate 1 (Discovery Approval)" },
        { phase: 2, track: "B — RESEARCH", name: "Brand & Market Intelligence", engine: "Intelligence Engine", gate: "Prep Gate 2" },
        { phase: 3, track: "C — STRATEGY", name: "Strategy Formulation", engine: "Workflow Engine", gate: "Gate 2 (Strategy Signoff)" },
        { phase: 4, track: "C — STRATEGY", name: "Creative Planning", engine: "Experience Engine", gate: "Gate 3 (Creative Concept Gate)" },
        { phase: 5, track: "D — PRODUCTION", name: "Pre-Production", engine: "Workflow Engine", gate: "Gate 4 (Pre-Production Readiness)" },
        { phase: 6, track: "D — PRODUCTION", name: "Production (Capture & GenAI)", engine: "Workflow Engine", gate: "Gate 5 (Production Wrap)" },
        { phase: 7, track: "D — PRODUCTION", name: "Post-Production (Edit, Motion, Sound)", engine: "Workflow Engine", gate: "Gate 6 (Post-Production Polish)" },
        { phase: 8, track: "D — PRODUCTION", name: "Quality Assurance (7 Layers)", engine: "Governance Engine", gate: "Gate 7 (QA Signoff)" },
        { phase: 9, track: "D — PRODUCTION", name: "Client Review & Revision", engine: "Experience Engine", gate: "Gate 8 (Client Acceptance)" },
        { phase: 10, track: "D — PRODUCTION", name: "Master Delivery", engine: "Workflow Engine", gate: "Gate 8b (Delivery Signoff)" },
        { phase: 11, track: "D — PRODUCTION", name: "Publishing & Distribution", engine: "Workflow Engine", gate: "Gate 9 (Publishing Gate)" },
        { phase: 12, track: "D — PRODUCTION", name: "Analytics & Telemetry", engine: "Intelligence Engine", gate: null },
        { phase: 13, track: "D — PRODUCTION", name: "Knowledge Capture", engine: "Knowledge Engine", gate: "Gate 10 (Project Close Gate)" },
        { phase: 14, track: "D — PRODUCTION", name: "Continuous Improvement Loop", engine: "Evolution Engine", gate: "Feedback to Track C" }
      ],
      schemas: this.data.cms_schemas,
      records: this.data.cms_records,
      sops: this.data.sops,
      prompts: this.data.prompts,
      xosArchitecture: this.data.xos,
      okrs: this.data.okrs,
      knowledgeGraphSummary: this.data.documents.map(d => ({
        filename: d.filename,
        title: d.title,
        category: d.category,
        wordCount: d.wordCount
      }))
    };
  }
}

const db = new XStudioDatabase();
module.exports = db;
