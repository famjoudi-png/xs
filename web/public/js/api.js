// @ts-nocheck
// Unified API Client for Studio X
const API = {
  baseUrl: '/api',

  async request(endpoint, options = {}) {
    const url = `${this.baseUrl}${endpoint}`;
    const headers = {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    };

    try {
      const response = await fetch(url, { ...options, headers });
      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || `HTTP error! status: ${response.status}`);
      }
      return data;
    } catch (err) {
      console.error(`[API Error] ${endpoint}:`, err);
      this.showToast(err.message || 'خطا در برقراری ارتباط با سرور', 'error');
      throw err;
    }
  },

  // System & Stats
  getStats: () => API.request('/stats'),
  getHealth: () => API.request('/health'),
  getSettings: () => API.request('/settings'),
  getAuditLogs: () => API.request('/audit-logs'),

  // Leads
  getLeads: () => API.request('/leads'),
  createLead: (leadData) => API.request('/leads', { method: 'POST', body: JSON.stringify(leadData) }),
  convertLead: (leadId, projectOverrides) => API.request(`/leads/${leadId}/convert`, { method: 'POST', body: JSON.stringify(projectOverrides || {}) }),

  // Projects & 15-Phase Workflow
  getProjects: () => API.request('/projects'),
  getPhasesMeta: () => API.request('/projects/meta/phases'),
  advanceProject: (projectId, approvedBy) => API.request(`/projects/${projectId}/advance`, { method: 'POST', body: JSON.stringify({ approvedBy }) }),
  addTask: (projectId, taskData) => API.request(`/projects/${projectId}/tasks`, { method: 'POST', body: JSON.stringify(taskData) }),
  updateTask: (projectId, taskId, updates) => API.request(`/projects/${projectId}/tasks/${taskId}`, { method: 'PATCH', body: JSON.stringify(updates) }),

  // Hubs & Services
  getHubs: () => API.request('/hubs'),
  getServices: () => API.request('/hubs/meta/services'),

  // Knowledge Graph & 86 Docs
  getDocuments: (params = {}) => {
    const query = new URLSearchParams(params).toString();
    return API.request(`/knowledge/documents${query ? '?' + query : ''}`);
  },
  getDocumentById: (id) => API.request(`/knowledge/documents/${id}`),
  getSops: () => API.request('/knowledge/sops'),
  getPrompts: () => API.request('/knowledge/prompts'),

  // 30 AI Agents Mesh
  getAgents: () => API.request('/agents'),
  runAgentPrompt: (agentId, prompt, context = {}) => API.request(`/agents/${agentId}/run`, { method: 'POST', body: JSON.stringify({ prompt, context }) }),
  getAgentLogs: () => API.request('/agents/meta/logs'),

  // Headless CMS
  verifyPasskey: (passkey) => API.request('/cms/auth/verify-passkey', { method: 'POST', body: JSON.stringify({ passkey }) }),
  getCmsSchemas: () => API.request('/cms/schemas'),
  createCmsSchema: (schemaData) => API.request('/cms/schemas', { method: 'POST', body: JSON.stringify(schemaData) }),
  getCmsRecords: (schemaSlug, status) => {
    const params = new URLSearchParams();
    if (schemaSlug) params.set('schema', schemaSlug);
    if (status) params.set('status', status);
    const qs = params.toString();
    return API.request(`/cms/records${qs ? '?' + qs : ''}`);
  },
  createCmsRecord: (recordData) => API.request('/cms/records', { method: 'POST', body: JSON.stringify(recordData) }),
  updateCmsRecord: (id, recordData) => API.request(`/cms/records/${id}`, { method: 'PUT', body: JSON.stringify(recordData) }),
  deleteCmsRecord: (id) => API.request(`/cms/records/${id}`, { method: 'DELETE' }),
  // Media Library
  getCmsMedia: () => API.request('/cms/media'),
  uploadCmsMedia: (filename, dataBase64) => API.request('/cms/media', { method: 'POST', body: JSON.stringify({ filename, dataBase64 }) }),
  deleteCmsMedia: (id) => API.request(`/cms/media/${id}`, { method: 'DELETE' }),
  // Site Settings (copyright / homepage / modules / sliders)
  getCmsSiteSettings: () => API.request('/cms/settings'),
  updateCmsSiteSettings: (settingsData) => API.request('/cms/settings', { method: 'PUT', body: JSON.stringify(settingsData) }),
  // AI Draft Generation
  generateCmsDraft: (topic, type, tone, keywords) => API.request('/cms/ai/draft', { method: 'POST', body: JSON.stringify({ topic, type, tone, keywords }) }),

  // ERP & Financials
  getFinance: () => API.request('/erp/finance'),
  createInvoice: (invoiceData) => API.request('/erp/finance/invoices', { method: 'POST', body: JSON.stringify(invoiceData) }),
  getTeam: () => API.request('/erp/team'),
  getNexus: () => API.request('/erp/nexus'),
  getVendors: () => API.request('/erp/vendors'),
  getOkrs: () => API.request('/erp/okrs'),
  // Contracts (multi-row, installments/checks, shares, barter)
  getContracts: () => API.request('/erp/contracts'),
  createContract: (contractData) => API.request('/erp/contracts', { method: 'POST', body: JSON.stringify(contractData) }),
  updateInstallment: (contractId, no, updates) => API.request(`/erp/contracts/${contractId}/installments/${no}`, { method: 'PATCH', body: JSON.stringify(updates) }),
  updateContractStatus: (contractId, status) => API.request(`/erp/contracts/${contractId}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),

  // KPI & Satisfaction Engine
  getKpis: () => API.request('/kpi'),
  getSatisfaction: () => API.request('/kpi/satisfaction'),
  submitSatisfaction: (surveyData) => API.request('/kpi/satisfaction', { method: 'POST', body: JSON.stringify(surveyData) }),

  // X OS 5-Layer Architecture
  getOsPackage: () => API.request('/os'),
  getOsWorkflow: () => API.request('/os/workflow'),
  getOsPhase: (phase) => API.request(`/os/workflow/${phase}`),
  getOsSops: (agentCode) => API.request(`/os/sops${agentCode ? '?agent=' + encodeURIComponent(agentCode) : ''}`),
  getPromptStandard: () => API.request('/os/prompt-standard'),
  getQaFramework: () => API.request('/os/qa-framework'),
  computeQaScore: (scores) => API.request('/os/qa-framework/score', { method: 'POST', body: JSON.stringify(scores) }),
  getStageGates: () => API.request('/os/stage-gates'),
  getMetadataSchema: () => API.request('/os/metadata-schema'),
  getIdStandards: () => API.request('/os/id-standards'),
  getKpiFramework: () => API.request('/os/kpi-framework'),
  getAgenticAnalysis: () => API.request('/os/agentic-analysis'),
  getAgentSystemPrompts: () => API.request('/os/agent-system-prompts'),
  getMediaArchitectureLayers: () => API.request('/os/media-architecture-layers'),
  getProposalBlueprint: () => API.request('/os/proposal-blueprint'),
  getProposalPipeline: () => API.request('/os/proposal-pipeline'),
  getSimulationCases: () => API.request('/os/simulation-cases'),
  getSimulationCase: (caseId) => API.request(`/os/simulation-cases/${encodeURIComponent(caseId)}`),
  getIntelligenceEngines: () => API.request('/os/intelligence-engines'),
  getInteractionArchitecture: () => API.request('/os/interaction-architecture'),
  getTechStack: () => API.request('/os/tech-stack'),
  getDashboardModel: () => API.request('/os/dashboard-model'),
  generateXosId: (payload) => API.request('/os/id/generate', { method: 'POST', body: JSON.stringify(payload) }),

  // Phase 1–5 — Infrastructure Specs (workflow matrix / automation / DB / RAG / FastAPI)
  getWorkflowMatrix: () => API.request('/os/workflow-matrix'),
  getAutomationMap: () => API.request('/os/automation-map'),
  getDbInit: () => API.request('/os/db-init'),
  getMediaAssetsDdl: () => API.request('/os/media-assets-ddl'),
  getDbTriggers: () => API.request('/os/db-triggers'),
  getIdGenerator: () => API.request('/os/id-generator'),
  getRagPipeline: () => API.request('/os/rag-pipeline'),
  getFastapiOrchestrator: () => API.request('/os/fastapi-orchestrator'),
  validateXosId: (id) => API.request('/os/id/validate', { method: 'POST', body: JSON.stringify({ id }) }),

  // Unified Agent Mesh (7 core + 30 extended)
  getCoreAgents: () => API.request('/agents/mesh/core'),
  getAllAgentsMesh: () => API.request('/agents/mesh/all'),

  // Toast System
  showToast(message, type = 'success') {
    let container = document.getElementById('toast-container');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toast-container';
      container.className = 'toast-container';
      document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `
      <span>${type === 'success' ? '✓' : '⚠'}</span>
      <span>${message}</span>
    `;

    container.appendChild(toast);
    setTimeout(() => {
      toast.remove();
    }, 4000);
  }
};
