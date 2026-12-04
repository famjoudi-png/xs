#!/usr/bin/env python3
"""
Discovery Agent — XStudio-AntiGravity YouTube Content Factory
=============================================================

مرحله ۱ کارخانه محتوای یوتوب: کشف ایده‌های ویدیویی درباره مولانا/رومی
از طریق Apify MCP Server (YouTube scraper actor) و ذخیره در Knowledge Store.

ورودی:   کلمات کلیدی (مثلاً "مولانا غزل", "رومی شعر")
خروجی:  لیست ویدیوهای کشف‌شده با متادیتا (title, views, channel, duration, url)

استفاده:
    python Scripts/discovery_agent.py --keywords "مولانا غزل,رومی شعر" --max-results 10
"""

from __future__ import annotations

import argparse
import os
import sys
import time
import uuid
from datetime import datetime, timezone
from pathlib import Path

import requests

# ---------------------------------------------------------------------------
# مسیر پروژه
# ---------------------------------------------------------------------------
PROJECT_ROOT = Path(__file__).resolve().parent.parent
if str(PROJECT_ROOT) not in sys.path:
    sys.path.insert(0, str(PROJECT_ROOT))

sys.path.insert(0, str(Path(__file__).resolve().parent))
from factory_common import AUDIENCE, extract_video_id  # noqa: E402

# ---------------------------------------------------------------------------
# تنظیمات Apify و FastAPI
# ---------------------------------------------------------------------------
APIFY_API_BASE = "https://api.apify.com/v2"
APIFY_TOKEN = os.getenv("APIFY_TOKEN", "")
FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")

YOUTUBE_SCRAPER_ACTOR = "streamers/youtube-scraper"

# ---------------------------------------------------------------------------
# Helperها
# ---------------------------------------------------------------------------

def _now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def _apify_headers() -> dict[str, str]:
    if not APIFY_TOKEN:
        raise RuntimeError(
            "APIFY_TOKEN تنظیم نشده است. مثلاً: $env:APIFY_TOKEN='توکن_شما'"
        )
    return {"Authorization": f"Bearer {APIFY_TOKEN}", "Content-Type": "application/json"}


def call_apify_actor(actor_id: str, input_payload: dict) -> list[dict]:
    """اجرا و منتظر ماندن برای تکمیل یک Actor در Apify."""
    start_url = f"{APIFY_API_BASE}/acts/{actor_id}/runs"
    resp = requests.post(start_url, headers=_apify_headers(), json=input_payload, timeout=60)
    resp.raise_for_status()
    run = resp.json()
    run_id = run["data"]["id"]

    # Poll تا حداکثر ۲ دقیقه
    status = "RUNNING"
    for _ in range(24):  # 24 * 5s = 120s
        time.sleep(5)
        status_url = f"{APIFY_API_BASE}/actor-runs/{run_id}"
        status_resp = requests.get(status_url, headers=_apify_headers(), timeout=30)
        status_resp.raise_for_status()
        status = status_resp.json()["data"]["status"]
        if status in ("SUCCEEDED", "FAILED", "ABORTED"):
            break

    if status != "SUCCEEDED":
        raise RuntimeError(f"Apify run {run_id} finished with status: {status}")

    items_url = f"{APIFY_API_BASE}/actor-runs/{run_id}/dataset/items"
    items_resp = requests.get(items_url, headers=_apify_headers(), timeout=60)
    items_resp.raise_for_status()
    return items_resp.json()


