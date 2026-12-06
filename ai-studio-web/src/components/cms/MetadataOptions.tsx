'use client';

/**
 * Content Factory — schema-driven metadata & tags options (MTE v1).
 *
 * The component renders the *contract* (field registry + tag taxonomy +
 * workflow) instead of hard-coded inputs, so every field declares whether it
 * is required or optional, which default it carries, where its pre-filled
 * value comes from and whether the operator may change it.
 *
 * Governing document: `Scripts/COS.md` (Studio X v12 — Conscious Organization
 * OS): the Identity / Knowledge / Decision / Experience / Evolution engines.
 */
import { useMemo, useState, type ReactNode } from 'react';
import { Check, Info, Lock, Sparkles, Tag, X } from 'lucide-react';
import {
  METADATA_CONTRACT,
  mergeTags,
  normalizeTag,
  summarizeValidation,
  type MetadataContract,
  type MetadataFieldSpec,
  type MetadataValidation,
  type MetadataValues,
} from '@/lib/content/metadataSchema';

const INPUT_CLASS =
  'mt-2 w-full rounded-xl border border-white/10 bg-black/25 px-3 py-2.5 text-sm text-white outline-none focus:border-cyan-400/50 disabled:cursor-not-allowed disabled:opacity-60';

function FieldBadge({ tone, children }: { tone: string; children: ReactNode }) {
  const tones: Record<string, string> = {
    required: 'border-rose-400/25 bg-rose-400/[0.08] text-rose-200',
    optional: 'border-white/10 bg-white/[0.03] text-slate-400',
    prefilled: 'border-cyan-400/25 bg-cyan-400/[0.07] text-cyan-200',
    locked: 'border-amber-400/25 bg-amber-400/[0.07] text-amber-200',
  };
  return (
    <span className={`rounded-md border px-2 py-0.5 text-[10px] ${tones[tone] ?? tones.optional}`}>
      {children}
    </span>
  );
}

function FieldInput({
  field,
  value,
  disabled,
  onChange,
}: {
  field: MetadataFieldSpec;
  value: unknown;
  disabled: boolean;
  onChange: (value: unknown) => void;
}) {
  if (field.type === 'textarea') {
    return (
      <textarea
        value={String(value ?? '')}
        disabled={disabled}
        rows={3}
        onChange={(event) => onChange(event.target.value)}
        className={INPUT_CLASS}
      />
    );
  }
  if (field.type === 'bool') {
    return (
      <label className="mt-2 flex items-center gap-2 text-xs text-slate-400">
        <input
          type="checkbox"
          checked={Boolean(value)}
          disabled={disabled}
          onChange={(event) => onChange(event.target.checked)}
          className="h-4 w-4 accent-cyan-400"
        />
        فعال
      </label>
    );
  }
  if (field.type === 'select') {
    return (
      <select
        value={String(value ?? '')}
        disabled={disabled}
        onChange={(event) => onChange(event.target.value)}
        className={INPUT_CLASS}
      >
        {field.choices.map((choice) => (
          <option key={choice} value={choice}>
            {choice}
          </option>
        ))}
      </select>
    );
  }
  if (field.type === 'multiselect') {
    const selected = Array.isArray(value) ? (value as string[]) : [];
    return (
      <div className="mt-2 flex flex-wrap gap-2">
        {field.choices.map((choice) => {
          const active = selected.includes(choice);
          return (
            <button
              type="button"
              key={choice}
              disabled={disabled}
              aria-pressed={active}
              onClick={() =>
                onChange(
                  active
                    ? selected.filter((item) => item !== choice)
                    : [...selected, choice],
                )
              }
              className={`rounded-lg border px-2.5 py-1 text-[11px] transition ${
                active
                  ? 'border-cyan-400/40 bg-cyan-400/[0.1] text-cyan-100'
                  : 'border-white/10 bg-white/[0.03] text-slate-400 hover:text-slate-200'
              }`}
            >
              {choice}
            </button>
          );
        })}
      </div>
    );
  }
  if (field.type === 'tags') {
    const list = Array.isArray(value) ? (value as string[]) : [];
    return (
      <input
        value={list.join('، ')}
        disabled={disabled}
        onChange={(event) =>
          onChange(
            event.target.value
              .split(/[,،]+/)
              .map((item) => item.trim())
              .filter(Boolean),
          )
        }
        className={INPUT_CLASS}
      />
    );
  }
  if (field.type === 'number') {
    return (
      <input
        type="number"
        value={value === null || value === undefined ? '' : String(value)}
        min={field.min_value ?? undefined}
        max={field.max_value ?? undefined}
        disabled={disabled}
        onChange={(event) => onChange(event.target.value === '' ? null : Number(event.target.value))}
        className={INPUT_CLASS}
      />
    );
  }
  return (
    <input
      value={String(value ?? '')}
      disabled={disabled}
      maxLength={field.max_length ?? undefined}
      onChange={(event) => onChange(event.target.value)}
      className={INPUT_CLASS}
    />
  );
}


