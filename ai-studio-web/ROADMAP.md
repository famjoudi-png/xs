# X Studio Web — Master Development Roadmap
## فازبندی بر اساس X OS Protocol، Brand Guidelines، Hub Architecture

---

## 🎯 اصول حاکم (Ground Rules)

| اصل | توضیح |
|------|-------|
| **Premature Scaling** | هر بخشی که برچسب `PHASE-2`/`PHASE-3` دارد فقط بعد از تثبیت MVP ساخته شود |
| **Evidence Policy** | هر ادعا: `CONFIRMED` (از اسناد) / `INFERRED` (استدلال) / `RECOMMENDED` (پیشنهاد) / `GAP` (نیاز به پرسش) |
| **Design Tokens** | Primary: Graphite Black (70%), Secondary: Cool Gray (20%), Accent: Burnt Orange (10%) — رنگ‌های موجود در `globals.css` رعایت شود |
| **Typography** | فارسی: Vazirmatn (self-hosted) | انگلیسی: Satoshi / Neue Haas Grotesk |
| **RTL-First** | ساختار RTL، نه mirror — `dir="rtl"` در `layout.tsx` |
| **Dark-First** | همه کامپوننت‌ها در Dark Mode تست و طراحی شوند |
| **Language** | UI Copy: فارسی | Code/Schema/Route: انگلیسی |

---

## 📦 فاز ۰ — Foundation (MVP-NOW) ✅ **تکمیل شده**

| تسک | وضعیت | منبع |
|-----|-------|------|
| Next.js 16 + React 19 + TS Strict | ✅ | `package.json` |
| Static Export Config (`output: 'export'`) | ✅ | `next.config.ts` |
| Tailwind v4 + CSS Variables Design System | ✅ | `globals.css` |
| Zustand Stores (nav, auth, ai, project) + Persist | ✅ | `src/stores/` |
| NavigationBridge (Router Registration) | ✅ | `src/components/layout/NavigationBridge.tsx` |
| Firebase Config (Lazy Init + Env Vars) | ✅ | `src/lib/firebase.ts` |
| Lucide Icons Fixed (Brand → Generic) | ✅ | ۷ فایل |
| `navigateToWebsiteSection` در همه Teaser/Pageها | ✅ | ۹ کامپوننت |
| FAQ Accordion Bug Fixed (Custom impl) | ✅ | `FAQSection.tsx` |
| Build Pass (30 pages) | ✅ | `npm run build` |

---

## 📦 فاز ۱ — Core Website Polish (MVP-NOW) **در حال اجرا**

### ۱.۱ Hero Section — 21st Century Transitions
**منبع:** Brand Guidelines §۷، X_OS_AI_Native_Workflow_Protocol §۱ Design Tokens

| زیرتسک | توضیح | اولویت |
|--------|-------|-------|
| **Entrance Animation** | Staggered reveal: Badge → H1 → P → CTA → Trust Indicators (300ms stagger) | P0 |
| **Background Motion** | Subtle gradient shift (CSS `@keyframes` + `prefers-reduced-motion`) | P1 |
| **Scroll Reveal** | IntersectionObserver برای sections بعدی (Pipeline, Hubs, Teasers) | P1 |
| **Micro-interactions** | Button hover/tap states، Card hover lift، Icon rotate | P0 |
| **Performance** | `will-change` فقط روی transform/opacity، GPU acceleration | P1 |

