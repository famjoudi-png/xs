// Phase 5 — Source Attribution & Trust Layer unit tests
// Run with: npx tsx tests/sourceAttribution.test.ts
import {
  toXStudioSources,
  toWebSources,
  isValidWebUrl,
  type SourceAttribution,
} from '../src/lib/ai/sourceAttribution';
import { retrieveXStudioKnowledge } from '../src/lib/rag/retriever';

let pass = 0;
let fail = 0;
function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

async function run() {
  console.log('\n=== Phase 5 — Source Attribution Tests ===\n');

  // ── URL integrity ──
  check('valid https accepted', isValidWebUrl('https://example.com/a?b=1'));
  check('valid http accepted', isValidWebUrl('http://example.com'));
  check('ftp rejected', !isValidWebUrl('ftp://example.com/file'));
  check('javascript: rejected', !isValidWebUrl('javascript:alert(1)'));
  check('garbage rejected', !isValidWebUrl('not-a-url'));
  check('empty rejected', !isValidWebUrl(''));

  // ── Web mapping: fake/dangerous URLs are dropped, never fabricated ──
  const web = toWebSources([
    { id: 'w1', url: 'https://news.example.com/ai-2026', title: 'AI Market 2026', snippet: 'market grows' },
    { id: 'w2', url: 'ftp://bad.example.com/x', title: 'Bad', snippet: 'bad' },
    { id: 'w3', url: '', title: 'Empty', snippet: 'empty' },
  ]);
  check('only valid URLs kept (1 of 3)', web.length === 1);
  check('kept web source has type=web', web[0]?.type === 'web');
  check('kept web source has url preserved', web[0]?.url === 'https://news.example.com/ai-2026');
  check('kept web source has title preserved', web[0]?.title === 'AI Market 2026');

  // ── X Studio mapping from REAL knowledge base ──
  const hits = await retrieveXStudioKnowledge('سرویس‌های X Studio', 3);
  const xs = toXStudioSources(hits);
  check('real retrieval produced hits', hits.length > 0);
  check('attribution count matches hits', xs.length === hits.length);
  check('all attributions typed xstudio', xs.every((s: SourceAttribution) => s.type === 'xstudio'));
  check('all have real KB source path (Scripts/… or store.json)', xs.every((s) => (s.source ?? '').startsWith('Scripts/') || (s.source ?? '').includes('store.json')));
  check('section preserved when present', xs.some((s) => typeof s.section === 'string'));
  check('score preserved (numeric)', xs.some((s) => typeof s.score === 'number'));

  console.log(`\n--- Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) console.log('✅ All source attribution tests passed.');
  else { console.log('❌ FAILURES PRESENT'); process.exit(1); }
}

run();
