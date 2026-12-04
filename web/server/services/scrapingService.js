/**
 * X Studio Scraping Service — Crawlee + Cheerio/Playwright integration
 * SSRF guard blocks localhost/private IPs.
 */

// ─────────────────────────────────────────────────────────────────────────────
// Crawlee runtime configuration (must be set BEFORE `require('crawlee')`).
//
// On this Windows host Crawlee 3.18 cannot start a crawler at all:
//   • systemInfoV2=true  → @crawlee/utils ps-tree.js parses a PowerShell
//     `Get-CimInstance Win32_Process | Format-Table ...` table whose header is
//     localized → throws "Unknown process listing header: ..." and kills the
//     node process before the first request.
//   • systemInfoV2=false → the legacy collector shells out to `wmic.exe`,
//     which was removed from recent Windows 11 builds → "spawn wmic.exe ENOENT".
// Setting CRAWLEE_MEMORY_MBYTES gives the autoscaler a fixed ceiling so no OS
// process listing is needed at all.
//
// CRAWLEE_PERSIST_STORAGE=false keeps the API stateless: with a persisted
// RequestQueue an already-scraped URL is silently skipped, producing an empty
// result set (HTTP 404 "محتوایی یافت نشد") instead of fresh content.
// ─────────────────────────────────────────────────────────────────────────────
process.env.CRAWLEE_SYSTEM_INFO_V2 = process.env.CRAWLEE_SYSTEM_INFO_V2 || 'false';
process.env.CRAWLEE_MEMORY_MBYTES = process.env.CRAWLEE_MEMORY_MBYTES || '4096';
process.env.CRAWLEE_PERSIST_STORAGE = process.env.CRAWLEE_PERSIST_STORAGE || 'false';

const { PlaywrightCrawler, CheerioCrawler, Configuration } = require('crawlee');

// Enforce the same values on the global configuration in case the crawlee
// module was already loaded (and its global config already built) elsewhere.
try {
  const globalConfig = Configuration.getGlobalConfig();
  globalConfig.set('systemInfoV2', false);
  globalConfig.set('memoryMbytes', Number(process.env.CRAWLEE_MEMORY_MBYTES) || 4096);
  globalConfig.set('persistStorage', false);
} catch (err) {
  console.warn('[scrapingService] Crawlee global configuration not applied:', err.message);
}

const BLOCKED_HOSTS = new Set([
  'localhost', '127.0.0.1', '0.0.0.0', '::1',
  '169.254.169.254', 'metadata.google.internal',
]);

function isPrivateIP(hostname) {
  const parts = hostname.split('.').map(Number);
  if (parts.length !== 4 || parts.some(isNaN)) return false;
  return (
    parts[0] === 10 ||
    (parts[0] === 172 && parts[1] >= 16 && parts[1] <= 31) ||
    (parts[0] === 192 && parts[1] === 168) ||
    parts[0] === 127
  );
}

function validateUrl(rawUrl) {
  let parsed;
  try { parsed = new URL(rawUrl); } catch { throw new Error('URL نامعتبر: ' + rawUrl); }
  if (!['http:', 'https:'].includes(parsed.protocol)) throw new Error('فقط HTTP/HTTPS مجاز است');
  const host = parsed.hostname.toLowerCase();
  if (BLOCKED_HOSTS.has(host) || isPrivateIP(host)) throw new Error('SSRF Guard: آدرس مسدود');
  return parsed.href;
}

class ScrapingService {
  constructor() {
    this.activeJobs = new Map();
  }

