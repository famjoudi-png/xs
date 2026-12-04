"""Discovery providers for the video factory.

Provider chain (``source=auto``):

1. **Apify REST** — used when ``APIFY_TOKEN`` is present. Calls the YouTube
   scraper Actor; falls through to the next provider on any error.
2. **Crawlee + Playwright** — fully local, no cloud token. Uses Crawlee's
   ``PlaywrightCrawler`` against YouTube search result pages. Requires
   Playwright browsers to be installed (``playwright install firefox``).
3. **Mock** — deterministic offline fixtures so the pipeline is always
   runnable and testable.

Each provider returns the same item dict shape, so the engine does not care
which one produced the data.
"""

from __future__ import annotations

import json
import os
import re
import time
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Any

YOUTUBE_SEARCH = "https://www.youtube.com/results?search_query={query}"
APIFY_YOUTUBE_ACTOR = "streamers/youtube-scraper"

_VID_RE = re.compile(r'"videoId":"([A-Za-z0-9_-]{11})"')
_TITLE_RE = re.compile(r'"title":\{"runs":\[\{"text":"([^"]+)"')
_CHANNEL_RE = re.compile(r'"ownerText":\{"runs":\[\{"text":"([^"]+)"')
_VIEW_RE = re.compile(r'"viewCountText":\{"simpleText":"([^"]+)"')
_LENGTH_RE = re.compile(r'"lengthText":\{"accessibility":\{"accessibilityData":\{"label":"([^"]+)"')
_PUBLISHED_RE = re.compile(r'"publishedTimeText":\{"simpleText":"([^"]+)"')

_MOCK_POOL = [
    ("مولانا غزل", "غزل شماره ۱۲۳ — از دیوان شمس", "کانال عرفان و مولانا", "شریفی"),
    ("رومی شعر", "ای جان جهان دفتر عشق", "آوای شعر و نغمه", "صنایع دستی"),
    ("مولانا غزل", "شنیدن پاسخ چنگ غم و کوکبه", "نغمه‌سرای مولانا", "هنر و عرفان"),
    ("رومی شعر", "بشنو از نی چون حکایت می‌کند", "صوت مولانا", "موسیقی سنتی"),
    ("مولانا غزل", "در هوایت بی‌قرارم روز و شب", "عاشقانه‌ها", "عرفان کلاسیک"),
]


def _now() -> str:
    return datetime.now(timezone.utc).isoformat()


def _parse_views(raw: str | None) -> int:
    if not raw:
        return 0
    raw = raw.replace(",", "").replace(" ", "").strip()
    m = re.search(r"([\d.]+)\s*([KMB]?)", raw, re.I)
    if not m:
        return 0
    try:
        value = float(m.group(1))
    except ValueError:
        return 0
    suffix = (m.group(2) or "").upper()
    mult = {"": 1, "K": 1_000, "M": 1_000_000, "B": 1_000_000_000}.get(suffix, 1)
    return int(value * mult)


def _make_item(keyword: str, title: str, channel: str, video_id: str = "",
               url: str = "", views: int = 0, duration: str = "",
               published: str = "", source: str = "") -> dict[str, Any]:
    return {
        "id": f"disc_{abs(hash((keyword, video_id or title))) % (10 ** 10):010d}",
        "keyword": keyword,
        "title": title,
        "channel": channel,
        "channel_id": "",
        "video_id": video_id,
        "url": url or (f"https://www.youtube.com/watch?v={video_id}" if video_id else ""),
        "views": views,
        "likes": 0,
        "duration": duration,
        "published_at": published,
        "description": "",
        "source": source,
        "discovered_at": _now(),
    }


# ---------------------------------------------------------------------------
# Provider 1 — Apify
# ---------------------------------------------------------------------------

