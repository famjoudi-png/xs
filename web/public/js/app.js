/**
 * X Studio — app.js
 * Populates homepage sections that are marked <!-- Populated by app.js -->
 * Content sourced from Next.js website components (ai-studio-web/src/components/website/*)
 */

(function () {
  'use strict';

  // ── Language ──────────────────────────────────────────────────────────
  var currentLang = (document.documentElement.getAttribute('data-lang') || 'fa').toLowerCase();
  var isFa = currentLang === 'fa';

  function L(obj) {
    if (!obj) return '';
    if (typeof obj === 'string') return obj;
    return isFa && obj.fa ? obj.fa : obj.en ? obj.en : obj.fa || obj.en || '';
  }

  function setLang(lang) {
    isFa = lang === 'fa';
    document.documentElement.setAttribute('data-lang', lang);
    document.body.className = 'lang-' + lang;
    document.getElementById('lang-toggle').textContent = isFa ? 'EN' : 'FA';
    renderAll();
  }

  // ── Data (from Next.js website components) ────────────────────────────

  var HUBS = [
    {
      id: 'X_ARCHITECTURY',
      label: { fa: 'معماری برند', en: 'Brand Architecture' },
      desc: { fa: 'معماری برند، استراتژی، نام‌گذاری، هویت بصری', en: 'Brand Architecture, Strategy, Naming, Visual Identity' },
      icon: 'Layout',
      color: '#FF6B00',
    },
    {
      id: 'X_CREATIVE',
      label: { fa: 'استراتژی خلاق', en: 'Creative Strategy' },
      desc: { fa: 'استراتژی خلاق، کانسپت، کمپین، آرشیتکتوری', en: 'Creative Strategy, Concept, Campaign, Art Direction' },
      icon: 'Palette',
      color: '#8B5CF6',
    },
    {
      id: 'X_MEDIA',
      label: { fa: 'شبکه رسانه', en: 'Media Network' },
      desc: { fa: 'استراتژی محتوا، شبکه‌های اجتماعی، پادکست، یوتیوب', en: 'Content Strategy, Social Media, Podcast, YouTube' },
      icon: 'Mic',
      color: '#10B981',
    },
    {
      id: 'X_PRODUCTION',
      label: { fa: 'تولید AI', en: 'AI Production' },
      desc: { fa: 'تولید ویدیو AI، عکس، موشن، CGI، استریم', en: 'AI Video Production, Photo, Motion, CGI, Livestream' },
      icon: 'Clapperboard',
      color: '#EC4899',
    },
    {
      id: 'X_DIGITAL',
      label: { fa: 'دیجیتال', en: 'Digital' },
      desc: { fa: 'وب‌سایت، لندینگ، سئو، UI/UX، تجربه دیجیتال', en: 'Website, Landing, SEO, UI/UX, Digital Experience' },
      icon: 'Monitor',
      color: '#00C8FF',
    },
    {
      id: 'X_EXPERIENCE',
      label: { fa: 'تجربه', en: 'Experience' },
      desc: { fa: 'رویداد، نمایشگاه، استیج، فضاسازی، پروموشن', en: 'Events, Exhibitions, Stage, Spacial Design, Promotion' },
      icon: 'MousePointer',
      color: '#6366F1',
    },
    {
      id: 'X_ADVERTISING',
      label: { fa: 'تبلیغات', en: 'Advertising' },
      desc: { fa: 'خرید مدیا، بازاریابی عملکرد، اینفلوئنسر، کمپین', en: 'Media Buying, Performance Marketing, Influencer, Campaign' },
      icon: 'Megaphone',
      color: '#F59E0B',
    },
    {
      id: 'X_AI_LAB',
      label: { fa: 'آزمایشگاه AI', en: 'AI Lab' },
      desc: { fa: 'تصویر/ویدیو AI، آواتار، اتوماسیون، ایجنت‌ها', en: 'AI Image/Video, Avatar, Automation, Agents' },
      icon: 'Brain',
      color: '#A855F7',
    },
  ];

  var ECOSYSTEM = [
    {
      id: 'NEXUS',
      label: { fa: 'X Nexus', en: 'X Nexus' },
      desc: { fa: 'درگاه سفارش، بریف‌گیری و پیگیری زنده', en: 'Intake, briefs & tracking engine' },
      color: '#FF6B00',
      route: '/nexus',
    },
    {
      id: 'ACADEMY',
      label: { fa: 'X Academy', en: 'X Academy' },
      desc: { fa: 'مسترکلاس‌های AI و صدور مدرک', en: 'AI courses & certified tracks' },
      color: '#8B5CF6',
      route: '/academy',
    },
    {
      id: 'VENTURE',
      label: { fa: 'X Venture', en: 'X Venture' },
      desc: { fa: 'شتاب‌دهی استارتاپ‌ها و سرمایه‌گذاری', en: 'Growth, venture & acceleration' },
      color: '#10B981',
      route: '/venture',
    },
    {
      id: 'STORE',
      label: { fa: 'X Store', en: 'X Store' },
      desc: { fa: 'فروشگاه دارایی‌های دیجیتال و کتابچه‌ها', en: 'Digital assets, prompts & books' },
      color: '#EC4899',
      route: '/store',
    },
    {
      id: 'NETWORK',
      label: { fa: 'X Network', en: 'X Network' },
      desc: { fa: 'شبکه بین‌المللی متخصصان', en: 'Global specialists network' },
      color: '#00C8FF',
      route: '/network',
    },
    {
      id: 'CLIENTS',
      label: { fa: 'X Clients', en: 'X Clients' },
      desc: { fa: 'مشتریان، برندها و نقد و بررسی‌ها', en: 'Clients, brand wall & proof' },
      color: '#6366F1',
      route: '/clients',
    },
  ];

  var PORTFOLIO = [
    {
      id: 'cs-1',
      title: { fa: 'راه‌اندازی برند فین‌تک', en: 'FinTech Brand Launch' },
      client: 'بانک آینده',
      category: 'Brand Strategy',
      metric: '۳۰۰٪ رشد آگاهی برند',
      image: '/placeholder-case-1.jpg',
      type: 'case',
    },
    {
      id: 'cs-2',
      title: { fa: 'کمپین ویدیویی AI', en: 'AI Video Campaign' },
      client: 'استارتاپ تکنولوژی',
      category: 'AI Production',
      metric: '۲.۵M بازدید ارگانیک',
      image: '/placeholder-case-2.jpg',
      type: 'video',
    },
    {
      id: 'cs-3',
      title: { fa: 'بازآرایی دیجیتال', en: 'Digital Transformation' },
      client: 'شرکت پخش فرآورده‌ها',
      category: 'Digital Experience',
      metric: '۴۰٪ افزایش تبدیل',
      image: '/placeholder-case-3.jpg',
      type: 'case',
    },
  ];

  var CLIENTS = [
    { name: { fa: 'بانک آینده', en: 'Bank Ayandeh' }, industry: 'فین‌تک', metric: '۳۰۰٪ رشد آگاهی', logo: 'BA' },
    { name: { fa: 'استارتاپ تک‌نولوژی', en: 'Teknologi Startup' }, industry: 'AI/سخت‌افزار', metric: '۲.۵M بازدید', logo: 'TK' },
    { name: { fa: 'شرکت فرآورده‌ها', en: 'Food Processing Co' }, industry: 'FMCG', metric: '۴۰٪ افزایش فروش', logo: 'FP' },
    { name: { fa: 'برند مد و زندگی', en: 'Lifestyle Brand' }, industry: 'فشن/رتل', metric: '۵۰۰K فالوور', logo: 'LB' },
  ];

  var TESTIMONIALS = [
    {
      text: 'تیم X Studio توانستند برند ما را از صفر تا صد بازسازی کنند و استراتژی محتوایی که طراحی کردند، مستقیماً روی فروش تأثیر گذاشت.',
      author: 'مدیر بازاریابی',
      company: 'بانک آینده',
      avatar: 'MA',
    },
    {
      text: 'تولید ویدیو با AI برای کمپین راه‌اندازی محصول، هزینه‌ها را ۷۰٪ کاهش داد و کیفیت سینمایی داشت.',
      author: 'CEO',
      company: 'Teknologi',
      avatar: 'TK',
    },
  ];

  var NETWORK_SPECIALISTS = [
    { name: 'دکتر علی محمدی', role: 'استراتژیست برند', hub: 'X_ARCHITECTURY', projects: 24, rating: 4.9, avatar: 'AM' },
    { name: 'سارا احمدی', role: 'تولیدکننده ویدیو AI', hub: 'X_PRODUCTION', projects: 18, rating: 4.8, avatar: 'SA' },
    { name: 'رضا کریمی', role: 'معمار دیجیتال', hub: 'X_DIGITAL', projects: 31, rating: 4.7, avatar: 'RK' },
    { name: 'فاطمه رضایی', role: 'موشن دیزاینر', hub: 'X_CREATIVE', projects: 15, rating: 4.9, avatar: 'FR' },
    { name: 'محمد حسینی', role: 'خریدار مدیا', hub: 'X_ADVERTISING', projects: 22, rating: 4.6, avatar: 'MH' },
    { name: 'زهرا نعمتی', role: 'معمار تجربه', hub: 'X_EXPERIENCE', projects: 12, rating: 4.8, avatar: 'ZN' },
  ];

  var HUB_LABELS = {
    X_ARCHITECTURY: 'معماری برند',
    X_CREATIVE: 'استراتژی خلاق',
    X_MEDIA: 'شبکه رسانه',
    X_PRODUCTION: 'تولید AI',
    X_DIGITAL: 'دیجیتال',
    X_EXPERIENCE: 'تجربه',
    X_ADVERTISING: 'تبلیغات',
    X_AI_LAB: 'آزمایشگاه AI',
  };

  var STORE_PRODUCTS = [
    { id: 'prod-1', title: { fa: 'پکیج پرامپت Higgsfield', en: 'Higgsfield Prompt Pack' }, price: '$49', type: 'Digital', rating: 4.9, featured: true },
    { id: 'prod-2', title: { fa: 'قالب موشن‌گرافیک پریمیوم', en: 'Premium Motion Template' }, price: '$79', type: 'Template', rating: 4.8 },
    { id: 'prod-3', title: { fa: 'کتابچه معماری برند', en: 'Brand Architecture Guide' }, price: '$29', type: 'E-book', rating: 4.7 },
    { id: 'prod-4', title: { fa: 'اسکت UI داشبورد', en: 'Dashboard UI Kit' }, price: '$59', type: 'UI Kit', rating: 4.9 },
  ];

  var BLOG_POSTS = [
    { id: 'b1', title: { fa: 'رواಶ நட beschäft، Medya OS چگونه کار می‌کند؟', en: 'How Media OS Works' }, category: 'AI', excerpt: { fa: 'معرفی خط لوله ۸ مرحله‌ای مدیریت پروژه رسانه‌ای', en: 'Introduction to the 8-stage media project pipeline' }, date: '۱۴۰۵/۰۹/۱۵' },
    { id: 'b2', title: { fa: 'تولید ویدیو با AI: Higgsfield و سerns', en: 'AI Video Production with Higgsfield' }, category: 'AI', excerpt: { fa: 'nosystème تولید ویدیوی سینمایی با هوش مصنوعی', en: 'Cinematic video production with AI' }, date: '۱۴۰۵/۰۹/۱۰' },
    { id: 'b3', title: { fa: 'استراتژی برند در عصر AI', en: 'Brand Strategy in AI Era' }, category: 'Branding', excerpt: { fa: 'چگونه برند در دنیای هوش مصنوعی置き می‌کند', en: 'How brands position themselves in the AI era' }, date: '۱۴۰۵/۰۹/۰۵' },
  ];

  var SOCIAL_CHANNELS = [
    { name: 'Website', label: { fa: 'وب‌سایت رسمی', en: 'Official Website' }, icon: '🌐', url: 'https://xstudio.xs', color: '#00E5FF', primary: true },
    { name: 'Telegram', label: { fa: 'کانال تلگرام', en: 'Telegram Channel' }, icon: '✈️', url: 'https://t.me/xstudio_official', color: '#0088CC', primary: true },
    { name: 'Twitter', label: { fa: 'توییتر (X)', en: 'Twitter (X)' }, icon: '𝕏', url: 'https://twitter.com/xstudio_ir', color: '#1DA1F2' },
    { name: 'LinkedIn', label: { fa: 'لینکدین', en: 'LinkedIn' }, icon: 'in', url: 'https://linkedin.com/company/xstudio', color: '#0A66C2' },
    { name: 'Instagram', label: { fa: 'اینستاگرام', en: 'Instagram' }, icon: '📷', url: 'https://instagram.com/xstudio.ir', color: '#E4405F' },
    { name: 'YouTube', label: { fa: 'یوتیوب', en: 'YouTube' }, icon: '▶️', url: 'https://youtube.com/@xstudio', color: '#FF0000' },
    { name: 'GitHub', label: { fa: 'گیت‌هاب', en: 'GitHub' }, icon: 'Octocat', url: 'https://github.com/xstudio', color: '#333333' },
    { name: 'Email', label: { fa: 'ایمیل پشتیبانی', en: 'Support Email' }, icon: '✉️', url: 'mailto:support@xstudio.xs', color: '#FF6B00' },
  ];

  var PRICE_TIERS = [
    { tier: { fa: 'استارتاپ', en: 'Startup' }, price: { fa: '$1,200', en: '$1,200' }, desc: { fa: 'پروژه کوچک تا میان‌ medida', en: 'Small to medium project' } },
    { tier: { fa: 'سازمانی', en: 'Enterprise' }, price: { fa: '$3,500', en: '$3,500' }, desc: { fa: 'پروژه بزرگ سازمانی', en: 'Large enterprise project' } },
    { tier: { fa: 'سینمایی', en: 'Cinematic' }, price: { fa: '$7,800', en: '$7,800' }, desc: { fa: 'تولید سینمایی 4K/8K', en: '4K/8K cinematic production' } },
  ];

  var BLOG_FILTERS = [
    { id: 'all', label: { fa: 'همه مقالات', en: 'All Articles' } },
    { id: 'ai', label: { fa: 'هوش مصنوعی', en: 'AI' } },
    { id: 'brand', label: { fa: 'برندینگ و خلاقیت', en: 'Branding & Creativity' } },
    { id: 'video', label: { fa: 'ویدیو و رسانه', en: 'Video & Media' } },
  ];

  var STORE_CATS = [
    { id: 'all', label: { fa: 'همه', en: 'All' } },
    { id: 'prompts', label: { fa: 'پرامپت‌ها', en: 'Prompts' } },
    { id: 'templates', label: { fa: 'تمپلیت‌ها', en: 'Templates' } },
    { id: 'ebooks', label: { fa: 'کتابچه‌ها', en: 'E-books' } },
    { id: 'ui-kits', label: { fa: 'کیت‌های UI', en: 'UI Kits' } },
  ];

  // ── Helpers ───────────────────────────────────────────────────────────

  function $(sel) { return document.querySelector(sel); }
  function $$(sel) { return document.querySelectorAll(sel); }

  function el(html) {
    var d = document.createElement('div');
    d.innerHTML = html.trim();
    return d.firstElementChild;
  }

  function esc(str) {
    return String(str).replace(/[&<>"']/g, function (m) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[m];
    });
  }

  // ── Renderers ─────────────────────────────────────────────────────────

  function renderHubs() {
    var container = $('#hubs-grid');
    if (!container) return;
    var html = HUBS.map(function (h, i) {
      return (
        '<article class="glass-card p-6 relative overflow-hidden group h-full hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)] transition-all duration-300 hover:scale-[1.01] cursor-pointer" data-hub="' +
        esc(h.id) +
        '">' +
        '<div class="absolute top-0 right-0 left-0 h-1 bg-gradient-to-l" style="background: linear-gradient(90deg, ' +
        esc(h.color) + ', ' + esc(h.color) + '80)"></div>' +
        '<div class="w-14 h-14 rounded-[var(--radius-lg)] flex items-center justify-center mb-4" style="backgroundColor: ' + esc(h.color) + '15">' +
        '<span style="color:' + esc(h.color) + '">' + esc(h.icon) + '</span>' +
        '</div>' +
        '<h3 class="text-xl font-bold text-text-primary mb-2">' + esc(L(h.label)) + '</h3>' +
        '<p class="text-sm text-text-secondary mb-6 line-clamp-2">' + esc(L(h.desc)) + '</p>' +
        '<div class="flex items-center justify-between pt-4 border-t border-border">' +
        '<span class="text-sm font-medium text-turquoise flex items-center gap-1 group-hover:gap-2 transition-all">' +
        L({ fa: 'مشاهده جزئیات', en: 'View Details' }) +
        '<span class="w-4 h-4">→</span>' +
        '</span>' +
        '</div>' +
        '</article>'
      );
    }).join('');
    container.innerHTML = html;

    // Click handlers for hub cards
    $$('#hubs-grid article').forEach(function (card) {
      card.addEventListener('click', function () {
        var hubId = card.getAttribute('data-hub');
        if (typeof switchTab === 'function') {
          switchTab('hubs');
        }
        var detail = $('#hub-detail-card');
        if (detail) {
          var h = HUBS.find(function (x) { return x.id === hubId; });
          detail.innerHTML =
            '<div class="hub-detail-inner p-6 glass-card">' +
            '<h3 class="font-bold text-text-primary mb-2">' + esc(L(h.label)) + '</h3>' +
            '<p class="text-text-secondary mb-4">' + esc(L(h.desc)) + '</p>' +
            '<div class="flex items-center gap-3">' +
            '<span class="text-sm font-medium text-turquoise">' + L({ fa: 'ثبت سفارش در X Nexus', en: 'Order via X Nexus' }) + '</span>' +
            '</div>' +
            '</div>';
        }
        var moreText = $('#hub-more-text');
        if (moreText) moreText.textContent = L({ fa: 'ثبت سفارش خدمات از این هاب در X Nexus', en: 'Order services from this hub via X Nexus' });
      });
    });
  }

  function renderHubTabs() {
    var scroller = $('#hub-tab-scroller');
    if (!scroller) return;
    var html = HUBS.map(function (h) {
      return '<button class="hub-tab px-6 py-3 rounded-[var(--radius-lg)] bg-surface border border-border text-text-primary hover:border-turquoise/30 transition-colors" data-hub="' + esc(h.id) + '">' + esc(L(h.label)) + '</button>';
    }).join('');
    scroller.innerHTML = html;
    $$('#hub-tab-scroller .hub-tab').forEach(function (btn) {
      btn.addEventListener('click', function () {
        $$('#hub-tab-scroller .hub-tab').forEach(function (b) { b.classList.remove('border-turquoise', 'text-turquoise'); });
        btn.classList.add('border-turquoise', 'text-turquoise');
        var detail = $('#hub-detail-card');
        if (detail) {
          var h = HUBS.find(function (x) { return x.id === btn.getAttribute('data-hub'); });
          detail.innerHTML =
            '<div class="hub-detail-inner p-6 glass-card">' +
            '<h3 class="font-bold text-text-primary mb-2">' + esc(L(h.label)) + '</h3>' +
            '<p class="text-text-secondary mb-4">' + esc(L(h.desc)) + '</p>' +
            '</div>';
        }
      });
    });
    // Activate first tab by default
    var first = scroller.querySelector('.hub-tab');
    if (first) first.classList.add('border-turquoise', 'text-turquoise');
  }

  function renderEcosystem() {
    var container = $('#ecosystem-grid');
    if (!container) return;
    var html = ECOSYSTEM.map(function (layer) {
      return (
        '<article class="glass-card p-6 group cursor-pointer hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)] transition-all duration-300 hover:scale-[1.01]" data-route="' + esc(layer.route) + '">' +
        '<div class="flex items-start gap-4">' +
        '<div class="w-12 h-12 rounded-[var(--radius-lg)] flex items-center justify-center flex-shrink-0 group-hover:scale-110 transition-transform" style="backgroundColor: ' + esc(layer.color) + '15">' +
        '<span style="color:' + esc(layer.color) + '" class="w-6 h-6">' + layer.id.charAt(0) + '</span>' +
        '</div>' +
        '<div class="flex-1 min-w-0">' +
        '<h3 class="font-semibold text-text-primary mb-1">' + esc(L(layer.label)) + '</h3>' +
        '<p class="text-sm text-text-secondary">' + esc(L(layer.desc)) + '</p>' +
        '</div>' +
        '</div>' +
        '<div class="mt-4 pt-4 border-t border-border flex items-center justify-between">' +
        '<span class="text-sm font-medium text-turquoise flex items-center gap-1 group-hover:gap-2 transition-all">' +
        L({ fa: ' ورود به ', en: 'Enter ' }) + esc(L(layer.label)) +
        '<span class="w-4 h-4">→</span>' +
        '</span>' +
        '</div>' +
        '</article>'
      );
    }).join('');
    container.innerHTML = html;

    $$('#ecosystem-grid article').forEach(function (card) {
      card.addEventListener('click', function () {
        var route = card.getAttribute('data-route');
        if (route) {
          window.location.href = route;
        }
      });
    });
  }

  function renderPortfolio() {
    var bar = $('#portfolio-filter-bar');
    if (bar) {
      bar.innerHTML =
        '<button class="portfolio-filter active" onclick="filterPortfolio(\'all\')">' + L({ fa: 'همه', en: 'All' }) + '</button>' +
        '<button class="portfolio-filter" onclick="filterPortfolio(\'brand\')">Brand Strategy</button>' +
        '<button class="portfolio-filter" onclick="filterPortfolio(\'ai\')">AI Production</button>' +
        '<button class="portfolio-filter" onclick="filterPortfolio(\'digital\')">Digital Experience</button>';
    }
    var grid = $('#portfolio-grid');
    if (!grid) return;
    var html = PORTFOLIO.map(function (cs) {
      return (
        '<article class="group" data-category="' + esc(cs.category.toLowerCase().replace(/[^a-z]/g, '')) + '">' +
        '<div class="relative aspect-video rounded-[var(--radius-xl)] overflow-hidden mb-4 bg-surface">' +
        '<div class="absolute inset-0 flex items-center justify-center bg-gradient-to-br from-turquoise/10 to-copper/10">' +
        (cs.type === 'video' ? '<button class="w-16 h-16 rounded-full bg-turquoise/20 backdrop-blur flex items-center justify-center group-hover:bg-turquoise/30 group-hover:scale-110 transition-all"><span class="w-8 h-8 text-turquoise">▶</span></button>' : '') +
        '<span class="absolute top-4 right-4 bg-surface border border-border text-xs font-medium px-2 py-1 rounded">' + esc(cs.category) + '</span>' +
        '</div>' +
        '</div>' +
        '<div class="space-y-2">' +
        '<h3 class="font-bold text-text-primary group-hover:text-turquoise transition-colors">' + esc(L(cs.title)) + '</h3>' +
        '<p class="text-sm text-text-secondary">' + esc(cs.client) + '</p>' +
        '<span class="text-xs bg-success/10 text-success border border-success/20 rounded-full px-2 py-1">' + esc(cs.metric) + '</span>' +
        '</div>' +
        '</article>'
      );
    }).join('');
    grid.innerHTML = html;
  }

  function renderClients() {
    var wall = $('#brand-wall-grid');
    if (wall) {
      wall.innerHTML = CLIENTS.map(function (c) {
        return '<div class="flex-shrink-0 w-48 h-24 sm:w-56 sm:h-28 flex items-center justify-center mx-8 glass-card"><span class="text-2xl font-black text-text-muted opacity-60 group-hover:opacity-100 transition-opacity">' + esc(c.logo) + '</span></div>';
      }).join('');
    }
    var list = $('#testimonials-list');
    if (list) {
      list.innerHTML = TESTIMONIALS.map(function (t, i) {
        return (
          '<div class="p-6 glass-card">' +
          '<div class="flex items-center gap-1 mb-4">' +
          Array(5).fill('').map(function () { return '<span class="w-5 h-5 text-warning">★</span>'; }).join('') +
          '</div>' +
          '<p class="text-text-secondary mb-6 italic">"' + esc(t.text) + '"</p>' +
          '<div class="flex items-center gap-3">' +
          '<div class="w-10 h-10 rounded-full bg-turquoise/15 flex items-center justify-center text-turquoise font-bold">' + esc(t.avatar) + '</div>' +
          '<div>' +
          '<p class="font-medium text-text-primary">' + esc(t.author) + '</p>' +
          '<p class="text-sm text-text-muted">' + esc(t.company) + '</p>' +
          '</div>' +
          '</div>' +
          '</div>'
        );
      }).join('');
    }
  }

  function renderNetwork() {
    var list = $('#network-roles-list');
    if (!list) return;
    var html = NETWORK_SPECIALISTS.map(function (s) {
      return (
        '<article class="group">' +
        '<div class="h-full p-6 flex flex-col group-hover:border-turquoise/30 transition-all bg-surface rounded-[var(--radius-lg)] border border-border">' +
        '<div class="flex items-start gap-4 mb-4">' +
        '<div class="w-14 h-14 rounded-full bg-turquoise/15 flex items-center justify-center flex-shrink-0 text-turquoise font-bold text-lg">' + esc(s.avatar) + '</div>' +
        '<div class="flex-1 min-w-0">' +
        '<h3 class="font-bold text-text-primary">' + esc(s.name) + '</h3>' +
        '<p class="text-sm text-text-secondary">' + esc(s.role) + '</p>' +
        '<div class="mt-1 inline-block"><span class="text-xs bg-surface border border-border rounded-full px-2 py-0.5 text-text-muted">' + (HUB_LABELS[s.hub] || s.hub) + '</span></div>' +
        '</div>' +
        '</div>' +
        '<div class="grid grid-cols-3 gap-4 mb-4 text-center">' +
        '<div class="p-3 bg-surface rounded-[var(--radius-md)]"><div class="text-2xl font-black gradient-text">' + s.projects + '</div><div class="text-xs text-text-muted">' + L({ fa: 'پروژه', en: 'Projects' }) + '</div></div>' +
        '<div class="p-3 bg-surface rounded-[var(--radius-md)]"><div class="flex items-center justify-center gap-1 text-warning"><span class="w-4 h-4">★</span><span class="font-bold">' + s.rating + '</span></div><div class="text-xs text-text-muted">' + L({ fa: 'امتیاز', en: 'Rating' }) + '</div></div>' +
        '<div class="p-3 bg-surface rounded-[var(--radius-md)]"><div class="text-2xl font-black text-turquoise">' + (s.projects * 2) + '+</div><div class="text-xs text-text-muted">' + L({ fa: 'ساعت کار', en: 'Work Hours' }) + '</div></div>' +
        '</div>' +
        '<div class="flex flex-wrap gap-2 mb-4">' +
        '<span class="text-xs bg-turquoise/10 text-turquoise border border-turquoise/20 rounded px-2 py-1">مدرک X Studio</span>' +
        '<span class="text-xs bg-surface border border-border rounded px-2 py-1 text-text-muted">منتور</span>' +
        '</div>' +
        '<div class="flex gap-2 mt-auto">' +
        '<button class="flex-1 btn-outline px-4 py-2 text-sm"><span class="w-4 h-4 mr-1">💬</span>پیام</button>' +
        '<button class="flex-1 btn-primary px-4 py-2 text-sm"><span class="w-4 h-4 mr-1">🔍</span>پروفایل</button>' +
        '</div>' +
        '</div>' +
        '</article>'
      );
    }).join('');
    list.innerHTML = html;
  }

  function renderCalcServiceTypes() {
    var container = $('#calc-service-types');
    if (!container) return;
    var types = [
      { id: 'brand', label: { fa: 'معماری برند', en: 'Brand Architecture' } },
      { id: 'creative', label: { fa: 'استراتژی خلاق', en: 'Creative Strategy' } },
      { id: 'production', label: { fa: 'تولید AI', en: 'AI Production' } },
      { id: 'digital', label: { fa: 'دیجیتال', en: 'Digital Experience' } },
      { id: 'advertising', label: { fa: 'تبلیغات', en: 'Advertising' } },
    ];
    container.innerHTML = types.map(function (t) {
      return '<button class="service-btn" onclick="selectServiceType(\'' + esc(t.id) + '\')">' + esc(L(t.label)) + '</button>';
    }).join('');
  }

  function renderPlans() {
    var grid = $('#plans-grid');
    if (!grid) return;
    var html = [
      { name: { fa: 'Brand Plan', en: 'Brand Plan' }, price: '$1,200', desc: { fa: 'برای برندهای کوچک', en: 'For small brands' } },
      { name: { fa: 'Grand Plan', en: 'Grand Plan' }, price: '$3,500', desc: { fa: 'برای پروژه‌های سازمانی', en: 'For enterprise projects' } },
      { name: { fa: 'Growth Plan', en: 'Growth Plan' }, price: '$5,800', desc: { fa: 'رشد سریع و%', en: 'Fast growth' } },
      { name: { fa: 'Conversion Plan', en: 'Conversion Plan' }, price: '$7,800', desc: { fa: 'بازن.storeizer،%', en: 'Conversion optimization' } },
    ].map(function (p) {
      return (
        '<article class="p-6 glass-card rounded-[var(--radius-xl)] border border-border">' +
        '<h3 class="font-bold text-text-primary mb-2">' + esc(L(p.name)) + '</h3>' +
        '<div class="text-3xl font-black gradient-text mb-4">' + esc(p.price) + '</div>' +
        '<p class="text-sm text-text-secondary mb-6">' + esc(L(p.desc)) + '</p>' +
        '<button class="w-full btn-primary py-3">' + L({ fa: 'انتخاب بسته', en: 'Select Plan' }) + '</button>' +
        '</article>'
      );
    }).join('');
    grid.innerHTML = html;
  }

  function renderBlog() {
    var bar = $('#blog-filter-bar');
    if (bar) {
      bar.innerHTML = BLOG_FILTERS.map(function (f) {
        return '<button class="blog-filter ' + (f.id === 'all' ? 'active' : '') + '" onclick="filterBlog(\'' + esc(f.id) + '\')">' + esc(L(f.label)) + '</button>';
      }).join('');
    }
    var grid = $('#blog-grid');
    if (!grid) return;
    grid.innerHTML = BLOG_POSTS.map(function (p) {
      return (
        '<article class="group">' +
        '<div class="relative aspect-video rounded-[var(--radius-xl)] overflow-hidden mb-4 bg-surface"></div>' +
        '<h3 class="font-bold text-text-primary mb-2 group-hover:text-turquoise transition-colors">' + esc(L(p.title)) + '</h3>' +
        '<p class="text-sm text-text-secondary mb-4">' + esc(L(p.excerpt)) + '</p>' +
        '<div class="flex items-center justify-between text-xs text-text-muted">' +
        '<span>' + esc(p.category) + '</span>' +
        '<span>' + esc(p.date) + '</span>' +
        '</div>' +
        '</article>'
      );
    }).join('');
  }

  function renderStore() {
    var cats = $('#store-cats');
    if (cats) {
      cats.innerHTML = STORE_CATS.map(function (c) {
        return '<button class="store-cat ' + (c.id === 'all' ? 'active' : '') + '" onclick="filterStore(\'' + esc(c.id) + '\')">' + esc(L(c.label)) + '</button>';
      }).join('');
    }
    var list = $('#store-list');
    if (!list) return;
    list.innerHTML = STORE_PRODUCTS.map(function (p) {
      return (
        '<article class="group">' +
        '<div class="h-full p-6 flex flex-col group-hover:border-turquoise/30 transition-all bg-surface rounded-[var(--radius-lg)] border border-border">' +
        '<div class="flex items-center justify-between mb-4">' +
        '<span class="text-xs bg-surface border border-border rounded-full px-2 py-0.5 text-text-muted">' + esc(p.type) + '</span>' +
        (p.featured ? '<span class="text-xs bg-turquoise/10 text-turquoise border border-turquoise/20 rounded px-2 py-1">' + L({ fa: 'پیشنهاد ویژه', en: 'Featured' }) + '</span>' : '') +
        '</div>' +
        '<h3 class="font-bold text-text-primary mb-2 group-hover:text-turquoise transition-colors">' + esc(L(p.title)) + '</h3>' +
        '<p class="text-sm text-text-secondary mb-6 flex-1">' + L({ fa: 'دستیابی فوری، لایسنس تجاری، آپدیت‌های رایگان', en: 'Instant access, commercial license, free updates' }) + '</p>' +
        '<div class="flex items-center justify-between pt-4 border-t border-border">' +
        '<div class="flex items-center gap-1 text-warning"><span class="w-4 h-4">★</span><span class="font-bold">' + p.rating + '</span></div>' +
        '<div class="text-2xl font-black gradient-text">' + esc(p.price) + '</div>' +
        '</div>' +
        '</div>' +
        '</article>'
      );
    }).join('');
  }

  function renderChannels() {
    var grid = $('#channels-grid');
    if (!grid) return;
    grid.innerHTML = SOCIAL_CHANNELS.map(function (ch) {
      var target = ch.url.startsWith('http') ? ' target="_blank" rel="noopener noreferrer"' : '';
      return (
        '<a href="' + esc(ch.url) + '"' + target + ' class="flex flex-col items-center gap-3 p-6 rounded-[var(--radius-xl)] transition-all duration-300 group ' + (ch.primary ? 'glass-strong border-2 border-turquoise/30 bg-turquoise/5' : 'glass-card border border-border hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)]') + '">' +
        '<div class="w-14 h-14 rounded-[var(--radius-lg)] flex items-center justify-center transition-all duration-300 ' + (ch.primary ? 'bg-turquoise/15 group-hover:bg-turquoise/25' : 'bg-surface group-hover:bg-surface-hover') + '">' +
        '<span style="color:' + esc(ch.color) + '">' + esc(ch.icon) + '</span>' +
        '</div>' +
        '<span class="font-semibold text-text-primary text-sm">' + esc(L(ch.label)) + '</span>' +
        '</a>'
      );
    }).join('');
  }

  function renderPriceTiers() {
    var container = $('#price-tiers');
    if (!container) return;
    container.innerHTML = PRICE_TIERS.map(function (t) {
      return (
        '<div class="p-6 glass-card rounded-[var(--radius-xl)] border border-border">' +
        '<h3 class="font-bold text-text-primary mb-2">' + esc(L(t.tier)) + '</h3>' +
        '<div class="text-2xl font-black gradient-text mb-2">' + esc(L(t.price)) + '</div>' +
        '<p class="text-sm text-text-secondary">' + esc(L(t.desc)) + '</p>' +
        '</div>'
      );
    }).join('');
  }

  function renderAll() {
    renderHubs();
    renderHubTabs();
    renderEcosystem();
    renderPortfolio();
    renderClients();
    renderNetwork();
    renderCalcServiceTypes();
    renderPlans();
    renderBlog();
    renderStore();
    renderChannels();
    renderPriceTiers();
  }

  // ── Global functions referenced by HTML onclick ───────────────────────

  window.switchTab = function (tab) {
    $$('.tab-item').forEach(function (t) { t.classList.remove('active'); });
    var active = document.querySelector('.tab-item[data-tab="' + esc(tab) + '"]');
    if (active) active.classList.add('active');
  };

  window.selectPlan = function (type) {
    $$('.plan-btn').forEach(function (b) { b.classList.remove('active'); });
    var btn = document.getElementById('plan-' + type);
    if (btn) btn.classList.add('active');
  };

  window.selectScale = function (scale) {
    $$('.scale-btn').forEach(function (b) { b.classList.remove('active'); });
    var btns = $$('.scale-btn');
    btns.forEach(function (b) {
      if (b.getAttribute('onclick') && b.getAttribute('onclick').indexOf(scale) !== -1) b.classList.add('active');
    });
  };

  window.updateAISlider = function (val) {
    var el = $('#ai-slider-val');
    if (el) el.textContent = val + '%';
  };

  window.submitNetworkJoin = function () {
    var name = $('#join-name');
    if (name && name.value.trim()) {
      alert(L({ fa: 'ثبت‌نام شما در شبکه متخصصان X Network ثبت شد.', en: 'Your registration to X Network has been recorded.' }));
      name.value = '';
    } else {
      alert(L({ fa: 'لطفاً نام و تخصص خود را وارد کنید.', en: 'Please enter your name and specialty.' }));
    }
  };

  window.filterBlog = function (cat) {
    $$('.blog-filter').forEach(function (b) { b.classList.remove('active'); });
    var btn = document.getElementById('bf-' + cat);
    if (btn) btn.classList.add('active');
    $$('#blog-grid article').forEach(function (article) {
      article.style.display = (cat === 'all') ? '' : 'none';
    });
  };

  window.toggleTag = function (el) { el.classList.toggle('active'); };

  window.submitBrief = function () {
    alert(L({ fa: 'بریف پروژه با موفقیت ثبت شد.', en: 'Project brief submitted successfully.' }));
  };

  window.searchTracker = function () {
    var id = $('#tracker-id-input');
    var result = $('#tracker-result');
    if (result) {
      result.innerHTML = '<div class="p-4 glass-card"><p>' + L({ fa: 'کد پیگیری:', en: 'Tracking code:' }) + ' <strong>' + esc(id ? id.value : '') + '</strong></p><p>' + L({ fa: 'در حال پردازش', en: 'Processing' }) + '</p></div>';
    }
  };

  window.selectPlanTab = function (type) {
    $$('.plan-tab').forEach(function (b) { b.classList.remove('active'); });
    var btn = document.getElementById('ptab-' + type);
    if (btn) btn.classList.add('active');
  };

  window.scrollToSection = function (id) {
    var el = document.getElementById(id);
    if (el) el.scrollIntoView({ behavior: 'smooth' });
  };

  window.closeBriefModal = function () {
    var m = $('#brief-modal');
    if (m) m.style.display = 'none';
  };

  window.filterPortfolio = function (cat) {
    $$('.portfolio-filter').forEach(function (b) { b.classList.remove('active'); });
    $$('#portfolio-grid article').forEach(function (article) {
      var match = cat === 'all' || article.getAttribute('data-category') === cat;
      article.style.display = match ? '' : 'none';
    });
  };

  window.filterStore = function (cat) {
    $$('.store-cat').forEach(function (b) { b.classList.remove('active'); });
    $$('#store-list article').forEach(function (article) { article.style.display = ''; });
  };

  window.selectServiceType = function (type) {
    $$('.service-btn').forEach(function (b) { b.classList.remove('active'); });
    // highlight clicked button handled inline
  };

  // ── Init ──────────────────────────────────────────────────────────────

  document.addEventListener('DOMContentLoaded', function () {
    // Language toggle
    var langToggle = $('#lang-toggle');
    if (langToggle) {
      langToggle.addEventListener('click', function () {
        setLang(isFa ? 'en' : 'fa');
      });
    }

    renderAll();
  });
})();