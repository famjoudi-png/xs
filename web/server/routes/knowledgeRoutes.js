const express = require('express');
const router = express.Router();
const db = require('../db');
const fs = require('fs');
const path = require('path');
const { ChromaClient } = require('chromadb');
const { loadXenovaModel } = require('@xenova/transformers');

let chromaClient = null;
let embeddingModel = null;

// Initialize ChromaDB connection (lazy — only when first vector query arrives)
async function initChroma() {
  if (!chromaClient) {
    try {
      chromaClient = new ChromaClient({ path: 'http://localhost:8000' });
      await chromaClient.getOrCreateCollection({ name: 'xstudio_knowledge' });
      // Load embedding model
      embeddingModel = await loadXenovaModel('Xenova/bge-m3');
      console.log('[XStudio RAG] ChromaDB + bge-m3 embedding model initialized');
    } catch (err) {
      console.warn('[XStudio RAG] ChromaDB not available, falling back to text search only:', err.message);
      chromaClient = null;
    }
  }
}

// Embed a single text string into ChromaDB vector
async function embedText(text) {
  if (!embeddingModel) await initChroma();
  if (!embeddingModel) return null;
  try {
    const result = await embeddingModel(text, {});
    const arr = [];
    for (const key of Object.keys(result.data)) {
      arr.push(result.data[key]);
    }
    return arr;
  } catch (err) {
    console.warn('[XStudio RAG] Embedding error:', err.message);
    return null;
  }
}

// Hybrid search: vector similarity + text filter
async function hybridSearch(query, categoryFilter = null) {
  await initChroma();

  // Text-based filter first (fast)
  const textResults = db.data.documents.filter(d => {
    if (categoryFilter && d.category !== categoryFilter) return false;
    return (
      d.title.toLowerCase().includes(query.toLowerCase()) ||
      d.filename.toLowerCase().includes(query.toLowerCase()) ||
      (d.fullContent && d.fullContent.toLowerCase().includes(query.toLowerCase()))
    );
  });

  // Vector similarity search
  if (!chromaClient) return { count: textResults.length, results: textResults.map(d => ({
    id: d.id, filename: d.filename, title: d.title, category: d.category,
    excerpt: d.contentSnippet, content: d.fullContent ? d.fullContent.slice(0, 1500) : d.contentSnippet
  })) };

  try {
    const queryVector = await embedText(query);
    if (!queryVector) return { count: textResults.length, results: textResults.map(d => ({
      id: d.id, filename: d.filename, title: d.title, category: d.category,
      excerpt: d.contentSnippet, content: d.fullContent ? d.fullContent.slice(0, 1500) : d.contentSnippet
    })) };

    const collection = await chromaClient.getCollection({ name: 'xstudio_knowledge' });
    const searchResults = await collection.query({
      queryEmbeddings: [queryVector],
      nResults: 20,
      where: categoryFilter ? { category: categoryFilter } : undefined
    });

    // Chroma returns arrays of arrays
    const ids = searchResults.ids?.[0] || [];
    const documents = searchResults.documents?.[0] || [];
    const metadatas = searchResults.metadatas?.[0] || [];

    // Build vector results
    const vectorResults = ids.map((id, i) => {
      const idx = db.data.documents.findIndex(d => d.id === id || d.filename === id);
      if (idx >= 0) return db.data.documents[idx];
      return null;
    }).filter(Boolean);

    // Combine: give priority to vector results, then supplement with text results
    const combined = [...vectorResults];
    textResults.forEach(tr => {
      if (!combined.some(c => c.id === tr.id)) combined.push(tr);
    });

    return {
      count: combined.length,
      results: combined.slice(0, 15).map(d => ({
        id: d.id, filename: d.filename, title: d.title, category: d.category,
        excerpt: d.contentSnippet, content: d.fullContent ? d.fullContent.slice(0, 1500) : d.contentSnippet
      }))
    };
  } catch (err) {
    console.error('[XStudio RAG] Hybrid search error:', err.message);
    return { count: textResults.length, results: textResults.map(d => ({
      id: d.id, filename: d.filename, title: d.title, category: d.category,
      excerpt: d.contentSnippet, content: d.fullContent ? d.fullContent.slice(0, 1500) : d.contentSnippet
    })) };
  }
}

// ── Endpoints ────────────────────────────────────────────────

// Text + Vector hybrid search (default: text-only if Chroma unavailable)
router.get('/search', async (req, res) => {
  const q = (req.query.q || req.query.query || '').toLowerCase();
  const category = req.query.category || undefined;
  const result = await hybridSearch(q, category);
  res.json({ count: result.count, results: result.results });
});

