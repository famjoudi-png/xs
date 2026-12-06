import assert from 'node:assert/strict';
import React from 'react';
import { renderToStaticMarkup } from 'react-dom/server';
import { MetadataOptions } from '../src/components/cms/MetadataOptions';
import { ContentFactory } from '../src/components/cms/ContentFactory';
import {
  METADATA_CONTRACT,
  buildPrefillPayload,
  defaultTags,
  editableFields,
  fieldsByGroup,
  getMetadataField,
  lockedTags,
  mergeTags,
  normalizeTag,
  summarizeValidation,
  type MetadataValidation,
  type MetadataValues,
} from '../src/lib/content/metadataSchema';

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

const values: MetadataValues = {};
for (const field of METADATA_CONTRACT.fields) values[field.key] = field.default;

test('the bundled contract is the full MTE v1 registry', () => {
  assert.equal(METADATA_CONTRACT.version, 'mte-v1');
  assert.ok(METADATA_CONTRACT.fields.length >= 30);
  assert.equal(METADATA_CONTRACT.decision_questions.length, 5);
  assert.equal(METADATA_CONTRACT.workflow.length, 7);
  assert.ok(METADATA_CONTRACT.counts.required > 0);
  assert.ok(METADATA_CONTRACT.counts.optional > 0);
  assert.ok(METADATA_CONTRACT.counts.locked > 0);
  assert.equal(METADATA_CONTRACT.counts.fields, METADATA_CONTRACT.fields.length);
});

test('every required field declares a default and every field a valid group', () => {
  const groups = new Set(METADATA_CONTRACT.groups.map((group) => group.key));
  for (const field of METADATA_CONTRACT.fields) {
    assert.ok(groups.has(field.group), `${field.key} has an unknown group`);
    if (field.required) {
      assert.notEqual(field.default, null, `${field.key} is required without a default`);
      assert.notEqual(field.default, '', `${field.key} is required without a default`);
    }
    if (field.locked) assert.equal(field.editable, false, `${field.key} is locked but editable`);
  }
});

test('the contract exposes groups, editable fields and field lookup', () => {
  const grouped = fieldsByGroup();
  assert.equal(grouped.length, METADATA_CONTRACT.groups.length);
  assert.ok(grouped.every((entry) => entry.fields.length > 0));
  assert.equal(getMetadataField('brand_name')?.locked, true);
  assert.equal(getMetadataField('target_audience')?.required, true);
  assert.ok(editableFields().every((field) => !field.locked && field.editable));
});

test('tag helpers normalise, de-duplicate, keep locked tags and respect the cap', () => {
  assert.equal(normalizeTag('  #مولانا  '), 'مولانا');
  const merged = mergeTags(['#مولانا', 'مولانا', 'غزل'], defaultTags());
  assert.equal(merged.filter((tag) => tag === 'مولانا').length, 1);
  assert.ok(lockedTags().every((tag) => merged.includes(tag)));
  assert.ok(merged.length <= METADATA_CONTRACT.tags.rules.maxTags);
  const capped = mergeTags(Array.from({ length: 40 }, (_, index) => `تگ-${index}`));
  assert.equal(capped.length, METADATA_CONTRACT.tags.rules.maxTags);
});

test('the prefill payload carries keywords, overrides and tags', () => {
  const payload = buildPrefillPayload({
    keywords: ['مولانا غزل'],
    style: 'شعر و غزل',
    overrides: { target_audience: 'مخاطب' },
    tags: ['تگ-ویژه'],
  }) as Record<string, unknown>;
  assert.deepEqual(payload.keywords, ['مولانا غزل']);
  assert.equal(payload.style, 'شعر و غزل');
  assert.deepEqual(payload.overrides, { target_audience: 'مخاطب' });
  assert.deepEqual(payload.tags, ['تگ-ویژه']);
});

test('the validation summary reports the five-question gate', () => {
  const validation: MetadataValidation = {
    ok: true,
    errors: [],
    warnings: [],
    gate: {
      score: 0.8,
      status: 'approved',
      questions: METADATA_CONTRACT.decision_questions.map((question, index) => ({
        ...question,
        passed: index < 4,
      })),
    },
    tags: {
      count: 6,
      min: 5,
      max: 15,
      totalChars: 40,
      maxTotalChars: 480,
      locked: lockedTags(),
      missingLocked: [],
    },
  };
  const summary = summarizeValidation(validation);
  assert.equal(summary.status, 'approved');
  assert.equal(summary.label, 'تأییدشده');
  assert.equal(summary.passed, 4);
  assert.equal(summary.total, 5);
  assert.equal(summary.errors, 0);
  assert.equal(summarizeValidation(null).status, 'pending');
});

test('the options UI renders the contract groups, badges and tag taxonomy', () => {
  const html = renderToStaticMarkup(
    React.createElement(MetadataOptions, {
      values,
      tags: defaultTags(),
      validation: null,
      onChangeValues: () => undefined,
      onChangeTags: () => undefined,
    }),
  );
  assert.match(html, /data-metadata-options="mte-v1"/);
  assert.match(html, /قرارداد متادیتا و تگ/);
  assert.match(html, /قفل‌شده/);
  assert.match(html, /لازم/);
  assert.match(html, /تگ‌های انتشار/);
  assert.match(html, /دیوان شمس/);
});

test('the factory page exposes the seven-step metadata workflow', () => {
  const html = renderToStaticMarkup(React.createElement(ContentFactory));
  assert.match(html, /ورک‌فلو پیشنهادی بسط متادیتا و تگ/);
  assert.match(html, /دروازهٔ تصمیم/);
  assert.match(html, /ثبت یادگیری و تکامل/);
});

console.log(`\n${passed}/8 metadata contract tests passed.`);
