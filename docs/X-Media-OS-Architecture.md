# X OS Media Architecture — Technical Specification

> **Version:** 1.0.0
> **Last Updated:** 2026-09-25
> **Status:** Draft
> **Owner:** X Studio Architecture Team

---

## 1. Overview

The **X OS Media Architecture** is a 5-layer enterprise system that transforms raw content production into measurable, sustainable brand impact. It codifies the Studio X philosophy: *every project is a data asset*.

## 2. Layer Architecture

| Layer | Component | Responsibility |
|-------|-----------|----------------|
| **L1 — Infrastructure** | Cloud servers, security, CI/CD | Foundation & compliance |
| **L2 — Data** | Knowledge Graph, Vector DB (Chroma), Metadata store | Structured & unstructured data |
| **L3 — Automation** | Workflow Engine, Stage Gates | Process orchestration |
| **L4 — Intelligence** | 12 AI Engines (Content, Brand, Trend, Audience, Creative, Production, Distribution, Performance, Knowledge, Automation, Strategy) | Cognitive layer |
| **L5 — Application** | Hub APIs, Dashboards, Portals | User-facing services |
| **L6 — Experience** | Client portals, Review interfaces | End-user touchpoints |

## 3. Hub Definitions

| Hub | Code | Key Output |
|-----|------|------------|
| X Architectury | `X Architectury` | Strategy roadmap |
| X Creative | `X Creative` | Creative concepts |
| X Media | `X Media` | Smart content distribution |
| X Production | `X Production` | Visual/audio assets |
| X Digital | `X Digital` | Interactive gateways |
| X Experience | `X Experience` | Physical events |
| X Advertising | `X Advertising` | Paid media campaigns |
| X AI Lab | `X AI Lab` | AI tools & innovations |

## 4. Production Lifecycle (14 Phases)

Phase 0 → Lead Intake (TRACK A)
Phase 1 → Discovery (TRACK B)
Phase 2 → Brand Intelligence (TRACK B)
Phase 3 → Strategy (TRACK C)
Phase 4 → Creative Planning (TRACK C)
Phase 5 → Pre-Production (TRACK D)
Phase 6 → Production (TRACK D)
Phase 7 → Post-Production (TRACK D)
Phase 8 → Quality Assurance (TRACK D)
Phase 9 → Client Review (TRACK D)
Phase 10 → Delivery (TRACK D)
Phase 11 → Publishing (TRACK D)
Phase 12 → Analytics (TRACK D)
Phase 13 → Knowledge Capture & Evolution (TRACK D)

## 5. API Endpoints Summary

| Method | Path | Module | Description |
|--------|------|--------|-------------|
| GET | `/api/v1/hubs` | Hub Router | List all 8 hubs |
| GET | `/api/v1/hubs/{code}` | Hub Router | Get hub details |
| POST | `/api/v1/hubs/{code}/projects` | Hub Router | Create hub project |
| GET | `/api/v1/intelligence/engines` | Intelligence Router | List 12 engines |
| POST | `/api/v1/intelligence/engines/{key}/query` | Intelligence Router | Query an engine |
| POST | `/api/v1/knowledge/` | Knowledge Router | Create knowledge item |
| GET | `/api/v1/knowledge/` | Knowledge Router | List knowledge items |
| POST | `/api/v1/production/projects` | Production Router | Create production project |
| POST | `/api/v1/production/projects/{id}/phases/{phase}` | Production Router | Execute phase |
| GET | `/api/v1/production/phases` | Production Router | List all phases |
| POST | `/api/v1/hrm/evaluations` | HRM Router | Create 5D evaluation |
| GET | `/api/v1/hrm/tiers` | HRM Router | List partnership tiers |
| GET | `/api/v1/bpm/projects/{id}/gates/{gate_id}/verify` | BPM Router | Verify stage gate |
| GET | `/api/v1/video-factory/tiers` | Video Factory | List SLA tiers |
| POST | `/api/v1/video-factory/estimate` | Video Factory | Estimate cost |

## 6. Database Schema (SQLAlchemy)

Core tables:
- **projects**: id, name, client_id, hub, service_level, status, current_gate, created_at
- **gate_approvals**: project_id, gate, decision, approver, note, qa_score, decided_at
- **knowledge_records**: id, title, source_type, source_ref, content, chunk_count, metadata_json, rag_step, created_at
- **evaluations**: id, period, subject_id, evaluator_id, total, tier, notes, created_at

## 7. QA Scorecard Formula

```
Final QA Score = (Technical × 0.25) + (Creative × 0.30) + (Brand × 0.25) + (Business × 0.20)
```

**Thresholds:**
- X Platinum (95-100): Auto-route to Asset Library
- X Gold (90-94.99): Approve for Client Review
- X Standard (80-89.99): Minor revisions
- Rejected (<80): Halt workflow

## 8. Stage Gates (10 Gates)

| Gate | Code | Automation | Owner |
|------|------|------------|-------|
| 1 | GATE-01 | Human | AGT-SALES-001 |
| 2 | GATE-02 | Hybrid | AGT-SALES-001 |
| 3 | GATE-03 | Hybrid | AGT-CREAT-001 |
| 4 | GATE-04 | Hybrid | AGT-CREAT-001 |
| 5 | GATE-05 | AI Assisted | AGT-PROD-001 |
| 6 | GATE-06 | AI Assisted | AGT-PROD-001 |
| 7 | GATE-07 | AI Assisted | AGT-PROD-001 |
| 8 | GATE-08 | Hybrid | AGT-QA-001 |
| 9 | GATE-09 | Human | — |
| 10 | GATE-10 | Hybrid | AGT-KNOW-001 |

## 9. CI/CD Integration

```yaml
# .github/workflows/xos-deploy.yml
name: X OS Deploy
on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Install dependencies
        run: pip install -r requirements.txt
      - name: Run tests
        run: pytest tests/ -v
  deploy:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to production
        run: echo "Deploy X OS services"
```

## 10. Value Formula

```
Value = (Strategy × Execution × Knowledge × Technology) ÷ Complexity
```

> **Principle:** Knowledge reduces complexity; systematic documentation amplifies value.

---

*End of Technical Specification*