  /**
   * Crawlee deduplicates requests by `uniqueKey` inside the RequestQueue.
   * The queue is shared per process, so re-scraping the same URL would be
   * silently skipped and the route would answer 404 ("محتوایی یافت نشد").
   * A per-run unique key keeps every scrape request independent.
   */
  requestFor(url) {
    return {
      url,
      uniqueKey: `${url}#xstudio-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
    };
  }

  async scrapeUrl(url, options = {}) {
    const safeUrl = validateUrl(url);
    const {
      useBrowser = false, selector = null, waitFor = null,
      screenshot = false, timeout = 30000,
    } = options;

    const results = [];

    if (useBrowser) {
      const crawler = new PlaywrightCrawler({
        maxRequestsPerCrawl: 1,
        requestHandlerTimeoutSecs: Math.ceil(timeout / 1000),
        async requestHandler({ page, request }) {
          if (waitFor) await page.waitForSelector(waitFor, { timeout: 10000 }).catch(() => {});
          const data = await page.evaluate((sel) => {
            const content = sel ? document.querySelector(sel)?.innerText : document.body.innerText;
            return {
              title: document.title,
              content: (content || '').slice(0, 50000),
              url: window.location.href,
              metaDescription: document.querySelector('meta[name="description"]')?.content || '',
            };
          }, selector);
          if (screenshot) {
            const buf = await page.screenshot({ type: 'jpeg', quality: 70 });
            data.screenshot = buf.toString('base64');
            data.screenshotMime = 'image/jpeg';
          }
          data.scrapedAt = new Date().toISOString();
          data.method = 'playwright';
          results.push(data);
        },
        failedRequestHandler({ request, error }) {
          results.push({ url: request.url, error: error.message, scrapedAt: new Date().toISOString() });
        },
      });
      await crawler.run([this.requestFor(safeUrl)]);
    } else {
      const crawler = new CheerioCrawler({
        maxRequestsPerCrawl: 1,
        requestHandlerTimeoutSecs: Math.ceil(timeout / 1000),
        async requestHandler({ $, request }) {
          const links = [];
          $('a[href]').each((i, el) => { if (i < 50) links.push($(el).attr('href')); });
          results.push({
            title: $('title').text().trim(),
            content: selector
              ? $(selector).text().trim().slice(0, 50000)
              : $('body').text().replace(/\s+/g, ' ').trim().slice(0, 50000),
            url: request.url,
            metaDescription: $('meta[name="description"]').attr('content') || '',
            links,
            scrapedAt: new Date().toISOString(),
            method: 'cheerio',
          });
        },
        failedRequestHandler({ request, error }) {
          results.push({ url: request.url, error: error.message, scrapedAt: new Date().toISOString() });
        },
      });
      await crawler.run([this.requestFor(safeUrl)]);
    }

    return results[0] || null;
  }

  async scrapeBatch(urls, options = {}) {
    const { concurrency = 3, useBrowser = false } = options;
    const safeUrls = urls.map(validateUrl);
    const jobId = 'job_' + Date.now() + '_' + Math.random().toString(36).slice(2, 8);
    this.activeJobs.set(jobId, { status: 'running', total: safeUrls.length, done: 0, startedAt: new Date().toISOString() });
    const results = [];
    const job = this.activeJobs.get(jobId);

    const handlerConfig = {
      maxConcurrency: concurrency,
      maxRequestsPerCrawl: safeUrls.length,
      requestHandlerTimeoutSecs: 30,
      async requestHandler(ctx) {
        const { request } = ctx;
        try {
          if (useBrowser) {
            const { page } = ctx;
            const data = await page.evaluate(() => ({
              title: document.title,
              content: document.body.innerText.slice(0, 20000),
              url: window.location.href,
            }));
            results.push({ ...data, scrapedAt: new Date().toISOString(), method: 'playwright' });
          } else {
            const { $ } = ctx;
            results.push({
              url: request.url,
              title: $('title').text().trim(),
              content: $('body').text().replace(/\s+/g, ' ').trim().slice(0, 20000),
              scrapedAt: new Date().toISOString(),
              method: 'cheerio',
            });
          }
        } catch (err) { results.push({ url: request.url, error: err.message }); }
        job.done++;
      },
      failedRequestHandler({ request, error }) {
        results.push({ url: request.url, error: error.message });
        job.done++;
      },
    };

    const crawler = useBrowser ? new PlaywrightCrawler(handlerConfig) : new CheerioCrawler(handlerConfig);
    await crawler.run(safeUrls.map((u) => this.requestFor(u)));
    job.status = 'completed';
    job.completedAt = new Date().toISOString();
    job.results = results;
    return { jobId, status: 'completed', total: safeUrls.length, results };
  }

  getJob(jobId) { return this.activeJobs.get(jobId) || null; }

  listJobs() {
    const jobs = [];
    for (const [id, job] of this.activeJobs) {
      jobs.push({ jobId: id, status: job.status, total: job.total, done: job.done });
    }
    return jobs;
  }
}

module.exports = new ScrapingService();
