/**
 * X Studio RAG Service — Retrieval-Augmented Generation pipeline
 * Stages: INGEST → EMBED → STORE → RETRIEVE → GENERATE
 *
 * Storage    : ChromaDB server when reachable (config.vectorDb), otherwise a
 *              local persistent vector store (web/data/rag_vectors.json).
 * Embedding  : Ollama /api/embed (bge-m3) when the model is present locally,
 *              otherwise a deterministic lexical (hashed bag-of-words) vector.
 * Generation : Ollama → NVIDIA chain → LiteLLM. Never throws; always returns text.
 *
 * Config is read from web/server/config.js (config.vectorDb / config.ai).
 * Root .env supplies NVIDIA_API_KEY, GEN_MODEL, EMBED_MODEL, OLLAMA_* settings.
 */
const fs = require('fs');
const path = require('path');
const dotenv = require('dotenv');

const ROOT = path.resolve(__dirname, '../../..');
dotenv.config({ path: path.join(ROOT, '.env') });

const config = require('../config');

const EMBED_DIM = 1024;          // bge-m3 / e5-v5 compatible width
const CHUNK_SIZE = 900;
const CHUNK_OVERLAP = 150;
const SEPARATORS = ['\n\n', '\n', '؟ ', '. ', '، ', ' ', ''];
const VECTOR_FILE = path.join(ROOT, 'web', 'data', 'rag_vectors.json');
const OLLAMA_BASE = process.env.OLLAMA_BASE_URL || 'http://localhost:11434';

function chunkText(text, chunkSize = CHUNK_SIZE, overlap = CHUNK_OVERLAP) {
  text = String(text || '').trim();
  if (!text) return [];
  if (text.length <= chunkSize) return [text];
  for (const sep of SEPARATORS) {
    if (sep && text.includes(sep)) {
      const pieces = text.split(sep);
      const chunks = [];
      let buf = '';
      for (const piece of pieces) {
        const candidate = buf ? buf + sep + piece : piece;
        if (candidate.length <= chunkSize) { buf = candidate; continue; }
        if (buf) chunks.push(buf);
        if (piece.length > chunkSize) {
          chunks.push(...chunkText(piece, chunkSize, overlap));
          buf = '';
        } else { buf = piece; }
      }
      if (buf) chunks.push(buf);
      if (chunks.length) return chunks;
    }
  }
  const step = Math.max(chunkSize - overlap, 1);
  const result = [];
  for (let i = 0; i < text.length; i += step) result.push(text.slice(i, i + chunkSize));
  return result;
}

const METADATA_SCHEMA = {
  layer1_source: ['url', 'title', 'scraped_at', 'method'],
  layer2_content: ['chunk_index', 'total_chunks', 'word_count', 'language'],
  layer3_semantic: ['embedding_model', 'embedding_dim', 'similarity_score'],
  layer4_governance: ['project_id', 'agent_id', 'stage_gate', 'audit_trail'],
};

const tokenize = (text) => String(text || '')
  .toLowerCase()
  .replace(/[^\p{L}\p{N}\s]/gu, ' ')
  .split(/\s+/)
  .filter((t) => t.length > 1);

function hashToken(token) {
  let h = 2166136261;
  for (let i = 0; i < token.length; i++) {
    h ^= token.charCodeAt(i);
    h = Math.imul(h, 16777619);
  }
  return Math.abs(h) % EMBED_DIM;
}

/** Deterministic offline fallback: hashed bag-of-words, L2 normalised. */
function lexicalEmbedding(text) {
  const vec = new Array(EMBED_DIM).fill(0);
  for (const token of tokenize(text)) vec[hashToken(token)] += 1;
  const norm = Math.sqrt(vec.reduce((s, v) => s + v * v, 0)) || 1;
  return vec.map((v) => v / norm);
}

function cosine(a, b) {
  if (!a || !b || a.length !== b.length) return 0;
  let dot = 0, na = 0, nb = 0;
  for (let i = 0; i < a.length; i++) { dot += a[i] * b[i]; na += a[i] * a[i]; nb += b[i] * b[i]; }
  if (!na || !nb) return 0;
  return dot / (Math.sqrt(na) * Math.sqrt(nb));
}