def _discover_apify(keywords: list[str], max_results: int) -> tuple[list[dict], str]:
    """Call the Apify YouTube scraper Actor. Returns (items, status)."""
    import requests

    token = os.environ.get("APIFY_TOKEN", "").strip()
    if not token:
        return [], "no-token"

    items: list[dict[str, Any]] = []
    for keyword in keywords:
        payload = {
            "startUrls": [{"url": YOUTUBE_SEARCH.format(query=keyword.replace(" ", "+"))}],
            "maxItems": max_results,
            "searchMode": "keywords",
            "keywords": keyword,
        }
        try:
            run = requests.post(
                f"https://api.apify.com/v2/acts/{APIFY_YOUTUBE_ACTOR}/runs?token={token}",
                json=payload, timeout=90,
            )
            if run.status_code >= 400:
                continue
            run_data = run.json().get("data", {})
            dataset_id = run_data.get("defaultDatasetId")
            if not dataset_id:
                continue
            ds = requests.get(
                f"https://api.apify.com/v2/datasets/{dataset_id}/items?token={token}",
                timeout=60,
            )
            if ds.status_code >= 400:
                continue
            for row in ds.json():
                title = row.get("title") or ""
                vid = row.get("videoId") or row.get("id") or ""
                items.append(_make_item(
                    keyword=keyword, title=title,
                    channel=row.get("channelName") or row.get("author") or "",
                    video_id=vid, url=row.get("url") or row.get("videoUrl") or "",
                    views=int(row.get("viewCount") or 0),
                    duration=str(row.get("duration") or ""),
                    published=str(row.get("publishedAt") or row.get("uploadDate") or ""),
                    source="apify",
                ))
        except Exception as exc:  # noqa: BLE001 — fall through to next provider
            return items, f"error: {type(exc).__name__}"
    return items, "ok" if items else "empty"


# ---------------------------------------------------------------------------
# Provider 2 — Crawlee + Playwright (local)
# ---------------------------------------------------------------------------

def _discover_crawlee(keywords: list[str], max_results: int,
                      out_dir: Path) -> tuple[list[dict], str]:
    """Scrape YouTube search pages locally with Crawlee's PlaywrightCrawler."""
    try:
        from crawlee.crawlers import PlaywrightCrawler
    except Exception as exc:  # noqa: BLE001
        return [], f"crawlee-unavailable: {type(exc).__name__}: {str(exc)[:160]}"

    items: list[dict[str, Any]] = []

    async def _crawl() -> None:
        crawler = PlaywrightCrawler(
            max_requests_per_crawl=max(4, len(keywords) * 2),
            headless=True,
            browser_type="firefox",
            navigation_timeout=timedelta(seconds=45),
            request_handler_timeout=timedelta(seconds=120),
            goto_options={"wait_until": "domcontentloaded"},
        )

        @crawler.router.default_handler
        async def default_handler(context) -> None:  # type: ignore[no-untyped-def]
            keyword = context.request.url.split("search_query=")[-1].replace("+", " ")
            await context.page.wait_for_load_state("domcontentloaded")
            # YouTube renders results client-side; wait for the video list to hydrate.
            try:
                await context.page.wait_for_selector("ytd-video-renderer", timeout=20000)
            except Exception:  # noqa: BLE001
                await context.page.wait_for_timeout(5000)
            html = await context.page.content()
            vids = _VID_RE.findall(html)
            titles = _TITLE_RE.findall(html)
            channels = _CHANNEL_RE.findall(html)
            views = _VIEW_RE.findall(html)
            lengths = _LENGTH_RE.findall(html)
            published = _PUBLISHED_RE.findall(html)
            for i, vid in enumerate(dict.fromkeys(vids)):
                if len(items) >= max_results * len(keywords):
                    break
                items.append(_make_item(
                    keyword=keyword,
                    title=titles[i] if i < len(titles) else f"ویدئو {vid}",
                    channel=channels[i] if i < len(channels) else "",
                    video_id=vid,
                    views=_parse_views(views[i] if i < len(views) else None),
                    duration=lengths[i] if i < len(lengths) else "",
                    published=published[i] if i < len(published) else "",
                    source="crawlee",
                ))
            await context.push_data({"keyword": keyword, "count": len(items)})

        start_urls = [YOUTUBE_SEARCH.format(query=k.replace(" ", "+")) for k in keywords]
        await crawler.run(start_urls)
        try:
            await crawler.export_data(str(out_dir / "crawlee_results.json"))
        except Exception:  # noqa: BLE001
            pass

    try:
        import asyncio
        asyncio.run(_crawl())
    except Exception as exc:  # noqa: BLE001
        return items, f"error: {type(exc).__name__}: {str(exc)[:200]}"
    return items, "ok" if items else "empty"


