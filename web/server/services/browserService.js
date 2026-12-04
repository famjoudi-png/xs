/**
 * X Studio Browser Automation Service — Playwright
 * Screenshot, PDF, form automation. Singleton browser, fresh context per request.
 */
const { chromium } = require('playwright');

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

class BrowserService {
  constructor() {
    this.browser = null;
    this.launching = null;
  }

  async getBrowser() {
    if (this.browser && this.browser.isConnected()) return this.browser;
    if (this.launching) return this.launching;
    this.launching = chromium.launch({
      headless: true,
      args: ['--no-sandbox', '--disable-setuid-sandbox', '--disable-dev-shm-usage', '--disable-gpu'],
    });
    this.browser = await this.launching;
    this.launching = null;
    return this.browser;
  }

  async screenshot(url, options = {}) {
    const safeUrl = validateUrl(url);
    const browser = await this.getBrowser();
    const context = await browser.newContext({
      viewport: options.viewport || { width: 1280, height: 720 },
      locale: options.locale || 'fa-IR',
    });
    const page = await context.newPage();
    try {
      await page.goto(safeUrl, { waitUntil: options.waitUntil || 'networkidle', timeout: options.timeout || 30000 });
      if (options.waitFor) await page.waitForSelector(options.waitFor, { timeout: 10000 }).catch(() => {});
      const buffer = await page.screenshot({
        type: options.type || 'jpeg',
        quality: (options.type || 'jpeg') === 'jpeg' ? (options.quality || 80) : undefined,
        fullPage: options.fullPage || false,
      });
      return {
        image: buffer.toString('base64'),
        mimeType: (options.type || 'jpeg') === 'png' ? 'image/png' : 'image/jpeg',
        width: (options.viewport || {}).width || 1280,
        height: (options.viewport || {}).height || 720,
        url: page.url(),
        title: await page.title(),
      };
    } finally { await context.close(); }
  }

  async pdf(url, options = {}) {
    const safeUrl = validateUrl(url);
    const browser = await this.getBrowser();
    const page = await browser.newPage();
    try {
      await page.goto(safeUrl, { waitUntil: 'networkidle', timeout: 30000 });
      const buffer = await page.pdf({
        format: options.format || 'A4',
        printBackground: options.printBackground !== false,
        margin: options.margin || { top: '1cm', bottom: '1cm', left: '1cm', right: '1cm' },
        landscape: options.landscape || false,
      });
      return { pdf: buffer.toString('base64'), mimeType: 'application/pdf', url: page.url(), title: await page.title() };
    } finally { await page.close(); }
  }

  async automate(url, actions) {
    const safeUrl = validateUrl(url);
    if (!Array.isArray(actions) || actions.length === 0) throw new Error('actions array is required');
    if (actions.length > 30) throw new Error('حداکثر ۳۰ اکشن مجاز است');
    const browser = await this.getBrowser();
    const context = await browser.newContext({ locale: 'fa-IR' });
    const page = await context.newPage();
    const log = [];
    try {
      await page.goto(safeUrl, { waitUntil: 'networkidle', timeout: 30000 });
      log.push({ step: 'goto', url: safeUrl, status: 'ok' });
      for (let i = 0; i < actions.length; i++) {
        const action = actions[i];
        const stepLog = { step: i + 1, type: action.type };
        try {
          switch (action.type) {
            case 'click': await page.click(action.selector, { timeout: 10000 }); stepLog.selector = action.selector; break;
            case 'fill': await page.fill(action.selector, action.value || '', { timeout: 10000 }); stepLog.selector = action.selector; break;
            case 'select': await page.selectOption(action.selector, action.value, { timeout: 10000 }); stepLog.selector = action.selector; break;
            case 'wait': await page.waitForSelector(action.selector, { timeout: action.timeout || 10000 }); stepLog.selector = action.selector; break;
            case 'wait_ms': await page.waitForTimeout(Math.min(action.value || 1000, 10000)); stepLog.duration = action.value; break;
            case 'scroll':
              if (action.selector) await page.locator(action.selector).scrollIntoViewIfNeeded();
              else await page.evaluate(() => window.scrollTo(0, document.body.scrollHeight));
              break;
            case 'hover': await page.hover(action.selector, { timeout: 10000 }); stepLog.selector = action.selector; break;
            case 'press': await page.keyboard.press(action.value || 'Enter'); stepLog.key = action.value; break;
            case 'screenshot': { const buf = await page.screenshot({ type: 'jpeg', quality: 70 }); stepLog.screenshot = buf.toString('base64').slice(0, 100) + '...'; break; }
            default: stepLog.status = 'skipped'; stepLog.reason = 'Unknown: ' + action.type;
          }
          if (!stepLog.status) stepLog.status = 'ok';
        } catch (stepErr) { stepLog.status = 'error'; stepLog.error = stepErr.message; }
        log.push(stepLog);
      }
      return {
        success: true, finalUrl: page.url(), title: await page.title(),
        content: await page.evaluate(() => document.body.innerText.slice(0, 10000)),
        actionLog: log,
      };
    } finally { await context.close(); }
  }

  async close() { if (this.browser) { await this.browser.close(); this.browser = null; } }
}

module.exports = new BrowserService();
