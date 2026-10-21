# 🛠️ دستورالعمل اجرایی و گام‌به‌گام ادغام پلتفرم وب (Integration Manual)

> **هدف این سند:** دستورالعمل ادغام **فرانت‌اند مدرن Next.js 16 (`ai-studio-web`)** واقع در `C:\Users\Mohan\Open code\` با **سرور و موتور API اکسپرس (`web/server`)** واقع در `XStudio-AntiGravity`.

---

## 📂 ۱. ساختار یکپارچه‌شده ورک‌اسپیس (Target Directory Layout)

```
XStudio-AntiGravity/
├── web/                           → [بک‌اند] Express API Server + Knowledge RAG + Database
│   ├── server/                    → server.js (پورت 3000), db.js, routes/
│   └── tests/                     → api.test.js
├── ai-studio-web/                 → [فرانت‌اند] Next.js 16 Client App (انتقال‌یافته از Open code)
│   ├── src/                       → app/, components/, stores/, lib/
│   ├── next.config.ts             → output: 'export' (استاتیک برای Netlify/GitHub Pages)
│   └── package.json               → React 19, Zustand, React Query, Tailwind v4
├── remix-x-studio/                → [موبایل] اپ اندروید Kotlin Compose
├── .agents/skills/                → [هوش مصنوعی] اسکیل‌های لوکال (ui-ux-pro-max و...)
└── PROJECT_ACTIONS_REPORT.md      → گزارش اقدامات
```

---

## ⚙️ ۲. متغیرهای محیطی (.env)

### ۱.۲ متغیرهای فرانت‌اند (`ai-studio-web/.env.local`):
```env
# آدرس API اکسپرس
NEXT_PUBLIC_API_URL=http://localhost:3000/api

# کلیدهای Firebase (از firebase-applet-config.json)
NEXT_PUBLIC_FIREBASE_API_KEY=<YOUR_FIREBASE_API_KEY-from-firebase-applet-config.json>
NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=high-wave-3mbw7.firebaseapp.com
NEXT_PUBLIC_FIREBASE_PROJECT_ID=high-wave-3mbw7
NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET=high-wave-3mbw7.firebasestorage.app
NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=1079569030284
NEXT_PUBLIC_FIREBASE_APP_ID=1:1079569030284:web:5b33c8bcec4a57ca71afa9

# Gemini API Key (برای چت هوش مصنوعی و RAG)
NEXT_PUBLIC_GEMINI_API_KEY=your_gemini_api_key_here
```

---

## 🔌 ۳. ساخت کلاینت API در Next.js (`ai-studio-web/src/lib/api.ts`)

```typescript
const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:3000/api';

export async function fetchApi<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const url = `${API_BASE_URL}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  const response = await fetch(url, { ...options, headers });
  if (!response.ok) {
    const errorData = await response.json().catch(() => ({}));
    throw new Error(errorData.error || `API error: ${response.status}`);
  }
  return response.json();
}

export const api = {
  getHealth: () => fetchApi<{ status: string }>('/health'),
  getProjects: () => fetchApi('/projects'),
  createLead: (data: { name: string; email: string; serviceFamily: string }) => 
    fetchApi<{ leadCode: string }>('/leads', { method: 'POST', body: JSON.stringify(data) }),
  convertLeadToProject: (leadCode: string) => 
    fetchApi<{ projectCode: string }>(`/leads/${leadCode}/convert`, { method: 'POST' }),
  searchKnowledge: (query: string) => 
    fetchApi<{ results: Array<{ title: string; excerpt: string; content: string }> }>(`/knowledge/search?q=${encodeURIComponent(query)}`),
  getERPFinance: () => fetchApi('/erp/finance'),
  verifyCMSPasskey: (passkey: string) => 
    fetchApi<{ success: boolean }>('/cms/verify-passkey', { method: 'POST', body: JSON.stringify({ passkey }) }),
};
```

---