**مقایسه با اسکرین‌شات‌ها:** `C:\Users\Mohan\Open code\ScreenShot\` — Hero باید «نخستین درک برند» باشد: Graphite bg، Turquoise accent، Vazirmatn Bold، whitespace بالا.

### ۱.۲ Pipeline Infographic — Interactive & Animated
**منبع:** X_OS Protocol Track D (Phases 5-13), Media OS 8 Stages

| زیرتسک | توضیح |
|--------|-------|
| **8-Stage Visual** | Horizontal timeline با numbered gates (G1-G10) |
| **Hover/Click Detail** | Tooltip/Modal برای هر فاز: Input → Output → Owner → Gate Criteria |
| **Progress Indicator** | Current project phase highlight (از store) |
| **Animation** | Stage connect lines draw on scroll (SVG stroke-dashoffset) |

### ۱.۳ HubsGrid — Card Interactions
**منبع:** Hub Architecture (8 Hubs), Brand Guidelines §۹ Imagery

| زیرتسک | توضیح |
|--------|-------|
| **Icon Animation** | Hover: scale 1.1 + color shift + glow |
| **Card 3D Tilt** | `transform: perspective(1000px) rotateX/Y` بر اساس mouse position |
| **Staggered Entrance** | 100ms delay per card (CSS `--delay`) |
| **Click → Navigate** | `navigateToWebsiteSection('HUBS', hub)` — вже پیاده |

### ۱.۴ All Teaser Sections — Consistent Polish
**Teasers:** Nexus, Portfolio, Academy, Store, Venture, Clients, Network, Contact

| استاندارد | اعمال شود |
|-----------|-----------|
| Container | `container-main` + `space-y-20` |
| Entrance | `animate-slide-up` با stagger |
| Hover State | `glass-card` → `hover:border-turquoise/30` + `shadow-glow-turquoise` |
| CTA Button | `btn-primary` / `btn-outline` consistent |
| RTL Copy | همه متن‌ها فارسی، فقط Route انگلیسی |

---

## 📦 فاز ۲ — Dashboard & Auth (MVP-NOW)

### ۲.۱ Auth Pages — Polish & Accessibility
| صفحه | تسک‌ها |
|------|-------|
| `/login` | Form validation (Zod), Google OAuth button, 2FA toggle, Error states RTL |
| `/2fa` | QR code display, TOTP input, Backup codes, Accessible labels |
| `/dashboard/profile` | Avatar upload (Firebase Storage), Name/Email/Role edit, Theme/Language sync |

### ۲.۲ Dashboard Layout — Ops Board (Heart of MVP)
**منبع:** X_OS Protocol §۴ Role-Based UI — Team View

| کامپوننت | وضعیت | تسک باقی‌مانده |
|----------|-------|---------------|
| Sidebar | ✅ | Collapse/Expand smooth (CSS transition) |
| TopBar | ✅ | Search debounce، Notifications dropdown |
| Projects Kanban | ⚠️ | Columns = 15 Phases، Drag&Drop (dnd-kit) |
| Project Card | ⚠️ | Phase badge، Health score، Due date، Quick actions |
| Empty/Loading/Error States | ❌ | Skeleton loaders، Empty illustrations، Error boundaries |

### ۲.۳ Phase 0 Lead Intake — Form Wizard
**منبع:** X_OS Protocol Phase 0 (Track A)

| Step | Fields | Validation |
|------|--------|------------|
| 1. Contact | Name, Email, Phone, Company | Required, Email format |
| 2. Brief | Industry, Problem, Audience, KPI, Budget, Deadline | Required, Char limits |
| 3. Confirm | Summary + Submit → Create Lead + Temp Project Code | Zod schema |

---

## 📦 فاز ۳ — AI Features (PHASE-2 → بعد از ۵ پروژه واقعی)

### ۳.۱ AI Chat (`/ai/chat`)
- **MVP-NOW:** Basic Gemini chat، conversation history (localStorage)
- **PHASE-2:** Context injection (project data)، Prompt templates، Token usage tracking

### ۳.۲ AI Remixer (`/ai/remixer`)
- **MVP-NOW:** Text input → Style transfer (preset prompts)
- **PHASE-2:** Image/Video prompt generation، Higgsfield/Veo integration via Firebase Functions

### ۳.۳ AI Agents (Backend)
| Agent | Phase | Maturity |
|-------|-------|----------|
| Discovery Draft | 1 | PHASE-2 |
| Research/Competitor | 2 | PHASE-2 |
| Strategy Draft | 3 | PHASE-2 |
| Moodboard | 4 | PHASE-2 |
| QA Pre-Score | 8 | PHASE-2 |
| Knowledge Extraction | 13 | PHASE-2 |

**قانون:** Agent فقط بعد از ۱۰ اجرای انسانی + مستندسازی SOP ساخته شود (Production Bible).

---

## 📦 فاز ۴ — X OS Core Modules (PHASE-2/PHASE-3)

### ۴.۱ Project State Machine (Backend)
**منبع:** X_OS Protocol §۳ Entities + §۱ Stage Gates

```typescript
// State Machine (MVP-NOW: manual transitions only)
type ProjectStatus = 'draft' | 'active' | 'on_hold' | 'blocked' | 'delivered' | 'closed';
type Phase = 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 | 14;

