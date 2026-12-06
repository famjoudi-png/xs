import assert from 'node:assert/strict';
import React from 'react';
import { renderToStaticMarkup } from 'react-dom/server';
import { ContentFactory } from '../src/components/cms/ContentFactory';
import { DEMO_CONTENT_ID, DEMO_RUN_ID } from '../src/lib/content/contentFactory';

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

const html = renderToStaticMarkup(React.createElement(ContentFactory));

test('module renders the Persian factory identity and real demo run', () => {
  assert.match(html, /کارخانه محتوای یوتیوب/);
  assert.match(html, new RegExp(DEMO_RUN_ID));
  assert.match(html, new RegExp(DEMO_CONTENT_ID));
  assert.match(html, /غزل شماره ۱۲۳/);
});

test('all six production stages are visible', () => {
  const keys = [...html.matchAll(/data-stage-key="([^"]+)"/g)].map((match) => match[1]);
  assert.deepEqual(keys, ['discovery', 'content', 'audio', 'video', 'assembly', 'publish']);
});

test('real video, poster, audio and downloadable project assets are wired', () => {
  assert.match(html, /<video[^>]+src="\/demo\/content-factory\/final\.mp4"/);
  assert.match(html, /poster="\/demo\/content-factory\/thumbnail\.jpg"/);
  assert.match(html, /href="\/demo\/content-factory\/audio\.mp3"/);
  assert.match(html, /href="\/demo\/content-factory\/youtube_metadata\.json"/);
  assert.match(html, /href="\/demo\/content-factory\/run\.json"/);
});

test('publish output is honestly labelled package-ready, not uploaded', () => {
  assert.match(html, /آمادهٔ انتشار/);
  assert.match(html, /آپلود نشده/);
  assert.doesNotMatch(html, /منتشر شد در یوتیوب/);
});

console.log(`\n${passed}/4 content factory UI smoke tests passed.`);