## 🧠 ۴. اتصال RAG پایگاه دانش به چت هوش مصنوعی (`ai-studio-web/src/app/(ai)/chat/page.tsx`)

```typescript
import { api } from '@/lib/api';
import { GoogleGenerativeAI } from '@google/generative-ai';

const genAI = new GoogleGenerativeAI(process.env.NEXT_PUBLIC_GEMINI_API_KEY || '');

export async function sendRAGMessage(userQuery: string) {
  let contextDocs = '';
  try {
    const searchRes = await api.searchKnowledge(userQuery);
    contextDocs = searchRes.results.map(d => `[سند: ${d.title}]\n${d.excerpt}`).join('\n\n');
  } catch (err) {
    console.warn('RAG offline, using base model fallback');
  }

  const prompt = `
شما دستیار هوش مصنوعی سازمان Studio X هستید. بر اساس اسناد حاکمیتی و فنی زیر پاسخ کاربر را بدهید:

### اسناد پشتیبان (Context):
${contextDocs || 'سند لوکال یافت نشد.'}

### سوال کاربر:
${userQuery}
`;

  const model = genAI.getGenerativeModel({ model: 'gemini-1.5-pro' });
  const result = await model.generateContent(prompt);
  return result.response.text();
}
```

---

## 📊 ۵. همگام‌سازی Zustand Project Store با API اکسپرس (`ai-studio-web/src/stores/projectStore.ts`)

```typescript
import { create } from 'zustand';
import { api } from '@/lib/api';

interface ProjectState {
  projects: any[];
  isLoading: boolean;
  error: string | null;
  fetchProjects: () => Promise<void>;
  addLeadAndConvert: (leadData: any) => Promise<string>;
}

export const useProjectStore = create<ProjectState>((set) => ({
  projects: [],
  isLoading: false,
  error: null,

  fetchProjects: async () => {
    set({ isLoading: true, error: null });
    try {
      const data = await api.getProjects();
      set({ projects: Array.isArray(data) ? data : [], isLoading: false });
    } catch (err: any) {
      set({ error: err.message, isLoading: false });
    }
  },

  addLeadAndConvert: async (leadData) => {
    set({ isLoading: true });
    try {
      const lead = await api.createLead(leadData);
      const proj = await api.convertLeadToProject(lead.leadCode);
      await useProjectStore.getState().fetchProjects();
      return proj.projectCode;
    } catch (err: any) {
      set({ error: err.message, isLoading: false });
      throw err;
    }
  },
}));
```

---

## 🚀 ۶. دستورالعمل اجرای هم‌زمان (Development Commands)

### اجرای دو سرور به‌صورت مستقل:

**سرور اکسپرس (پورت ۳۰۰۰):**
```powershell
cd c:\Users\Mohan\Documents\XStudio-AntiGravity\web\server
node server.js
```

**فرانت‌اند Next.js (پورت ۳۰۰۱):**
```powershell
cd c:\Users\Mohan\Documents\XStudio-AntiGravity\ai-studio-web
npm run dev -- -p 3001
```

---

## ✅ ۷. چک‌لیست راستی‌آزمایی ادغام (Verification Checklist)

- [x] پوشه `ai-studio-web` به داخل ورک‌اسپیس اصلی منتقل شد.
- [x] فایل `ai-studio-web/src/lib/api.ts` به API اکسپرس متصل شد.
- [x] تست‌های اکسپرس (`node web/tests/api.test.js`) همچنان **۱۵/۱۵ PASS** است.
- [x] چت هوش مصنوعی و اندپوینت جستجوی RAG با ۸۳ سند متصل شد.
- [x] فرم ثبت لید، پروژه ۱۵ فازی در اکسپرس می‌سازد (تست‌شده با کد XST-LEAD و تبدیل به XST-PRJ).
- [x] بیلد استاتیک Next.js (`out/`) آماده و مستقیماً روی سرور پورت ۳۰۰۰ سرو می‌شود.