def _discover_crawlee_resilient(keywords: list[str], max_results: int,
                                out_dir: Path) -> tuple[list[dict], str]:
    """Crawlee discovery with a retry.

    YouTube search is client-side rendered and occasionally serves a page
    without results (consent wall, A/B bucket, transient hydration failure).
    A single empty page must not fail the whole factory run, so retry once
    with the keywords reversed and a short pause.
    """
    items, status = _discover_crawlee(keywords, max_results, out_dir)
    if items:
        return items, status

    time.sleep(3)
    retry_keywords = list(reversed(keywords))
    retry_items, retry_status = _discover_crawlee(retry_keywords, max_results, out_dir)
    if retry_items:
        for item in retry_items:
            item["keyword"] = keyword
        return retry_items, f"{status}->retry-ok"

    # Last resort: one keyword at a time — a long multi-word Persian query
    # often returns nothing while a short one works.
    for keyword in keywords:
        single, single_status = _discover_crawlee([keyword], max_results, out_dir)
        if single:
            return single, f"{status}->single-ok({single_status})"
    return items, status


# ---------------------------------------------------------------------------
# Provider 3 — Mock
# ---------------------------------------------------------------------------

def _discover_mock(keywords: list[str], max_results: int) -> tuple[list[dict], str]:
    items: list[dict[str, Any]] = []
    pool = list(_MOCK_POOL)
    for keyword in keywords:
        tokens = {t for t in keyword.split() if len(t) > 2}
        matches = [p for p in pool if p[0] == keyword]
        if not matches:
            # A multi-word query ("مولانا دیوان شمس غزل") shares a token with
            # the fixtures — match on any shared token instead of the exact
            # phrase, otherwise the mock provider returns nothing at all.
            matches = [
                p for p in pool
                if tokens & {t for t in p[0].split() if len(t) > 2}
            ] or pool
        for idx, (kw, title, channel, _tag) in enumerate(matches):
            if len(items) >= max_results * max(1, len(keywords)):
                break
            vid = f"mock{abs(hash((keyword, title))) % (10 ** 8):08d}"
            items.append(_make_item(
                keyword=keyword, title=title, channel=channel, video_id=vid,
                views=1000 + idx * 250, duration=f"{2 + idx}:3{idx}",
                published=f"{idx + 1} روز پیش", source="mock-fallback",
            ))
    return items[:max_results * max(1, len(keywords))], "ok"


# ---------------------------------------------------------------------------
# Entry point
# ---------------------------------------------------------------------------

def discover(keywords: list[str], max_results: int = 5, source: str = "auto",
             out_dir: Path | None = None) -> dict[str, Any]:
    """Run the discovery chain and return {items, count, source, provider_status}."""
    out = Path(out_dir) if out_dir else Path(".")
    out.mkdir(parents=True, exist_ok=True)
    provider_status: dict[str, Any] = {}
    items: list[dict[str, Any]] = []
    used = "mock"

    order = {
        "auto": ["apify", "crawlee", "mock"],
        "apify": ["apify"],
        "crawlee": ["crawlee", "mock"],
        "mock": ["mock"],
    }.get(source, ["apify", "crawlee", "mock"])

    for provider in order:
        if provider == "apify":
            items, status = _discover_apify(keywords, max_results)
        elif provider == "crawlee":
            items, status = _discover_crawlee_resilient(keywords, max_results, out)
        else:
            items, status = _discover_mock(keywords, max_results)
        provider_status[provider] = status
        if items:
            used = provider
            break

    try:
        (out / "discovery.json").write_text(
            json.dumps({"items": items, "source": used,
                        "provider_status": provider_status},
                       ensure_ascii=False, indent=2), encoding="utf-8")
    except OSError:
        pass

    return {
        "items": items[:max_results * max(1, len(keywords))],
        "count": len(items),
        "source": used,
        "provider_status": provider_status,
    }


def capability_probe() -> dict[str, Any]:
    """Report which discovery providers are usable right now."""
    import shutil
    import importlib.util

    has_token = bool(os.environ.get("APIFY_TOKEN", "").strip())
    has_crawlee = importlib.util.find_spec("crawlee") is not None
    has_playwright = importlib.util.find_spec("playwright") is not None
    browsers_dir = Path(os.environ.get("PLAYWRIGHT_BROWSERS_PATH",
                                      Path.home() / "AppData/Local/ms-playwright"))
    browsers = [p.name for p in browsers_dir.glob("*")] if browsers_dir.exists() else []
    return {
        "apify_token": has_token,
        "crawlee": has_crawlee,
        "playwright": has_playwright,
        "browsers": browsers,
        "ffmpeg": shutil.which("ffmpeg"),
    }
