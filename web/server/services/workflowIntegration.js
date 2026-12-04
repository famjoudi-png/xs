/**
 * Workflow Integration Service — Scraping ↔ 15-Phase Workflow Engine
 *
 * Connects scraping operations to the X OS workflow lifecycle:
 *   Phase 1  (Brief)        → scrape competitor/reference URLs
 *   Phase 3  (Research)     → batch scrape + RAG ingest
 *   Phase 7  (Production)   → automated content extraction
 *   Phase 13 (Knowledge)    → capture learnings back to KB
 *
 * Each scrape job can be linked to a projectId and stageGate,
 * enabling audit trail and governance compliance.
 */

const scrapingService = require('./scrapingService');
const ragService = require('./ragService');

class WorkflowIntegration {
  constructor() {
    this.phaseHooks = new Map();
    this.activeWorkflows = new Map();
  }

  /**
   * Register a hook that fires when a scrape completes for a specific phase.
   * @param {number} phase - 1-15
   * @param {function} hook - async (scrapeResult, context) => void
   */
  onPhaseComplete(phase, hook) {
    if (!this.phaseHooks.has(phase)) this.phaseHooks.set(phase, []);
    this.phaseHooks.get(phase).push(hook);
  }

  /**
   * Execute scraping as part of a workflow phase.
   * @param {object} params
   * @param {string} params.projectId
   * @param {number} params.phase - current workflow phase
   * @param {string[]} params.urls - URLs to scrape
   * @param {object} params.options - scraping options
   * @returns {object} { workflowId, scrapeResults, ragResults }
   */
  async executePhaseScrape(params) {
    const { projectId, phase, urls, options = {} } = params;
    const workflowId = `wf_${projectId}_phase${phase}_${Date.now()}`;

    this.activeWorkflows.set(workflowId, {
      projectId, phase, status: 'running', startedAt: new Date().toISOString(),
    });

    const scrapeResults = [];
    const ragResults = [];

    for (const url of urls) {
      try {
        // 1. Scrape
        const result = await scrapingService.scrapeUrl(url, {
          useBrowser: options.useBrowser || phase >= 7, // use browser for production phases
          selector: options.selector,
          screenshot: options.screenshot || false,
        });

        if (result && !result.error) {
          scrapeResults.push(result);

          // 2. Auto-ingest into RAG if phase >= 3
          if (phase >= 3 && result.content) {
            const ragResult = await ragService.ingest({
              url: result.url,
              title: result.title,
              content: result.content,
              projectId,
              stageGate: `G${phase}`,
              scrapedAt: result.scrapedAt,
              method: result.method,
            });
            ragResults.push(ragResult);
          }
        }
      } catch (err) {
        scrapeResults.push({ url, error: err.message });
      }
    }

    // 3. Fire phase hooks
    const hooks = this.phaseHooks.get(phase) || [];
    for (const hook of hooks) {
      try { await hook({ scrapeResults, ragResults }, { projectId, phase }); } catch (e) { console.warn('[Workflow] Hook error:', e.message); }
    }

    this.activeWorkflows.set(workflowId, {
      projectId, phase, status: 'completed', completedAt: new Date().toISOString(),
      scrapeCount: scrapeResults.length, ragCount: ragResults.length,
    });

    return { workflowId, scrapeResults, ragResults };
  }

  /**
   * Get workflow status.
   */
  getWorkflow(workflowId) {
    return this.activeWorkflows.get(workflowId) || null;
  }

  /**
   * List all workflows for a project.
   */
  listProjectWorkflows(projectId) {
    const results = [];
    for (const [id, wf] of this.activeWorkflows) {
      if (wf.projectId === projectId) results.push({ workflowId: id, ...wf });
    }
    return results;
  }

  /**
   * Phase-specific scraping presets.
   */
  getPhasePreset(phase) {
    const presets = {
      1: { useBrowser: false, screenshot: false, description: 'Brief — quick HTML scrape' },
      3: { useBrowser: false, screenshot: true, description: 'Research — scrape + visual capture + RAG' },
      5: { useBrowser: true, screenshot: false, description: 'Strategy — JS-heavy competitor analysis' },
      7: { useBrowser: true, screenshot: true, description: 'Production — full browser + RAG ingest' },
      13: { useBrowser: false, screenshot: false, description: 'Knowledge Capture — lightweight ingest' },
    };
    return presets[phase] || { useBrowser: false, screenshot: false, description: 'Default scrape' };
  }
}

module.exports = new WorkflowIntegration();
