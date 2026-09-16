'use client';

/**
 * X Studio — Lightweight bilingual (FA/EN) i18n.
 * No new dependency: a zustand store + flat dictionary + `useT()` hook.
 * Usage:
 *   const t = useT();
 *   t('nav.home')              // dictionary hit
 *   t('some.key', 'پیش‌فرض')    // fallback if key missing
 */
import { useCallback } from 'react';
import { create } from 'zustand';

export type Lang = 'fa' | 'en';

interface LangState {
  lang: Lang;
  setLang: (l: Lang) => void;
  toggle: () => void;
}

const STORAGE_KEY = 'xstudio-lang';

function initialLang(): Lang {
  if (typeof window === 'undefined') return 'fa';
  return window.localStorage.getItem(STORAGE_KEY) === 'en' ? 'en' : 'fa';
}

export const useLang = create<LangState>((set, get) => ({
  lang: initialLang(),
  setLang: (l) => {
    if (typeof window !== 'undefined') {
      window.localStorage.setItem(STORAGE_KEY, l);
      document.documentElement.lang = l;
      document.documentElement.dir = l === 'fa' ? 'rtl' : 'ltr';
    }
    set({ lang: l });
  },
  toggle: () => get().setLang(get().lang === 'fa' ? 'en' : 'fa'),
}));

type Entry = { fa: string; en: string };

