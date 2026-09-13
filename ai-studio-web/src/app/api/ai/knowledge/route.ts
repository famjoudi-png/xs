import { NextResponse } from 'next/server';
import { retrieveXStudioKnowledge, getKnowledgeStats } from '@/lib/rag/retriever';

export const runtime = 'nodejs';
export const dynamic = 'force-dynamic';

export async function POST(request: Request) {
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return NextResponse.json({ error: 'Invalid JSON body.' }, { status: 400 });
  }

  const query = (body as { query?: unknown })?.query;
  if (typeof query !== 'string' || !query.trim()) {
    return NextResponse.json(
      { error: 'A non-empty "query" string is required.' },
      { status: 400 },
    );
  }

  const rawTopK = (body as { topK?: unknown })?.topK;
  if (rawTopK !== undefined && (typeof rawTopK !== 'number' || !Number.isFinite(rawTopK))) {
    return NextResponse.json(
      { error: '"topK" must be a finite number.' },
      { status: 400 },
    );
  }

  const topK = typeof rawTopK === 'number' ? Math.min(20, Math.max(1, Math.floor(rawTopK))) : 5;

  try {
    const results = await retrieveXStudioKnowledge(query, topK);
    const stats = await getKnowledgeStats();

    return NextResponse.json({
      query: query.trim(),
      topK,
      count: results.length,
      results,
      // Include lightweight built stats (excluding source filenames list to keep response slim)
      stats: {
        documents: stats.documents,
        chunks: stats.chunks,
        builtAt: stats.builtAt,
        warningsCount: stats.warnings.length,
      },
    });
  } catch (err) {
    console.error('[XStudio RAG Endpoint Error]', err);
    return NextResponse.json(
      { error: `Internal retrieval error: ${err instanceof Error ? err.message : String(err)}` },
      { status: 500 },
    );
  }
}
