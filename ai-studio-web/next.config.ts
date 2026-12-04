import type { NextConfig } from "next";

const EXPRESS_ORIGIN = process.env.EXPRESS_ORIGIN || "http://127.0.0.1:5000";
const XOS_ORIGIN = process.env.XOS_ORIGIN || "http://127.0.0.1:8000";
const isStaticExport = process.env.STATIC_EXPORT === "1";

const nextConfig: NextConfig = {
  ...(isStaticExport ? { output: "standalone" as const } : {}),
  images: { unoptimized: true },
  trailingSlash: true,
  reactStrictMode: true,
  // Pin the Turbopack workspace root to this app. Without it Next.js walks up
  // and picks a parent folder (e.g. C:\Users\Mohan) because of unrelated
  // lockfiles, which prints "inferred your workspace root" warnings and can
  // break file watching in dev.
  turbopack: { root: process.cwd() },
  typescript: {
    ignoreBuildErrors: true,
  },
  async rewrites() {
    if (isStaticExport) return [];
    return [
      // X OS Media OS backend (xos_services / FastAPI) — all 8 routers
      { source: "/api/v1/:path*", destination: `${XOS_ORIGIN}/api/v1/:path*` },
      { source: "/health", destination: `${XOS_ORIGIN}/health` },
      { source: "/os", destination: `${EXPRESS_ORIGIN}/os` },
      { source: "/os/", destination: `${EXPRESS_ORIGIN}/os` },
      { source: "/cms", destination: `${EXPRESS_ORIGIN}/cms` },
      { source: "/cms/", destination: `${EXPRESS_ORIGIN}/cms` },
      { source: "/erp", destination: `${EXPRESS_ORIGIN}/erp` },
      { source: "/erp/", destination: `${EXPRESS_ORIGIN}/erp` },
      { source: "/api/health", destination: `${EXPRESS_ORIGIN}/api/health` },
      { source: "/api/health/", destination: `${EXPRESS_ORIGIN}/api/health` },
      // Changes dashboard (live commits, C↔D parity, service health)
      { source: "/changes", destination: `${EXPRESS_ORIGIN}/changes.html` },
      { source: "/changes/", destination: `${EXPRESS_ORIGIN}/changes.html` },
      { source: "/api/changes/:path*", destination: `${EXPRESS_ORIGIN}/api/changes/:path*` },
      { source: "/api/leads/:path*", destination: `${EXPRESS_ORIGIN}/api/leads/:path*` },
      { source: "/api/projects/:path*", destination: `${EXPRESS_ORIGIN}/api/projects/:path*` },
      { source: "/api/hubs/:path*", destination: `${EXPRESS_ORIGIN}/api/hubs/:path*` },
      { source: "/api/cms/:path*", destination: `${EXPRESS_ORIGIN}/api/cms/:path*` },
      { source: "/api/knowledge/:path*", destination: `${EXPRESS_ORIGIN}/api/knowledge/:path*` },
      { source: "/api/agents/:path*", destination: `${EXPRESS_ORIGIN}/api/agents/:path*` },
      { source: "/api/erp/:path*", destination: `${EXPRESS_ORIGIN}/api/erp/:path*` },
      // Previously missing → login (/api/auth), KPI (/api/kpi) and the whole
      // X OS contract surface (/api/os) 404'd when called from the browser,
      // even though the Express server mounts all three.
      // See PROJECT_DEVELOPMENT_REPORT.md §5 (P1-6).
      { source: "/api/auth/:path*", destination: `${EXPRESS_ORIGIN}/api/auth/:path*` },
      { source: "/api/kpi/:path*", destination: `${EXPRESS_ORIGIN}/api/kpi/:path*` },
      { source: "/api/os/:path*", destination: `${EXPRESS_ORIGIN}/api/os/:path*` },
      { source: "/css/:path*", destination: `${EXPRESS_ORIGIN}/css/:path*` },
      { source: "/js/:path*", destination: `${EXPRESS_ORIGIN}/js/:path*` },
      { source: "/img/:path*", destination: `${EXPRESS_ORIGIN}/img/:path*` },
      { source: "/images/:path*", destination: `${EXPRESS_ORIGIN}/images/:path*` },
      { source: "/assets/:path*", destination: `${EXPRESS_ORIGIN}/assets/:path*` },
      { source: "/vendor/:path*", destination: `${EXPRESS_ORIGIN}/vendor/:path*` },
      { source: "/fonts/:path*", destination: `${EXPRESS_ORIGIN}/fonts/:path*` },
      { source: "/os/:path*", destination: `${EXPRESS_ORIGIN}/os/:path*` },
      { source: "/cms/:path*", destination: `${EXPRESS_ORIGIN}/cms/:path*` },
      { source: "/erp/:path*", destination: `${EXPRESS_ORIGIN}/erp/:path*` },
    ];
  },
};

export default nextConfig;
