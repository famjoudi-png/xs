#!/usr/bin/env node
/**
 * Studio X — «نقشه راه ۹۰ روزه» infographic exporter.
 *
 * Usage (from the web/ folder):
 *   node scripts/capture-infographic.js            # both variants
 *   node scripts/capture-infographic.js index      # portrait only
 *   node scripts/capture-infographic.js story      # 1080×1920 only
 *
 * Output: web/public/assets/infographics/90-day-roadmap/*.png
 * Requires a Chromium build. Falls back: puppeteer → playwright → manual.
 */
const path = require('path');
const fs = require('fs');

const here = path.resolve(__dirname, '..');
const srcDir = path.join(here, 'public', 'infographics', '90-day-roadmap');
const outDir = path.join(here, 'public', 'assets', 'infographics', '90-day-roadmap');

const VARIANTS = {
  index: { file: 'index.html', width: 1240, height: 900, fullPage: true, out: '90-day-roadmap-portrait@2x' },
  story: { file: 'story.html', width: 1080, height: 1920, fullPage: false, out: '90-day-roadmap-story-1080x1920@2x' },
};

const toFileUrl = (p) => 'file:///' + p.replace(/\\/g, '/');

async function launchBrowser() {
  const launchOpts = {
    args: ['--no-sandbox', '--disable-setuid-sandbox', '--font-render-hinting=none'],
    executablePath: process.env.CHROME_PATH || undefined,
  };
  try {
    const puppeteer = require('puppeteer');
    const browser = await puppeteer.launch({ headless: 'new', ...launchOpts });
    return { engine: 'puppeteer', browser };
  } catch (err) {
    console.warn(`puppeteer unavailable (${err.message.split('\n')[0]}) — trying playwright…`);
  }
  try {
    const { chromium } = require('playwright');
    const browser = await chromium.launch({ channel: process.env.CHROME_CHANNEL || 'chrome', args: launchOpts.args });
    return { engine: 'playwright', browser };
  } catch (err) {
    console.warn(`playwright unavailable (${err.message.split('\n')[0]})`);
  }
  return null;
}

async function capture(engine, browser, key) {
  const v = VARIANTS[key];
  const file = path.join(srcDir, v.file);
  if (!fs.existsSync(file)) throw new Error(`missing source: ${file}`);

  const page = await browser.newPage();
  await page.setViewport({ width: v.width, height: v.height, deviceScaleFactor: 2 });
  await page.goto(toFileUrl(file), { waitUntil: 'load' });
  await page.evaluate(() => document.fonts && document.fonts.ready);
  await new Promise((r) => setTimeout(r, 350));

  const outPath = path.join(outDir, `${v.out}.png`);
  await page.screenshot({ path: outPath, fullPage: v.fullPage });
  await page.close();

  const kb = Math.round(fs.statSync(outPath).size / 1024);
  console.log(`📸 ${engine} → ${path.relative(here, outPath)} (${kb} KB)`);
}

(async () => {
  fs.mkdirSync(outDir, { recursive: true });
  const requested = process.argv.slice(2).filter((a) => VARIANTS[a]);
  const keys = requested.length ? requested : Object.keys(VARIANTS);

  const launched = await launchBrowser();
  if (!launched) {
    console.log('\n⚠️  No headless Chromium found. Two manual options:\n' +
      '   1) npx puppeteer browsers install chrome   (then re-run this script)\n' +
      '   2) Open the HTML in Chrome → Print → Save as PDF (A3 portrait)\n');
    process.exitCode = 1;
    return;
  }

  try {
    for (const key of keys) await capture(launched.engine, launched.browser, key);
    console.log('\n✅ Infographic export complete.');
  } finally {
    await launched.browser.close();
  }
})().catch((err) => {
  console.error('❌ export failed:', err.message);
  process.exitCode = 1;
});
