const fs = require('fs');
const express = require('express');
const cors = require('cors');
const path = require('path');
const db = require('./db');

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true, limit: '10mb' }));

// Static Files: prioritize modern Next.js build (ai-studio-web/out), fallback to publicPath
const publicPath = path.join(__dirname, '../public');
const aiStudioOutPath = path.resolve(__dirname, '../../ai-studio-web/out');
const fallbackFrontendOut = path.resolve(__dirname, '../../frontend/out');
const frontendOutPath = fs.existsSync(aiStudioOutPath) ? aiStudioOutPath : fallbackFrontendOut;
const hasFrontendOut = fs.existsSync(frontendOutPath);

// Portal sub-asset passthrough: /os/css/x.css -> /css/x.css (relative-path fix
// for portal HTML resolved with a trailing slash on the main :3000 origin).
app.use((req, res, next) => {
  const m = req.path.match(/^\/(os|cms|erp)\/((?:css|js|img|images|assets|vendor|fonts|data)\/.+?)(?:[\/]+)?$/);
  if (m) req.url = '/' + m[2];
  next();
});

if (hasFrontendOut) {
  app.use(express.static(frontendOutPath));
}
app.use(express.static(publicPath));

// API Routes
app.use('/api', require('./routes/apiRoutes'));
app.use('/api/leads', require('./routes/leadsRoutes'));
app.use('/api/projects', require('./routes/projectsRoutes'));
app.use('/api/hubs', require('./routes/hubsRoutes'));
app.use('/api/cms', require('./routes/cmsRoutes'));
app.use('/api/knowledge', require('./routes/knowledgeRoutes'));
app.use('/api/agents', require('./routes/agentRoutes'));
app.use('/api/erp', require('./routes/erpRoutes'));
app.use('/api/ai', require('./routes/aiRoutes'));
app.use('/api/kpi', require('./routes/kpiRoutes'));

// App Views Routes (Native X OS / CMS / ERP) — X OS is the flagship resident desktop
// Additive portal chrome: a small floating badge (no layout interference)
// linking back to the main site and the resident AI assistant.
function portalBadge(title) {
  return '<div style="position:fixed;inset-inline-start:14px;bottom:14px;z-index:9999;display:flex;gap:8px;font-family:Vazirmatn,Tahoma,system-ui,sans-serif;direction:rtl">'
    + '<a href="/" style="background:#0b0f14e6;color:#2dd4bf;border:1px solid #2dd4bf55;border-radius:9999px;padding:8px 14px;font-size:12px;text-decoration:none">\u2190 ایکس استودیو | ' + title + '</a>'
    + '<a href="/chat" style="background:#2dd4bfe6;color:#0b0f14;border-radius:9999px;padding:8px 14px;font-size:12px;font-weight:700;text-decoration:none">\u2726 دستیار هوشمند</a>'
    + '</div>';
}
function sendPortal(res, file, title) {
  const fp = path.join(publicPath, file);
  fs.readFile(fp, 'utf8', (err, html) => {
    if (err || typeof html !== 'string' || !html.includes('</body>')) {
      res.sendFile(fp);
      return;
    }
    res.type('html').send(html.replace('</body>', portalBadge(title) + '</body>'));
  });
}

app.get('/os', (req, res) => {
  sendPortal(res, 'os.html', 'Web OS');
});

app.get('/cms', (req, res) => {
  sendPortal(res, 'cms.html', 'Headless CMS');
});

app.get('/erp', (req, res) => {
  sendPortal(res, 'erp.html', 'ERP');
});

// Fallback for HTML5 navigation & Next.js routes
app.get('*', (req, res) => {
  if (req.path.startsWith('/api')) {
    return res.status(404).json({ error: "Endpoint not found" });
  }

  if (hasFrontendOut) {
    const normalizedPath = req.path.replace(/^\//, '');
    const nestedIndex = path.join(frontendOutPath, normalizedPath, 'index.html');
    const htmlFile = path.join(frontendOutPath, `${normalizedPath}.html`);
    const directFile = path.join(frontendOutPath, normalizedPath);

    if (fs.existsSync(nestedIndex)) {
      return res.sendFile(nestedIndex);
    } else if (fs.existsSync(htmlFile)) {
      return res.sendFile(htmlFile);
    } else if (fs.existsSync(directFile) && fs.statSync(directFile).isFile()) {
      return res.sendFile(directFile);
    }
    return res.sendFile(path.join(frontendOutPath, 'index.html'));
  }

  res.sendFile(path.join(publicPath, 'index.html'));
});

// Error handling
app.use((err, req, res, next) => {
  console.error('[XStudio Server Error]', err.stack);
  res.status(500).json({ error: "خطای داخلی سرور رخ داد.", message: err.message });
});

if (require.main === module) {
  app.listen(PORT, () => {
    console.log(`=======================================================`);
    console.log(`🚀 Studio X Universal Web Platform is running!`);
    console.log(`📍 Web Portal (Next.js): http://localhost:${PORT}/`);
    console.log(`⚡ Next.js Pages:         http://localhost:${PORT}/hubs, /nexus, /portfolio, /dashboard`);
    console.log(`💻 Web OS:               http://localhost:${PORT}/os`);
    console.log(`📝 Headless CMS:         http://localhost:${PORT}/cms`);
    console.log(`📊 Enterprise ERP:       http://localhost:${PORT}/erp`);
    console.log(`🔌 API Gateway:          http://localhost:${PORT}/api/health`);
    console.log(`=======================================================`);
  });
}

module.exports = app;
