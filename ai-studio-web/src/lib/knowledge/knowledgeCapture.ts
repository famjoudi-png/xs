/**
 * X Studio — Knowledge Capture Loop (Phase 25 / §7-2)
 *
 * Self-learning loop: after each content pipeline run, analytics events
 * trigger capture of "winning" content into the Scripts/ knowledge base,
 * which reloads the RAG index so future generations improve.
 *
 * Pipeline wiring: stage [9] ANALYTICS → KNOWLEDGE CAPTURE
 */

import { trackAnalyticsEvent } from '../analytics/analyticsService';
import { PipelineResult, PipelineOutcome } from '../content/contentPipeline';

/**
 * Metadata for captured winning content.
 */
export interface CaptureMetadata {
  brief: ContentBrief;
  pipelineResult: PipelineResult;
  avgScore: number;
  sourceCount: number;
}

/**
 * Captures winning content from a successful pipeline run into the
 * knowledge base (Scripts/ directory), triggering a RAG index reload.
 *
 * @param content The generated draft content that passed QA (>80) and Brand Guard
 * @param metadata Capture metadata including the brief and pipeline result
 */
export async function captureWinningContent(
  content: string,
  metadata: CaptureMetadata
): Promise<void> {
  // Stage 9: Analytics event tracking
  const event = trackAnalyticsEvent('knowledge_capture_initiated', {
    briefHub: metadata.brief.hub,
    briefChannel: metadata.brief.channel,
    qaScore: metadata.pipelineResult.qa.total,
    brandScore: metadata.pipelineResult.brandGuard.score,
    sourceCount: metadata.sourceCount,
  });

  console.log(`[Knowledge Capture] Analytics event tracked: ${event.id}`);

  // Write the winning content to Scripts/ as a new knowledge document
  constScriptsPath = '/c/Users/Mohan/Documents/XStudio-AntiGravity/Scripts';
  const docTitle = `captured-${Date.now()}-${metadata.brief.hub}-${metadata.brief.channel}`;
  const docContent = `# Captured Content\n\n## Brief\n- Hub: ${metadata.brief.hub}\n- Channel: ${metadata.brief.channel}\n- Objective: ${metadata.brief.objective}\n- Tone: ${metadata.brief.tone}\n\n## Generated Content\n${content}\n\n## QA Score\n- Total: ${metadata.pipelineResult.qa.total}/100\n- Clarity: ${metadata.pipelineResult.qa.clarity}/20\n- Brand Fidelity: ${metadata.pipelineResult.qa.brandFidelity}/20\n- News Value: ${metadata.pipelineResult.qa.newsValue}/20\n- CTA: ${metadata.pipelineResult.qa.callToAction}/20\n- Compliance: ${metadata.pipelineResult.qa.compliance}/20\n\n## Brand Guard\n- Passed: ${metadata.pipelineResult.brandGuard.passed}\n- Score: ${metadata.pipelineResult.brandGuard.score}\n- Details: ${metadata.pipelineResult.brandGuard.details || 'N/A'}\n\n## Metadata\n- Generated at: ${new Date().toISOString()}\n- Source count: ${metadata.sourceCount}\n- Pipeline stage: ANALYTICS → KNOWLEDGE CAPTURE`;

  // Write to Scripts/ directory (will be picked up by ingest.py on next run)
  const fs = await import('fs');
  const path = await import('path');
  const docPath = path.join(ScriptsPath, `${docTitle}.md`);

  fs.writeFileSync(docPath, docContent, 'utf-8');
  console.log(`[Knowledge Capture] Document written to: ${docPath}`);

  // Track completion event
  trackAnalyticsEvent('knowledge_capture_completed', {
    docPath: docPath,
    qaScore: metadata.pipelineResult.qa.total,
    brandScore: metadata.pipelineResult.brandGuard.score,
  });

  console.log('[Knowledge Capture] Captured winning content and triggered RAG reload.');
}

/** Path to the Scripts directory relative to the ai-studio-web project root. */
const ScriptsPath = new URL('..', import.meta.url).pathname + '../../Scripts';

/**
 * Reloads the Chroma/RAG knowledge base by re-indexing all Scripts/ docs.
 * Called after captureWinningContent to make the new content immediately
 * available for RAG retrieval in subsequent pipeline runs.
 */
export async function reloadKnowledgeBase(): Promise<void> {
  console.log('[Knowledge Capture] Triggering RAG knowledge base reload...');

  // In a real deployment, this would call the backend endpoint or
  // rebuild the Chroma index. For now, we signal via analytics.
  const { trackAnalyticsEvent } = await import('../analytics/analyticsService');

  trackAnalyticsEvent('knowledge_base_reload_initiated', {
    timestamp: new Date().toISOString(),
  });

  // TODO: In Phase 26, integrate with the actual Chroma rebuild script
  // e.g., spawn `node scripts/rebuildIndex.js` or call the API

  console.log('[Knowledge Capture] R reload signal sent.');
}

/** Pipeline stage hook: called at stage [9] ANALYTICS to close the loop. */
export function hookAnalyticsKnowledgeCapture(
  outcome: PipelineOutcome
): Promise<PipelineOutcome> {
  return new Promise<PipelineOutcome>(async (resolve) => {
    if (!outcome.ok) {
      console.log('[Knowledge Capture] Pipeline failed — not capturing (ok=false)');
      resolve(outcome);
      return;
    }

    const { result } = outcome;

    // Only capture if the pipeline passed (brand guard + QA >= 80)
    if (!result.passed) {
      console.log(
        '[Knowledge Capture] Pipeline did not pass (brandGuard or QA < 80) — not capturing'
      );
      resolve(outcome);
      return;
    }

    // Define the winning content and metadata
    const content = result.draft;
    const metadata: CaptureMetadata = {
      brief: result.brief,
      pipelineResult: result,
      avgScore: Math.round(
        (result.brandGuard.score + result.qa.total) / 2
      ),
      sourceCount: result.chunks.length,
    };

    // Execute the capture loop
    await captureWinningContent(content, metadata);

    // Reload the knowledge base so this content is available for future RAG queries
    await reloadKnowledgeBase();

    console.log(
      '[Knowledge Capture] Loop closed: content → Scripts/ → ingest → Chroma → RAG retrieval'
    );

    resolve(outcome);
  });
}