"""PostgreSQL DDL for the X OS services schema.

Mirrors the entity set in xos_services/store.py and the contracts defined in
xos_services/contracts_*.py. Execute once against the production database
when PostgreSQL becomes available; the in-memory Store is used in dev.
"""

CREATE_TABLES = """
CREATE TABLE IF NOT EXISTS projects (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    client_id TEXT,
    hub TEXT NOT NULL DEFAULT 'X Studio',
    service_level TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'active',
    current_gate INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS gate_approvals (
    project_id TEXT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    gate INTEGER NOT NULL,
    decision TEXT NOT NULL CHECK (decision IN ('approved', 'rejected')),
    approver TEXT NOT NULL,
    note TEXT,
    qa_score FLOAT,
    decided_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (project_id, gate)
);

CREATE TABLE IF NOT EXISTS knowledge_records (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    source_type TEXT NOT NULL,
    source_ref TEXT,
    content TEXT NOT NULL,
    chunk_count INTEGER NOT NULL,
    metadata JSONB NOT NULL,
    rag_step TEXT NOT NULL DEFAULT 'awaiting_embed',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS evaluations (
    id TEXT PRIMARY KEY,
    period TEXT NOT NULL,
    subject_id TEXT NOT NULL,
    evaluator_id TEXT,
    total FLOAT NOT NULL,
    tier JSONB NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Sequential gate trigger (DB_TRIGGERS contract)
CREATE OR REPLACE FUNCTION enforce_gate_sequence()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.gate > 1 THEN
        IF NOT EXISTS (
            SELECT 1 FROM gate_approvals
            WHERE project_id = NEW.project_id AND gate = NEW.gate - 1
            AND decision = 'approved'
        ) THEN
            RAISE EXCEPTION
                'Gate % must be approved before gate % can be verified',
                NEW.gate - 1, NEW.gate;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_gate_advance
BEFORE INSERT ON gate_approvals
FOR EACH ROW EXECUTE FUNCTION enforce_gate_sequence();
"""