/**
 * X Studio Local RAG — Text Search (TF-IDF, fully local)
 *
 * - Persian + English normalization (Arabic→Persian chars, ZWNJ→space,
 *   diacritics/tatweel removal, Arabic digits→ASCII, lowercase)
 * - Whitespace tokenization over letters/digits (ASCII + Arabic block)
 * - Small fa/en stopword list
 * - Classic TF-IDF scoring with a title/section boost — no embeddings,
 *   no vector DB, no network. 100% free & local.
 */
import type { RagChunk } from './types';

const STOPWORDS = new Set([
  // Persian
  'و', 'در', 'به', 'از', 'که', 'این', 'با', 'است', 'برای', 'آن', 'را', 'بر',
  'تا', 'هم', 'یا', 'اگر', 'اما', 'هر', 'های', 'ها', 'می', 'شود', 'شده',
  'بود', 'کرد', 'کند', 'چه', 'چیست', 'چی', 'کدام', 'چگونه', 'چطور', 'نیز',
  'یک', 'دو', 'بین', 'روی', 'سوی', 'درباره', 'مورد', 'باید', 'خواهد',
  // English
  'the', 'a', 'an', 'and', 'or', 'of', 'in', 'on', 'to', 'for', 'is', 'are',
  'what', 'how', 'with', 'by', 'at', 'from', 'as', 'be', 'this', 'that',
]);

/** Normalize Persian/Arabic variants + digits so doc & query match reliably. */
export function normalizeText(raw: string): string {
  return raw
    .replace(/\u064A/g, 'ی') // ي → ی
    .replace(/\u0643/g, 'ک') // ك → ک
    .replace(/\u0629/g, 'ه') // ة → ه
    .replace(/[\u0623\u0625\u0671]/g, 'ا') // أ إ ٱ → ا
    .replace(/\u0649/g, 'ی') // ى → ی
    .replace(/[\u064B-\u065F\u0670]/g, '') // diacritics
    .replace(/\u0640/g, '') // tatweel
    .replace(/\u200C/g, ' ') // ZWNJ → space (می‌شود → می شود)
    .replace(/[\u200E\u200F\uFEFF]/g, '')
    .replace(/[\u06F0-\u06F9]/g, (d) => String(d.charCodeAt(0) - 0x06f0))
    .replace(/[\u0660-\u0669]/g, (d) => String(d.charCodeAt(0) - 0x0660))
    .toLowerCase();
}

/** Tokenize normalized text into searchable terms. */
export function tokenize(text: string): string[] {
  const normalized = normalizeText(text);
  const matches = normalized.match(/[a-z0-9\u0600-\u06FF]+/g);
  if (!matches) return [];
  return matches.filter((t) => t.length >= 2 && !STOPWORDS.has(t));
}

export interface IndexedChunk {
  chunk: RagChunk;
  /** term frequency map for the chunk body */
  tf: Map<string, number>;
  /** total token count of the chunk body */
  length: number;
  /** tokens coming from title + section (used for scoring boost) */
  titleTokens: Set<string>;
}

export interface SearchIndex {
  items: IndexedChunk[];
  /** document frequency per term */
  df: Map<string, number>;
  /** number of indexed chunks */
  n: number;
}

export function buildSearchIndex(chunks: RagChunk[]): SearchIndex {
  const items: IndexedChunk[] = [];
  const df = new Map<string, number>();

  for (const chunk of chunks) {
    const tokens = tokenize(chunk.content);
    const tf = new Map<string, number>();
    for (const t of tokens) tf.set(t, (tf.get(t) ?? 0) + 1);

    const titleTokens = new Set<string>([...tokenize(chunk.title), ...tokenize(chunk.section)]);
    // Title tokens may not exist in the body; make sure df counts them too
    // so idf stays sane for queries that hit titles only.
    for (const t of titleTokens) if (!df.has(t)) df.set(t, 0);
    for (const t of tf.keys()) df.set(t, (df.get(t) ?? 0) + 1);

    items.push({ chunk, tf, length: Math.max(tokens.length, 1), titleTokens });
  }

  return { items, df, n: items.length };
}

export interface ScoredChunk {
  chunk: RagChunk;
  score: number;
}

export function searchIndex(index: SearchIndex, query: string, topK: number): ScoredChunk[] {
  const queryTokens = [...new Set(tokenize(query))];
  if (queryTokens.length === 0 || index.n === 0) return [];

  const scored: ScoredChunk[] = [];

  for (const item of index.items) {
    let score = 0;
    for (const t of queryTokens) {
      const tf = item.tf.get(t);
      if (tf === undefined) continue;
      const idf = Math.log(1 + index.n / (1 + (index.df.get(t) ?? 0)));
      let contribution = (tf / item.length) * idf;
      if (item.titleTokens.has(t)) contribution *= 1.6; // title/section boost
      score += contribution;
    }
    if (score > 0) scored.push({ chunk: item.chunk, score: Math.round(score * 10000) / 10000 });
  }

  scored.sort((a, b) => b.score - a.score);
  return scored.slice(0, topK);
}
