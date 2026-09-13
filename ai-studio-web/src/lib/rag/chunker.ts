/**
 * X Studio Local RAG — Chunker
 *
 * Splits real documents into searchable chunks. Markdown documents are split
 * on headings (## … ######) so `section` metadata stays meaningful; long
 * sections are grouped by paragraph. Structured cards (hubs/agents/… from
 * store.json) are short and usually end up as a single chunk.
 */
import type { RagChunk, RagDocument } from './types';

const MAX_CHUNK_CHARS = 1200;
const MIN_CHUNK_CHARS = 40;

interface Section {
  heading: string;
  body: string;
}

function splitIntoSections(content: string): Section[] {
  const lines = content.split(/\r?\n/);
  const sections: Section[] = [];
  let heading = '';
  let body: string[] = [];

  const flush = () => {
    sections.push({ heading, body: body.join('\n') });
    body = [];
  };

  for (const line of lines) {
    const m = line.match(/^(#{1,6})\s+(.*)$/);
    if (m) {
      flush();
      heading = m[2].trim();
    } else {
      body.push(line);
    }
  }
  flush();
  return sections;
}

/** Group paragraphs (or sentences) so no chunk exceeds MAX_CHUNK_CHARS. */
function splitLongBody(body: string): string[] {
  const trimmed = body.trim();
  if (trimmed.length <= MAX_CHUNK_CHARS) return [trimmed];

  const paragraphs = trimmed.split(/\n\s*\n/);
  const out: string[] = [];
  let current = '';

  const pushCurrent = () => {
    if (current.trim().length > 0) out.push(current.trim());
    current = '';
  };

  for (const p of paragraphs) {
    if (p.length > MAX_CHUNK_CHARS) {
      // Extremely long paragraph → split on sentence-ish boundaries.
      pushCurrent();
      const sentences = p.split(/([.!؟?۔]+)\s+/);
      let buf = '';
      for (const s of sentences) {
        if (buf.length + s.length > MAX_CHUNK_CHARS && buf.length > 0) {
          out.push(buf.trim());
          buf = s;
        } else {
          buf += s;
        }
      }
      if (buf.trim().length > 0) out.push(buf.trim());
      continue;
    }
    if (current.length + p.length + 2 > MAX_CHUNK_CHARS) pushCurrent();
    current += (current.length > 0 ? '\n\n' : '') + p;
  }
  pushCurrent();
  return out.filter((s) => s.length > 0);
}

export function chunkDocument(doc: RagDocument): RagChunk[] {
  const chunks: RagChunk[] = [];
  const sections = splitIntoSections(doc.content);

  for (const section of sections) {
    const pieces = splitLongBody(section.body);
    for (const piece of pieces) {
      if (pieces.length > 1 || sections.length > 1) {
        if (piece.length < MIN_CHUNK_CHARS) continue;
      }
      const body = section.heading.length > 0 ? `## ${section.heading}\n\n${piece}` : piece;
      chunks.push({
        id: `${doc.id}#${chunks.length}`,
        documentId: doc.id,
        source: doc.source,
        title: doc.title,
        category: doc.category,
        section: section.heading,
        content: body,
      });
    }
  }

  if (chunks.length === 0 && doc.content.trim().length > 0) {
    chunks.push({
      id: `${doc.id}#0`,
      documentId: doc.id,
      source: doc.source,
      title: doc.title,
      category: doc.category,
      section: '',
      content: doc.content.trim(),
    });
  }
  return chunks;
}
