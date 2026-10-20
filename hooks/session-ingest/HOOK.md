---
name: session-ingest
description: "Run ingest.py after session reset/new to capture agent knowledge into Chroma"
metadata:
  openclaw:
    events:
      - "command:new"
      - "command:reset"
      - "session:auto-reset"
    requires:
      bins:
        - "python"
    hookKey: "session-ingest"
---

# Session Ingest Hook

Runs the XStudio Persian RAG Agent ingestion pipeline (`ingest.py`) after
session reset/new/auto-reset events to capture any new knowledge generated
during the session into the Chroma vector database.

## Events

- `command:new` — User runs `/new` to start a fresh session
- `command:reset` — User runs `/reset` to reset the current session
- `session:auto-reset` — Automatic daily/idle rollover

## Behavior

1. Triggered after session ends (captures departing conversation)
2. Runs `python ingest.py` in the XStudio project root
3. Ingests `.docx` files from `scripts/` into Chroma (`./chroma_db/`)
4. Logs success/failure to Gateway logs

## Requirements

- Python 3.10+ on PATH
- XStudio project at `C:\Users\Mohan\Documents\XStudio-AntiGravity`
- `.env` with NVIDIA_API_KEY configured
- Dependencies installed (chromadb, langchain, python-docx, etc.)

## Verification

After `/new` or `/reset`:
1. Check Gateway logs for `[session-ingest]` entries
2. Verify Chroma collection `hozhi_scripts` updated
3. Test with `python -c "from agent import ask; print(ask('test'))"`