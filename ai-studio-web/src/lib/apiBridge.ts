/**
 * Studio X Universal API Bridge
 * Connects the Next.js Frontend with the Express Backend & Knowledge Graph
 */

const API_BASE_URL = typeof window !== 'undefined' 
  ? (process.env.NEXT_PUBLIC_API_URL || '') 
  : (process.env.INTERNAL_API_URL || 'http://127.0.0.1:3000');

export async function fetchApi<T = any>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const url = `${API_BASE_URL}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
  
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  try {
    const res = await fetch(url, { ...options, headers });
    if (!res.ok) {
      const errorBody = await res.text();
      throw new Error(`API Error [${res.status}] ${res.statusText}: ${errorBody}`);
    }
    return await res.json() as T;
  } catch (err: any) {
    console.error(`[XStudio API Bridge Error] Endpoint: ${endpoint}`, err);
    throw err;
  }
}

// Health & System
export const getSystemHealth = () => fetchApi('/api/health');

// Projects (15-Phase Flow)
export const getProjects = () => fetchApi('/api/projects');
export const getProjectById = (id: string) => fetchApi(`/api/projects/${id}`);
export const createProject = (projectData: any) =>
  fetchApi('/api/projects', { method: 'POST', body: JSON.stringify(projectData) });
export const deleteProject = (id: string) =>
  fetchApi(`/api/projects/${id}`, { method: 'DELETE' });

// Leads (Phase 0 Intake)
export const getLeads = () => fetchApi('/api/leads');
export const submitLead = (leadData: any) => 
  fetchApi('/api/leads', { method: 'POST', body: JSON.stringify(leadData) });

// 8 Hubs
export const getHubs = () => fetchApi('/api/hubs');
export const getHubById = (id: string) => fetchApi(`/api/hubs/${id}`);

// Knowledge Graph (86 Governance Documents)
export const searchKnowledge = (query: string) => 
  fetchApi(`/api/knowledge/search?q=${encodeURIComponent(query)}`);
export const getGovernanceDocuments = () => fetchApi('/api/knowledge/documents');

// Agent Mesh (30 Orchestrated AI Agents)
export const getAgents = () => fetchApi('/api/agents');
export const runAgentTask = (agentId: string, prompt: string, context: any = {}) => 
  fetchApi(`/api/agents/${agentId}/run`, { 
    method: 'POST', 
    body: JSON.stringify({ prompt, context }) 
  });

// Enterprise ERP & Financials
export const getErpOverview = () => fetchApi('/api/erp');
export const getFinancials = () => fetchApi('/api/erp/financials');
export const getOkrs = () => fetchApi('/api/erp/okrs');
export const getNexusPartners = () => fetchApi('/api/erp/nexus');
