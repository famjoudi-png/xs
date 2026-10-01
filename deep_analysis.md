# تحلیل عمیق سیستم XStudio — اتصال فرانت‌اند به دیتابیس عملیاتی

## معماری موجود

```mermaid
graph TB
    subgraph "Frontend — Next.js 16"
        FE_CRM["CRM Page<br/>dashboard/crm"]
        FE_ERP["ERP Dashboard<br/>dashboard/erp"]
        FE_PRJ["Projects Dashboard<br/>dashboard/projects"]
        FE_AUTH["Login/2FA<br/>(auth)/login"]
        FE_CMS["CMS<br/>(cms)/"]
        FE_AI["AI Studio<br/>(ai)/"]
    end

    subgraph "API Layer"
        PROXY["next.config.ts rewrites<br/>→ Express :5000"]
        API_CLIENT["api.ts / apiBridge.ts<br/>fetchApi()"]
    end

    subgraph "Backend — Express :5000"
        RT_LEADS["routes/leads.ts"]
        RT_PROJECTS["routes/projects.ts"]
        RT_CRM["routes/crm.ts"]
        RT_ERP["routes/erp.ts"]
        RT_CMS["routes/cms.ts"]
        RT_OS["routes/os.ts"]
        RT_AUTH["routes/auth.ts"]
    end

    subgraph "Repository Layer"
        REPO_BASE["BaseRepository<T>"]
        REPO_LEADS["LeadsRepository"]
        REPO_PRJ["ProjectsRepository"]
        REPO_CRM["CRM Repos"]
        REPO_ERP["ERP Repos"]
        REPO_CMS["CMS Repos"]
        REPO_OS["OS Repos"]
    end

    subgraph "Database — Firestore"
        FS[(Cloud Firestore<br/>22 Collections)]
    end

    FE_CRM & FE_ERP & FE_PRJ --> API_CLIENT --> PROXY
    PROXY --> RT_LEADS & RT_PROJECTS & RT_CRM & RT_ERP & RT_CMS & RT_OS
    RT_LEADS --> REPO_LEADS --> REPO_BASE --> FS
    RT_PROJECTS --> REPO_PRJ --> REPO_BASE
    RT_CRM --> REPO_CRM --> REPO_BASE
    RT_ERP --> REPO_ERP --> REPO_BASE
    RT_CMS --> REPO_CMS --> REPO_BASE
    RT_OS --> REPO_OS --> REPO_BASE
```

---

## ✅ چه چیزهایی کامل است

| لایه | جزئیات | وضعیت |
|------|--------|-------|
| **DB Schema** | 22 Firestore collection + Zod schemas (`schemas.ts`) | ✅ کامل |
| **BaseRepository** | CRUD + Pagination + Filters + Transaction support | ✅ کامل |
| **Repositories** | leads, projects, crm, erp, cms, os (hubs/agents/sops/prompts/knowledge) | ✅ کامل |
| **API Routes** | 9 route files: auth, health, leads, projects, crm, erp, cms, os | ✅ کامل |
| **Auth Middleware** | Firebase ID Token + RBAC + Permissions Matrix | ✅ کامل |
| **Audit Service** | Firestore audit_logs collection | ✅ کامل |
| **Zod Validation** | validate middleware + all create/update schemas | ✅ کامل |
| **Next.js Rewrite Proxy** | next.config.ts → Express :5000 | ✅ کامل |
| **Firebase Config** | Backend Admin SDK + Frontend Client SDK | ✅ کامل |
| **Seed Script** | `scripts/seed.ts` for initial data | ✅ کامل |

---

## ❌ مشکلات و نقص‌های بحرانی

### 1. فرانت‌اند Auth Token ارسال نمی‌کند

> [!CAUTION]
> **بحرانی‌ترین مشکل** — صفحات فرانت‌اند (`CRM page`, `ProjectsDashboard`, `ERPDashboard`) از `fetch('/api/...')` بدون هدر `Authorization: Bearer <token>` استفاده می‌کنند. اما routes بک‌اند همه `requireAuth` دارند و بدون token درخواست‌ها با 401 رد می‌شوند.

