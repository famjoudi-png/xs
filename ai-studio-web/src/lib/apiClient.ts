/**
 * X Studio — Unified API Client (Phase 18)
 *
 * Single source of truth for ALL frontend ↔ backend communication.
 * - Auto-injects Authorization: Bearer <Firebase ID token>
 * - Normalizes both response shapes:
 *     * Express legacy: raw array / object
 *     * Express new:   { success: true, data: T, pagination? }
 * - Exposes typed methods for every domain (leads, projects, hubs, knowledge, ERP, CMS, agents)
 * - Replaces: api.ts, apiBridge.ts, and all raw fetch('/api/...') calls
 */

import { getFirebaseAuth } from './firebase';

/** Payload for creating new leads (Phase 0). */
export interface LeadPayload {
  name?: string;
  clientName?: string;
  contactName?: string;
  contactPerson?: string;
  email?: string;
  contactEmail?: string;
  phone?: string;
  contactPhone?: string;
  serviceFamily?: string;
  serviceType?: string;
  projectTitle?: string;
  budgetTier?: string;
  budgetEstimateUsd?: number;
  notes?: string;
}

/** Result type for AI knowledge RAG search (Next.js /api/ai/knowledge route) */
export interface AiKnowledgeSearchResult {
  query: string;
  topK: number;
  count: number;
  results: Array<{
    id: string;
    title: string;
    source: string;
    section?: string;
    score: number;
    content: string;
  }>;
  stats?: {
    documents: number;
    chunks: number;
    builtAt: string;
    warningsCount: number;
  };
}

/** Base URL — same logic as legacy api.ts / apiBridge.ts */
const API_BASE_URL = typeof window !== 'undefined'
  ? (process.env.NEXT_PUBLIC_API_URL || '/api')
  : (process.env.INTERNAL_API_URL || 'http://127.0.0.1:3000/api');

/** Normalized result wrapper returned by ALL apiClient methods */
export interface ApiResult<T> {
  data: T;
  pagination?: { page: number; pageSize: number; total: number; totalPages: number };
  rawSuccess?: boolean; // true when backend returned { success: true }
}

/** T-038: Express JWT obtained via POST /api/auth/firebase token exchange.
 *  When present it takes precedence over the Firebase ID token, because the
 *  Express requireAuth middleware only accepts its own signed JWTs. */
const EXPRESS_TOKEN_KEY = 'xstudio.expressToken';
let expressTokenCache: string | null = null;

export function getExpressToken(): string | null {
  if (expressTokenCache) return expressTokenCache;
  if (typeof window === 'undefined') return null;
  try {
    expressTokenCache = window.localStorage.getItem(EXPRESS_TOKEN_KEY);
  } catch {
    expressTokenCache = null;
  }
  return expressTokenCache;
}

export function setExpressToken(token: string | null) {
  expressTokenCache = token;
  if (typeof window === 'undefined') return;
  try {
    if (token) window.localStorage.setItem(EXPRESS_TOKEN_KEY, token);
    else window.localStorage.removeItem(EXPRESS_TOKEN_KEY);
  } catch {
    // storage unavailable (private mode) — token stays in memory only
  }
}

