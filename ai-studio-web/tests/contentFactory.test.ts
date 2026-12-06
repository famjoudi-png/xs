import assert from 'node:assert/strict';
import { existsSync, readFileSync, statSync } from 'node:fs';
import { join } from 'node:path';
import {
  DEMO_CONTENT_ID,
  FACTORY_STAGES,
  buildStageViewModel,
  formatDuration,
  parseKeywords,
  type FactoryRun,
} from '../src/lib/content/contentFactory';

let passed = 0;
function test(name: string, fn: () => void) {
  try {
    fn();
    passed += 1;
    console.log(`[PASS] ${name}`);
  } catch (error) {
    console.error(`[FAIL] ${name}`);
    throw error;
  }
}

test('Persian and ASCII keyword separators produce clean keywords', () => {
  assert.deepEqual(
    parseKeywords(' مولانا غزل، دیوان شمس, شعر فارسی,,  '),
    ['مولانا غزل', 'دیوان شمس', 'شعر فارسی'],
  );
  assert.deepEqual(parseKeywords('   '), ['مولانا غزل']);
});

test('duration formatter handles sub-second and long-running stages', () => {
  assert.equal(formatDuration(585), '۰٫۶ ثانیه');
  assert.equal(formatDuration(20116), '۲۰٫۱ ثانیه');
  assert.equal(formatDuration(65000), '۱ دقیقه و ۵ ثانیه');
  assert.equal(formatDuration(null), '—');
});

test('six-stage view model preserves real run state and fills pending stages', () => {
  assert.deepEqual(FACTORY_STAGES.map((stage) => stage.key), [
    'discovery', 'content', 'audio', 'video', 'assembly', 'publish',
  ]);
  const pending = buildStageViewModel(null);
  assert.equal(pending.length, 6);
  assert.ok(pending.every((stage) => stage.status === 'pending'));

  const run = {
    id: 'run-test', status: 'running', keywords: ['مولانا'], style: 'شعر و غزل',
    source: 'mock', started_at: '2026-12-04T00:00:00Z', stages: [
      { key: 'discovery', status: 'succeeded', duration_ms: 4607, output: { count: 3 } },
      { key: 'content', status: 'failed', duration_ms: 1200, output: {}, error: 'expected test error' },
    ],
  } as FactoryRun;
  const stages = buildStageViewModel(run);
  assert.equal(stages[0].status, 'succeeded');
  assert.equal(stages[0].duration_ms, 4607);
  assert.equal(stages[1].status, 'failed');
  assert.equal(stages[1].error, 'expected test error');
  assert.equal(stages[2].status, 'pending');
});

test('demo package is the real successful six-stage factory output', () => {
  const root = process.cwd();
  const demoDir = join(root, 'public', 'demo', 'content-factory');
  const run = JSON.parse(readFileSync(join(demoDir, 'run.json'), 'utf8')) as FactoryRun;
  const metadata = JSON.parse(readFileSync(join(demoDir, 'youtube_metadata.json'), 'utf8'));

  assert.equal(run.id, 'run_20261204_162259_ac2c48');
  assert.equal(run.status, 'succeeded');
  assert.equal(run.stages.length, 6);
  assert.ok(run.stages.every((stage) => stage.status === 'succeeded'));
  assert.equal(run.stages[1].output.content_id, DEMO_CONTENT_ID);
  assert.equal(metadata.content_id, DEMO_CONTENT_ID);
  assert.equal(JSON.parse(run.stages[5].output.metadata).publish_status, 'package_ready');
  assert.equal(JSON.parse(run.stages[5].output.metadata).youtube_url, null);

  for (const file of ['final.mp4', 'audio.mp3', 'thumbnail.jpg', 'description.txt']) {
    const path = join(demoDir, file);
    assert.ok(existsSync(path), `${file} must exist`);
    assert.ok(statSync(path).size > 100, `${file} must not be empty`);
  }
  assert.equal(statSync(join(demoDir, 'final.mp4')).size, 1_421_226);
  assert.equal(statSync(join(demoDir, 'audio.mp3')).size, 724_784);
});

console.log(`\n${passed}/4 content factory contract tests passed.`);