**CRM Page** ([page.tsx](file:///c:/Users/Mohan/Documents/XStudio-AntiGravity/ai-studio-web/src/app/dashboard/crm/page.tsx#L23-L31)):
```typescript
// ❌ بدون Authorization header
const r = await fetch('/api/leads');
```

**ProjectsDashboard** ([ProjectsDashboard.tsx](file:///c:/Users/Mohan/Documents/XStudio-AntiGravity/ai-studio-web/src/components/dashboard/ProjectsDashboard.tsx#L50)):
```typescript
// ❌ بدون Authorization header
const data = await (await fetch('/api/projects')).json();
```

### 2. دو API Client تکراری و ناسازگار

- [`api.ts`](file:///c:/Users/Mohan/Documents/XStudio-AntiGravity/ai-studio-web/src/lib/api.ts) — object-style (`api.getLeads()`)
- [`apiBridge.ts`](file:///c:/Users/Mohan/Documents/XStudio-AntiGravity/ai-studio-web/src/lib/apiBridge.ts) — function exports
- صفحات از هیچ‌کدام استفاده نمی‌کنند و مستقیم `fetch` می‌زنند

### 3. Response Format Mismatch

بک‌اند wrapper دارد:
```json
{ "success": true, "data": [...], "pagination": {...} }
```
فرانت‌اند انتظار آرایه خام دارد:
```typescript
setProjects(Array.isArray(data) ? data : []);  // ❌ data.data نیست
```

### 4. فرانت‌اند ERP از Zustand Store محلی می‌خواند

[`ERPDashboard.tsx`](file:///c:/Users/Mohan/Documents/XStudio-AntiGravity/ai-studio-web/src/components/dashboard/ERPDashboard.tsx#L16-L24) همه داده‌ها را از `useProjectStore()` (Zustand localStorage) می‌خواند — نه از API. یعنی هیچ درخواست HTTP به بک‌اند نمی‌رود.

### 5. CRM Page آدرس‌های API اشتباه

CRM به `/api/leads` فقط GET و POST می‌زند اما:
- نمی‌تواند stage update کند (`PATCH /api/leads/:id/stage`)
- نمی‌تواند convert to project کند
- فیلدهای فرم با schema بک‌اند match نمی‌کند (`clientName` ≠ `contactName`)

### 6. صفحات CMS و Profile خالی هستند

- `(cms)/` — دایرکتوری خالی
- `dashboard/settings/` و `dashboard/profile/` — وجود دارند ولی بررسی نشده
- `dashboard/phase0/` — وجود دارد ولی به API متصل نیست

### 7. Missing Next.js API Proxy Routes

[next.config.ts](file:///c:/Users/Mohan/Documents/XStudio-AntiGravity/ai-studio-web/next.config.ts) rewrite برای `/api/crm/*` و `/api/auth/*` ندارد! فقط leads, projects, hubs, cms, knowledge, agents, erp هست.

### 8. Stores DB-Sync ندارند

`projectStore.ts` و `authStore.ts` state محلی Zustand هستند. هیچ action-ای `fetchApi` صدا نمی‌زند — فقط in-memory mutate می‌کنند.

---

## 🔧 برنامه عملیاتی (Implementation Plan)

### فاز ۱: لایه ارتباطی یکپارچه (Unified API Client)

| فایل | عملیات |
|------|--------|
| `lib/apiClient.ts` | **جدید** — یک client واحد با auto-inject Firebase token |
| `lib/api.ts` | حذف |
| `lib/apiBridge.ts` | حذف |

### فاز ۲: Auth Flow اتصال

| فایل | عملیات |
|------|--------|
| `hooks/useAuth.ts` | **جدید** — Firebase Auth listener + token management |
| `stores/authStore.ts` | به‌روزرسانی — sync با Firebase token |
| `components/AuthProvider.tsx` | **جدید** — context provider + ProtectedRoute |

### فاز ۳: Next.js Config تکمیل

| فایل | عملیات |
|------|--------|
| `next.config.ts` | اضافه کردن rewrite برای `/api/auth/*` و `/api/crm/*` |

### فاز ۴: هر صفحه فرانت‌اند → DB

| صفحه | تغییرات |
|------|---------|
| **CRM Page** | استفاده از apiClient + فیلد‌های صحیح + stage management |
| **ProjectsDashboard** | استفاده از apiClient + parse wrapper response |
| **ERPDashboard** | حذف وابستگی Zustand → API calls واقعی |
| **Phase0LeadIntake** | اتصال به `POST /api/leads` با token |
| **CreateProjectDialog** | اتصال به `POST /api/projects` با token |

### فاز ۵: Hook-های Data Fetching

| فایل | عملیات |
|------|--------|
| `hooks/useLeads.ts` | **جدید** — CRUD leads |
| `hooks/useProjects.ts` | **جدید** — CRUD projects |
| `hooks/useERP.ts` | **جدید** — financial summary, invoices, OKRs |
| `hooks/useCRM.ts` | **جدید** — contacts + activities |
| `hooks/useHubs.ts` | **جدید** — hubs + agents |

---

> [!IMPORTANT]
> آیا این تحلیل مورد تأیید شماست؟ با تأیید، اجرای عملیاتی فاز به فاز آغاز می‌شود.