/** Internal: fetch with auth + normalization */
async function fetchWithAuth<T>(endpoint: string, options: RequestInit = {}): Promise<ApiResult<T>> {
  // 1) Prefer the Express JWT (T-038); fall back to the Firebase ID token
  let authHeader: string | undefined;
  const expressToken = getExpressToken();
  if (expressToken) {
    authHeader = `Bearer ${expressToken}`;
  } else {
    const auth = getFirebaseAuth();
    if (auth?.currentUser) {
      try {
        const token = await auth.currentUser.getIdToken();
        authHeader = `Bearer ${token}`;
      } catch {
        // Token refresh failed — proceed without auth (backend will 401 if needed)
      }
    }
  }

  // 2) Build headers
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> || {}),
  };
  if (authHeader) headers.Authorization = authHeader;

  // 3) Execute request
  const url = `${API_BASE_URL}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
  const response = await fetch(url, { ...options, headers });

  // 4) Parse JSON (or throw)
  const json = await response.json().catch(() => ({})) as any;

  // 5) Handle HTTP errors
  if (!response.ok) {
    const message = json?.error || json?.message || `API error: ${response.status} ${response.statusText}`;
    throw new ApiError(message, response.status, json);
  }

  // 6) Normalize shape
  // Legacy Express: returns raw array/object directly
  // New Express: returns { success: true, data: [...], pagination? }
  if (json && typeof json === 'object' && 'success' in json && 'data' in json) {
    return {
      data: json.data as T,
      pagination: json.pagination,
      rawSuccess: json.success === true,
    };
  }
  // Legacy raw response
  return { data: json as T, rawSuccess: undefined };
}

/** Typed error class for callers that want structured error handling */
export class ApiError extends Error {
  readonly status: number;
  readonly body: any;
  constructor(message: string, status: number, body: any) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}

export const apiClient = {
  // Health
  getHealth: () => fetchWithAuth<{ status: string; knowledgeDocsCount: number; activeProjects: number }>('/health'),

  // Leads (Phase 0)
  getLeads: () => fetchWithAuth<any[]>('/leads'),
  createLead: (data: LeadPayload) =>
    fetchWithAuth<{ success: boolean; leadCode: string; lead: any }>('/leads', {
      method: 'POST',
      body: JSON.stringify(data),
    }),
  convertLeadToProject: (leadCode: string, overrides: any = {}) =>
    fetchWithAuth<{ success: boolean; projectCode: string; project: any }>(`/leads/${leadCode}/convert`, {
      method: 'POST',
      body: JSON.stringify(overrides),
    }),

  // Projects (15-Phase Flow)
  getProjects: () => fetchWithAuth<any[]>('/projects'),
  getProjectById: (id: string) => fetchWithAuth<any>(`/projects/${id}`),
  createProject: (projectData: any) =>
    fetchWithAuth<any>('/projects', { method: 'POST', body: JSON.stringify(projectData) }),
  deleteProject: (id: string) =>
    fetchWithAuth<any>(`/projects/${id}`, { method: 'DELETE' }),
  advanceProjectPhase: (projectId: string, notes?: string) =>
    fetchWithAuth<any>(`/projects/${projectId}/advance`, {
      method: 'POST',
      body: JSON.stringify({ notes }),
    }),

  // Hubs (8 Hubs)
  getHubs: () => fetchWithAuth<any[]>('/hubs'),
  getHubById: (id: string) => fetchWithAuth<any>(`/hubs/${id}`),

  // Knowledge Graph (86 Governance Documents)
  // RAG search → Next.js route /api/ai/knowledge (local TF-IDF over Scripts/ + store.json)
  searchKnowledge: (query: string, topK = 5) =>
    fetchWithAuth<AiKnowledgeSearchResult>('/ai/knowledge', {
      method: 'POST',
      body: JSON.stringify({ query, topK }),
    }),
  getGovernanceDocuments: (query?: string, category?: string) => {
    const params = new URLSearchParams();
    if (query) params.append('query', query);
    if (category) params.append('category', category);
    return fetchWithAuth<any[]>(`/knowledge/documents?${params.toString()}`);
  },

  // ERP & Financials
  getERPFinance: () => fetchWithAuth<any>('/erp/finance'),
  getERPOkrs: () => fetchWithAuth<any[]>('/erp/okrs'),
  getNexusPartners: () => fetchWithAuth<any[]>('/erp/nexus'),
  getTeam: () => fetchWithAuth<any[]>('/erp/team'),

  // CMS (Headless)
  verifyCmsPasskey: (passkey: string) =>
    fetchWithAuth<{ success: boolean; token?: string; role?: string }>('/cms/verify-passkey', {
      method: 'POST',
      body: JSON.stringify({ passkey }),
    }),
  getCmsSchemas: () => fetchWithAuth<any[]>('/cms/schemas'),
  getCmsRecords: (schemaSlug?: string) =>
    fetchWithAuth<any[]>(schemaSlug ? `/cms/records?schema=${schemaSlug}` : '/cms/records'),
  createCmsRecord: (draft: Record<string, unknown>, passkey?: string) =>
    fetchWithAuth<any>('/cms/records', {
      method: 'POST',
      headers: passkey ? { 'x-cms-passkey': passkey } : {},
      body: JSON.stringify(draft),
    }),
  deleteCmsRecord: (id: string, passkey?: string) =>
    fetchWithAuth<any>(`/cms/records/${id}`, {
      method: 'DELETE',
      headers: passkey ? { 'x-cms-passkey': passkey } : {},
    }),

  // AI Agent Mesh (30 Orchestrated Agents)
  getAgents: () => fetchWithAuth<any[]>('/agents'),
  runAgentTask: (agentId: string, prompt: string, context: any = {}) =>
    fetchWithAuth<{ success: boolean; result: any }>(`/agents/${agentId}/run`, {
      method: 'POST',
      body: JSON.stringify({ prompt, context }),
    }),

  // KPI / OS (X OS Media OS)
  getKpiOverview: () => fetchWithAuth<any>('/kpi/overview'),
  getOsStatus: () => fetchWithAuth<any>('/os/status'),

  // Auth profile (Phase 19 / T-035)
  getMe: () => fetchWithAuth<{ user: any; permissions: string[] }>('/auth/me'),
  updateMe: (data: { displayName?: string; hubRole?: string }) =>
    fetchWithAuth<{ success: boolean; user: any }>('/auth/me', {
      method: 'PUT',
      body: JSON.stringify(data),
    }),

  // T-038: exchange a Firebase ID token for an Express JWT and cache it.
  // Call once after every Firebase sign-in; on failure (offline, verifier
  // unavailable) the caller keeps the Firebase-token fallback behaviour.
  exchangeFirebaseToken: async (idToken: string) => {
    const result = await fetchWithAuth<{ success: boolean; token: string; role: string; user: any }>(
      '/auth/firebase',
      { method: 'POST', body: JSON.stringify({ idToken }) },
    );
    if (result.data?.token) setExpressToken(result.data.token);
    return result.data;
  },
  clearExpressToken: () => setExpressToken(null),

  // Workspace UI preferences (Phase 19 / T-036) — credential-shaped keys
  // are rejected server-side; settings.defaultPasskey is never exposed.
  getOsSettings: () => fetchWithAuth<{ success: boolean; preferences: Record<string, unknown> }>('/os/settings'),
  updateOsSettings: (preferences: Record<string, unknown>) =>
    fetchWithAuth<{ success: boolean; preferences: Record<string, unknown>; rejected?: string[] }>('/os/settings', {
      method: 'PUT',
      body: JSON.stringify(preferences),
    }),

  // Generic escape hatch for any other endpoint
  request: <T>(endpoint: string, options?: RequestInit) => fetchWithAuth<T>(endpoint, options),
};