/**
 * File-backed vector store used whenever a ChromaDB server is not reachable.
 * Keeps the same contract as the Chroma collection (add/query/get/delete/count).
 */
class LocalVectorStore {
  constructor(file) {
    this.file = file;
    this.items = [];
    this.loaded = false;
  }

  load() {
    if (this.loaded) return;
    try {
      const raw = fs.readFileSync(this.file, 'utf8');
      const parsed = JSON.parse(raw);
      this.items = Array.isArray(parsed) ? parsed : (parsed.items || []);
    } catch {
      this.items = [];
    }
    this.loaded = true;
  }

  save() {
    fs.mkdirSync(path.dirname(this.file), { recursive: true });
    fs.writeFileSync(this.file, JSON.stringify(this.items), 'utf8');
  }

  async add({ ids, embeddings, metadatas, documents }) {
    this.load();
    const byId = new Map(this.items.map((i) => [i.id, i]));
    ids.forEach((id, i) => {
      byId.set(id, {
        id,
        doc_id: metadatas[i]?.doc_id || '',
        chunk_index: metadatas[i]?.chunk_index ?? i,
        text: documents[i] || '',
        metadata: metadatas[i] || {},
        vector: embeddings[i] || [],
      });
    });
    this.items = Array.from(byId.values());
    this.save();
    return ids.length;
  }

  async query({ vector, topK, filter }) {
    this.load();
    const scored = [];
    for (const item of this.items) {
      if (filter && !Object.entries(filter).every(([k, v]) => String(item.metadata[k] ?? '') === String(v))) continue;
      const score = cosine(vector, item.vector);
      scored.push({ id: item.id, content: item.text, metadata: item.metadata, score, vector: item.vector });
    }
    scored.sort((a, b) => b.score - a.score);
    return scored.slice(0, topK);
  }

  async getByDoc(docId) {
    this.load();
    return this.items.filter((i) => i.doc_id === docId);
  }

  async deleteByDoc(docId) {
    this.load();
    const before = this.items.length;
    this.items = this.items.filter((i) => i.doc_id !== docId);
    this.save();
    return before - this.items.length;
  }

  async count() {
    this.load();
    return this.items.length;
  }
}

async function ollamaModels() {
  try {
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), 2000);
    const res = await fetch(`${OLLAMA_BASE}/api/tags`, { signal: ctrl.signal });
    clearTimeout(timer);
    if (!res.ok) return [];
    const data = await res.json();
    return (data.models || []).map((m) => m.name);
  } catch {
    return [];
  }
}

async function ollamaEmbedding(text, model) {
  const res = await fetch(`${OLLAMA_BASE}/api/embed`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ model, input: text }),
  });
  if (!res.ok) throw new Error(`ollama embed ${res.status}`);
  const data = await res.json();
  const vector = data.embeddings?.[0] || data.embedding;
  if (!Array.isArray(vector) || !vector.length) throw new Error('ollama embed empty');
  return vector;
}

class RAGService {
  constructor() {
    this.collectionName = config.vectorDb?.collectionName || 'xstudio_knowledge';
    this.maxResults = config.vectorDb?.maxResults || 5;
    this.similarityThreshold = config.vectorDb?.similarityThreshold || 0.7;
    this.chromaClient = null;
    this.collection = null;
    this.localStore = null;
    this.backend = null;
    this.embeddingProvider = null;
    this.embeddingModel = null;
    this.embeddingCache = new Map();
    this.maxCacheSize = 1000;
  }

  /** Chroma server port: explicit CHROMA_PORT wins, otherwise 8010 (8000 = X OS API). */
  get chromaPort() {
    return process.env.CHROMA_PORT ? config.vectorDb.port : 8010;
  }

  async probeChroma() {
    const base = `http://${config.vectorDb.host}:${this.chromaPort}`;
    try {
      const ctrl = new AbortController();
      const timer = setTimeout(() => ctrl.abort(), 2000);
      const res = await fetch(`${base}/api/v1/heartbeat`, { signal: ctrl.signal });
      clearTimeout(timer);
      return res.ok;
    } catch {
      return false;
    }
  }

