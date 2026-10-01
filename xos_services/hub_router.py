"""
Hub Management Router — mirrors web/server/xosArchitecture.js hub system
"""
from __future__ import annotations

from fastapi import APIRouter, HTTPException, Request
from pydantic import BaseModel, ConfigDict, Field
from typing import Literal, Optional, List, Dict, Any
import datetime as _dt

from xos_services.store import new_id

router = APIRouter(prefix="/api/v1/hubs", tags=["Hubs"])

# Hub definitions from xosArchitecture.js
HUB_DEFINITIONS = [
    {
        "code": "X Architectury",
        "nameEn": "X Architectury",
        "nameFa": "ایکس آرکیتکچری (معماری برند)",
        "icon": "palette",
        "value": "طراحی معماری دقیق پیش از تولید",
        "description": "مرکز استراتژیک و رؤیا برند"
    },
    {
        "code": "X Creative",
        "nameEn": "X Creative",
        "nameFa": "ایکس کریتیو (استراتژی خلاق)",
        "icon": "palette",
        "value": "تبدیل استراتژی کلان به مفاهیم بصری و روایی متمیز",
        "description": "مرکز خلاقیت و ایده‌پردازی"
    },
    {
        "code": "X Media",
        "nameEn": "X Media",
        "nameFa": "ایکس مدیا (کانتنت دیجیتال)",
        "icon": "smartphone",
        "value": "مدیریت حضور هوشمند و ارگانیک در پلتفرم‌ها",
        "description": "مرکز توزیع و مدیریت محتوا"
    },
    {
        "code": "X Production",
        "nameEn": "X Production",
        "nameFa": "ایکس پروداکشن (تولید چندرسانه‌ای)",
        "icon": "video-camera",
        "value": "اجرا باکیفیت ایده‌ها در قالب‌های چندرسانه‌ای",
        "description": "مرکز تولید و پس‌تولید"
    },
    {
        "code": "X Digital",
        "nameEn": "X Digital",
        "nameFa": "ایکس دیجیتال (تجربه کاربری)",
        "icon": "laptop",
        "value": "بهینه‌سازی تجربه کاربر در نقاط تماس دیجیتال",
        "description": "مرکز طراحی وب و اپلیکیشن"
    },
    {
        "code": "X Experience",
        "nameEn": "X Experience",
        "nameFa": "ایکس اکسپریانس (تجربه حضوری)",
        "icon": "calendar-check",
        "value": "خلق تجربیات حضوری و رویدادهای زنده",
        "description": "مرکز رویداد و تفاعلی"
    },
    {
        "code": "X Advertising",
        "nameEn": "X Advertising",
        "nameFa": "ایکس ادورتیسینگ (تبلیغات پولی)",
        "icon": "megaphone",
        "value": "افزایش سرعت رشد از طریق مدیریت هوشمند رسانه‌های پولی",
        "description": "مرکز تبلیغات و کاوش"
    },
    {
        "code": "X AI Lab",
        "nameEn": "X AI Lab",
        "nameFa": "ایکس ای‌آی لاب (تحقیق و توسعه)",
        "icon": "robot",
        "value": "کاهش هزینه‌های تولید و افزایش بی‌سابقه سرعت از طریق اتوماسیون هوشمند",
        "description": "مرکز نوآوری و ابداع"
    }
]

class HubResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    code: str
    nameEn: str
    nameFa: str
    icon: str
    value: str
    description: str
    status: str = "active"

class HubStatsResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    hub: str
    active_projects: int
    completed_projects: int
    avg_qa_score: float
    knowledge_assets: int

@router.get("", include_in_schema=False)
@router.get("/", response_model=List[HubResponse])
def list_hubs():
    """Get all hub definitions"""
    return [HubResponse(**hub) for hub in HUB_DEFINITIONS]

@router.get("/{hub_code}", response_model=HubResponse)
def get_hub(hub_code: str):
    """Get specific hub by code"""
    for hub in HUB_DEFINITIONS:
        if hub["code"] == hub_code:
            return HubResponse(**hub)
    raise HTTPException(status_code=404, detail=f"Hub {hub_code} not found")

@router.get("/{hub_code}/stats", response_model=HubStatsResponse)
def get_hub_stats(hub_code: str):
    """Get statistics for a specific hub"""
    # Mock stats - in real implementation, this would query the database
    return HubStatsResponse(
        hub=hub_code,
        active_projects=5,
        completed_projects=23,
        avg_qa_score=87.5,
        knowledge_assets=12
    )

class HubProjectCreateRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    name: str = Field(min_length=3, max_length=200)
    client_id: Optional[str] = Field(default=None, max_length=64)
    service_level: Literal["essential", "pro", "enterprise"] = "essential"
    metadata: Optional[Dict[str, Any]] = None

@router.post("/{hub_code}/projects", response_model=Dict[str, Any])
def create_hub_project(hub_code: str, body: HubProjectCreateRequest, request: Request):
    """Create a new project under a specific hub"""
    # Validate hub exists
    hub_exists = any(hub["code"] == hub_code for hub in HUB_DEFINITIONS)
    if not hub_exists:
        raise HTTPException(status_code=404, detail=f"Hub {hub_code} not found")
    
    # Create project record
    project_id = new_id()
    project_record = {
        "id": project_id,
        "name": body.name,
        "hub": hub_code,
        "client_id": body.client_id,
        "service_level": body.service_level,
        "status": "active",
        "current_gate": 1,
        "created_at": _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds"),
        "metadata": body.metadata or {}
    }
    
    # Store in the store
    request.app.state.store.add_project(project_record)
    
    return {
        "id": project_id,
        "message": f"Project created in {hub_code} hub",
        "project": project_record
    }

