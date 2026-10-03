/**
 * X Studio AI — AI Orchestrator / Intelligent Task Routing (Phase 7)
 *
 * Encapsulates ALL decision-making about WHAT resources to use, WHAT provider,
 * WHAT context, and in WHAT order. The application/route layer delegates here
 * and never decides about RAG / Web / Provider directly.
 *
 * Pipeline: User Query → plan() → ExecutionPlan → execute() → OrchestrationResult
 *
 * Depends ONLY on abstractions (queryRouter, retriever, webSearch, providerRegistry,
 * sourceAttribution). No direct dependency on Qwen / LiteLLM / Ollama internals.
 */
import { routeQuery, type QueryRoute, type RouteDecision } from './queryRouter';
import { retrieveXStudioKnowledge } from '../rag/retriever';
import { getWebSearchProvider } from './webSearch';
import { getAIProvider } from './providerRegistry';
import { toXStudioSources, toWebSources, type SourceAttribution } from './sourceAttribution';
import { buildMemoryContextBlock } from '../memory/memoryManager';
import { selectToolCalls } from '../tools/toolSelector';
import { executeToolSafe } from '../tools/toolRegistry';
import type { ToolResult } from '../tools/types';
import { apiClient } from '../apiClient';

const X_STUDIO_SYSTEM_PROMPT = [
  'You are X Studio AI.',
  'For X Studio related questions, you MUST answer only from the supplied X Studio Knowledge Base context.',
  'Do not invent X Studio facts.',
  'If the supplied context does not contain enough information, explicitly say that the X Studio Knowledge Base does not contain enough information.',
  'Do not use general model knowledge to fill missing X Studio facts.',
  'When you cite information, reference the source title or section from the supplied context.',
  'Never fabricate sources, citations or URLs. Only reference the sources explicitly supplied in the context above.',
].join('\n');

const WEB_SYSTEM_PROMPT = [
  'You are a helpful AI assistant.',
  'Use the supplied Web Search Results to answer the user\'s question.',
  'Be concise and cite relevant information from the search results.',
  'If the search results do not contain enough information, say so honestly.',
].join('\n');

const HYBRID_SYSTEM_PROMPT = [
  'You are X Studio AI.',
  'The context below has two clearly separated sections.',
  'The "=== X STUDIO KNOWLEDGE ===" section is the single source of truth about X Studio internal matters (services, hubs, SOPs, architecture, documents).',
  'The "=== CURRENT WEB INFORMATION ===" section is ONLY for current, time-sensitive, external information (news, prices, market status).',
  'If the two sections conflict about an internal X Studio fact, the X Studio Knowledge Base always wins.',
  'Never present web information as an internal X Studio fact.',
  'For claims about current external facts, rely only on the CURRENT WEB INFORMATION section.',
  'If the available information is not enough, say so honestly — do not guess.',
  'Answer naturally in Persian. When useful, you may note the origin of a claim (e.g. "بر اساس اسناد X Studio..." or "بر اساس اطلاعات فعلی وب...") but do not over-label every sentence.',
  'When you cite information, reference the source title or section.',
  'Never fabricate sources, citations or URLs. If a web claim has no supplied source, say the information is unavailable.',
].join('\n');

export interface ExecutionPlan {
  route: QueryRoute;
  knowledge: boolean;
  webSearch: boolean;
  provider: string;
  sources: { xstudio: boolean; web: boolean };
  memory: boolean;
}

export interface OrchestrationResult {
  content: string;
  route: QueryRoute;
  provider: string;
  model: string;
  sources: SourceAttribution[];
  knowledgeUsed: boolean;
  webUsed: boolean;
  xstudioSourcesCount: number;
  webSourcesCount: number;
  memoryUsed: boolean;
  memoryCount: number;
  memoryScopes: string[];
  /** Phase 9 — ids of tools that executed successfully for this request. */
  toolsUsed: string[];
}

export interface OrchestrationRequest {
  query: string;
  messages: Array<{ role: 'system' | 'user' | 'assistant'; content: string }>;
}

export interface AIOrchestrator {
  plan(request: OrchestrationRequest): Promise<ExecutionPlan>;
  execute(plan: ExecutionPlan, request: OrchestrationRequest): Promise<OrchestrationResult>;
  orchestrate(request: OrchestrationRequest): Promise<OrchestrationResult>;
}

