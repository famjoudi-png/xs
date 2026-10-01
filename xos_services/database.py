"""Database configuration for PostgreSQL integration with pgvector.

This module provides SQLAlchemy models for the X OS services and serves as the
planned replacement for the process-local Store. In the current development
environment, PostgreSQL is not available, so services continue to use the
in-memory Store from xos_services/store.py.

Future migration:
  - Replace Store with repository methods that delegate to these models.
  - Use a connection pool with asyncpg and pgvector extension.
"""

from __future__ import annotations

from datetime import datetime
from typing import Optional

from sqlalchemy import (
    Column,
    Integer,
    String,
    Float,
    Text,
    DateTime,
    ForeignKey,
    UniqueConstraint,
    text,
)
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import relationship

Base = declarative_base()


# ---------------------------------------------------------------------------
# Entities mirrored from the contract / store.py schema
# ---------------------------------------------------------------------------

class Project(Base):
    __tablename__ = "projects"
    id = Column(String, primary_key=True)
    name = Column(String, nullable=False)
    client_id = Column(String, nullable=True)
    hub = Column(String, nullable=False, server_default="X Studio")
    service_level = Column(String, nullable=False)
    status = Column(String, nullable=False, server_default="active")
    current_gate = Column(Integer, nullable=False, server_default=text("1"))
    created_at = Column(DateTime, nullable=False, default=datetime.utcnow)

    gate_approvals = relationship("GateApproval", back_populates="project")


class GateApproval(Base):
    __tablename__ = "gate_approvals"
    project_id = Column(String, ForeignKey("projects.id"), primary_key=True)
    gate = Column(Integer, primary_key=True)
    decision = Column(String, nullable=False)  # "approved" or "rejected"
    approver = Column(String, nullable=False)
    note = Column(Text, nullable=True)
    qa_score = Column(Float, nullable=True)
    decided_at = Column(DateTime, nullable=False, default=datetime.utcnow)

    project = relationship("Project", back_populates="gate_approvals")

    __table_args__ = (
        UniqueConstraint("project_id", "gate", name="_project_gate_uc"),
    )


class KnowledgeRecord(Base):
    __tablename__ = "knowledge_records"
    id = Column(String, primary_key=True)
    title = Column(String, nullable=False)
    source_type = Column(String, nullable=False)
    source_ref = Column(String, nullable=True)
    content = Column(Text, nullable=False)
    chunk_count = Column(Integer, nullable=False)
    metadata_json = Column("metadata", Text, nullable=False)
    rag_step = Column(String, nullable=False, server_default="awaiting_embed")
    created_at = Column(DateTime, nullable=False, default=datetime.utcnow)


class Evaluation(Base):
    __tablename__ = "evaluations"
    id = Column(String, primary_key=True)
    period = Column(String, nullable=False)
    subject_id = Column(String, nullable=False)
    evaluator_id = Column(String, nullable=True)
    total = Column(Float, nullable=False)
    tier = Column(Text, nullable=False)  # JSON-encoded TierInfo
    notes = Column(Text, nullable=True)
    created_at = Column(DateTime, nullable=False, default=datetime.utcnow)


class Hub(Base):
    """The 8 hub definitions (mirrors HUB_DEFINITIONS in hub_router.py)."""
    __tablename__ = "hubs"
    code = Column(String, primary_key=True)
    name_en = Column(String, nullable=False)
    name_fa = Column(String, nullable=False)
    icon = Column(String, nullable=False)
    value = Column(String, nullable=False)
    description = Column(String, nullable=True)
    status = Column(String, nullable=False, server_default="active")
    created_at = Column(DateTime, nullable=False, default=datetime.utcnow)


# ---------------------------------------------------------------------------
# Simple repository facade for backward‑compatible with Store interface
# ---------------------------------------------------------------------------

from xos_services.store import Store

_store: Optional[Store] = None


def init_store(store_instance: Store) -> None:
    """Inject the fallback in‑memory store when the DB is unavailable."""
    global _store
    _store = store_instance


def create_all(url: str) -> None:
    """Create tables using the provided PostgreSQL DSN.

    In development (when the URL is empty), this is a no‑op to avoid crashing.
    In production, SQLAlchemy will attempt to connect and run the migrations.
    """
    if not url:
        return
    from sqlalchemy import create_engine

    engine = create_engine(url)
    Base.metadata.create_all(bind=engine)