export interface MetadataOptionsProps {
  contract?: MetadataContract;
  values: MetadataValues;
  tags: string[];
  validation?: MetadataValidation | null;
  busy?: boolean;
  onChangeValues: (values: MetadataValues) => void;
  onChangeTags: (tags: string[]) => void;
  onPrefill?: () => void;
  onValidate?: () => void;
}

export function MetadataOptions({
  contract = METADATA_CONTRACT,
  values,
  tags,
  validation = null,
  busy = false,
  onChangeValues,
  onChangeTags,
  onPrefill,
  onValidate,
}: MetadataOptionsProps) {
  const [tagDraft, setTagDraft] = useState('');
  const groups = useMemo(
    () =>
      contract.groups.map((group) => ({
        group,
        fields: contract.fields.filter((field) => field.group === group.key),
      })),
    [contract],
  );
  const summary = summarizeValidation(validation);
  // Locked tags come from the *passed* contract so a live schema stays in sync.
  const locked = useMemo(
    () =>
      contract.tags.groups
        .filter((group) => group.locked)
        .flatMap((group) => group.defaults.map(normalizeTag))
        .filter(Boolean),
    [contract],
  );

  function update(key: string, value: unknown) {
    onChangeValues({ ...values, [key]: value });
  }

  function addTag() {
    const tag = normalizeTag(tagDraft);
    if (!tag) return;
    onChangeTags(mergeTags(tags, [tag]));
    setTagDraft('');
  }

  function removeTag(tag: string) {
    if (locked.some((item) => item.toLocaleLowerCase() === tag.toLocaleLowerCase())) return;
    onChangeTags(tags.filter((item) => item !== tag));
  }

  return (
    <div className="space-y-4" data-metadata-options="mte-v1">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <p className="text-[11px] text-cyan-300">قرارداد متادیتا و تگ · {contract.version}</p>
          <p className="mt-1 text-xs leading-6 text-slate-500">
            {contract.counts.required} فیلد لازم، {contract.counts.optional} فیلد اختیاری و{' '}
            {contract.counts.locked} فیلد قفل‌شده بر پایهٔ مستندات حاکم ایکس‌استودیو (COS.md).
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          {onPrefill && (
            <button
              type="button"
              disabled={busy}
              onClick={onPrefill}
              className="inline-flex items-center gap-2 rounded-xl border border-cyan-400/25 bg-cyan-400/[0.07] px-3 py-2 text-xs text-cyan-100 transition hover:bg-cyan-400/[0.12] disabled:opacity-50"
            >
              <Sparkles className="h-3.5 w-3.5" />پیش‌پرش هوشمند
            </button>
          )}
          {onValidate && (
            <button
              type="button"
              disabled={busy}
              onClick={onValidate}
              className="inline-flex items-center gap-2 rounded-xl border border-violet-400/25 bg-violet-400/[0.07] px-3 py-2 text-xs text-violet-100 transition hover:bg-violet-400/[0.12] disabled:opacity-50"
            >
              <Check className="h-3.5 w-3.5" />بررسی دروازهٔ تصمیم
            </button>
          )}
        </div>
      </div>

      {groups.map(({ group, fields }) => (
        <section key={group.key} className="rounded-2xl border border-white/[0.07] bg-white/[0.02] p-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h4 className="text-sm font-semibold text-white">{group.nameFa}</h4>
            <span className="text-[10px] text-slate-500">
              {group.engine} · {group.cosLayer}
            </span>
          </div>
          <div className="mt-3 grid gap-3 md:grid-cols-2">
            {fields.map((field) => {
              const source = field.prefill ? 'پیش‌پرش' : 'پیش‌فرض';
              return (
                <label key={field.key} className="block text-xs text-slate-400">
                  <span className="flex flex-wrap items-center gap-2">
                    <span className="text-slate-300">{field.label_fa}</span>
                    {field.required ? (
                      <FieldBadge tone="required">لازم</FieldBadge>
                    ) : (
                      <FieldBadge tone="optional">اختیاری</FieldBadge>
                    )}
                    {field.locked ? <FieldBadge tone="locked">قفل‌شده</FieldBadge> : null}
                    {field.editable && !field.locked ? (
                      <FieldBadge tone="prefilled">{source}</FieldBadge>
                    ) : null}
                  </span>
                  <FieldInput
                    field={field}
                    value={values[field.key] ?? field.default}
                    disabled={field.locked || !field.editable}
                    onChange={(value) => update(field.key, value)}
                  />
                  {field.description_fa ? (
                    <span className="mt-1 flex items-start gap-1 text-[10px] leading-5 text-slate-600">
                      <Info className="mt-0.5 h-3 w-3 shrink-0" />
                      {field.description_fa}
                    </span>
                  ) : null}
                </label>
              );
            })}
          </div>
        </section>
      ))}


      <section className="rounded-2xl border border-white/[0.07] bg-white/[0.02] p-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h4 className="flex items-center gap-2 text-sm font-semibold text-white">
            <Tag className="h-4 w-4 text-violet-300" />تگ‌های انتشار
          </h4>
          <span className="text-[10px] text-slate-500">
            {contract.tags.rules.minTags} تا {contract.tags.rules.maxTags} تگ · سقف{' '}
            {contract.tags.rules.maxTotalChars} کاراکتر
          </span>
        </div>
        <div className="mt-3 flex flex-wrap gap-2">
          {contract.tags.groups.map((group) => (
            <span
              key={group.key}
              title={group.ruleFa}
              className="rounded-lg border border-white/10 bg-white/[0.03] px-2 py-1 text-[10px] text-slate-400"
            >
              {group.nameFa}: {group.defaults.length ? group.defaults.join('، ') : '—'}
              {group.locked ? ' · قفل' : ''}
            </span>
          ))}
        </div>
        <div className="mt-3 flex flex-wrap gap-2">
          {tags.map((tag) => {
            const isLocked = locked.some((item) => item.toLocaleLowerCase() === tag.toLocaleLowerCase());
            return (
              <span
                key={tag}
                className={`inline-flex items-center gap-1 rounded-lg border px-2 py-1 text-[11px] ${
                  isLocked
                    ? 'border-amber-400/25 bg-amber-400/[0.07] text-amber-200'
                    : 'border-white/10 bg-white/[0.04] text-slate-300'
                }`}
              >
                #{tag}
                {isLocked ? (
                  <Lock className="h-3 w-3" />
                ) : (
                  <button
                    type="button"
                    aria-label={`حذف ${tag}`}
                    onClick={() => removeTag(tag)}
                    className="text-slate-500 hover:text-rose-300"
                  >
                    <X className="h-3 w-3" />
                  </button>
                )}
              </span>
            );
          })}
        </div>
        <div className="mt-3 flex flex-wrap gap-2">
          <input
            value={tagDraft}
            onChange={(event) => setTagDraft(event.target.value)}
            onKeyDown={(event) => {
              if (event.key === 'Enter') {
                event.preventDefault();
                addTag();
              }
            }}
            placeholder="تگ تازه…"
            className="min-w-[160px] flex-1 rounded-xl border border-white/10 bg-black/25 px-3 py-2 text-xs text-white outline-none focus:border-cyan-400/50"
          />
          <button
            type="button"
            onClick={addTag}
            className="rounded-xl border border-white/10 bg-white/[0.04] px-3 py-2 text-xs text-slate-300 transition hover:text-white"
          >
            افزودن تگ
          </button>
        </div>
      </section>

      {validation ? (
        <section className="rounded-2xl border border-violet-400/20 bg-violet-400/[0.05] p-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h4 className="text-sm font-semibold text-white">دروازهٔ تصمیم (پنج پرسش COS.md)</h4>
            <span className="text-[11px] text-violet-200">
              {summary.label} · امتیاز {summary.score} · {summary.passed}/{summary.total}
            </span>
          </div>
          <ul className="mt-3 space-y-2">
            {validation.gate.questions.map((question) => (
              <li key={question.key} className="flex items-start gap-2 text-[11px] leading-6 text-slate-300">
                <span className={question.passed ? 'text-emerald-300' : 'text-amber-300'}>
                  {question.passed ? <Check className="h-3.5 w-3.5" /> : <X className="h-3.5 w-3.5" />}
                </span>
                <span>
                  <span className="font-semibold text-white">{question.questionFa}</span>{' '}
                  {question.checkFa}
                </span>
              </li>
            ))}
          </ul>
          {validation.errors.length ? (
            <ul className="mt-3 space-y-1 text-[11px] leading-6 text-rose-200">
              {validation.errors.map((error) => (
                <li key={`${error.field}-${error.message}`}>• {error.message}</li>
              ))}
            </ul>
          ) : null}
        </section>
      ) : null}
    </div>
  );
}


