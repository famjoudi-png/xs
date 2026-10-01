"""SQLAlchemy / pgvector repository entry point for X OS services.

This module is intentionally thin and re-exports the schema objects from
xos_services.database so callers can import the conventional db.py name
without changing the rest of the service code.
"""

from xos_services.database import (
    Base,
    Evaluation,
    GateApproval,
    Hub,
    KnowledgeRecord,
    Project,
    create_all,
    init_store,
)

__all__ = [
    "Base",
    "Evaluation",
    "GateApproval",
    "Hub",
    "KnowledgeRecord",
    "Project",
    "create_all",
    "init_store",
]