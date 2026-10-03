/**
 * X Studio — Content OS (Phase 18 / R5)
 *
 * Headless content pipeline: brief → prompt templates → brand guard →
 * content pipeline → CMS record.
 *
 * This module is framework-agnostic and can be used both server-side
 * (Next.js API routes) and client-side (hooks).
 */

export * from './brief';
export * from './promptTemplates';
export * from './brandGuard';
export * from './contentPipeline';