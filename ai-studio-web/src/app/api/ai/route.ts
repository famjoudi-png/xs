import { NextResponse } from 'next/server';
import { routeTag } from '@/lib/ai/queryRouter';
import { getAIOrchestrator } from '@/lib/ai/orchestrator';
import {
  AIProviderError,
  AIProviderTimeoutError,
} from '@/lib/ai/providerTypes';

/**
 * POST /api/ai
 *
 * Thin entry-point. All orchestration (routing, RAG, Web, context assembly,
 * provider selection) is delegated to the AI Orchestrator (Phase 7).
 *
 * Previous phases:
 *   Phase 2 — Intelligent Query Router
 *   Phase 5 — Source Attribution / Trust Layer
 *   Phase 6 — Multi-Model Provider Layer
 *   Phase 7 — AI Orchestrator (this file is now a thin wrapper)
 *
 * Expected body: { "messages": [ { "role": "user", "content": "..." } ] }
 * Returns: { "content", "route", "provider", "model", "sources", "orchestration" }
 */

// Temporarily removed for static export compatibility
// // export const runtime = 'nodejs';
// // export const dynamic = 'force-dynamic';

interface ChatMessage {
  role: 'system' | 'user' | 'assistant';
  content: string;
}

function getLastUserContent(messages: ChatMessage[]): string {
  for (let i = messages.length - 1; i >= 0; i -= 1) {
    const m = messages[i];
    if (m.role === 'user' && m.content.trim().length > 0) return m.content;
  }
  return '';
}

export async function POST(request: Request) {
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return NextResponse.json({ error: 'Invalid JSON body.' }, { status: 400 });
  }

  const messages = (body as { messages?: unknown })?.messages;
  if (!Array.isArray(messages) || messages.length === 0) {
    return NextResponse.json(
      { error: 'A non-empty "messages" array is required.' },
      { status: 400 },
    );
  }

  const cleanedMessages: ChatMessage[] = messages.map((m) => {
    const msg = m as Partial<ChatMessage>;
    return {
      role: (msg.role === 'assistant' || msg.role === 'system' ? msg.role : 'user') as ChatMessage['role'],
      content: typeof msg.content === 'string' ? msg.content : '',
    };
  });

  // Phase 7 — delegate everything to the Orchestrator.
  const orchestrator = getAIOrchestrator();
  try {
    const result = await orchestrator.orchestrate({
      query: getLastUserContent(cleanedMessages),
      messages: cleanedMessages,
    });
    console.log(routeTag(result.route));

    return NextResponse.json({
      content: result.content,
      route: result.route,
      provider: result.provider,
      model: result.model,
      sources: result.sources,
      // Phase 7+8 — observability metadata
      orchestration: {
        knowledgeUsed: result.knowledgeUsed,
        webUsed: result.webUsed,
        xstudioSourcesCount: result.xstudioSourcesCount,
        webSourcesCount: result.webSourcesCount,
        memoryUsed: result.memoryUsed,
        memoryCount: result.memoryCount,
        memoryScopes: result.memoryScopes,
        // Phase 9 — deterministic tools that executed for this request
        toolsUsed: result.toolsUsed,
      },
    });
  } catch (err) {
    if (err instanceof AIProviderTimeoutError) {
      return NextResponse.json({ error: err.message }, { status: 504 });
    }
    if (err instanceof AIProviderError) {
      return NextResponse.json({ error: err.message }, { status: err.statusCode });
    }
    return NextResponse.json(
      { error: `Failed to reach provider: ${err instanceof Error ? err.message : String(err)}` },
      { status: 502 },
    );
  }
}
