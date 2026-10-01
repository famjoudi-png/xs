"""
Production Engine Router — manages the 14-stage production lifecycle
"""
from __future__ import annotations

from fastapi import APIRouter, HTTPException, Request
from pydantic import BaseModel, ConfigDict, Field
from typing import Optional, List, Dict, Any, Literal
import datetime as _dt

from xos_services.store import new_id
from xos_services.contracts_workflow import XOS_WORKFLOW

router = APIRouter(prefix="/api/v1/production", tags=["Production"])

class ProductionProjectCreate(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    name: str = Field(min_length=3, max_length=200)
    hub: str = Field(min_length=2, max_length=80)
    client_id: Optional[str] = Field(default=None, max_length=64)
    service_level: Literal["essential", "pro", "enterprise"] = "essential"
    metadata: Optional[Dict[str, Any]] = None

class ProductionProjectResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    id: str
    name: str
    hub: str
    client_id: Optional[str]
    service_level: str
    status: str
    current_phase: int
    current_gate: int
    created_at: str
    phases_completed: List[int] = []

class ProductionPhaseRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    phase: int = Field(ge=0, le=13)
    inputs: Dict[str, Any]
    gate_decision: Optional[Literal["approved", "rejected"]] = None
    approver: Optional[str] = Field(default=None, min_length=2, max_length=120)
    note: Optional[str] = Field(default=None, max_length=2000)

class ProductionPhaseResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    project_id: str
    phase: int
    phase_name: str
    status: str
    gate: Optional[str]
    gate_decision: Optional[str]
    outputs: Dict[str, Any]
    next_gate: Optional[int]
    completed_at: Optional[str]

@router.post("/projects", response_model=ProductionProjectResponse, status_code=201)
def create_production_project(body: ProductionProjectCreate, request: Request):
    """Create a new production project"""
    project_id = new_id()
    now = _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")
    
    record = {
        "id": project_id,
        "name": body.name,
        "hub": body.hub,
        "client_id": body.client_id,
        "service_level": body.service_level,
        "status": "active",
        "current_phase": 0,
        "current_gate": 1,
        "created_at": now,
        "phases_completed": []
    }
    
    request.app.state.store.add_project(record)
    
    return ProductionProjectResponse(**record)

@router.get("/projects/{project_id}", response_model=ProductionProjectResponse)
def get_production_project(project_id: str, request: Request):
    """Get production project details"""
    record = request.app.state.store.get_project(project_id)
    if record is None:
        raise HTTPException(status_code=404, detail="پروژه یافت نشد.")
    return ProductionProjectResponse(**record)

@router.post("/projects/{project_id}/phases/{phase}", response_model=ProductionPhaseResponse)
def execute_phase(project_id: str, phase: int, body: ProductionPhaseRequest, request: Request):
    """Execute a production phase"""
    record = request.app.state.store.get_project(project_id)
    if record is None:
        raise HTTPException(status_code=404, detail="پروژه یافت نشد.")
    
    # Find phase definition
    phase_def = next((p for p in XOS_WORKFLOW["phases"] if p["phase"] == phase), None)
    if phase_def is None:
        raise HTTPException(status_code=404, detail=f"Phase {phase} not found")
    
    # Update project
    record["current_phase"] = phase
    if phase not in record.get("phases_completed", []):
        record["phases_completed"].append(phase)
    
    # Determine next gate
    next_gate = None
    if phase_def.get("gate"):
        gate_num = int(phase_def["gate"].split("(")[1].split(")")[0].replace("Gate ", "").replace("Legacy ", ""))
        record["current_gate"] = gate_num + 1
        next_gate = gate_num + 1
    
    request.app.state.store.add_project(record)
    
    return ProductionPhaseResponse(
        project_id=project_id,
        phase=phase,
        phase_name=phase_def["nameEn"],
        status="completed",
        gate=phase_def.get("gate"),
        gate_decision=body.gate_decision,
        outputs=body.inputs,
        next_gate=next_gate,
        completed_at=_dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")
    )

@router.get("/phases", response_model=List[Dict[str, Any]])
def list_phases():
    """Get all 14 production phases"""
    return XOS_WORKFLOW["phases"]

@router.get("/phases/{phase}", response_model=Dict[str, Any])
def get_phase(phase: int):
    """Get a specific phase definition"""
    phase_def = next((p for p in XOS_WORKFLOW["phases"] if p["phase"] == phase), None)
    if phase_def is None:
        raise HTTPException(status_code=404, detail=f"Phase {phase} not found")
    return phase_def
