/**
 * Changes Routes — /api/changes/*
 *
 * Live "what changed" view for the two-workspace setup:
 *  - recent commits in the canonical repo and in the mirror
 *  - MD5 parity of the key core files between canonical (C:) and mirror (D:)
 *  - health of every local service (Express / FastAPI / Next.js / Ollama)
 *  - a short human-readable summary of the stabilisation work
 */
const express = require('express');
const router = express.Router();
const { execFileSync } = require('child_process');
const crypto = require('crypto');
const fs = require('fs');
const path = require('path');
const http = require('http');

const CANONICAL_ROOT = path.resolve(__dirname, '../../..');
const MIRROR_ROOT = process.env.XSTUDIO_MIRROR || 'D:\\XStudio-AntiGravity';

const KEY_FILES = [
  'web\\server\\services\\scrapingService.js',
  'web\\server\\services\\ragService.js',
  'web\\server\\routes\\workflowRoutes.js',
  'xos_services\\scraper\\router.py',
  'xos_services\\main.py',
  'tools\\sync-workspaces.ps1',
  'SYNC_STATE.md',
  'start-all.bat',
];

const SERVICES = [
  { name: 'Express Web Platform', url: 'http://127.0.0.1:5000/api/health', home: 'http://localhost:5000/' },
  { name: 'FastAPI X OS', url: 'http://127.0.0.1:8000/health', home: 'http://localhost:8000/docs' },
  { name: 'Next.js AI Studio', url: 'http://127.0.0.1:3000/api/health/', home: 'http://localhost:3000/' },
  { name: 'Ollama', url: 'http://127.0.0.1:11434/api/tags', home: 'http://localhost:11434/' },
];

const CHANGE_SUMMARY = [
  {
    area: 'Crawlee / scraping',
    title: 'رفع ۵۰۳ روی ویندوز',
    detail:
      'مسیر systemInfoV2 جدول PowerShell را نمی‌توانست parse کند و مسیر legacy هم wmic.exe (حذف‌شده در ویندوز ۱۱) را صدا می‌زد. ' +
      "قبل از require('crawlee'): CRAWLEE_SYSTEM_INFO_V2=false، CRAWLEE_MEMORY_MBYTES=4096، CRAWLEE_PERSIST_STORAGE=false.",
  },
  {
    area: 'Dedupe',
    title: 'رفع ۴۰۴ در اسکرپ تکراری',
    detail: 'uniqueKey یکتا برای هر درخواست Crawlee ⇒ اسکرپ دوبارهٔ همان URL دیگر خالی/404 برنمی‌گرداند.',
  },
  {
    area: 'Proxy',
    title: 'رفع ۵۰۳ FastAPI → Express',
    detail:
      'sing-box با پراکسی سیستمی WinINET (127.0.0.1:10809) درخواست‌های loopback را می‌ربود و 503 با بدنهٔ خالی برمی‌گرداند. ' +
      'راه‌حل: httpx.AsyncClient(trust_env=False) + NO_PROXY در start-all.bat.',
  },
  {
    area: 'RAG',
    title: 'بازسازی سرویس RAG',
    detail:
      'chromadb@1.10.5 حالت embedded ندارد ⇒ LocalVectorStore روی web/data/rag_vectors.json؛ امبدینگ Ollama /api/embed با bge-m3 (۱۰۲۴ بعد) ' +
      'و fallback قطعی lexical؛ زنجیرهٔ تولید Ollama → NVIDIA → LiteLLM؛ MMR rerank و re-probe هر ۶۰ ثانیه.',
  },
  {
    area: 'Workflow / Strategic',
    title: 'ترتیب routeها و داشبورد',
    detail: 'در workflowRoutes.js مسیرهای /project و /preset پیش از /:workflowId ثبت شدند؛ /api/strategic/intelligence فعال است.',
  },
  {
    area: 'Workspace sync',
    title: 'همگام‌سازی C ↔ D',
    detail:
      'tools/sync-workspaces.ps1 با سوییچ -CoreOnly و قاعدهٔ «مقصدِ جدیدتر overwrite نشود» ⇒ کار هم‌زمان Hermes حفظ می‌شود. ' +
      'C canonical (SSD) و D mirror؛ همهٔ فایل‌های کلیدی MD5-یکسان.',
  },
  {
    area: 'Content factory',
    title: 'ارتقای factory pipeline',
    detail:
      'factory_common.py، به‌روزرسانی agentهای content/audio/video/publish/assembly، media_render fit، run_factory CLI، ' +
      'video_factory discovery/engine + دو فایل تست جدید (۳۲ تست پاس).',
  },
  {
    area: 'AI Studio',
    title: 'Next.js روی :3000',
    detail:
      'npm install انجام و روی :3000 اجرا شد؛ turbopack.root تثبیت شد تا هشدار workspace root حذف شود؛ ' +
      'پراکسی به Express و FastAPI از طریق rewrites کار می‌کند.',
  },
];


function safeGitLog(repo, count) {
  try {
    const out = execFileSync(
      'git',
      ['-C', repo, 'log', `-${count}`, '--pretty=format:%h\t%ad\t%an\t%s', '--date=short'],
      { encoding: 'utf8', timeout: 8000, windowsHide: true }
    );
    return out
      .split('\n')
      .filter(Boolean)
      .map((line) => {
        const [hash, date, author, ...subject] = line.split('\t');
        return { hash, date, author, subject: subject.join('\t') };
      });
  } catch (error) {
    return [{ hash: 'n/a', date: '', author: '', subject: `git log failed: ${error.message}` }];
  }
}

function md5(file) {
  try {
    return crypto.createHash('md5').update(fs.readFileSync(file)).digest('hex');
  } catch (error) {
    return null;
  }
}

function httpProbe(url) {
  return new Promise((resolve) => {
    const req = http.get(url, { timeout: 5000 }, (res) => {
      let body = '';
      res.on('data', (chunk) => {
        body += chunk;
        if (body.length > 4000) req.destroy();
      });
      res.on('end', () => resolve({ status: res.statusCode, body: body.slice(0, 400) }));
    });
    req.on('timeout', () => {
      req.destroy();
      resolve({ status: 0, body: 'timeout' });
    });
    req.on('error', (error) => resolve({ status: 0, body: error.message }));
  });
}

// GET /api/changes — everything the dashboard needs in one call
router.get('/', async (req, res) => {
  const commitCount = Math.min(parseInt(req.query.commits, 10) || 20, 100);
  const parity = KEY_FILES.map((rel) => {
    const canonicalHash = md5(path.join(CANONICAL_ROOT, rel));
    const mirrorHash = md5(path.join(MIRROR_ROOT, rel));
    return {
      file: rel,
      canonical: canonicalHash,
      mirror: mirrorHash,
      same: !!canonicalHash && canonicalHash === mirrorHash,
    };
  });

  const services = await Promise.all(
    SERVICES.map(async (svc) => {
      const probe = await httpProbe(svc.url);
      return {
        name: svc.name,
        url: svc.url,
        home: svc.home,
        status: probe.status,
        online: probe.status >= 200 && probe.status < 400,
        detail: (probe.body || '').replace(/\s+/g, ' ').slice(0, 180),
      };
    })
  );

  res.json({
    success: true,
    data: {
      generatedAt: new Date().toISOString(),
      canonical: CANONICAL_ROOT,
      mirror: MIRROR_ROOT,
      commits: {
        canonical: safeGitLog(CANONICAL_ROOT, commitCount),
        mirror: safeGitLog(MIRROR_ROOT, commitCount),
      },
      parity,
      services,
      changes: CHANGE_SUMMARY,
    },
  });
});

module.exports = router;