function buildRagContext(
  ragResults: Array<{ content: string; source: string; title: string; section: string; score: number }>,
): string {
  if (ragResults.length === 0) return '(no X Studio context was retrieved)';
  return ragResults
    .map((r, i) => {
      const sec = r.section ? ` / ${r.section}` : '';
      return `[X STUDIO SOURCE #${i + 1}]\nTitle: ${r.title}${sec}\nPath: ${r.source}\nContent:\n${r.content}`;
    })
    .join('\n\n---\n\n');
}

function buildWebContext(
  results: Array<{ id: string; url: string; title: string; snippet: string }>,
): string {
  if (results.length === 0) return '(no web results)';
  return results
    .map((r, i) => `[WEB SOURCE #${i + 1}]\nTitle: ${r.title}\nURL: ${r.url}\nContent:\n${r.snippet}`)
    .join('\n\n---\n\n');
}

function planForRoute(route: QueryRoute): Omit<ExecutionPlan, 'provider'> {
  switch (route) {
    case 'X_STUDIO_KNOWLEDGE':
      return { route, knowledge: true, webSearch: false, sources: { xstudio: true, web: false }, memory: true };
    case 'HYBRID':
      return { route, knowledge: true, webSearch: true, sources: { xstudio: true, web: true }, memory: true };
    case 'WEB_REQUIRED':
      return { route, knowledge: false, webSearch: true, sources: { xstudio: false, web: true }, memory: false };
    case 'NO_SEARCH':
    case 'GENERAL_KNOWLEDGE':
    default:
      return { route, knowledge: false, webSearch: false, sources: { xstudio: false, web: false }, memory: false };
  }
}
/** Phase 9 — run deterministic tool calls selected for this query (READ_ONLY only). */
async function runToolCalls(query: string): Promise<ToolResult[]> {
  const calls = selectToolCalls(query);
  if (calls.length === 0) return [];
  return Promise.all(
    calls.map((c) => executeToolSafe(c.toolId, c.input, { allowedPermissions: ['READ_ONLY'] })),
  );
}

/** Build the prompt block for successful tool outputs (ground truth, not guesses). */
function buildToolContext(results: ToolResult[]): string {
  const ok = results.filter((r) => r.ok);
  if (ok.length === 0) return '';
  const lines = ok.map((r, i) => `[TOOL #${i + 1}] ${r.toolId}\n${r.display}`);
  return [
    '=== TOOL RESULTS ===',
    'The outputs below come from deterministic, verified tools (NOT model guesses).',
    'Treat them as ground truth for the corresponding computation and do not recompute them.',
    ...lines,
    '=== END TOOL RESULTS ===',
  ].join('\n');
}

export class XStudioOrchestrator implements AIOrchestrator {
  async plan(request: OrchestrationRequest): Promise<ExecutionPlan> {
    const decision: RouteDecision = routeQuery(request.query);
    const base = planForRoute(decision.route);
    const provider = getAIProvider().id;
    return { ...base, provider };
  }

