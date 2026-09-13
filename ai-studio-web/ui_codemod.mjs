// UI codemod — idempotent patches; safe to re-run. Run: node ui_codemod.mjs
import fs from 'node:fs';
const ROOT = 'C:/Users/Mohan/Documents/XStudio-AntiGravity/ai-studio-web/src';
const log = [];
function patch(rel, name, isApplied, apply) {
  const p = `${ROOT}/${rel}`;
  if (!fs.existsSync(p)) { log.push(`[MISS-FILE] ${rel}`); return; }
  let src = fs.readFileSync(p, 'utf8');
  if (isApplied(src)) { log.push(`[SKIP] ${rel} :: ${name}`); return; }
  const before = src;
  let out;
  try { out = apply(src); } catch (e) { log.push(`[ERR] ${rel} :: ${name} :: ${e.message}`); return; }
  if (out === before) { log.push(`[MISS] ${rel} :: ${name}`); return; }
  fs.writeFileSync(p, out, 'utf8');
  log.push(`[OK] ${rel} :: ${name}`);
}
const firstImportAfter = (src, insert) => {
  const i = src.search(/^import /m);
  return i < 0 ? insert + src : src.slice(0, i) + insert + src.slice(i);
};

// 1) app/layout.tsx — mount LangDirection for global dir/lang switching
patch('app/layout.tsx', 'mount LangDirection',
  (s) => s.includes('<LangDirection'),
  (s) => {
    let out = firstImportAfter(s, "import LangDirection from '@/components/layout/LangDirection';\n");
    out = out.replace(/(<body[^>]*>)/, '$1\n      <LangDirection />');
    return out;
  });

// 2) WebsiteLayout.tsx — swap TopBar -> TopNav (polished bilingual nav)
patch('components/layout/WebsiteLayout.tsx', 'import TopNav',
  (s) => s.includes("from '@/components/layout/TopNav'"),
  (s) => firstImportAfter(s, "import TopNav from '@/components/layout/TopNav';\n"));
patch('components/layout/WebsiteLayout.tsx', 'render TopNav instead of TopBar',
  (s) => /<TopNav\b/.test(s),
  (s) => s
    .replace(/<TopBar\b([^>]*?)\/>/g, '<TopNav$1 />')
    .replace(/<TopBar\b([^>]*?)>([\s\S]*?)<\/TopBar>/g, '<TopNav$1>$2</TopNav>'));

// 3) ProjectsDashboard.tsx — working create-project flow via dialog
const DASH = 'components/dashboard/ProjectsDashboard.tsx';
patch(DASH, 'import CreateProjectDialog',
  (s) => s.includes('CreateProjectDialog'),
  (s) => firstImportAfter(s, "import CreateProjectDialog from '@/components/dashboard/CreateProjectDialog';\n"));
patch(DASH, 'add showCreate state',
  (s) => s.includes('showCreate'),
  (s) => {
    const m = s.match(/export default function ProjectsDashboard[^{]*\{\n?/);
    if (!m) throw new Error('component opening not found');
    return s.replace(m[0], `${m[0]}  const [showCreate, setShowCreate] = useState(false);\n`);
  });
patch(DASH, 'new-project button opens dialog',
  (s) => /onClick=\{[^}]*setShowCreate\(true\)/.test(s),
  (s) => s
    .replace(/onClick=\{\(\) => \{?[^}]*setCurrentProject\(null\)[^}]*\}\}/g, 'onClick={() => setShowCreate(true)}')
    .replace(/setCurrentProject\(null\)/g, 'setShowCreate(true)'));
patch(DASH, 'mount CreateProjectDialog',
  (s) => s.includes('<CreateProjectDialog'),
  (s) => {
    const anchor = s.lastIndexOf('</div>');
    if (anchor < 0) throw new Error('no </div> anchor');
    return s.slice(0, anchor) +
      '\n      <CreateProjectDialog open={showCreate} onClose={() => setShowCreate(false)} />' +
      s.slice(anchor);
  });

// 4) Connection report (no mutation): chat + remixer + i18n exports
for (const rel of ['components/ai/ChatScreen.tsx', 'components/ai/AiRemixer.tsx']) {
  const p = `${ROOT}/${rel}`;
  if (!fs.existsSync(p)) { log.push(`[CONN] ${rel} :: FILE-MISSING`); continue; }
  const s = fs.readFileSync(p, 'utf8');
  const conn = s.includes('/api/ai') ? 'CONNECTED' : 'NOT-CONNECTED';
  log.push(`[CONN] ${rel} :: ${conn}`);
}
const i18nP = `${ROOT}/lib/i18n.ts`;
if (fs.existsSync(i18nP)) {
  const exports = fs.readFileSync(i18nP, 'utf8').match(/^export [^\n]+/gm) || [];
  log.push(`[I18N] exports: ${exports.join(' | ')}`);
} else log.push('[I18N] lib/i18n.ts MISSING');

console.log(log.join('\n'));
const errs = log.filter((l) => l.startsWith('[ERR]') || l.startsWith('[MISS-FILE]')).length;
console.log(`CODEMOD_DONE errors=${errs}`);
