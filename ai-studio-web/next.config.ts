import type { NextConfig } from "next";

// Legacy Express backend (portals + DB-backed APIs) origin.
// The Next.js production server is the main entry on :3000 and proxies
// these paths to Express so the whole platform stays on one URL.
const EXPRESS_ORIGIN = process.env.EXPRESS_ORIGIN || "http://127.0.0.1:5000";

const nextConfig: NextConfig = {
  // `output: 'export'` was removed because the new /api/ai Route Handler
  // requires a Node.js server at runtime (dynamic POST endpoint).
  // If you need the static export again, remove `src/app/api/**` first.
  images: { unoptimized: true },
  trailingSlash: true,
  reactStrictMode: true,
  typescript: {
    ignoreBuildErrors: true,
  },
  async rewrites() {
    return [
      // Legacy enterprise portals (Web OS / Headless CMS / ERP)
      { source: "/os", destination: `${EXPRESS_ORIGIN}/os` },
      { source: "/os/", destination: `${EXPRESS_ORIGIN}/os` },
      { source: "/cms", destination: `${EXPRESS_ORIGIN}/cms` },
      { source: "/cms/", destination: `${EXPRESS_ORIGIN}/cms` },
      { source: "/erp", destination: `${EXPRESS_ORIGIN}/erp` },
      { source: "/erp/", destination: `${EXPRESS_ORIGIN}/erp` },
      // Express API gateway (DB-backed features) — /api/ai stays native (RAG + Router + Hybrid)
      { source: "/api/health", destination: `${EXPRESS_ORIGIN}/api/health` },
      { source: "/api/health/", destination: `${EXPRESS_ORIGIN}/api/health` },
      { source: "/api/leads/:path*", destination: `${EXPRESS_ORIGIN}/api/leads/:path*` },
      { source: "/api/projects/:path*", destination: `${EXPRESS_ORIGIN}/api/projects/:path*` },
      { source: "/api/hubs/:path*", destination: `${EXPRESS_ORIGIN}/api/hubs/:path*` },
      { source: "/api/cms/:path*", destination: `${EXPRESS_ORIGIN}/api/cms/:path*` },
      { source: "/api/knowledge/:path*", destination: `${EXPRESS_ORIGIN}/api/knowledge/:path*` },
      { source: "/api/agents/:path*", destination: `${EXPRESS_ORIGIN}/api/agents/:path*` },
      { source: "/api/erp/:path*", destination: `${EXPRESS_ORIGIN}/api/erp/:path*` },
      // Legacy portal assets (relative paths inside os/cms/erp HTML)
      { source: "/css/:path*", destination: `${EXPRESS_ORIGIN}/css/:path*` },
      { source: "/js/:path*", destination: `${EXPRESS_ORIGIN}/js/:path*` },
      { source: "/img/:path*", destination: `${EXPRESS_ORIGIN}/img/:path*` },
      { source: "/images/:path*", destination: `${EXPRESS_ORIGIN}/images/:path*` },
      { source: "/assets/:path*", destination: `${EXPRESS_ORIGIN}/assets/:path*` },
      { source: "/vendor/:path*", destination: `${EXPRESS_ORIGIN}/vendor/:path*` },
      { source: "/fonts/:path*", destination: `${EXPRESS_ORIGIN}/fonts/:path*` },
      // Portal sub-paths (e.g. /os/css/x.css when resolved with trailing slash) —
      // Express strips the /os|/cms|/erp asset prefix server-side.
      { source: "/os/:path*", destination: `${EXPRESS_ORIGIN}/os/:path*` },
      { source: "/cms/:path*", destination: `${EXPRESS_ORIGIN}/cms/:path*` },
      { source: "/erp/:path*", destination: `${EXPRESS_ORIGIN}/erp/:path*` },
    ];
  },
};

export default nextConfig;