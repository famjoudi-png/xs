"""
Intelligence Engine Router — 12 engines of X Intelligence
"""
from __future__ import annotations

from fastapi import APIRouter, HTTPException, Request
from pydantic import BaseModel, ConfigDict, Field
from typing import Optional, List, Dict, Any, Literal
import datetime as _dt

from xos_services.store import new_id

router = APIRouter(prefix="/api/v1/intelligence", tags=["Intelligence"])

# 12 engines of X Intelligence (from xosArchitecture.js)
ENGINE_DEFINITIONS = [
    {"order": 1, "key": "content_intelligence", "nameEn": "Content Intelligence", "nameFa": "هوش محتوا", "description": "تحلیل و بهینه‌سازی محتوای تولیدشده"},
    {"order": 2, "key": "brand_intelligence", "nameEn": "Brand Intelligence", "nameFa": "هوش برند", "description": "تحلیل هویت و جایگاه برند"},
    {"order": 3, "key": "competitor_intelligence", "nameEn": "Competitor Intelligence", "nameFa": "هوش رقبا", "description": "ردیابی و تحلیل حرکات رقبا"},
    {"order": 4, "key": "trend_intelligence", "nameEn": "Trend Intelligence", "nameFa": "هوش ترند", "description": "کشف و تحلیل روندهای بازار"},
    {"order": 5, "key": "audience_intelligence", "nameEn": "Audience Intelligence", "nameFa": "هوش مخاطب", "description": "تحلیل رفتار و نیازهای مخاطبان"},
    {"order": 6, "key": "creative_intelligence", "nameEn": "Creative Intelligence", "nameFa": "هوش خلاق", "description": "پیشنهاد ایده‌های خلاقانه و نوآورانه"},
    {"order": 7, "key": "production_intelligence", "nameEn": "Production Intelligence", "nameFa": "هوش تولید", "description": "بهینه‌سازی فرآیندهای تولید"},
    {"order": 8, "key": "distribution_intelligence", "nameEn": "Distribution Intelligence", "nameFa": "هوش توزیع", "description": "بهینه‌سازی کانال‌های توزیع محتوا"},
    {"order": 9, "key": "performance_intelligence", "nameEn": "Performance Intelligence", "nameFa": "هوش عملکرد", "description": "تحلیل عملکرد کمپین‌ها و محتوا"},
    {"order": 10, "key": "knowledge_intelligence", "nameEn": "Knowledge Intelligence", "nameFa": "هوش دانش", "description": "استخراج و سازماندهی دانش سازمانی"},
    {"order": 11, "key": "automation_intelligence", "nameEn": "Automation Intelligence", "nameFa": "هوش اتوماسیون", "description": "طراحی و بهینه‌سازی گردش کارهای خودکار"},
    {"order": 12, "key": "strategy_intelligence", "nameEn": "Strategy Intelligence", "nameFa": "هوش استراتژی", "description": "پشتیبانی از تصمیم‌گیری‌های استراتژیک"},
]

class EngineResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    order: int
    key: str
    nameEn: str
    nameFa: str
    description: str

class IntelligenceRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    engine_key: str
    query: str = Field(min_length=3, max_length=5000)
    context: Optional[Dict[str, Any]] = None

class IntelligenceResponse(BaseModel):
    model_config = ConfigDict(extra="forbid")
    
    engine_key: str
    result: Dict[str, Any]
    confidence: float = Field(ge=0, le=1)
    processed_at: str

@router.get("/engines", response_model=List[EngineResponse])
def list_engines():
    """Get all 12 intelligence engines"""
    return [EngineResponse(**engine) for engine in ENGINE_DEFINITIONS]

@router.get("/engines/{engine_key}", response_model=EngineResponse)
def get_engine(engine_key: str):
    """Get specific intelligence engine"""
    for engine in ENGINE_DEFINITIONS:
        if engine["key"] == engine_key:
            return EngineResponse(**engine)
    raise HTTPException(status_code=404, detail=f"Engine {engine_key} not found")

@router.post("/engines/{engine_key}/query", response_model=IntelligenceResponse)
def query_engine(engine_key: str, body: IntelligenceRequest, request: Request):
    """Query a specific intelligence engine"""
    # Validate engine exists
    engine_exists = any(engine["key"] == engine_key for engine in ENGINE_DEFINITIONS)
    if not engine_exists:
        raise HTTPException(status_code=404, detail=f"Engine {engine_key} not found")
    
    # In real implementation, this would route to the appropriate AI agent/model
    # For now, return a structured response with confidence score
    result = {
        "query": body.query,
        "status": "processed",
        "engine": engine_key,
        "context": body.context or {},
        "recommendation": f"نتیجه پردازش توسط موتور {engine_key}"
    }
    
    response = IntelligenceResponse(
        engine_key=engine_key,
        result=result,
        confidence=0.85,
        processed_at=_dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds")
    )
    
    return response

@router.get("/map", response_model=Dict[str, Any])
def get_engine_map():
    """Get the full engine map with descriptions"""
    return {
        "nameEn": "X Intelligence Engine Map",
        "nameFa": "نقشه موتورهای هوش X OS",
        "count": len(ENGINE_DEFINITIONS),
        "engines": ENGINE_DEFINITIONS
    }
