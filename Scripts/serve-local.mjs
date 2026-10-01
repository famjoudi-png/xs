// ============================================================================
// Studio X — Localhost preview server for the ./deploy static bundle
// Mimics Netlify's _redirects file so /, /os, /api/*.json behave like CDN.
// Usage: node Scripts/serve-local.mjs [port]   (default 8080)
// ============================================================================
import fs from 'node:fs';
import path from 'node:path';
import http from 'node:http';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const deployDir = path.join(root, 'deploy');
const port = Number(process.argv[2]) || 8080;

if (!fs.existsSync(path.join(deployDir, 'index.html'))) {
  console.error('[serve-local] deploy/index.html not found — run Scripts/build-netlify.mjs first.');
  process.exit(1);
}

// Parse _redirects: lines like "/os        /os.html   200"
const rules = [];
const redirectsFile = path.join(deployDir, '_redirects');
if (fs.existsSync(redirectsFile)) {
  for (const line of fs.readFileSync(redirectsFile, 'utf8').split(/\r?\n/)) {
    const t = line.trim();
    if (!t || t.startsWith('#')) continue;
    const parts = t.split(/\s+/);
    if (parts.length >= 2) rules.push({ from: parts[0], to: parts[1], code: parts[2] || '200' });
  }
}

const MIME = {
  '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8', '.svg': 'image/svg+xml',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg',
  '.gif': 'image/gif', '.ico': 'image/x-icon', '.webp': 'image/webp',
  '.woff': 'font/woff', '.woff2': 'font/woff2', '.txt': 'text/plain; charset=utf-8',
  '.xml': 'application/xml; charset=utf-8', '.map': 'application/json; charset=utf-8',
};

function safeJoin(base, urlPath) {
  const p = path.normalize(decodeURIComponent(urlPath.split('?')[0])).replace(/^(\.\.[/\\])+/, '');
  const full = path.join(base, p);
  return full.startsWith(base) ? full : null;
}

function send(res, code, file) {
  const ext = path.extname(file).toLowerCase();
  res.writeHead(code, { 'Content-Type': MIME[ext] || 'application/octet-stream' });
  fs.createReadStream(file).pipe(res);
}

const server = http.createServer((req, res) => {
  const urlPath = req.url.split('?')[0];
  // Apply _redirects rules in order (Netlify semantics)
  let target = null;
  for (const r of rules) {
    if (urlPath === r.from || (r.from.endsWith('/') && urlPath === r.from.slice(0, -1))) {
      if (r.code.startsWith('3')) { res.writeHead(Number(r.code), { Location: r.to }); return res.end(); }
      target = r.to; break;
    }
  }
  // Wildcard rules ("/prefix/*") — Netlify splat semantics (targets here never use :splat)
  if (!target) {
    for (const r of rules) {
      if (r.from.endsWith('/*') && urlPath.startsWith(r.from.slice(0, -1))) {
        if (r.code.startsWith('3')) { res.writeHead(Number(r.code), { Location: r.to }); return res.end(); }
        target = r.to; break;
      }
    }
  }
  let filePath = safeJoin(deployDir, target || urlPath);
  if (!filePath) { res.writeHead(403); return res.end('Forbidden'); }
  if (fs.existsSync(filePath) && fs.statSync(filePath).isDirectory()) filePath = path.join(filePath, 'index.html');
  if (!fs.existsSync(filePath)) {
    if (!path.extname(filePath) && fs.existsSync(filePath + '.html')) filePath += '.html';
    else if (urlPath === '/') filePath = path.join(deployDir, 'index.html');
    else if (urlPath.startsWith('/api/')) filePath = path.join(deployDir, 'api', 'stub.json'); // Netlify: /api/* → stub
    else { res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' }); return res.end('404 Not Found'); }
  }
  send(res, 200, filePath);
});

server.listen(port, '127.0.0.1', () => {
  console.log(`[serve-local] deploy/ served at http://127.0.0.1:${port} (${rules.length} _redirects rules loaded)`);
});