// Gate Approvals (required for transition)
interface GateApproval {
  gateId: 'G1_Discovery' | 'G2_Strategy' | 'G3_Creative' | 'G4_Script' | 
          'G5_ProductionReady' | 'G6_ProductionReview' | 'G7_PostProduction' | 
          'G8_QA' | 'G9_ClientApproval' | 'G10_Knowledge';
  approvedBy: string;
  approvedAt: string;
  criteria: Record<string, boolean>;
}
```

### ۴.۲ Knowledge Capture (Phase 13) — Gate 10 Mandatory
- **Wizard UI:** Lessons Learned، SOP/Prompt提案، Case Study Summary
- **Backend:** `KnowledgeItem`، `SOP`، `Prompt` entities + Versioning
- **Trigger:** Project cannot close without Gate 10 approval

### ۴.۳ Continuous Improvement (Phase 14) — PHASE-3
- Pattern Detection across projects
- SOP Diff Viewer، Changelog
- Requires historical data (≥5 closed projects)

---

## 📦 فاز ۵ — Ecosystem Layer (PHASE-2/3)

| ماژول | Route | Maturity | Dependency |
|-------|-------|----------|------------|
| **X Academy** | `/academy` | MVP-NOW (Static) → PHASE-2 (LMS) | Courses data |
| **X Store** | `/store` | MVP-NOW (Static) → PHASE-2 (Payments) | Products data |
| **X Nexus** | `/nexus` | MVP-NOW (Calculator) → PHASE-2 (Marketplace) | Package Comparator |
| **X Network** | `/network` | PHASE-2 | Specialist profiles |
| **X Venture** | `/venture` | MVP-NOW (Static) → PHASE-2 (Deal Flow) | Portfolio data |
| **X IP** | `/ip` | PHASE-3 | Knowledge Capture output |

---

## 🐛 Bug Fixes Priority (Current Sprint)

| # | Bug | File | Fix |
|---|-----|------|-----|
| 1 | FAQ Accordion Jump | `FAQSection.tsx` | ✅ Custom impl with maxHeight animation |
| 2 | Hydration Mismatch (TopBar `aria-current`) | `TopBar.tsx` | ✅ Used `useNavigationStore` selector |
| 3 | Hydration Mismatch (HubsGrid Icon casing) | `HubsGrid.tsx` | ✅ Explicit component map |
| 4 | `navigateToWebsiteSection` missing | 9 components | ✅ Added imports + destructure |
| 5 | TypeScript Errors (22) | Multiple | Non-blocking (`ignoreBuildErrors: true`) — fix incrementally |

---

## 🎨 Design System Audit (Against Brand Guidelines)

| Token | Current (`globals.css`) | Brand Guidelines | Action |
|-------|------------------------|------------------|--------|
| Primary | `#0B0F19` (Midnight) | Graphite Black | ✅ Match |
| Secondary | `#1A1F2E` (Surface) | Cool Gray | ✅ Match |
| Accent | `#00E5FF` (Turquoise) | Electric Cyan / Burnt Orange | ⚠️ **GAP** — Brand says Burnt Orange (#FF6B00 Copper) is accent |
| Font FA | Vazirmatn | IRANSansX | ⚠️ **GAP** — Vazirmatn OK if IRANSansX unavailable |
| Font EN | System UI | Satoshi / Neue Haas | ⚠️ **GAP** — Add Satoshi via `@fontsource` |
| Accent Usage | Turquoise everywhere | Max 1 accent per screen | ⚠️ **Refactor needed** |

**Action:** Audit all `turquoise` usage → restrict to 1 per screen، introduce `copper` (`#FF6B00`) as true accent.

---

## 📋 Execution Protocol (Prompt-Driven)

### برای هر فاز:
```
1. انتخاب فاز (مثلاً: "Phase 1.1 Hero Entrance")
2. اجرای Sub-prompt مربوطه در AI Studio
3. کد تولید شده → پیاده‌سازی در ریپو
4. `npm run build` + `npm run dev` + تست CDP
5. Quality Gate چک‌لیست (بخش ۷ X_OS Protocol)
6. Commit + Push → Netlify Preview Deploy
7. تایید → Phase بعد
```

### Sub-prompt Template (Phase N):
```
GENERATE UI FOR PHASE [N]:
Using the protocol above, produce for Phase [N] only:
1) Screen name + which role(s) see it
2) Layout description (sections, not pixels) — RTL, dark-first, tokens from Section 1
3) Component list (forms, cards, tables, toggles, etc.) with Persian labels
4) States: empty / loading / error / success
5) The exact user action that triggers the Gate/transition to the next phase
6) Maturity tag (MVP-NOW / PHASE-2 / PHASE-3) for each element
Keep it implementation-ready for a frontend engineer, not a mood description.
```

---

## 📅 Timeline (Realistic)

| هفته | فاز | تحویل‌ها |
|------|-----|----------|
| ۱ | ۱.۱-۱.۴ | Hero, Pipeline, Hubs, Teasers polished |
| ۲ | ۲.۱-۲.۳ | Auth, Dashboard Kanban, Phase 0 Wizard |
| ۳ | Netlify Deploy + Firebase Auth Domains + Custom Domain |
| ۴ | ۳.۱-۳.۲ | AI Chat/Remixer MVP-NOW |
| ۵+ | ۴-۵ | بر اساس تراکم پروژه واقعی (Premature Scaling Rule) |

---

## 🔗Quick Links
- **X_OS Protocol:** `C:\Users\Mohan\Open code\MD\X_OS_AI_Native_Workflow_Protocol.md`
- **Brand Guidelines:** `C:\Users\Mohan\Open code\MD\Brand Guidelines.md`
- **Hub Architecture:** `C:\Users\Mohan\Open code\MD\X-Master-Document-Part5-Hubs.md`
- **Screenshots Reference:** `C:\Users\Mohan\Open code\ScreenShot\`
- **Android Skill:** `C:\Users\Mohan\Open code\Skill\ui-ux-pro-max-skill-main\`
- **remix-x-studio (Android App):** `C:\Users\Mohan\Open code\remix-x-studio\`

---

## 🚀 Next Immediate Action
```
ادامه → Phase 1.1 Hero Section Entrance Animations
```