// Vector-only search (when Chroma is available)
router.get('/search/vector', async (req, res) => {
  const q = (req.query.q || '').toLowerCase();
  const category = req.query.category || undefined;
  const result = await hybridSearch(q, category);
  result.isVectorSearch = true;
  res.json({ count: result.count, results: result.results, isVectorSearch: true });
});

// Get all documents with filtering
router.get('/documents', (req, res) => {
  const { query, category } = req.query;
  let results = db.data.documents;

  if (category) {
    results = results.filter(d => d.category.toLowerCase().includes(category.toLowerCase()));
  }

  if (query) {
    const q = query.toLowerCase();
    results = results.filter(d =>
      d.title.toLowerCase().includes(q) ||
      d.filename.toLowerCase().includes(q) ||
      (d.fullContent && d.fullContent.toLowerCase().includes(q))
    );
  }

  // Return list with snippet
  res.json(results.map(d => ({
    id: d.id, filename: d.filename, title: d.title, category: d.category,
    sizeBytes: d.sizeBytes, wordCount: d.wordCount,
    readingTimeMin: d.readingTimeMin, updatedAt: d.updatedAt,
    contentSnippet: d.contentSnippet
  })));
});

// Get single document by ID
router.get('/documents/:id', (req, res) => {
  const doc = db.data.documents.find(d => d.id === req.params.id || d.filename === req.params.id);
  if (!doc) return res.status(404).json({ error: "سند یافت نشد." });
  res.json(doc);
});

// Get Standard Operating Procedures (SOPs)
router.get('/sops', (req, res) => {
  res.json(db.data.sops);
});

// Get AI Prompt Library
router.get('/prompts', (req, res) => {
  res.json(db.data.prompts);
});

// Ingest all MD documents from Scripts/ into Knowledge Graph + ChromaDB
router.post('/ingest', async (req, res) => {
  try {
    const scriptsPath = path.resolve(__dirname, '../../Scripts');
    const files = fs.readdirSync(scriptsPath).filter(f => f.endsWith('.md'));
    const newDocs = [];

    for (const file of files) {
      const filePath = path.join(scriptsPath, file);
      const content = fs.readFileSync(filePath, 'utf-8');
      const titleMatch = content.match(/^#\s+(.+)$/m);
      const title = titleMatch ? titleMatch[1].trim() : file.replace('.md', '');
      const words = content.trim().split(/\s+/).length;
      const readingTimeMin = Math.ceil(words / 200);

      let category = "General Governance";
      if (file.startsWith("L") || file.includes("Manual")) category = "Enterprise Architecture (L0-L8)";
      else if (file.includes("Master-Document")) category = "Master Documents (12 Parts)";
      else if (file.includes("Brand") || file.includes("Guidelines")) category = "Brand Identity";
      else if (file.includes("AI") || file.includes("Higssfield")) category = "AI Lab & Media OS";
      else if (file.includes("Workflow") || file.includes("Sop") || file.includes("Bible")) category = "Workflows & SOPs";
      else if (file.includes("Investment") || file.includes("CANVAS") || file.includes("Business")) category = "Business & Strategy";

      const newDoc = {
        id: `doc-${db.data.documents.length + 1}`,
        filename: file,
        title: title,
        category: category,
        sizeBytes: fs.statSync(filePath).size,
        wordCount: words,
        readingTimeMin: readingTimeMin,
        updatedAt: new Date().toISOString(),
        contentSnippet: content.slice(0, 350) + "...",
        fullContent: content
      };

      newDocs.push(newDoc);
    }

    // Add to in-memory DB
    db.data.documents.push(...newDocs);
    db.save();

    // Upsert into ChromaDB
    if (chromaClient) {
      const collection = await chromaClient.getOrCreateCollection({ name: 'xstudio_knowledge' });
      for (const doc of newDocs) {
        const vector = await embedText(doc.fullContent || doc.title);
        if (vector) {
          await collection.add({
            ids: [doc.id],
            embeddings: [vector],
            documents: [doc.fullContent || ''],
            metadatas: [{ filename: doc.filename, title: doc.title, category: doc.category }]
          });
        }
      }
    }

    res.json({
      success: true,
      message: `${newDocs.length} سند به Knowledge Graph افزوده شد`,
      indexed: db.data.documents.length,
      chromaIndexed: chromaClient ? 'Connected' : 'Not available'
    });
  } catch (err) {
    console.error('[XStudio RAG] Ingest error:', err);
    res.status(500).json({ error: err.message });
  }
});

module.exports = router;