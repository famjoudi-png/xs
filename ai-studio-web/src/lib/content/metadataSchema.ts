/**
 * X Studio — Content Factory metadata & tags contract (MTE v1).
 *
 * The canonical contract lives in the FastAPI service
 * (`xos_services/video_factory/metadata.py`) and is governed by
 * `Scripts/COS.md` (Studio X v12 — Conscious Organization OS).
 * `metadataSchema.json` is a *generated* copy of that contract:
 *
 *   python xos_services/video_factory/metadata.py \
 *     --export ai-studio-web/src/lib/content/metadataSchema.json
 *
 * `tests/test_video_factory_metadata.py` fails when the copy drifts from the
 * canonical registry, so the two can never diverge silently.
 */
import contractJson from './metadataSchema.json';

export type MetadataFieldType =
  | 'text'
  | 'textarea'
  | 'select'
  | 'multiselect'
  | 'tags'
  | 'number'
  | 'bool';

export interface MetadataFieldSpec {
  key: string;
  label_fa: string;
  label_en: string;
  type: MetadataFieldType;
  group: string;
  stage: string;
  required: boolean;
  default: unknown;
  prefill: string | null;
  editable: boolean;
  locked: boolean;
  choices: string[];
  max_length: number | null;
  min_value: number | null;
  max_value: number | null;
  cos_layer: string;
  engine: string;
  description_fa: string;
  example: string;
}

export interface MetadataGroupSpec {
  key: string;
  nameFa: string;
  nameEn: string;
  cosLayer: string;
  engine: string;
}

export interface TagGroupSpec {
  key: string;
  nameFa: string;
  nameEn: string;
  defaults: string[];
  maxTags: number;
  locked: boolean;
  ruleFa: string;
}

export interface TagRules {
  minTags: number;
  maxTags: number;
  maxTotalChars: number;
  dedupeCaseInsensitive: boolean;
  stripHash: boolean;
  normalizeWhitespace: boolean;
}

export interface WorkflowStep {
  order: number;
  key: string;
  nameFa: string;
  nameEn: string;
  flow: string;
  engine: string;
  stage: string | null;
  gate: string | null;
  descriptionFa: string;
}

export interface DecisionQuestion {
  key: string;
  questionFa: string;
  checkFa: string;
  passed?: boolean;
}

export interface MetadataContract {
  version: string;
  fields: MetadataFieldSpec[];
  groups: MetadataGroupSpec[];
  tags: { rules: TagRules; groups: TagGroupSpec[] };
  workflow: WorkflowStep[];
  decision_questions: DecisionQuestion[];
  cos_layers: string[];
  counts: {
    fields: number;
    required: number;
    optional: number;
    editable: number;
    locked: number;
    tagGroups: number;
  };
  defaults: { tags: string[]; lockedTags: string[] };
}

export interface MetadataValues {
  [key: string]: unknown;
}

export interface MetadataValidation {
  ok: boolean;
  errors: Array<{ field: string; message: string }>;
  warnings: Array<{ field: string; message: string }>;
  gate: {
    score: number;
    status: 'approved' | 'rejected' | 'pending';
    questions: DecisionQuestion[];
  };
  tags: {
    count: number;
    min: number;
    max: number;
    totalChars: number;
    maxTotalChars: number;
    locked: string[];
    missingLocked: string[];
  };
}

export interface MetadataProfile {
  version: string;
  generated_at: string;
  values: MetadataValues;
  sources: Record<string, string>;
  tags: string[];
  validation: MetadataValidation;
  warnings: string[];
  workflow: WorkflowStep[];
}

export const METADATA_CONTRACT = contractJson as unknown as MetadataContract;

export const METADATA_API = {
  schema: '/api/v1/video-factory/metadata-schema',
  prefill: '/api/v1/video-factory/metadata/prefill',
  validate: '/api/v1/video-factory/metadata/validate',
};

/** Field lookup by key. */
export function getMetadataField(key: string): MetadataFieldSpec | undefined {
  return METADATA_CONTRACT.fields.find((field) => field.key === key);
}

/** Fields grouped by their contract group, in the declared group order. */
export function fieldsByGroup(): Array<{ group: MetadataGroupSpec; fields: MetadataFieldSpec[] }> {
  return METADATA_CONTRACT.groups.map((group) => ({
    group,
    fields: METADATA_CONTRACT.fields.filter((field) => field.group === group.key),
  }));
}