export const DICT: Record<string, Entry> = {
  // ── Brand / common ──
  'brand.name': { fa: 'ایکس استودیو', en: 'X Studio' },
  'brand.tagline': { fa: 'اکوسیستم خلاق هوش مصنوعی', en: 'Creative AI Ecosystem' },
  'common.learn_more': { fa: 'بیشتر بدانید', en: 'Learn more' },
  'common.compare': { fa: 'مقایسه', en: 'Compare' },
  'common.explore': { fa: 'کاوش', en: 'Explore' },
  'common.view_all': { fa: 'مشاهده همه', en: 'View all' },
  'common.close': { fa: 'بستن', en: 'Close' },
  'common.cancel': { fa: 'انصراف', en: 'Cancel' },
  'common.create': { fa: 'ایجاد', en: 'Create' },
  'common.save': { fa: 'ذخیره', en: 'Save' },
  'common.loading': { fa: 'در حال بارگذاری…', en: 'Loading…' },
  'common.send': { fa: 'ارسال', en: 'Send' },
  'common.search': { fa: 'جستجو…', en: 'Search…' },
  'common.lang_label': { fa: 'EN', en: 'FA' },

  // ── Top navigation ──
  'nav.home': { fa: 'خانه', en: 'Home' },
  'nav.hubs': { fa: 'ایکس هاب‌ها', en: 'X Hubs' },
  'nav.nexus': { fa: 'نکسوس', en: 'Nexus' },
  'nav.network': { fa: 'ایکس نتورک', en: 'X Network' },
  'nav.portfolio': { fa: 'نمونه‌کارها', en: 'Portfolio' },
  'nav.clients': { fa: 'کارفرمایان', en: 'Clients' },
  'nav.dashboard': { fa: 'داشبورد', en: 'Dashboard' },
  'nav.chat': { fa: 'چت هوش مصنوعی', en: 'AI Chat' },
  'nav.remixer': { fa: 'ریمیکسر', en: 'Remixer' },
  'nav.start_project': { fa: 'شروع پروژه', en: 'Start Project' },
  'nav.menu_open': { fa: 'باز کردن منو', en: 'Open menu' },

  // ── Packages / pricing ──
  'packages.title': { fa: 'پکیج‌های خدمات', en: 'Service Packages' },
  'packages.subtitle': { fa: 'پکیجی را انتخاب کنید که با مقیاس و اهداف برند شما هم‌سو است', en: 'Choose the package that matches your brand scale and goals' },
  'packages.popular': { fa: 'محبوب‌ترین', en: 'Most Popular' },
  'packages.custom_title': { fa: 'پکیج سفارشی نیاز دارید؟', en: 'Need a custom package?' },
  'packages.custom_desc': { fa: 'برای پروژه‌های منحصر به فرد، تیم ما یک پکیج مخصوص برند شما طراحی می‌کند.', en: 'For unique projects, our team designs a package tailored to your brand.' },
  'packages.request_quote': { fa: 'درخواست قیمت اختصاصی', en: 'Request Custom Quote' },

  // ── Dashboard / projects ──
  'dash.projects': { fa: 'پروژه‌ها', en: 'Projects' },
  'dash.new_project': { fa: 'پروژه جدید', en: 'New Project' },
  'dash.create_project': { fa: 'ایجاد پروژه جدید', en: 'Create New Project' },
  'dash.project_title': { fa: 'عنوان پروژه', en: 'Project title' },
  'dash.project_desc': { fa: 'توضیحات (اختیاری)', en: 'Description (optional)' },
  'dash.hub': { fa: 'هاب', en: 'Hub' },
  'dash.created_ok': { fa: 'پروژه ایجاد شد ✓', en: 'Project created ✓' },
  'dash.count_of': { fa: 'پروژه', en: 'projects' },
  'dash.selected': { fa: 'انتخاب شده', en: 'selected' },
  'dash.no_projects': { fa: 'هیچ پروژه‌ای یافت نشد', en: 'No projects found' },
  'dash.start_first': { fa: 'شروع کنید با ایجاد اولین پروژه خود', en: 'Start by creating your first project' },

  // ── Remixer / Chat ──
  'remixer.title': { fa: 'ریمیکسر AI', en: 'AI Remixer' },
  'remixer.subtitle': { fa: 'تولید و تبدیل محتوا با مدل محلی Qwen', en: 'Generate and transform content with local Qwen model' },
  'remixer.generate': { fa: 'تولید کن', en: 'Generate' },
  'remixer.generating': { fa: 'در حال تولید…', en: 'Generating…' },
  'remixer.send_to_chat': { fa: 'ارسال به چت', en: 'Send to Chat' },
  'remixer.mode': { fa: 'حالت تولید', en: 'Generation Mode' },
  'remixer.style': { fa: 'سبک خروجی', en: 'Output Style' },
  'remixer.prompt': { fa: 'پرامپت خود را بنویسید…', en: 'Write your prompt…' },
  'remixer.input_content': { fa: 'محتوای ورودی (برای ریمیکس)', en: 'Input content (for remix)' },
  'remixer.output': { fa: 'خروجی', en: 'Output' },
  'remixer.copy': { fa: 'کپی', en: 'Copy' },
  'remixer.copied': { fa: 'کپی شد ✓', en: 'Copied ✓' },
  'remixer.settings': { fa: 'تنظیمات مدل', en: 'Model Settings' },
  'remixer.temperature': { fa: 'دما', en: 'Temperature' },

  // ── Hero / Brand copywriting (grounded in Master Blueprint) ──
  'hero.badge': { fa: 'اکوسیستم رسانه و هوش مصنوعی', en: 'Media & AI Ecosystem' },
  'hero.essence': { fa: 'از ایده تا اجرا', en: 'From Idea to Impact' },
  'hero.title': { fa: 'استودیو ایکس؛ از ایده تا اجرا، با هوش مصنوعی', en: 'Studio X — From Idea to Impact, powered by AI' },
  'hero.desc': { fa: 'معماری برند، رسانه و تولید محتوا؛ در مسیر تبدیل‌شدن به نخستین Media Operating System فارسی‌زبان. طراحی، تولید، مدیریت و اتوماسیون رسانه از ایده تا اجرا — با ترکیب تخصص انسانی، فناوری و هوش مصنوعی.', en: 'Brand, media and content architecture — on the path to the first Persian-language Media Operating System. Design, production, management and automation of media from idea to execution — blending human expertise, technology and artificial intelligence.' },
  'hero.cta_primary': { fa: 'شروع پروژه', en: 'Start a Project' },
  'hero.cta_secondary': { fa: 'گفتگو با دستیار هوشمند', en: 'Talk to AI Assistant' },
  'engine.services': { fa: 'خدمات', en: 'Services' },
  'engine.services_desc': { fa: 'موتور جریان نقدی؛ از استراتژی برند تا تولید و اجرای کمپین.', en: 'The cash-flow engine; from brand strategy to campaign production and execution.' },
  'engine.products': { fa: 'محصولات', en: 'Products' },
  'engine.products_desc': { fa: 'موتور درآمد مقیاس‌پذیر؛ ابزارها و قالب‌های آماده رسانه.', en: 'The scalable-income engine; ready-made media tools and templates.' },
  'engine.intelligence': { fa: 'هوش', en: 'Intelligence' },
  'engine.intelligence_desc': { fa: 'موتور دارایی‌سازی؛ دانش، اتوماسیون و سیستم‌های هوشمند.', en: 'The asset-creation engine; knowledge, automation and intelligent systems.' },
  'brand.vision': { fa: 'چشم‌انداز: نخستین Media Operating System فارسی‌زبان', en: 'Vision: the first Persian-language Media Operating System' },

  // ── Resident AI Assistant ──
  'assistant.title': { fa: 'دستیار هوشمند ایکس استودیو', en: 'X Studio AI Assistant' },
  'assistant.subtitle': { fa: 'متصل به دانش داخلی + جستجوی وب', en: 'Connected to internal knowledge + web' },
  'assistant.open': { fa: 'باز کردن دستیار هوشمند', en: 'Open AI assistant' },
  'assistant.close': { fa: 'بستن دستیار', en: 'Close assistant' },
  'assistant.placeholder': { fa: 'سؤال خود را بپرسید…', en: 'Ask a question…' },
  'assistant.greeting': { fa: 'سلام! من دستیار هوشمند ایکس استودیو هستم. از خدمات، هاب‌ها، بلوپرینت یا وضعیت پروژه‌های ما بپرسید — پاسخ‌ها مستند به دانش داخلی استودیو و در صورت نیاز وب ارائه می‌شود.', en: 'Hi! I am the X Studio AI assistant. Ask about our services, hubs, blueprint or projects — answers are grounded in Studio X internal knowledge and, when needed, the web.' },
  'assistant.thinking': { fa: 'در حال فکر کردن…', en: 'Thinking…' },
  'assistant.error': { fa: 'ارتباط با موتور هوش مصنوعی برقرار نشد. لطفاً دوباره تلاش کنید.', en: 'Could not reach the AI engine. Please try again.' },
  'assistant.route.X_STUDIO_KNOWLEDGE': { fa: 'دانش داخلی', en: 'Internal KB' },
  'assistant.route.WEB_REQUIRED': { fa: 'جستجوی وب', en: 'Web search' },
  'assistant.route.HYBRID': { fa: 'ترکیبی (KB + وب)', en: 'Hybrid (KB + web)' },
  'assistant.route.GENERAL_KNOWLEDGE': { fa: 'دانش عمومی', en: 'General' },
  'assistant.route.NO_SEARCH': { fa: 'گفتگو', en: 'Chat' },

  // ── Knowledge Hub page ──
  'knowledge.title': { fa: 'دانش‌نامه ایکس استودیو', en: 'X Studio Knowledge Base' },
  'knowledge.subtitle': { fa: 'کل دانش سازمانی — بلوپرینت‌ها، Bibleها و اسناد حاکمیتی — همیشه قابل جستجو و مبتنی بر RAG', en: 'The full organizational knowledge — blueprints, Bibles and governance docs — always searchable, RAG-powered' },
  'knowledge.search_placeholder': { fa: 'جستجو در دانش… مثلاً: Master Blueprint، Brand Agent', en: 'Search the knowledge… e.g. Master Blueprint, Brand Agent' },
  'knowledge.search_btn': { fa: 'جستجو', en: 'Search' },
  'knowledge.docs_count': { fa: 'سند دانش', en: 'knowledge documents' },
  'knowledge.top_sources': { fa: 'منابع برتر', en: 'Top sources' },
  'knowledge.no_results': { fa: 'نتیجه‌ای یافت نشد؛ عبارت دیگری را امتحان کنید.', en: 'No results; try a different phrase.' },
  'knowledge.catalog_title': { fa: 'کاتالوگ اسناد', en: 'Document Catalog' },
  'knowledge.catalog_desc': { fa: 'اسناد ایندکس‌شده از پوشه دانش (Scripts) — با دسته‌بندی، حجم و زمان مطالعه', en: 'Indexed documents from the knowledge folder (Scripts) — with category, size and reading time' },
  'knowledge.reading_min': { fa: 'دقیقه مطالعه', en: 'min read' },
  'knowledge.ask_ai': { fa: 'پرسیدن از دستیار هوشمند', en: 'Ask the AI Assistant' },

  // ── CRM (dashboard) ──
  'crm.title': { fa: 'CRM — خط لوله مشتریان', en: 'CRM — Client Pipeline' },
  'crm.subtitle': { fa: 'سرنخ‌ها، پیشنهادها و وضعیت پیگیری در یک نما', en: 'Leads, proposals and follow-up status in one view' },
  'crm.new_lead': { fa: 'ثبت سرنخ جدید', en: 'Register New Lead' },
  'crm.client_name': { fa: 'نام کارفرما', en: 'Client name' },
  'crm.contact': { fa: 'شخص رابط', en: 'Contact person' },
  'crm.service': { fa: 'خدمت درخواستی', en: 'Requested service' },
  'crm.brief': { fa: 'شرح درخواست', en: 'Request brief' },
  'crm.submit': { fa: 'ثبت سرنخ', en: 'Submit Lead' },
  'crm.created_ok': { fa: 'سرنخ با موفقیت ثبت شد ✓', en: 'Lead registered successfully ✓' },
  'crm.leads_count': { fa: 'سرنخ فعال', en: 'active leads' },
  'crm.pipeline_title': { fa: 'خط لوله سرنخ‌ها', en: 'Lead Pipeline' },
  'crm.no_leads': { fa: 'هنوز سرنخی ثبت نشده است.', en: 'No leads registered yet.' },
  'crm.code': { fa: 'کد پیگیری', en: 'Tracking code' },
  'crm.phase': { fa: 'فاز', en: 'Phase' },
  'crm.registered_at': { fa: 'تاریخ ثبت', en: 'Registered at' },

  'proj.refresh': { fa: 'به‌روزرسانی', en: 'Refresh' },
  'proj.search_placeholder': { fa: 'جستجو در پروژه‌ها (نام، کد، کارفرما، فاز)…', en: 'Search projects (name, code, client, phase)…' },
  'proj.load_error': { fa: 'بارگذاری پروژه‌ها ناموفق بود.', en: 'Failed to load projects.' },
  'proj.delete_confirm': { fa: 'پروژه «{title}» حذف شود؟', en: 'Delete project "{title}"?' },
  'proj.delete_error': { fa: 'حذف پروژه ناموفق بود.', en: 'Failed to delete project.' },
  'proj.gates': { fa: 'گیت‌ها', en: 'Gates' },
  'proj.tasks': { fa: 'تسک‌ها', en: 'Tasks' },
  'proj.export': { fa: 'خروجی JSON', en: 'Export JSON' },
  'proj.delete': { fa: 'حذف پروژه', en: 'Delete project' },
  'proj.phase': { fa: 'فاز جاری', en: 'Current phase' },
  'proj.name_required': { fa: 'نام پروژه را وارد کنید.', en: 'Please enter a project name.' },
  'proj.created_from_dash': { fa: 'ایجادشده از داشبورد X Studio', en: 'Created from the X Studio dashboard' },
  'proj.create_error': { fa: 'ایجاد پروژه ناموفق بود.', en: 'Project creation failed.' },
  'proj.name_label': { fa: 'نام پروژه', en: 'Project name' },
  'proj.name_placeholder': { fa: 'مثلاً: کمپین برند تابستان', en: 'e.g. Summer brand campaign' },
  'proj.hub_label': { fa: 'هاب (اختیاری)', en: 'Hub (optional)' },
  'proj.hub_default': { fa: 'پیش‌فرض (بدون هاب)', en: 'Default (no hub)' },
  'proj.dialog_hint': { fa: 'ذخیره در پایگاه داده پلتفرم — با فازبندی ۱۵ مرحله‌ای و ۱۰ گیت', en: 'Saved to the platform database — with the 15-phase / 10-gate workflow' },
  'proj.creating': { fa: 'در حال ایجاد…', en: 'Creating…' },
  'proj.create_btn': { fa: 'ایجاد پروژه', en: 'Create project' },
  'hub.X_AI_LAB': { fa: 'هوش مصنوعی', en: 'AI Lab' },
  'hub.X_MEDIA': { fa: 'رسانه و محتوا', en: 'Media & Content' },
  'hub.X_CREATIVE': { fa: 'برند و هویت', en: 'Creative & Brand' },
  'hub.X_DIGITAL': { fa: 'توسعه وب', en: 'Web & Digital' },

  // __SECTION_3__
};

export function translate(key: string, lang: Lang): string | undefined {
  return DICT[key]?.[lang];
}

/** React hook → returns a stable `t(key, fallback?)` function bound to the active language. */
export function useT() {
  const lang = useLang((s) => s.lang);
  return useCallback(
    (key: string, fallback?: string): string =>
      DICT[key]?.[lang] ?? fallback ?? key,
    [lang]
  );
}
