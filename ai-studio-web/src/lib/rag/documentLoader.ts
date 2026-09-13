/**
 * X Studio Local RAG — Document Loader (SERVER-ONLY)
 *
 * Loads the REAL X Studio knowledge sources from disk, in place:
 *   1. ../Scripts/*.md                → full governance documents. Content lives ONLY here:
 *                                      web/server/db.js holds fullContent in memory and
 *                                      deliberately does not persist it into store.json.
 *   2. ../web/data/store.json        → document metadata (title/category per filename)
 *                                      + structured cards (hubs, services, sops, agents, prompts).
 *
 * Nothing is copied into ai-studio-web; no fake corpus is created. Files are
 * read in place whenever the (cached) knowledge base is (re)built.
 */
import fs from 'node:fs/promises';
import path from 'node:path';
import type { RagDocument } from './types';

// ---------------------------------------------------------------------------
// Real source path resolution
// ---------------------------------------------------------------------------

function workspaceCandidates(): string[] {
  const cwd = process.cwd();
  // npm scripts run from ai-studio-web → workspace root is cwd/..
  return [path.resolve(cwd, '..'), cwd];
}

async function resolveExisting(candidates: string[], kind: 'dir' | 'file'): Promise<string | null> {
  for (const candidate of candidates) {
    try {
      const st = await fs.stat(candidate);
      if (kind === 'dir' ? st.isDirectory() : st.isFile()) return candidate;
    } catch {
      // keep trying
    }
  }
  return null;
}

export async function resolveMdDirectory(): Promise<string | null> {
  const candidates = workspaceCandidates().map((ws) => path.join(ws, 'Scripts'));
  return resolveExisting(candidates, 'dir');
}

export async function resolveStoreFile(): Promise<string | null> {
  const candidates = workspaceCandidates().map((ws) => path.join(ws, 'web', 'data', 'store.json'));
  return resolveExisting(candidates, 'file');
}

// ---------------------------------------------------------------------------
// Category heuristic — mirrors web/server/db.js indexMarkdownDocuments()
// ---------------------------------------------------------------------------

function inferCategory(filename: string): string {
  if (/^L/i.test(filename) || filename.includes('Manual')) return 'Enterprise Architecture (L0-L8)';
  if (filename.includes('Master-Document')) return 'Master Documents (12 Parts)';
  if (filename.includes('Brand') || filename.includes('Guidelines')) return 'Brand Identity';
  if (filename.includes('AI') || filename.includes('Higssfield')) return 'AI Lab & Media OS';
  if (filename.includes('Investment') || filename.includes('CANVAS') || filename.includes('Business')) {
    return 'Business & Strategy';
  }
  return 'General Governance';
}

// ---------------------------------------------------------------------------
// store.json raw shapes (persisted by web/server/db.js)
// ---------------------------------------------------------------------------

interface RawDocumentMeta {
  filename?: unknown;
  title?: unknown;
  category?: unknown;
  updatedAt?: unknown;
}
interface RawHub {
  id?: unknown;
  code?: unknown;
  nameFa?: unknown;
  nameEn?: unknown;
  domain?: unknown;
  description?: unknown;
  services?: unknown;
  leadAgent?: unknown;
}
interface RawServiceFamily {
  id?: unknown;
  familyFa?: unknown;
  familyEn?: unknown;
  tagline?: unknown;
  packages?: unknown;
}
interface RawServicePackage {
  name?: unknown;
  sla?: unknown;
  deliverables?: unknown;
}
interface RawSop {
  id?: unknown;
  code?: unknown;
  title?: unknown;
  hub?: unknown;
  gate?: unknown;
  duration?: unknown;
  version?: unknown;
}
interface RawAgent {
  id?: unknown;
  code?: unknown;
  name?: unknown;
  role?: unknown;
  engine?: unknown;
  archetype?: unknown;
}
interface RawPrompt {
  id?: unknown;
  title?: unknown;
  category?: unknown;
  model?: unknown;
  promptText?: unknown;
}
interface StoreShape {
  documents?: unknown;
  hubs?: unknown;
  services?: unknown;
  sops?: unknown;
  agents?: unknown;
  prompts?: unknown;
}

function asArray<T>(value: unknown): T[] {
  return Array.isArray(value) ? (value as T[]) : [];
}

function str(value: unknown, fallback = ''): string {
  return typeof value === 'string' ? value : fallback;
}

