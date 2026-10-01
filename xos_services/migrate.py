"""X OS database migration CLI.

Creates the SQLAlchemy tables (projects, gate_approvals, knowledge_records,
evaluations, hubs) and seeds the 8 hub definitions from hub_router.

Usage:
    # SQLite (default when no DSN is given — used by CI and local dev)
    python -m xos_services.migrate
    python -m xos_services.migrate --url sqlite:///./xos.db

    # PostgreSQL
    python -m xos_services.migrate --url postgresql+psycopg2://user:pass@localhost/xos

    # Verify existing tables without creating anything
    python -m xos_services.migrate --verify

XOS_DATABASE_URL (or the --url flag) selects the DSN; the flag wins.
Idempotent: re-running never duplicates rows (hub codes are primary keys).
"""
from __future__ import annotations

import argparse
import os
import sys
from typing import Optional

DEFAULT_URL = "sqlite:///./xos_migration.db"


def run(url: Optional[str] = None, seed_hubs: bool = True) -> dict:
    """Create tables and seed hubs. Returns a summary dict."""
    from sqlalchemy import create_engine, inspect

    from xos_services.database import Base, Hub
    from xos_services.hub_router import HUB_DEFINITIONS

    dsn = url or os.getenv("XOS_DATABASE_URL") or DEFAULT_URL
    engine = create_engine(dsn)
    Base.metadata.create_all(bind=engine)

    seeded = 0
    if seed_hubs:
        from sqlalchemy.orm import Session

        with Session(engine) as session:
            for hub in HUB_DEFINITIONS:
                code = hub["code"]
                if session.get(Hub, code) is None:
                    session.add(
                        Hub(
                            code=code,
                            name_en=hub["nameEn"],
                            name_fa=hub["nameFa"],
                            icon=hub["icon"],
                            value=hub["value"],
                            description=hub["description"],
                        )
                    )
                    seeded += 1
            session.commit()

    tables = sorted(inspect(engine).get_table_names())
    engine.dispose()
    return {"dsn": dsn, "tables": tables, "hubs_seeded": seeded}


def verify(url: Optional[str] = None) -> dict:
    """Inspect existing tables; create nothing."""
    from sqlalchemy import create_engine, inspect

    dsn = url or os.getenv("XOS_DATABASE_URL") or DEFAULT_URL
    engine = create_engine(dsn)
    tables = sorted(inspect(engine).get_table_names())
    engine.dispose()
    expected = {"projects", "gate_approvals", "knowledge_records", "evaluations", "hubs"}
    return {
        "dsn": dsn,
        "tables": tables,
        "missing": sorted(expected - set(tables)),
        "ok": expected.issubset(tables),
    }


def main(argv: Optional[list[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="X OS database migration")
    parser.add_argument("--url", default=None, help="SQLAlchemy DSN (default: $XOS_DATABASE_URL or SQLite)")
    parser.add_argument("--verify", action="store_true", help="Verify tables exist; create nothing")
    parser.add_argument("--no-seed", action="store_true", help="Skip seeding hub definitions")
    args = parser.parse_args(argv)

    if args.verify:
        result = verify(args.url)
        print(f"DSN:    {result['dsn']}")
        print(f"Tables: {', '.join(result['tables']) or '(none)'}")
        if result["missing"]:
            print(f"MISSING: {', '.join(result['missing'])}")
        return 0 if result["ok"] else 1

    result = run(args.url, seed_hubs=not args.no_seed)
    print(f"DSN:         {result['dsn']}")
    print(f"Tables:      {', '.join(result['tables'])}")
    print(f"Hubs seeded: {result['hubs_seeded']}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
