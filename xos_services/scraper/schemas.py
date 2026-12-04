"""Pydantic schemas for scraper module."""
from pydantic import BaseModel
from typing import Optional


class ScrapedContent(BaseModel):
    url: str
    title: Optional[str] = None
    content: Optional[str] = None
    screenshot: Optional[str] = None
    scraped_at: Optional[str] = None
    method: Optional[str] = None
    meta_description: Optional[str] = None


class ScraperJobStatus(BaseModel):
    job_id: str
    status: str  # running, completed, failed
    total: int = 0
    done: int = 0
    results: list[ScrapedContent] = []