async function loadStore(warnings: string[]): Promise<StoreShape | null> {
  const storeFile = await resolveStoreFile();
  if (!storeFile) {
    warnings.push('store.json not found (expected ../web/data/store.json relative to the app root).');
    return null;
  }
  try {
    // Filesystem access is intentionally dynamic — ../web/data/store.json
    // lives outside the Next.js app root and is not part of the build trace.
    const raw = await fs.readFile(/*turbopackIgnore: true*/ storeFile, 'utf-8');
    return JSON.parse(raw) as StoreShape;
  } catch (err) {
    warnings.push(`Failed to parse store.json: ${err instanceof Error ? err.message : String(err)}`);
    return null;
  }
}

// ---------------------------------------------------------------------------
// Source 1: full markdown documents from ../MD
// ---------------------------------------------------------------------------

async function loadMarkdownDocuments(
  metaByFilename: Map<string, RawDocumentMeta>,
  warnings: string[],
): Promise<RagDocument[]> {
  const mdDir = await resolveMdDirectory();
  if (!mdDir) {
    warnings.push('Markdown directory not found (expected Scripts/ in the workspace).');
    return [];
  }

  // Filesystem access is intentionally dynamic — ../MD lives outside the
  // Next.js app root and is not part of the build trace.
  const entries = await fs.readdir(/*turbopackIgnore: true*/ mdDir, { withFileTypes: true });
  const files = entries
    .filter((e) => e.isFile() && e.name.toLowerCase().endsWith('.md'))
    .map((e) => e.name)
    .sort((a, b) => a.localeCompare(b));

  const docs: RagDocument[] = [];
  for (let i = 0; i < files.length; i += 1) {
    const filename = files[i];
    try {
      const content = await fs.readFile(/*turbopackIgnore: true*/ path.join(mdDir, filename), 'utf-8');
      const titleMatch = content.match(/^#\s+(.+)$/m);
      const meta = metaByFilename.get(filename);
      docs.push({
        id: `md-${i}`,
        source: `Scripts/${filename}`,
        title: (meta && str(meta.title)) || (titleMatch ? titleMatch[1].trim() : filename.replace(/\.md$/i, '')),
        category: (meta && str(meta.category)) || inferCategory(filename),
        content,
        updatedAt: (meta && str(meta.updatedAt)) || undefined,
      });
    } catch (err) {
      warnings.push(`Failed to read Scripts/${filename}: ${err instanceof Error ? err.message : String(err)}`);
    }
  }
  return docs;
}

// ---------------------------------------------------------------------------
// Source 2: structured metadata cards built from store.json (No duplication!)
// ---------------------------------------------------------------------------

function loadStoreCards(store: StoreShape | null, warnings: string[]): RagDocument[] {
  if (!store) return [];
  const cards: RagDocument[] = [];

  // Hubs (one card per Hub)
  const hubs = asArray<RawHub>(store.hubs);
  for (const hub of hubs) {
    const id = str(hub.id) || str(hub.code) || 'hub';
    const nameFa = str(hub.nameFa);
    const nameEn = str(hub.nameEn);
    const services = asArray<unknown>(hub.services).map((s) => str(s)).filter(Boolean).join('، ');

    const content = [
      `هاب تخصصی X Studio: ${nameFa}${nameEn ? ` (${nameEn})` : ''}`,
      str(hub.code) ? `کد هاب: ${str(hub.code)}` : '',
      str(hub.domain) ? `قلمرو و حوزه تخصصی: ${str(hub.domain)}` : '',
      str(hub.description) ? `توضیحات: ${str(hub.description)}` : '',
      services ? `خدمات کلیدی: ${services}` : '',
      str(hub.leadAgent) ? `ایجنت راهبر (Lead Agent): ${str(hub.leadAgent)}` : '',
    ].filter(Boolean).join('\n');

    cards.push({
      id: `store-hubs-${id}`,
      source: 'web/data/store.json#hubs',
      title: `${nameFa || nameEn || id}`,
      category: 'X Studio Hubs',
      content,
    });
  }

  // Service Families (one card per Service Family)
  const services = asArray<RawServiceFamily>(store.services);
  for (const srv of services) {
    const id = str(srv.id) || 'srv';
    const famFa = str(srv.familyFa);
    const famEn = str(srv.familyEn);
    const tagline = str(srv.tagline);

    const packages = asArray<unknown>(srv.packages).map((p) => {
      const pkg = p as RawServicePackage;
      const name = str(pkg.name);
      const sla = str(pkg.sla);
      const deliverables = str(pkg.deliverables);
      return `• پکیج: ${name}${sla ? ` | مدت تحویل: ${sla}` : ''}${deliverables ? ` | خروجی‌ها: ${deliverables}` : ''}`;
    }).filter(Boolean).join('\n');

    const content = [
      `خانواده خدمات: ${famFa}${famEn ? ` (${famEn})` : ''}`,
      tagline ? `شعار و ارزش پیشنهادی: ${tagline}` : '',
      packages ? `پکیج‌های خدماتی:\n${packages}` : '',
    ].filter(Boolean).join('\n');

    cards.push({
      id: `store-services-${id}`,
      source: 'web/data/store.json#services',
      title: famFa || famEn || id,
      category: 'X Studio Service Families',
      content,
    });
  }

  // SOPs (one card per SOP)
  const sops = asArray<RawSop>(store.sops);
  for (const sop of sops) {
    const id = str(sop.id) || str(sop.code) || 'sop';
    const title = str(sop.title);
    const code = str(sop.code);

    const content = [
      `سند استاندارد عملیاتی (SOP): ${title}`,
      code ? `کد استاندارد: ${code}` : '',
      str(sop.hub) ? `هاب متولی: ${str(sop.hub)}` : '',
      str(sop.gate) ? `دروازه کیفیت (Gate): ${str(sop.gate)}` : '',
      str(sop.duration) ? `مدت زمان اجرا/برآورد: ${str(sop.duration)}` : '',
      str(sop.version) ? `نسخه سند: ${str(sop.version)}` : '',
    ].filter(Boolean).join('\n');

    cards.push({
      id: `store-sops-${id}`,
      source: 'web/data/store.json#sops',
      title,
      category: 'X Studio SOPs',
      content,
    });
  }

  // Agents (one card per Agent)
  const agents = asArray<RawAgent>(store.agents);
  for (const agent of agents) {
    const id = str(agent.id) || str(agent.code) || 'agent';
    const name = str(agent.name);
    const code = str(agent.code);

    const content = [
      `ایجنت هوش مصنوعی (AI Agent): ${name}${code ? ` (${code})` : ''}`,
      str(agent.role) ? `نقش و ماموریت: ${str(agent.role)}` : '',
      str(agent.engine) ? `موتور هوش مصنوعی (Engine): ${str(agent.engine)}` : '',
      str(agent.archetype) ? `کهن‌الگو (Archetype): ${str(agent.archetype)}` : '',
    ].filter(Boolean).join('\n');

    cards.push({
      id: `store-agents-${id}`,
      source: 'web/data/store.json#agents',
      title: `${name}${code ? ` (${code})` : ''}`,
      category: 'X Studio Agents Mesh',
      content,
    });
  }

  // Prompts (one card per Prompt)
  const prompts = asArray<RawPrompt>(store.prompts);
  for (const pmt of prompts) {
    const id = str(pmt.id) || 'prompt';
    const title = str(pmt.title);

    const content = [
      `قالب پرامپت (Prompt Template): ${title}`,
      str(pmt.category) ? `دسته‌بندی: ${str(pmt.category)}` : '',
      str(pmt.model) ? `مدل هدف: ${str(pmt.model)}` : '',
      str(pmt.promptText) ? `متن پرامپت:\n${str(pmt.promptText)}` : '',
    ].filter(Boolean).join('\n');

    cards.push({
      id: `store-prompts-${id}`,
      source: 'web/data/store.json#prompts',
      title,
      category: 'X Studio Prompts',
      content,
    });
  }

  return cards;
}

// ---------------------------------------------------------------------------
// Combined Entry Point
// ---------------------------------------------------------------------------

export interface LoadedSources {
  docs: RagDocument[];
  warnings: string[];
  storeLoaded: boolean;
}

export async function loadRealSources(): Promise<LoadedSources> {
  const warnings: string[] = [];
  const store = await loadStore(warnings);

  // Extract metadata mapping from store documents list if available
  const metaByFilename = new Map<string, RawDocumentMeta>();
  if (store) {
    const docsMeta = asArray<RawDocumentMeta>(store.documents);
    for (const doc of docsMeta) {
      const filename = str(doc.filename);
      if (filename) metaByFilename.set(filename, doc);
    }
  }

  const [mdDocs, storeDocs] = await Promise.all([
    loadMarkdownDocuments(metaByFilename, warnings),
    Promise.resolve(loadStoreCards(store, warnings)),
  ]);

  return {
    docs: [...mdDocs, ...storeDocs],
    warnings,
    storeLoaded: store !== null,
  };
}