  async getStore() {
    if (this.collection || this.localStore) {
      return this.collection
        ? { kind: 'chroma', collection: this.collection }
        : { kind: 'local', store: this.localStore };
    }
    if (await this.probeChroma()) {
      try {
        const { ChromaClient } = require('chromadb');
        this.chromaClient = new ChromaClient({ host: config.vectorDb.host, port: this.chromaPort });
        this.collection = await this.chromaClient.getOrCreateCollection({
          name: this.collectionName,
          metadata: { description: 'X Studio unified knowledge base' },
        });
        this.backend = 'chroma';
        return { kind: 'chroma', collection: this.collection };
      } catch (err) {
        console.warn('[RAG] Chroma unavailable, using local vector store:', err.message);
      }
    }
    this.localStore = new LocalVectorStore(VECTOR_FILE);
    this.backend = 'local-file';
    return { kind: 'local', store: this.localStore };
  }

  async resolveEmbeddingModel() {
    if (this.embeddingModel) return this.embeddingModel;
    // Re-probe periodically so a newly pulled embedding model (e.g. bge-m3)
    // is picked up without restarting the service.
    const now = Date.now();
    if (this.lastModelProbe && now - this.lastModelProbe < 60000) return this.embeddingModel;
    this.lastModelProbe = now;
    const models = await ollamaModels();
    const preferred = [
      process.env.EMBED_OLLAMA_MODEL,
      'bge-m3',
      'nomic-embed-text',
      'mxbai-embed-large',
    ].filter(Boolean);
    this.embeddingModel = preferred.find(
      (m) => models.some((n) => n === m || n.startsWith(`${m}:`)),
    ) || null;
    this.embeddingProvider = this.embeddingModel ? 'ollama' : 'lexical';
    return this.embeddingModel;
  }

  async embed(text) {
    const input = String(text || '');
    if (!input) return lexicalEmbedding(input);
    const cacheKey = `${input.length}:${input.slice(0, 120)}`;
    if (this.embeddingCache.has(cacheKey)) return this.embeddingCache.get(cacheKey);

    let vector = null;
    const model = await this.resolveEmbeddingModel();
    if (model) {
      try {
        vector = await ollamaEmbedding(input.slice(0, 8000), model);
        this.embeddingProvider = 'ollama';
      } catch (err) {
        console.warn('[RAG] embedding via ollama failed, lexical fallback:', err.message);
        vector = null;
      }
    }
    if (!vector) vector = lexicalEmbedding(input);
    if (this.embeddingCache.size >= this.maxCacheSize) {
      this.embeddingCache.delete(this.embeddingCache.keys().next().value);
    }
    this.embeddingCache.set(cacheKey, vector);
    return vector;
  }

