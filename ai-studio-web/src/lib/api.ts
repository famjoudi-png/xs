/**
 * Studio X Universal API Client
 * Connects the Next.js Frontend with the Express Backend (Port 3000)
 */

const API_BASE_URL = typeof window !== 'undefined'
  ? (process.env.NEXT_PUBLIC_API_URL || '/api')
  : (process.env.INTERNAL_API_URL || 'http://127.0.0.1:3000/api');

export async function fetchApi<T = any>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const url = `${API_BASE_URL}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
  const headers = { 
    'Content-Type': 'application/json', 
    ...(options.headers || {}) 
  };

  try {
    const response = await fetch(url, { ...options, headers });
    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}));
      throw new Error(errorData.error || `API error: ${response.status} ${response.statusText}`);
    }
    return await response.json() as T;
  } catch (err: any) {
    console.error(`[XStudio API Client Error] Endpoint: ${endpoint}`, err);
    throw err;
  }
}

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

export const api = {
  // System Health
  getHealth: () => fetchApi<{ status: string; knowledgeDocsCount: number; activeProjects: number }>('/health'),

  // 15-Phase Projects
  getProjects: () => fetchApi<any[]>('/projects'),
  getProjectById: (id: string) => fetchApi<any>(`/projects/${id}`),
  advanceProjectPhase: (projectId: string, notes?: string) => 
    fetchApi(`/projects/${projectId}/advance`, { method: 'POST', body: JSON.stringify({ notes }) }),

  // Lead Intake (Phase 0)
  getLeads: () => fetchApi<any[]>('/leads'),
  createLead: (data: LeadPayload) => 
    fetchApi<{ success: boolean; leadCode: string; lead: any }>('/leads', { 
      method: 'POST', 
      body: JSON.stringify(data) 
    }),
  convertLeadToProject: (leadCode: string, overrides: any = {}) => 
    fetchApi<{ success: boolean; projectCode: string; project: any }>(`/leads/${leadCode}/convert`, { 
      method: 'POST', 
      body: JSON.stringify(overrides) 
    }),

  // Knowledge Graph RAG (86 Governance Documents)
  searchKnowledge: (query: string) => 
    fetchApi<{ count: number; results: Array<{ id: string; filename: string; title: string; category: string; excerpt: string; content: string }> }>(
      `/knowledge/search?q=${encodeURIComponent(query)}`
    ),
  getGovernanceDocuments: (query?: string, category?: string) => {
    const params = new URLSearchParams();
    if (query) params.append('query', query);
    if (category) params.append('category', category);
    return fetchApi<any[]>(`/knowledge/documents?${params.toString()}`);
  },

  // 8 Hubs
  getHubs: () => fetchApi<any[]>('/hubs'),
  getHubById: (id: string) => fetchApi<any>(`/hubs/${id}`),

  // ERP & Financials
  getERPFinance: () => fetchApi<any>('/erp/finance'),
  getERPOkrs: () => fetchApi<any[]>('/erp/okrs'),
  getNexusPartners: () => fetchApi<any[]>('/erp/nexus'),
  getTeam: () => fetchApi<any[]>('/erp/team'),

  // Headless CMS
  verifyCMSPasskey: (passkey: string) => 
    fetchApi<{ success: boolean; token?: string; role?: string }>('/cms/verify-passkey', { 
      method: 'POST', 
      body: JSON.stringify({ passkey }) 
    }),
  getCmsSchemas: () => fetchApi<any[]>('/cms/schemas'),
  getCmsRecords: (schemaSlug?: string) => 
    fetchApi<any[]>(schemaSlug ? `/cms/records?schema=${schemaSlug}` : '/cms/records'),

  // 30 AI Agents Mesh
  getAgents: () => fetchApi<any[]>('/agents'),
  runAgentTask: (agentId: string, prompt: string, context: any = {}) => 
    fetchApi<{ success: boolean; result: any }>(`/agents/${agentId}/run`, { 
      method: 'POST', 
      body: JSON.stringify({ prompt, context }) 
    }),
};

export default api;
