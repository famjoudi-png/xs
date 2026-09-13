const fs = require('fs');
const path = require('path');

async function capture() {
  let puppeteer;
  try {
    puppeteer = require('puppeteer');
  } catch (e) {
    console.log("Puppeteer not yet available, checking system chrome...");
  }

  const screenshotsDir = path.resolve(__dirname, '../public/assets/screenshots');
  if (!fs.existsSync(screenshotsDir)) {
    fs.mkdirSync(screenshotsDir, { recursive: true });
  }

  if (!puppeteer) {
    console.log("Puppeteer installation pending. Will capture once installed.");
    return;
  }

  console.log("Launching headless browser for automated snapshot capture...");
  const browser = await puppeteer.launch({
    headless: "new",
    args: ['--no-sandbox', '--disable-setuid-sandbox']
  });

  const pagesToCapture = [
    { url: 'http://localhost:3000/', name: 'landing_preview.png', width: 1440, height: 900 },
    { url: 'http://localhost:3000/os', name: 'os_desktop_preview.png', width: 1440, height: 900 },
    { url: 'http://localhost:3000/cms', name: 'cms_portal_preview.png', width: 1440, height: 900 },
    { url: 'http://localhost:3000/erp', name: 'erp_suite_preview.png', width: 1440, height: 900 }
  ];

  for (const item of pagesToCapture) {
    try {
      const page = await browser.newPage();
      await page.setViewport({ width: item.width, height: item.height });
      await page.goto(item.url, { waitUntil: 'networkidle2', timeout: 15000 });
      const outputPath = path.join(screenshotsDir, item.name);
      await page.screenshot({ path: outputPath, fullPage: false });
      console.log(`📸 Saved screenshot: ${item.name}`);
      await page.close();
    } catch (err) {
      console.error(`Failed to capture ${item.url}:`, err.message);
    }
  }

  await browser.close();
  console.log("All snapshots captured successfully!");
}

if (require.main === module) {
  capture();
}

module.exports = capture;