  async ingest(doc) {
    const { kind, collection, store } = await this.getStore();
    const docId = doc.id || `doc_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
    const chunks = chunkText(doc.content || '');
    if (chunks.length === 0) return { docId, chunks: 0, status: 'empty', backend: kind };

    const ids = [], embeddings = [], metadatas = [], documents = [];
    for (let i = 0; i < chunks.length; i++) {
      const chunk = chunks[i];
      ids.push(`${docId}_chunk_${i}`);
      embeddings.push(await this.embed(chunk));
      documents.push(chunk);
      metadatas.push({
        doc_id: docId,
        chunk_index: i,
        total_chunks: chunks.length,
        url: doc.url || '',
        title: doc.title || '',
        scraped_at: doc.scrapedAt || new Date().toISOString(),
        method: doc.method || 'unknown',
        language: doc.language || 'fa',
        word_count: chunk.split(/\s+/).length,
        embedding_model: this.embeddingModel || 'lexical-hash',
        embedding_dim: EMBED_DIM,
        project_id: doc.projectId || '',
        agent_id: doc.agentId || '',
        stage_gate: doc.stageGate || '',
      });
    }

    if (kind === 'chroma') {
      await collection.add({ ids, embeddings, metadatas, documents });
    } else {
      await store.add({ ids, embeddings, metadatas, documents });
    }
    return {
      docId,
      chunks: chunks.length,
      status: 'ingested',
      backend: kind,
      embeddingProvider: this.embeddingProvider,
    };
  }

  async retrieve(query, options = {}) {
    const { topK = this.maxResults, filter = {} } = options;
    const { kind, collection, store } = await this.getStore();
    const queryEmbedding = await this.embed(query);
    // Lexical vectors are sparse (bag-of-words) — their cosine range is much
    // narrower than a dense semantic model, so the threshold adapts.
    const minScore = options.minScore ?? (this.embeddingProvider === 'lexical' ? 0.02 : 0.25);
    let items = [];

    if (kind === 'chroma') {
      const where = Object.keys(filter).length
        ? (Object.keys(filter).length === 1
          ? filter
          : { $and: Object.entries(filter).map(([k, v]) => ({ [k]: v })) })
        : undefined;
      const results = await collection.query({
        queryEmbeddings: [queryEmbedding],
        nResults: topK * 3,
        where,
      });
      const ids = results.ids?.[0] || [];
      for (let i = 0; i < ids.length; i++) {
        const distance = results.distances?.[0]?.[i] ?? 1;
        const score = 1 - distance;
        if (score < minScore) continue;
        items.push({
          id: ids[i],
          content: results.documents?.[0]?.[i] || '',
          metadata: results.metadatas?.[0]?.[i] || {},
          score,
        });
      }
    } else {
      const hits = await store.query({ vector: queryEmbedding, topK: topK * 3, filter });
      items = hits.filter((h) => h.score >= minScore);
    }

    return this._mmr(items, topK);
  }

  _mmr(items, topK, lambda = 0.7) {
    if (items.length <= topK) return items;
    const selected = [items[0]];
    const remaining = items.slice(1);
    while (selected.length < topK && remaining.length > 0) {
      let bestIdx = 0;
      let bestScore = -Infinity;
      for (let i = 0; i < remaining.length; i++) {
        const simToQuery = remaining[i].score;
        const simToSelected = Math.max(
          ...selected.map((s) => this._similarity(remaining[i], s)),
        );
        const mmrScore = lambda * simToQuery - (1 - lambda) * simToSelected;
        if (mmrScore > bestScore) { bestScore = mmrScore; bestIdx = i; }
      }
      selected.push(remaining.splice(bestIdx, 1)[0]);
    }
    return selected;
  }

  _similarity(a, b) {
    if (a.vector && b.vector) return cosine(a.vector, b.vector);
    if (a.metadata?.url && a.metadata?.url === b.metadata?.url) return 0.9;
    if (a.metadata?.doc_id && a.metadata?.doc_id === b.metadata?.doc_id) return 0.7;
    return 0.1;
  }

  async generate(query, options = {}) {
    const { topK = this.maxResults, systemPrompt, temperature = 0.3 } = options;
    const sources = await this.retrieve(query, { topK });
    if (sources.length === 0) {
      return {
        answer: 'اطلاعات کافی در پایگاه دانش موجود نیست.',
        sources: [],
        confidence: 0,
        provider: null,
      };
    }
    const context = sources.map((s, i) =>
      `[منبع ${i + 1}: ${s.metadata.title || s.metadata.url}]\n${s.content}`,
    ).join('\n\n---\n\n');
    const prompt = `${systemPrompt || 'شما دستیار هوشمند X Studio هستید. بر اساس منابع زیر پاسخ دهید.'}\n\n=== منابع ===\n${context}\n\n=== سؤال ===\n${query}\n\n=== پاسخ ===`;
    const generated = await this._callLLM(prompt, temperature);
    return {
      answer: generated.text,
      sources: sources.map((s) => ({
        title: s.metadata.title,
        url: s.metadata.url,
        chunkIndex: s.metadata.chunk_index,
        score: Number((s.score || 0).toFixed(4)),
      })),
      confidence: Number((sources[0]?.score || 0).toFixed(4)),
      provider: generated.provider,
      model: generated.model,
    };
  }

  /** LLM chain: Ollama (local) → NVIDIA model chain → LiteLLM. */
  async _callLLM(prompt, temperature = 0.3) {
    const ollamaModel = process.env.OLLAMA_GEN_MODEL || config.ai?.models?.chat || 'qwen3:8b';
    try {
      const res = await fetch(`${OLLAMA_BASE}/api/chat`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          model: ollamaModel,
          messages: [{ role: 'user', content: prompt }],
          stream: false,
          options: { temperature },
        }),
      });
      if (res.ok) {
        const data = await res.json();
        const text = (data.message?.content || '').trim();
        if (text) return { text, provider: 'ollama', model: ollamaModel };
      }
    } catch (err) {
      console.warn('[RAG] ollama generation failed:', err.message);
    }

    const nvidiaKey = process.env.NVIDIA_API_KEY;
    if (nvidiaKey) {
      const base = process.env.NVIDIA_BASE_URL || 'https://integrate.api.nvidia.com/v1';
      const chain = [process.env.GEN_MODEL, ...(process.env.GEN_FALLBACKS || '').split(',')]
        .map((m) => (m || '').trim())
        .filter(Boolean);
      for (const model of chain) {
        try {
          const res = await fetch(`${base}/chat/completions`, {
            method: 'POST',
            headers: { Authorization: `Bearer ${nvidiaKey}`, 'Content-Type': 'application/json' },
            body: JSON.stringify({
              model,
              messages: [{ role: 'user', content: prompt }],
              temperature,
              max_tokens: config.ai?.maxTokens || 2048,
            }),
          });
          if (!res.ok) continue;
          const data = await res.json();
          const text = (data.choices?.[0]?.message?.content || '').trim();
          if (text) return { text, provider: 'nvidia', model };
        } catch (err) {
          console.warn(`[RAG] nvidia model ${model} failed:`, err.message);
        }
      }
    }

    try {
      const base = config.ai?.litellmBaseUrl;
      if (base) {
        const res = await fetch(`${base}/chat/completions`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${config.ai?.litellmApiKey || 'sk-local'}`,
          },
          body: JSON.stringify({
            model: config.ai?.models?.chat || 'qwen3-local',
            messages: [{ role: 'user', content: prompt }],
            temperature,
          }),
        });
        if (res.ok) {
          const data = await res.json();
          const text = (data.choices?.[0]?.message?.content || '').trim();
          if (text) return { text, provider: 'litellm', model: config.ai?.models?.chat };
        }
      }
    } catch (err) {
      console.warn('[RAG] litellm generation failed:', err.message);
    }

    return {
      text: 'در حال حاضر هیچ ارائه‌دهندهٔ مدل زبانی در دسترس نیست. لطفاً بعداً تلاش کنید.',
      provider: 'none',
      model: null,
    };
  }

  async deleteDocument(docId) {
    const { kind, collection, store } = await this.getStore();
    if (kind === 'chroma') {
      const found = await collection.get({ where: { doc_id: docId } });
      const ids = found.ids || [];
      if (ids.length) await collection.delete({ ids });
      return { deleted: ids.length, backend: kind };
    }
    const deleted = await store.deleteByDoc(docId);
    return { deleted, backend: kind };
  }

  async stats() {
    const { kind, collection, store } = await this.getStore();
    const totalChunks = kind === 'chroma' ? await collection.count() : await store.count();
    // Probe the embedding backend so provider/model reporting stays accurate
    // even before the first ingest (e.g. after `ollama pull bge-m3`).
    await this.resolveEmbeddingModel();
    return {
      collection: this.collectionName,
      backend: kind,
      totalChunks,
      embeddingProvider: this.embeddingProvider,
      embeddingModel: this.embeddingModel || 'lexical-hash',
      maxResults: this.maxResults,
      similarityThreshold: this.similarityThreshold,
    };
  }
}

const service = new RAGService();
module.exports = service;
module.exports.chunkText = chunkText;
module.exports.METADATA_SCHEMA = METADATA_SCHEMA;
module.exports.LocalVectorStore = LocalVectorStore;





