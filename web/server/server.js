const fs = require('fs');
const express = require('express');
const cors = require('cors');
const path = require('path');
const helmet = require('helmet');
const compression = require('compression');
const morgan = require('morgan');
const rateLimit = require('express-rate-limit');
const { createServer } = require('http');
const { Server } = require('socket.io');
const db = require('./db');
const config = require('./config');

// Fail fast in production when JWT_SECRET is missing/default/short.
require('./productionGuards').validateProductionSecurity();

const app = express();
const httpServer = createServer(app);
const PORT = process.env.PORT || 3000;

// Security Middleware
app.use(helmet(config.security.helmet));
app.use(compression());
app.use(morgan('combined'));
app.use(cors({ origin: config.security.corsOrigins, credentials: true }));

// Rate limiting
const limiter = rateLimit({
  windowMs: config.security.rateLimitWindowMs,
  max: config.security.rateLimitMaxRequests,
  message: { error: 'بیشتر از حد مجاز درخواست ارسال کردید. لطفاً بعداً تلاش کنید.' },
  standardHeaders: true,
  legacyHeaders: false
});
app.use(limiter);

// /api/v1/* → xos_services (FastAPI). MUST mount before express.json() so
// request bodies stream through to the upstream unparsed.
app.use('/api/v1', require('./middleware/xosProxy').xosProxy);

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
app.use('/api/auth', require('./routes/authRoutes'));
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
app.use('/api/os', require('./routes/osRoutes'));
app.use('/api/scraping', require('./routes/scrapingRoutes'));
app.use('/api/browser', require('./routes/browserRoutes'));
app.use('/api/rag', require('./routes/ragRoutes'));
app.use('/api/workflow', require('./routes/workflowRoutes'));
app.use('/api/strategic', require('./routes/strategicRoutes'));
app.use('/api/changes', require('./routes/changesRoutes'));

// Socket.io — Real-time Engine
const io = new Server(httpServer, {
  cors: { origin: config.websocket.corsOrigins, methods: ['GET', 'POST'], credentials: true },
  pingInterval: config.websocket.pingInterval,
  pingTimeout: config.websocket.pingTimeout,
  maxHttpBufferSize: config.websocket.maxPayload
});

// Attach io to app for route access
app.set('io', io);

io.on('connection', (socket) => {
  const token = socket.handshake.auth.token || socket.handshake.query.token;
  if (token) {
    const jwt = require('jsonwebtoken');
    try {
      const decoded = jwt.verify(token, config.security.jwtSecret);
      socket.user = decoded;
      socket.join(`user:${decoded.sub}`);
      socket.join(`role:${decoded.role}`);
      console.log(`[Socket.io] User connected: ${decoded.username} (${decoded.role})`);
    } catch (e) {
      console.warn('[Socket.io] Invalid token, anonymous connection');
    }
  }

  // Join project room
  socket.on('join:project', (projectId) => {
    socket.join(`project:${projectId}`);
  });

  // Leave project room
  socket.on('leave:project', (projectId) => {
    socket.leave(`project:${projectId}`);
  });

  // Agent execution streaming
  socket.on('agent:subscribe', (agentId) => {
    socket.join(`agent:${agentId}`);
  });

  socket.on('disconnect', () => {
    if (socket.user) console.log(`[Socket.io] User disconnected: ${socket.user.username}`);
  });
});

// Helper to emit to project room
function emitToProject(projectId, event, data) {
  io.to(`project:${projectId}`).emit(event, data);
}
function emitToRole(role, event, data) {
  io.to(`role:${role}`).emit(event, data);
}
function emitToAll(event, data) {
  io.emit(event, data);
}

// Make emitters available globally
global.emitToProject = emitToProject;
global.emitToRole = emitToRole;
global.emitToAll = emitToAll;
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
  httpServer.listen(PORT, () => {
    console.log(`=======================================================`);
    console.log(`🚀 Studio X Universal Web Platform is running!`);
    console.log(`📍 Web Portal (Next.js): http://localhost:${PORT}/`);
    console.log(`⚡ Next.js Pages:         http://localhost:${PORT}/hubs, /nexus, /portfolio, /dashboard`);
    console.log(`💻 Web OS:               http://localhost:${PORT}/os`);
    console.log(`📝 Headless CMS:         http://localhost:${PORT}/cms`);
    console.log(`📊 Enterprise ERP:       http://localhost:${PORT}/erp`);
    console.log(`🔌 API Gateway:          http://localhost:${PORT}/api/health`);
    console.log(`🔐 Auth:                 http://localhost:${PORT}/api/auth/login`);
    console.log(`⚡ Socket.io:            ws://localhost:${PORT}`);
    console.log(`=======================================================`);
  });
}

module.exports = app;