/** Fields the operator may change (not locked). */
export function editableFields(): MetadataFieldSpec[] {
  return METADATA_CONTRACT.fields.filter((field) => field.editable && !field.locked);
}


/** Normalise one tag: strip '#', collapse whitespace, trim. */
export function normalizeTag(tag: unknown): string {
  return String(tag ?? '')
    .trim()
    .replace(/^#+/, '')
    .replace(/\s+/g, ' ');
}

/** Tags of the locked taxonomy groups — they can never be removed. */
export function lockedTags(): string[] {
  return METADATA_CONTRACT.tags.groups
    .filter((group) => group.locked)
    .flatMap((group) => group.defaults.map(normalizeTag))
    .filter(Boolean);
}

/** Every taxonomy default (locked groups included). */
export function defaultTags(): string[] {
  return METADATA_CONTRACT.tags.groups
    .flatMap((group) => group.defaults.map(normalizeTag))
    .filter(Boolean);
}

/** Merge tag lists: normalise, de-duplicate, keep locked tags, cap length. */
export function mergeTags(...sources: Array<unknown[]>): string[] {
  const locked = new Set(lockedTags().map((tag) => tag.toLocaleLowerCase()));
  const seen = new Set<string>();
  const lockedFirst: string[] = [];
  const others: string[] = [];
  for (const source of sources) {
    for (const raw of source ?? []) {
      const tag = normalizeTag(raw);
      if (!tag) continue;
      const key = tag.toLocaleLowerCase();
      if (seen.has(key)) continue;
      seen.add(key);
      (locked.has(key) ? lockedFirst : others).push(tag);
    }
  }
  return [...lockedFirst, ...others].slice(0, METADATA_CONTRACT.tags.rules.maxTags);
}

/** Body for POST /api/v1/video-factory/metadata/prefill. */
export function buildPrefillPayload(input: {
  keywords: string[];
  style?: string;
  runId?: string | null;
  content?: Record<string, unknown>;
  overrides?: MetadataValues;
  tags?: string[];
}): Record<string, unknown> {
  return {
    keywords: input.keywords,
    style: input.style ?? 'شعر و غزل',
    run_id: input.runId ?? null,
    content: input.content ?? {},
    overrides: input.overrides ?? {},
    tags: input.tags ?? [],
  };
}

/** Human-readable label for a gate status. */
export function gateStatusLabel(status: MetadataValidation['gate']['status']): string {
  if (status === 'approved') return 'تأییدشده';
  if (status === 'rejected') return 'ردشده';
  return 'در انتظار بازبینی';
}

/** Compact summary of a validation report (used by the UI + tests). */
export function summarizeValidation(validation: MetadataValidation | null): {
  status: MetadataValidation['gate']['status'];
  label: string;
  score: number;
  passed: number;
  total: number;
  errors: number;
} {
  if (!validation) {
    return {
      status: 'pending',
      label: gateStatusLabel('pending'),
      score: 0,
      passed: 0,
      total: 5,
      errors: 0,
    };
  }
  const questions = validation.gate.questions ?? [];
  return {
    status: validation.gate.status,
    label: gateStatusLabel(validation.gate.status),
    score: validation.gate.score,
    passed: questions.filter((question) => question.passed).length,
    total: questions.length,
    errors: validation.errors.length,
  };
}

/** Fetch the live contract; falls back to the bundled copy when offline. */
export async function fetchMetadataContract(): Promise<MetadataContract> {
  try {
    const response = await fetch(METADATA_API.schema);
    if (!response.ok) throw new Error(`schema ${response.status}`);
    return (await response.json()) as MetadataContract;
  } catch {
    return METADATA_CONTRACT;
  }
}

/** Ask the service for a pre-filled profile (falls back to local defaults). */
export async function fetchPrefill(
  payload: Record<string, unknown>,
): Promise<MetadataProfile | null> {
  try {
    const response = await fetch(METADATA_API.prefill, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });
    if (!response.ok) throw new Error(`prefill ${response.status}`);
    return (await response.json()) as MetadataProfile;
  } catch {
    return null;
  }
}

/** Ask the service to validate a profile (the five Decision-Engine questions). */
export async function fetchValidation(
  values: MetadataValues,
  tags: string[],
): Promise<MetadataValidation | null> {
  try {
    const response = await fetch(METADATA_API.validate, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ values, tags }),
    });
    if (!response.ok) throw new Error(`validate ${response.status}`);
    return (await response.json()) as MetadataValidation;
  } catch {
    return null;
  }
}

