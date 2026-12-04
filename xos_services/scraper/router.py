"""Scraper Router — proxies scraping requests to Express Scraping Service.
X OS acts as orchestrator: receives requests, delegates to Node.js scrapers,
stores results in Knowledge base for RAG.
"""
from __future__ import annotations

import datetime as _dt
import os
import uuid
from typing import Optional

import httpx
from fastapi import APIRouter, HTTPException, Request
from pydantic import BaseModel, Field

router = APIRouter(prefix="/api/v1/scraper", tags=["scraper"])

EXPRESS_ORIGIN = os.getenv("EXPRESS_ORIGIN", "http://127.0.0.1:5000")


def _client(timeout: float) -> httpx.AsyncClient:
    """HTTP client for internal service calls that ignores the system proxy.

    This host runs sing-box with a WinINET system proxy (127.0.0.1:10809).
    httpx with the default ``trust_env=True`` picks proxies up from the Windows
    registry on Windows, so localhost calls (EXPRESS_ORIGIN) get routed through
    that proxy, which answers ``503 Service Unavailable`` with an empty body and
    the Express backend never sees the request. ``trust_env=False`` keeps
    internal traffic direct.
    """
    return httpx.AsyncClient(timeout=timeout, trust_env=False)


class ScrapeRequest(BaseModel):
    url: str = Field(..., description="URL to scrape")
    use_browser: bool = False
    selector: Optional[str] = None
    wait_for: Optional[str] = None
    screenshot: bool = False
    save_to_knowledge: bool = False


class BatchScrapeRequest(BaseModel):
    urls: list[str]
    concurrency: int = 3
    use_browser: bool = False


class AutomateAction(BaseModel):
    type: str
    selector: Optional[str] = None
    value: Optional[str] = None
    timeout: Optional[int] = None


class AutomateRequest(BaseModel):
    url: str
    actions: list[AutomateAction]


@router.post("/url")
async def scrape_url(req: ScrapeRequest, request: Request):
    """Scrape a URL and optionally save to knowledge base."""
    async with _client(60) as client:
        resp = await client.post(
            f"{EXPRESS_ORIGIN}/api/scraping/url",
            json={
                "url": req.url,
                "useBrowser": req.use_browser,
                "selector": req.selector,
                "waitFor": req.wait_for,
                "screenshot": req.screenshot,
            },
        )
        if resp.status_code not in (200, 422):
            raise HTTPException(status_code=resp.status_code, detail=resp.text)

        data = resp.json()

        if req.save_to_knowledge and data.get("data", {}).get("content"):
            _ingest_to_knowledge(request, data["data"])

        return data


@router.post("/batch")
async def scrape_batch(req: BatchScrapeRequest):
    """Batch scrape URLs (max 50)."""
    if len(req.urls) > 50:
        raise HTTPException(status_code=400, detail="Maximum 50 URLs per batch")
    async with _client(300) as client:
        resp = await client.post(
            f"{EXPRESS_ORIGIN}/api/scraping/batch",
            json={"urls": req.urls, "concurrency": req.concurrency, "useBrowser": req.use_browser},
        )
        if resp.status_code != 200:
            raise HTTPException(status_code=resp.status_code, detail=resp.text)
        return resp.json()


@router.post("/browser/screenshot")
async def browser_screenshot(url: str, full_page: bool = False):
    """Take screenshot of a URL."""
    async with _client(60) as client:
        resp = await client.post(
            f"{EXPRESS_ORIGIN}/api/browser/screenshot",
            json={"url": url, "fullPage": full_page},
        )
        return resp.json()


@router.post("/browser/pdf")
async def browser_pdf(url: str, format: str = "A4"):
    """Generate PDF from a URL."""
    async with _client(60) as client:
        resp = await client.post(
            f"{EXPRESS_ORIGIN}/api/browser/pdf",
            json={"url": url, "format": format},
        )
        return resp.json()


@router.post("/browser/automate")
async def browser_automate(req: AutomateRequest):
    """Execute browser automation sequence."""
    async with _client(120) as client:
        resp = await client.post(
            f"{EXPRESS_ORIGIN}/api/browser/automate",
            json={"url": req.url, "actions": [a.model_dump() for a in req.actions]},
        )
        return resp.json()


def _ingest_to_knowledge(request: Request, scraped_data: dict) -> dict:
    """Store scraped content in the X OS knowledge base (app-level store).

    Uses the same record shape as POST /api/v1/knowledge/capture so the
    Knowledge API can list/serve scraped pages alongside captured documents.
    """
    from xos_services.knowledge.router import chunk_text

    content = (scraped_data.get("content") or "")[:20000]
    record = {
        "id": f"scrape_{uuid.uuid4().hex[:12]}",
        "title": scraped_data.get("title") or scraped_data.get("url") or "Scraped page",
        "source_type": "report",
        "source_ref": scraped_data.get("url", ""),
        "content": content,
        "chunk_count": len(chunk_text(content)) if content else 0,
        "metadata": {
            "operational": {"creator_agent": "xos-scraper"},
            "knowledge": {},
            "contextual": {"source": "web_scrape"},
            "governance": {
                "confidentiality_level": "Internal",
                "approval_status": "Pending",
                "ai_generated_flag": True,
            },
            "scraped_at": scraped_data.get("scrapedAt"),
            "method": scraped_data.get("method", "unknown"),
            "has_screenshot": bool(scraped_data.get("screenshot")),
        },
        "rag_step": "awaiting_embed",
        "created_at": _dt.datetime.now(_dt.timezone.utc).isoformat(timespec="seconds"),
    }
    request.app.state.store.add_knowledge_record(record)
    return record
