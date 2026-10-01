/**
 * X Studio — reverse-proxy middleware for /api/v1/* → xos_services (FastAPI).
 *
 * Mount BEFORE express.json() so request bodies stream through untouched
 * (express.json consumes the stream, which would starve the proxy pipe).
 * Node built-ins only — no extra dependencies.
 *
 * Origin is configurable: XOS_ORIGIN (default http://127.0.0.1:8000).
 */
const http = require('http');
const https = require('https');
const { URL } = require('url');

const XOS_ORIGIN = process.env.XOS_ORIGIN || 'http://127.0.0.1:8000';

// RFC 7230 hop-by-hop headers must not be forwarded.
const HOP_BY_HOP = new Set([
  'connection',
  'keep-alive',
  'proxy-authenticate',
  'proxy-authorization',
  'te',
  'trailer',
  'transfer-encoding',
  'upgrade',
]);

function sanitize(headers) {
  const out = {};
  for (const [key, value] of Object.entries(headers)) {
    if (!HOP_BY_HOP.has(key.toLowerCase())) out[key] = value;
  }
  return out;
}

function xosProxy(req, res, next) {
  let target;
  try {
    target = new URL(XOS_ORIGIN);
  } catch (err) {
    return next(err);
  }

  const isHttps = target.protocol === 'https:';
  const requestHeaders = sanitize(req.headers);
  requestHeaders.host = target.host;
  requestHeaders['x-forwarded-for'] = req.ip;
  requestHeaders['x-forwarded-proto'] = req.protocol;

  const proxyReq = (isHttps ? https : http).request(
    {
      hostname: target.hostname,
      port: target.port || (isHttps ? 443 : 80),
      path: req.originalUrl, // full path incl. /api/v1/...
      method: req.method,
      headers: requestHeaders,
    },
    (proxyRes) => {
      const responseHeaders = sanitize(proxyRes.headers);
      responseHeaders['x-proxy-by'] = 'xos-express-proxy';
      res.writeHead(proxyRes.statusCode || 502, responseHeaders);
      proxyRes.pipe(res);
    }
  );

  proxyReq.on('error', (err) => {
    if (res.headersSent) {
      res.end();
      return;
    }
    res.status(502).json({
      error: 'xos_services unreachable',
      origin: XOS_ORIGIN,
      detail: err.message,
    });
  });

  // Body was NOT parsed yet (mounted before express.json) → stream it through.
  req.pipe(proxyReq);
}

module.exports = { xosProxy, XOS_ORIGIN };
