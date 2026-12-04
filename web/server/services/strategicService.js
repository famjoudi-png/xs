/**
 * Strategic Service — Agent Mesh + Intelligence + Governance + Evolution
 * Orchestrates high-level strategic operations across all X OS engines.
 */
const scrapingService = require('./scrapingService');
const ragService = require('./ragService');

class StrategicService {
  constructor() {
    this.agents = new Map();
    this.auditLog = [];
    this.evolutionMetrics = {
      totalScrapes: 0, successfulScrapes: 0, failedScrapes: 0,
      totalIngests: 0, totalRetrievals: 0, avgConfidence: 0,
      topSources: new Map(),
    };
    this._registerDefaultAgents();
  }

  _registerDefaultAgents() {
    this.agents.set('competitor-analyst', {
      id: 'competitor-analyst', name: 'تحلیلگر رقبا',
      capabilities: ['scrape', 'analyze', 'compare'],
      defaultOptions: { useBrowser: true, screenshot: true },
    });
    this.agents.set('content-harvester', {
      id: 'content-harvester', name: 'برداشت‌کننده محتوا',
      capabilities: ['scrape', 'ingest', 'chunk'],
      defaultOptions: { useBrowser: false, screenshot: false },
    });
    this.agents.set('research-assistant', {
      id: 'research-assistant', name: 'دستیار پژوهش',
      capabilities: ['scrape', 'retrieve', 'generate'],
      defaultOptions: { useBrowser: false, screenshot: true },
    });
    this.agents.set('seo-monitor', {
      id: 'seo-monitor', name: 'پایشگر SEO',
      capabilities: ['scrape', 'metadata-extract', 'track'],
      defaultOptions: { useBrowser: false, screenshot: false },
    });
  }

  async delegateToAgent(agentId, task) {
    const agent = this.agents.get(agentId);
    if (!agent) throw new Error(`Agent not found: ${agentId}`);
    const audit = {
      agentId, task: task.urls?.length || 1,
      startedAt: new Date().toISOString(), status: 'running',
    };
    const results = [];
    for (const url of (task.urls || [])) {
      try {
        const result = await scrapingService.scrapeUrl(url, { ...agent.defaultOptions, ...task.options });
        if (result && !result.error) {
          results.push(result);
          if (agent.capabilities.includes('ingest') && result.content) {
            await ragService.ingest({
              url: result.url, title: result.title, content: result.content,
              agentId, scrapedAt: result.scrapedAt, method: result.method,
            });
            this.evolutionMetrics.totalIngests++;
          }
          const domain = new URL(url).hostname;
          this.evolutionMetrics.topSources.set(domain, (this.evolutionMetrics.topSources.get(domain) || 0) + 1);
          this.evolutionMetrics.successfulScrapes++;
        } else { this.evolutionMetrics.failedScrapes++; }
        this.evolutionMetrics.totalScrapes++;
      } catch (err) {
        results.push({ url, error: err.message });
        this.evolutionMetrics.failedScrapes++;
        this.evolutionMetrics.totalScrapes++;
      }
    }
    let ragAnswer = null;
    if (agent.capabilities.includes('generate') && task.query) {
      ragAnswer = await ragService.generate(task.query, { topK: 5 });
      this.evolutionMetrics.totalRetrievals++;
      if (ragAnswer.confidence) {
        const prev = this.evolutionMetrics.avgConfidence;
        const count = this.evolutionMetrics.totalRetrievals;
        this.evolutionMetrics.avgConfidence = (prev * (count - 1) + ragAnswer.confidence) / count;
      }
    }
    audit.status = 'completed';
    audit.completedAt = new Date().toISOString();
    audit.resultCount = results.length;
    this.auditLog.push(audit);
    return { agentId, agentName: agent.name, results, ragAnswer, audit };
  }

  getIntelligenceDashboard() {
    const topSources = Array.from(this.evolutionMetrics.topSources.entries())
      .sort((a, b) => b[1] - a[1]).slice(0, 10)
      .map(([domain, count]) => ({ domain, count }));
    return {
      scraping: {
        total: this.evolutionMetrics.totalScrapes,
        successful: this.evolutionMetrics.successfulScrapes,
        failed: this.evolutionMetrics.failedScrapes,
        successRate: this.evolutionMetrics.totalScrapes > 0
          ? (this.evolutionMetrics.successfulScrapes / this.evolutionMetrics.totalScrapes * 100).toFixed(1) + '%' : '0%',
      },
      rag: {
        totalIngests: this.evolutionMetrics.totalIngests,
        totalRetrievals: this.evolutionMetrics.totalRetrievals,
        avgConfidence: this.evolutionMetrics.avgConfidence.toFixed(3),
      },
      topSources,
      activeAgents: Array.from(this.agents.values()).map(a => ({
        id: a.id, name: a.name, capabilities: a.capabilities,
      })),
    };
  }

  getAuditLog(filter = {}) {
    let logs = [...this.auditLog];
    if (filter.agentId) logs = logs.filter(l => l.agentId === filter.agentId);
    if (filter.startDate) logs = logs.filter(l => l.startedAt >= filter.startDate);
    if (filter.endDate) logs = logs.filter(l => l.startedAt <= filter.endDate);
    if (filter.limit) logs = logs.slice(-filter.limit);
    return logs.reverse();
  }

  getEvolutionReport() {
    const total = this.evolutionMetrics.totalScrapes;
    const success = this.evolutionMetrics.successfulScrapes;
    const fail = this.evolutionMetrics.failedScrapes;
    const recommendations = [];
    if (total > 0) {
      const failRate = fail / total;
      if (failRate > 0.3) recommendations.push('نرخ شکست بالا است — بررسی کنید SSRF Guard یا timeout را افزایش دهید');
      if (failRate > 0.5) recommendations.push('بیش از ۵۰٪ scrape ها شکست خورده — useBrowser=true را برای سایت‌های JS-heavy فعال کنید');
      if (this.evolutionMetrics.avgConfidence < 0.4) recommendations.push('اعتماد RAG پایین است — topK را افزایش دهید یا minScore را کاهش دهید');
      if (this.evolutionMetrics.totalIngests < success * 0.5) recommendations.push('بسیاری از scrape ها ingest نشده‌اند — بررسی کنید content خالی نباشد');
    }
    return {
      metrics: this.evolutionMetrics, recommendations,
      agentEfficiency: Array.from(this.agents.values()).map(a => ({
        id: a.id, name: a.name,
        usageCount: this.auditLog.filter(l => l.agentId === a.id).length,
      })),
    };
  }

  registerAgent(config) {
    if (!config.id || !config.name) throw new Error('Agent id and name required');
    this.agents.set(config.id, {
      id: config.id, name: config.name,
      capabilities: config.capabilities || ['scrape'],
      defaultOptions: config.defaultOptions || {},
    });
    return { registered: config.id };
  }

  listAgents() {
    return Array.from(this.agents.values());
  }
}

module.exports = new StrategicService();