def discover_youtube_videos(keywords: list[str], max_results: int = 10) -> list[dict]:
    """
    استخراج ویدیوهای یوتوب مرتبط با کلمات کلیدی Molana/Rumi.
    اگر APIFY_TOKEN تنظیم نشده باشد، داده‌های نمونه (mock) بازمی‌گرداند
    تا لوله تولید محتوا بدون توکن قابل اجرا باشد.
    """
    if not keywords:
        return []

    if not APIFY_TOKEN:
        print("[Discovery] APIFY_TOKEN تنظیم نشده — استفاده از داده‌های نمونه (mock)")
        return [
            {
                "id": f"mock_{i:03d}",
                "keyword": kw,
                "title": f"غزل مولانا {i+1} — عشق و آسمان",
                "channel": "سماع مولانا",
                "channel_id": f"mock_channel_{i:03d}",
                "video_id": f"mock_video_{i:03d}",
                "url": f"https://youtube.com/watch?v=mock_video_{i:03d}",
                "views": 1000 + i * 100,
                "likes": 50 + i * 5,
                "duration": "4:30",
                "published_at": "2026-12-02T00:00:00Z",
                "description": f"توضیح نمونه برای ویدیوی مولانا شماره {i+1} در لحن غزل و عرفان.",
                "discovered_at": _now_iso(),
                "source": "mock-fallback",
            }
            for i, kw in enumerate(keywords[:max_results])
        ]

    all_results: list[dict] = []

    for keyword in keywords:
        print(f"[Discovery] جستجوی یوتوب برای: {keyword}")
        input_payload = {
            "searchQueries": [keyword],
            "maxResults": max_results,
            "searchSort": "relevance",
            "includeVideoMetadata": True,
        }

        try:
            items = call_apify_actor(YOUTUBE_SCRAPER_ACTOR, input_payload)
            for item in items:
                # url.split("/")[-1] returns "watch?v=XXXX" for normal YouTube
                # URLs, which corrupts source_ref and breaks the Content lookup.
                video_id = extract_video_id(item.get("url")) or extract_video_id(
                    str(item.get("id") or "")
                )
                if not video_id:
                    print(
                        f"[Discovery] رد آیتم بدون شناسه معتبر یوتوب: {item.get('url')}",
                        file=sys.stderr,
                    )
                    continue
                all_results.append({
                    "id": str(uuid.uuid4().hex),
                    "keyword": keyword,
                    "title": item.get("title", ""),
                    "channel": item.get("channelName", ""),
                    "channel_id": item.get("channelId", ""),
                    "video_id": video_id,
                    "url": item.get("url") or f"https://www.youtube.com/watch?v={video_id}",
                    "views": item.get("viewCount", 0),
                    "likes": item.get("likeCount", 0),
                    "duration": item.get("duration", ""),
                    "published_at": item.get("publishDate", ""),
                    "description": (item.get("description") or "")[:500],
                    "discovered_at": _now_iso(),
                    "source": "apify-youtube-scraper",
                })
        except Exception as exc:  # noqa: BLE001
            print(f"[Discovery] خطا در استخراج برای '{keyword}': {exc}", file=sys.stderr)

    return all_results


def store_discovery_results(results: list[dict]) -> list[str]:
    """
    ذخیره نتایج کشف در Knowledge Store از طریق FastAPI /api/v1/knowledge/capture.
    Skema مطابق CaptureRequest ( operational/knowledge/contextual/governance ).
    """
    stored_ids: list[str] = []

    for result in results:
        payload = {
            "title": f"یوتوب کشف: {result['title'][:80]}",
            "content": result["description"] or result["title"],
            "source_type": "report",
            "source_ref": f"youtube:{result['video_id']}",
            "metadata": {
                "operational": {
                    "creator_agent": "discovery-agent",
                    "created_date": result["discovered_at"],
                    "version": "v1.0",
                },
                "knowledge": {
                    "reusability_score": 0.8,
                },
                "contextual": {
                    "business_goal": "کشف ایده ویدیویی مولانا برای کارخانه محتوای یوتوب",
                    "target_audience": AUDIENCE,
                    "target_platform": "youtube",
                    "ai_model": "hermes3:3b",
                    "funnel_layer": "discovery",
                },
                "governance": {
                    "confidentiality_level": "Internal",
                    "approval_status": "Pending",
                    "ai_generated_flag": True,
                },
            },
        }

        try:
            resp = requests.post(
                f"{FASTAPI_BASE}/api/v1/knowledge/capture",
                json=payload,
                timeout=30,
            )
            resp.raise_for_status()
            data = resp.json()
            stored_ids.append(data["id"])
            print(f"  [Stored] {data['id']} — {data['title'][:60]}")
        except Exception as exc:  # noqa: BLE001
            print(f"  [Store Error] {exc}", file=sys.stderr)

    return stored_ids


def main() -> None:
    parser = argparse.ArgumentParser(description="YouTube Discovery Agent for Molana content")
    parser.add_argument("--keywords", required=True, help="کلمات کلیدی جداشده با کاما (مثلاً 'مولانا غزل,رومی شعر')")
    parser.add_argument("--max-results", type=int, default=10, help="حداکثر نتیجه برای هر کلمه کلیدی")
    args = parser.parse_args()

    keywords = [k.strip() for k in args.keywords.split(",") if k.strip()]
    print(f"[Discovery] شروع کار با کلمات کلیدی: {keywords}")

    results = discover_youtube_videos(keywords, max_results=args.max_results)
    print(f"[Discovery] {len(results)} ویدیو کشف شد.")

    if results:
        stored_ids = store_discovery_results(results)
        print(f"[Discovery] {len(stored_ids)} رکورد در Knowledge Store ذخیره شد.")
    else:
        print("[Discovery] نتیجه‌ای یافت نشد.")

    # خلاصه خروجی
    print("\n=== خلاصه نتایج کشف ===")
    for r in results[:5]:
        print(f"  • {r['title']} | {r['channel']} | {r['views']:,} بازدید | {r['url']}")

    # Machine-readable handoff for run_factory.py: the orchestrator must never
    # guess a video id out of a knowledge-record uuid.
    for r in results[:5]:
        if r.get("video_id"):
            print(f"[Discovery] VIDEO_ID={r['video_id']}")

    print("\n[Discovery] تکمیل شد.")


if __name__ == "__main__":
    main()