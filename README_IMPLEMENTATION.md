# X Studio Media OS — Implementation Summary

This repository implements the X OS Media Architecture — a 5-layer enterprise system for content production and knowledge management.

## Repository Structure

- **xos_services/** - Python FastAPI backend services
- **web/** - Node.js/Express server and frontend
- **docs/** - Technical documentation
- **ai-studio-web/** - Next.js application

## Key Components

### Backend Services (xos_services)
- Main API gateway (`main.py`)
- Shared store for data persistence (`store.py`, `database.py`)
- Hub management (8 hubs: X Creative, X Production, etc.)
- Intelligence engines (12 AI engines for content, brand, trend analysis)
- Knowledge management (SOPs, prompts, case studies)
- Production lifecycle (14-phase workflow)
- HRM (5D performance evaluation)
- BPM (stage gate verification)
- Video Factory (SLA tiers and pricing)

### Frontend Integration
- Web server (`web/server/server.js`)
- API routes proxying to xos_services
- Portal interfaces (OS, CMS, ERP)
- Next.js application (ai-studio-web)

## Documentation

1. **X-Media-OS-Architecture.md** - Technical specification (5-layer architecture)
2. **X-Hub-Prompt-Templates.md** - 5 Hub-specific prompt templates
3. **X-Execution-Checklist.md** - 14-day implementation roadmap

## Quick Start

### Requirements (3 tiers)
| File | Contents | Who installs it |
|---|---|---|
| `requirements-api.txt` | Lean core: FastAPI, uvicorn, pydantic, httpx, SQLAlchemy, psycopg2, pytest | CI + Docker (default) |
| `requirements-cognitive.txt` | Heavy optional: numpy, chonkie, crawl4ai, qdrant-client, instructor, openai, ragas, dspy… | Cognitive router features |
| `requirements.txt` | Aggregates both + legacy extras (asyncpg, pgvector, redis, celery, langchain stack) | Full dev install |

> Lean installs are sufficient for the API: of the 16 third-party imports across `main.py`, `xos_services/`, and `tests/`, 6 are in `requirements-api.txt` and the remaining 10 are confined to `cognitive_router.py`, which is import-guarded in `xos_services/main.py` — it self-disables and reports the reason at `/health` (`cognitive_router: "disabled"`).

### Backend Services
```bash
pip install -r requirements-api.txt        # lean; add -r requirements-cognitive.txt for AI extras
python -m uvicorn xos_services.main:app --port 8000
# API available at http://localhost:8000  (OpenAPI at /docs)
```

### Database migration (optional — in-memory Store works without it)
```bash
python -m xos_services.migrate                    # SQLite default: creates 5 tables + seeds 8 hubs
python -m xos_services.migrate --verify           # inspect only
python -m xos_services.migrate --url postgresql+psycopg2://user:pass@host/xos
# Or auto-migrate on boot: set XOS_DATABASE_URL=<dsn> before starting uvicorn
```

### Frontend Server
```bash
cd web/server
npm install
node server.js
# Portal available at http://localhost:3000
# /api/v1/* is proxied to xos_services (XOS_ORIGIN, default http://127.0.0.1:8000)
```

### Next.js
```bash
cd ai-studio-web
npm run dev                # rewrites /api/v1/* and /health → XOS_ORIGIN (default :8000)
npm run build              # production build
```

## Infrastructure

### CI — `.github/workflows/xos-deploy.yml`
- **backend-tests**: lean install → pytest → smoke test → boots uvicorn and runs the live HTTP suite
- **db-migration**: runs the migration on SQLite, verifies tables + 8 hubs, asserts idempotency
- **docker-build**: builds the image, boots the container, curls `/health`

### Docker — `Dockerfile` + `.dockerignore`
```bash
docker build -t xos-services .                          # lean runtime (cognitive router auto-disables)
docker build --build-arg INSTALL_FULL=1 -t xos-services .   # full install
docker run -p 8000:8000 xos-services
```
Image includes a `/health` HEALTHCHECK; only `requirements-api.txt`, `xos_services/`, `main.py`, `tests/` are copied.
Build context was validated locally by simulating `.dockerignore`: every `COPY` root is present and all 36 `.py` modules are retained (only `__pycache__/*.pyc` are dropped), so the image ships the complete app.

### Front-end proxy paths
- **Next.js**: `next.config.ts` rewrites `/api/v1/:path*` and `/health` → `XOS_ORIGIN` (:8000)
- **Express**: `web/server/middleware/xosProxy.js` streams `/api/v1/*` → `XOS_ORIGIN` (Node built-ins only, mounted before `express.json()` so bodies pass through untouched)

## API Endpoints

### Core Endpoints
- GET `/api/v1/hubs` - List all 8 hubs
- POST `/api/v1/hubs/{hub}/projects` - Create project in hub
- GET `/api/v1/intelligence/engines` - List 12 intelligence engines
- POST `/api/v1/intelligence/engines/{key}/query` - Query an engine
- POST `/api/v1/knowledge/` - Create knowledge item (SOP/Prompt/etc)
- GET `/api/v1/knowledge/` - List knowledge items
- POST `/api/v1/production/projects` - Create production project
- POST `/api/v1/production/projects/{id}/phases/{phase}` - Execute production phase
- GET `/api/v1/bpm/projects/{id}/gates/{gate}/verify` - Verify stage gate
- POST `/api/v1/hrm/evaluations` - Create 5D performance evaluation

### Hubs
1. X Architectury - Strategy and brand architecture
2. X Creative - Creative concept generation
3. X Media - Smart content distribution
4. X Production - Visual/audio asset production
5. X Digital - Interactive experiences
6. X Experience - Physical events and activations
7. X Advertising - Paid media campaigns
8. X AI Lab - AI tools and innovations

### 14-Phase Production Lifecycle
Phases 0-13 covering Lead Intake → Knowledge Capture & Evolution

### QA Scorecard
Formula: (Technical×0.25) + (Creative×0.30) + (Brand×0.25) + (Business×0.20)
Thresholds: X Platinum (95-100), X Gold (90-94.99), X Standard (80-89.99), Rejected (<80)

## Value Formula
Value = (Strategy × Execution × Knowledge × Technology) ÷ Complexity

> **Principle:** Knowledge reduces complexity; systematic documentation amplifies value.

*Implementation complete as of 2026-09-25*
