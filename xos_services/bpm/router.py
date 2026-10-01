"""BPM router — project lifecycle + Stage Gate verification.

Implements POST /api/v1/bpm/projects/{id}/gates/{gate_id}/verify with the
two policy rules the Node contracts encode:

1. Sequential gates — trg_gate_advance (DB_TRIGGERS): a project cannot sit
   on gate N+1 without an `approved` record for gate N.
2. GATE-08 QA floor — QA_FRAMEWORK.passThreshold (80): approval requires
   compute_qa_score(...) to pass; the score is persisted on the record.
"""

from __future__ import annotations

import datetime as _dt

from fastapi import APIRouter, HTTPException, Request

from xos_services.contracts_ids import generate_xos_id
from xos_services.contracts_qa import QA_FRAMEWORK, STAGE_GATES, compute_qa_score, get_gate
from xos_services.contracts_workflow import XOS_WORKFLOW
from xos_services.bpm.schemas import (
    GateRecord,
    GateVerifyRequest,
    GateVerifyResponse,
    ProjectCreateRequest,
    ProjectResponse,
    QaResult,
    QaWeightsResponse,
    qa_weights,
)

router = APIRouter(prefix="/api/v1/bpm", tags=["BPM"])

GATE_POLICY = (
    "X OS Gate Policy: پروژه بدون تأیید Gate قبلی وارد فاز بعد نمی‌شود "
    "(trg_gate_advance — DB_TRIGGERS)."
)


def _now_iso() -> str:
    return _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")


@router.post("/projects", response_model=ProjectResponse, status_code=201)
def create_project(body: ProjectCreateRequest, request: Request) -> ProjectResponse:
    """Create a project parked at gate 1 (system layer of phase 0/1)."""
    store = request.app.state.store
    project_id = generate_xos_id("PRJ", "STR", store.next_seq("PRJ"))
    project = store.add_project({
        "id": project_id,
        "name": body.name,
        "client_id": body.client_id,
        "hub": body.hub,
        "service_level": body.service_level,
        "status": "active",
        "current_gate": 1,
        "created_at": _now_iso(),
    })
    return ProjectResponse(**project, gate_history=[])


@router.get("/projects/{project_id}", response_model=ProjectResponse)
def get_project(project_id: str, request: Request) -> ProjectResponse:
    store = request.app.state.store
    project = store.get_project(project_id)
    if project is None:
        raise HTTPException(status_code=404, detail="پروژه مورد نظر یافت نشد.")
    history = [GateRecord(**r) for r in store.gates_for_project(project_id)]
    return ProjectResponse(**project, gate_history=history)


@router.get("/stage-gates")
def list_stage_gates() -> dict:
    """10 gate contracts (mirrors Node GET /api/os/stage-gates)."""
    return {"gates": STAGE_GATES,
            "workflowCycleLength": XOS_WORKFLOW["cycleLength"]}


@router.get("/lifecycle")
def lifecycle() -> dict:
    """14-stage lifecycle (phases 0..13) with knowledge loop + legend."""
    return XOS_WORKFLOW


@router.get("/qa-weights", response_model=QaWeightsResponse)
def qa_weight_contract() -> QaWeightsResponse:
    return QaWeightsResponse(weights=qa_weights(),
                             passThreshold=QA_FRAMEWORK["passThreshold"],
                             formula=QA_FRAMEWORK["formula"])


@router.post("/projects/{project_id}/gates/{gate_id}/verify",
             response_model=GateVerifyResponse, status_code=201)
def verify_gate(project_id: str, gate_id: int, body: GateVerifyRequest,
                request: Request) -> GateVerifyResponse:
    """Verify (approve/reject) one stage gate for a project.

    Errors:
      404 — unknown project or gate outside 1..10
      409 — gate not sequential (project hasn't reached this gate)
      400 — GATE-08 without qa_scores, or QA score below passThreshold
            while requesting `approved`
      409 — gate already decided (gate_approvals UNIQUE(project_id, gate))
    """
    store = request.app.state.store
    project = store.get_project(project_id)
    if project is None:
        raise HTTPException(status_code=404, detail="پروژه مورد نظر یافت نشد.")

    gate = get_gate(gate_id)
    if gate is None:
        raise HTTPException(
            status_code=404,
            detail="فاز مورد نظر یافت نشد (بازه معتبر: ۱ تا ۱۰).",
        )

    if store.get_gate_record(project_id, gate_id) is not None:
        raise HTTPException(
            status_code=409,
            detail=(f"Gate {gate_id} برای این پروژه قبلاً ثبت شده است "
                    "(UNIQUE(project_id, gate) in gate_approvals)."),
        )

    current = project["current_gate"]
    if gate_id != current:
        raise HTTPException(
            status_code=409,
            detail=(GATE_POLICY + f" گیت فعلی: {current}؛ گیت درخواستی: {gate_id}."),
        )

    qa_result: QaResult | None = None
    if gate_id == 8:
        if body.qa_scores is None:
            raise HTTPException(
                status_code=400,
                detail="GATE-08 (QA Approval) نیازمند qa_scores چهارلایه است.",
            )
        try:
            raw = compute_qa_score(body.qa_scores.model_dump())
        except ValueError as exc:
            raise HTTPException(status_code=400, detail=str(exc)) from exc
        qa_result = QaResult(**raw)
        if body.decision == "approved" and not qa_result.passed:
            raise HTTPException(
                status_code=400,
                detail=(f"امتیاز QA ({qa_result.score}) کمتر از آستانه "
                        f"{QA_FRAMEWORK['passThreshold']} است — GATE-08 تأیید نمی‌شود."),
            )

    record = store.add_gate_record(project_id, gate_id, {
        "project_id": project_id,
        "gate": gate_id,
        "decision": body.decision,
        "approver": body.approver,
        "note": body.note,
        "qa_score": qa_result.score if qa_result else None,
        "decided_at": _now_iso(),
    })

    if body.decision == "approved":
        if gate_id >= 10:
            project["current_gate"] = 10
            project["status"] = "closed"
        else:
            project["current_gate"] = gate_id + 1
            if project["status"] == "delivered" and gate_id >= 9:
                project["status"] = "closed"
    # rejected → project stays on this gate; re-verify after fixing (record
    # already occupies UNIQUE slot, so caller must resolve — documented in 409).

    return GateVerifyResponse(
        gate=gate["gate"],
        code=gate["code"],
        nameEn=gate["nameEn"],
        nameFa=gate["nameFa"],
        automationLevel=gate["automationLevel"],
        criteria=gate["criteria"],
        record=GateRecord(**record),
        qa=qa_result,
        current_gate=project["current_gate"],
        status=project["status"],
        policy=GATE_POLICY,
    )
