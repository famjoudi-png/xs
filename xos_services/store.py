"""Shared in-memory store — mirrors the entity set the Node file DB
(web/data/store.json) and the planned PostgreSQL DDL keep (projects,
stage gate approvals, knowledge records, HRM evaluations).

Rationale: no PostgreSQL is reachable in this dev environment, so routers
persist here while sql/001_xos_init.sql carries the production schema.
Swap-in point for SQLAlchemy lives in xos_services/db.py.
"""

from __future__ import annotations

import datetime as _dt
import itertools
import uuid


def _now_iso() -> str:
    return _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")


class Store:
    """Process-local records for all three modules (fresh per create_app())."""

    def __init__(self) -> None:
        self.projects: dict[str, dict] = {}
        self.gate_records: dict[tuple[str, int], dict] = {}
        self.knowledge_records: dict[str, dict] = {}
        self.evaluations: dict[str, dict] = {}
        self._seq_counters: dict[str, "itertools.count[int]"] = {}

    # -- Universal ID sequences ------------------------------------------
    def next_seq(self, type_: str) -> int:
        if type_ not in self._seq_counters:
            self._seq_counters[type_] = itertools.count(1)
        return next(self._seq_counters[type_])

    # -- BPM ---------------------------------------------------------------
    def add_project(self, project: dict) -> dict:
        self.projects[project["id"]] = project
        return project

    def get_project(self, project_id: str) -> dict | None:
        return self.projects.get(project_id)

    def add_gate_record(self, project_id: str, gate: int, record: dict) -> dict:
        self.gate_records[(project_id, gate)] = record
        return record

    def get_gate_record(self, project_id: str, gate: int) -> dict | None:
        return self.gate_records.get((project_id, gate))

    def gates_for_project(self, project_id: str) -> list[dict]:
        return [rec for (pid, _g), rec in sorted(self.gate_records.items())
                if pid == project_id]

    # -- Knowledge ----------------------------------------------------------
    def add_knowledge_record(self, record: dict) -> dict:
        self.knowledge_records[record["id"]] = record
        return record

    def get_knowledge_record(self, record_id: str) -> dict | None:
        return self.knowledge_records.get(record_id)

    def list_knowledge_records(self, limit: int = 50) -> list[dict]:
        items = sorted(self.knowledge_records.values(),
                       key=lambda r: r.get("created_at", ""), reverse=True)
        return items[:limit]

    # -- HRM ---------------------------------------------------------------
    def add_evaluation(self, evaluation: dict) -> dict:
        self.evaluations[evaluation["id"]] = evaluation
        return evaluation

    def get_evaluation(self, evaluation_id: str) -> dict | None:
        return self.evaluations.get(evaluation_id)


def new_id() -> str:
    """UUID4 hex — same convention as knowledge_documents.id (gen_random_uuid)."""
    return uuid.uuid4().hex
