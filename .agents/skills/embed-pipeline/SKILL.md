---
name: embed-pipeline
description: لوله تولید امبدینگ برای اسناد RAG (۸۴ سند حکایتی + ۱۳۴ سند / ۳٬۴۲۰ چانک) با bge-m3 در Chroma. Trigger: manual یا ingest hook. Embedding-local only.
version: 1.0.0
author: X Studio
preferred_model: local/bge-m3 (D:/hf_cache/bge-m3-local)
fallback_model: ollama/qwen3:8b
tags: [embedding, rag, chroma, anticipated-sa2]
---

# Embed Pipeline Skill — X Studio

## هدف
تولید امبدینگ برای اسناد RAG فارسی و ذخیره در Chroma (کollecction `hozhi_scripts`).

## ورودی
- مسیر اسناد: `Scripts/*.docx`, `docs/*`, `memory/*`
- مدل امبدینگ: `bge-m3-local` (Defult) یا `ollama/qwen3:8b`
- chunk_size: 900 کاراکتر (پیش‌فرض)
- chunk_overlap: 150 کاراکتر (پیش‌فرض)

## خروجی
- تعداد چانک‌های امبد شده
- مسیر ذخیره در Chroma (`CHROMA_DIR`)
- لاگ فرآیند (`ingest.py` output)

## قوانین
- استفاده از `ingest.py` برای اجرای لوله
-avoid استفاده از `web/data/store.json` (حافظهٔ زندهٔ Express)
- پیش از اجرا، اطمینان از نصب وابستگی `.venv` (langchain, chromadb, docx)

## پرامپت سیستم
You are the Embed Pipeline Agent of X Studio.
Run ingest.py to chunk documents, embed with bge-m3-local, and persist to Chroma.
Never write to web/data/store.json; use dedicated .ai-memory path.

## ادغام اتوماسیون
- اجرا: `cd D:\XStudio-AntiGravity && .venv\Scripts\python.exe ingest.py`
- 컬렉شن: `hozhi_scripts`
- 내일: `session-ingest` hook → trigger این اسکل