  async execute(plan: ExecutionPlan, request: OrchestrationRequest): Promise<OrchestrationResult> {
    const knowledgeUsed = plan.knowledge;
    const webUsed = plan.webSearch;
    const [ragResults, webResults, memoryBlock, toolResults] = await Promise.all([
      plan.knowledge
        ? retrieveXStudioKnowledge(request.query, 5).catch((err) => {
            console.warn('[XStudio Orchestrator] RAG failed, continuing without context.', err);
            return [];
          })
        : Promise.resolve([]),
      plan.webSearch
        ? getWebSearchProvider().search(request.query, 5).catch((err) => {
            console.warn('[XStudio Orchestrator] Web search threw, treating as unavailable.', err);
            return { available: false, provider: 'none', results: [], note: 'fetch error' };
          })
        : Promise.resolve({ available: false, provider: 'none', results: [] }),
      plan.memory
        ? buildMemoryContextBlock(request.query).catch((err) => {
            console.warn('[XStudio Orchestrator] Memory retrieval failed, continuing without memory.', err);
            return '';
          })
        : Promise.resolve(''),
      runToolCalls(request.query).catch((err) => {
        console.warn('[XStudio Orchestrator] Tool execution failed, continuing without tools.', err);
        return [] as ToolResult[];
      }),
    ]);
    let systemContent = '';
    if (plan.route === 'X_STUDIO_KNOWLEDGE') {
      systemContent = `${X_STUDIO_SYSTEM_PROMPT}\n\n=== X STUDIO KNOWLEDGE ===\n${buildRagContext(ragResults)}`;
    } else if (plan.route === 'HYBRID') {
      const webCtx = webResults.available ? buildWebContext(webResults.results) : '(Web search unavailable — using X Studio internal knowledge only.)';
      systemContent = `${HYBRID_SYSTEM_PROMPT}\n\n=== X STUDIO KNOWLEDGE ===\n${buildRagContext(ragResults)}\n\n=== CURRENT WEB INFORMATION ===\n${webCtx}`;
    } else if (plan.route === 'WEB_REQUIRED') {
      const webCtx = webResults.available ? buildWebContext(webResults.results) : '(No web search results available.)';
      systemContent = `${WEB_SYSTEM_PROMPT}\n\n=== CURRENT WEB INFORMATION ===\n${webCtx}`;
    }
    // Inject memory context into the system prompt (Phase 8).
    // Priority: System Instructions > X Studio Knowledge > Memory > Web.
    if (memoryBlock) {
      systemContent = systemContent ? `${systemContent}\n\n${memoryBlock}` : memoryBlock;
    }
    // Phase 9 — inject deterministic tool outputs (ground truth) into the prompt.
    const toolBlock = buildToolContext(toolResults);
    if (toolBlock) {
      systemContent = systemContent ? `${systemContent}\n\n${toolBlock}` : toolBlock;
    }
    // The current turn (request.query) MUST always be present in the payload:
    // an OpenAI-compatible provider (Ollama) rejects an EMPTY messages array with
    //   HTTP 400 {"error":{"message":"[] is too short - 'messages'"}}
    // and routes NO_SEARCH / GENERAL_KNOWLEDGE carry neither RAG, web, memory nor
    // a system prompt, so a caller that only passes `query` (no history) would
    // otherwise send `messages: []` and crash the whole request.
    // Appenders are skipped when the last user message already IS the query, so
    // the Express/Next route layer (which passes the query inside `messages`)
    // keeps its exact previous payload — no duplicate user turn.
    const historyHasCurrentTurn = request.messages.some(
      (m) => m.role === 'user' && m.content === request.query,
    );
    const messagesForModel = [
      ...(systemContent ? [{ role: 'system' as const, content: systemContent }] : []),
      ...request.messages,
      ...(request.query.trim().length > 0 && !historyHasCurrentTurn
        ? [{ role: 'user' as const, content: request.query }]
        : []),
    ];
    const sources: SourceAttribution[] = [];
    if (plan.sources.xstudio && ragResults.length > 0) sources.push(...toXStudioSources(ragResults));
    if (plan.sources.web && webResults.available && webResults.results.length > 0) sources.push(...toWebSources(webResults.results));
    const memoryUsed = memoryBlock.length > 0;
    const memoryScopes = memoryUsed ? [...new Set(memoryBlock.split('\n').filter((l) => l.includes('(')).map((l) => {
      const m = l.match(/\(([^,)]+)/);
      return m ? m[1].trim() : '';
    }).filter(Boolean))] : [];
    const memoryCount = memoryUsed ? (memoryBlock.match(/\[MEMORY #/g) || []).length : 0;
    const toolsUsed = toolResults.filter((r) => r.ok).map((r) => r.toolId);
    const provider = getAIProvider();
    const result = await provider.generate({ messages: messagesForModel, temperature: 0.7 });
    return {
      content: result.content, route: plan.route, provider: result.provider, model: result.model, sources,
      knowledgeUsed, webUsed,
      xstudioSourcesCount: plan.sources.xstudio ? ragResults.length : 0,
      webSourcesCount: plan.sources.web && webResults.available ? webResults.results.length : 0,
      memoryUsed, memoryCount, memoryScopes,
      toolsUsed,
    };
  }

  async orchestrate(request: OrchestrationRequest): Promise<OrchestrationResult> {
    const plan = await this.plan(request);
    console.log(`[XStudio Orchestrator] route=${plan.route} knowledge=${plan.knowledge} web=${plan.webSearch} provider=${plan.provider}`);
    return this.execute(plan, request);
  }
}

let orchestratorSingleton: AIOrchestrator | null = null;

export function getAIOrchestrator(): AIOrchestrator {
  if (!orchestratorSingleton) orchestratorSingleton = new XStudioOrchestrator();
  return orchestratorSingleton;
}

export function setAIOrchestrator(o: AIOrchestrator | null): void { orchestratorSingleton = o; }