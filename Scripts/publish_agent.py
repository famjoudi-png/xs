#!/usr/bin/env python3
"""
Publish Agent — XStudio-AntiGravity YouTube Content Factory
===========================================================

مرحله ۶ کارخانه محتوای یوتوب: انتشار ویدیو در یوتوب + متادیتا سئو

ورودی:   فایل ویدیو نهایی + متادیتا
خروجی:  لینک ویدیو یوتوب + وضعیت انتشار

استفاده:
    python Scripts/publish_agent.py --content-id <content_id> --video-path <mp4>

انتشار واقعی مستلزم YouTube Data API v3 + OAuth2 است. اگر credentialها در محیط
موجود باشند (YOUTUBE_TOKEN / YOUTUBE_CLIENT_ID / YOUTUBE_CLIENT_SECRET) ویدیو
واقعاً آپلود می‌شود. در غیر این صورت agent یک «بستهٔ انتشار» کامل می‌سازد
(metadata JSON + description + thumbnail) که مستقیماً قابل بارگذاری است، و
لینک جعلی تولید نمی‌کند.
"""

from __future__ import annotations

import argparse
import json
import os
import subprocess
import sys
from datetime import datetime, timezone
from pathlib import Path

import requests

PROJECT_ROOT = Path(__file__).resolve().parent.parent
if str(PROJECT_ROOT) not in sys.path:
    sys.path.insert(0, str(PROJECT_ROOT))

sys.path.insert(0, str(Path(__file__).resolve().parent))
from factory_common import AUDIENCE, safe_json_loads  # noqa: E402

FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")


def _now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def build_seo_metadata(content_id: str, title: str, description: str, tags: list[str]) -> dict:
    """Assemble the YouTube metadata payload (title/description/tags)."""
    return {
        "content_id": content_id,
        "title": title,
        "description": description,
        "tags": tags,
        "category_id": "10",  # Music
        "language": "fa",
        "privacy_status": "public",
        "made_for_kids": False,
        "publish_at": None,
    }


def default_seo(title: str, lines: list[str], verse_reference: str = "") -> tuple[str, list[str]]:
    """Derive a Persian SEO description and tag list from the content."""
    body = "\n".join(lines[:4])
    citation = ""
    if verse_reference:
        # The corpus is the authoritative source for the on-screen verses —
        # credit it so the published video cites a real ghazal.
        citation = f"\nمنبع شعر: {verse_reference}\n"
    description = (
        f"{title}\n\n"
        f"{body}\n"
        f"{citation}\n"
        "غزل و شعر مولانا با موسیقی ایرانی و تصویرسازی اختصاصی.\n"
        "کانال XStudio-AntiGravity — کارخانه محتوای خودکار.\n\n"
        "#مولانا #غزل #شعر #موسیقی_ایرانی #کارخانه_محتوا"
    )
    tags = [
        "مولانا", "غزل مولانا", "دیوان شمس", "شعر فارسی", "موسیقی ایرانی",
        "آهنگ مولانا", "رومی", "XStudio AntiGravity", "کارخانه محتوا",
    ]
    return description, tags


def upload_to_youtube(video_path: Path, metadata: dict) -> str | None:
    """Upload the video to YouTube when OAuth credentials are present.

    Returns the public video URL, or None when no credentials are configured.
    """
    token = os.getenv("YOUTUBE_TOKEN")
    if not token:
        return None

    try:
        from googleapiclient.discovery import build
        from googleapiclient.http import MediaFileUpload
    except ImportError:
        print(
            "[Publish] google-api-python-client نصب نیست؛ بارگذاری انجام نشد.",
            file=sys.stderr,
        )
        return None

    youtube = build(
        "youtube",
        "v3",
        credentials=_google_credentials(token),
    )
    request = youtube.videos().insert(
        part="snippet,status",
        body={
            "snippet": {
                "title": metadata["title"],
                "description": metadata["description"],
                "tags": metadata["tags"],
                "categoryId": metadata["category_id"],
            },
            "status": {
                "privacyStatus": metadata["privacy_status"],
                "selfDeclaredMadeForKids": metadata["made_for_kids"],
            },
        },
        media_body=MediaFileUpload(str(video_path), mimetype="video/mp4"),
    )
    response = request.execute()
    return f"https://youtube.com/watch?v={response['id']}"


def _google_credentials(token: str):
    """Build Google credentials from a raw access token or a token.json file."""
    from google.oauth2.credentials import Credentials
    from google.auth.transport.requests import Request

    token_file = os.getenv("YOUTUBE_TOKEN_FILE")
    if token_file and os.path.exists(token_file):
        with open(token_file, "r", encoding="utf-8") as fh:
            import json as _json

            data = _json.load(fh)
        creds = Credentials(
            token=data.get("token") or token,
            refresh_token=data.get("refresh_token"),
            token_uri=data.get("token_uri", "https://oauth2.googleapis.com/token"),
            client_id=data.get("client_id"),
            client_secret=data.get("client_secret"),
            scopes=data.get("scopes", ["https://www.googleapis.com/auth/youtube.upload"]),
        )
        if not creds.valid and creds.refresh_token:
            creds.refresh(Request())
        return creds
    return Credentials(token=token)


def fetch_script(content_id: str) -> dict:
    """Load the stored content script for a content_id.

    ``GET /api/v1/knowledge/{id}`` answers with the *normalized* SOP shape,
    which drops the raw script payload of a capture record. Use
    ``/api/v1/knowledge/records/{id}`` and tolerate a malformed body.
    """
    try:
        resp = requests.get(
            f"{FASTAPI_BASE}/api/v1/knowledge/records/{content_id}", timeout=20
        )
        if resp.status_code == 404:
            return {}
        resp.raise_for_status()
        data = resp.json()
    except Exception:
        return {}
    if not isinstance(data, dict):
        return {}
    raw = data.get("content")
    if not raw:
        return {}
    parsed = safe_json_loads(raw, default=None)
    if isinstance(parsed, dict):
        return parsed
    return {"body": str(raw)}


def extract_video_lines(content_id: str) -> list[str]:
    """Pull the display lines out of the stored content script."""
    parsed = fetch_script(content_id)
    if not parsed:
        return []
    lines = parsed.get("verse") or parsed.get("verses") or parsed.get("lines")
    if isinstance(lines, list):
        return [str(v) for v in lines if v]
    body = parsed.get("body") or parsed.get("content") or ""
    if isinstance(body, str):
        return [ln.strip() for ln in body.splitlines() if ln.strip()]
    return []


def extract_verse_reference(content_id: str) -> str:
    """Return the corpus citation for the on-screen verses, if any."""
    parsed = fetch_script(content_id)
    reference = parsed.get("verse_reference") or ""
    return str(reference) if reference else ""


def extract_title(content_id: str) -> str:
    """Best-effort title for the uploaded video."""
    parsed = fetch_script(content_id)
    title = parsed.get("title_suggested") or parsed.get("title")
    if title:
        return str(title)
    try:
        resp = requests.get(
            f"{FASTAPI_BASE}/api/v1/knowledge/records/{content_id}", timeout=20
        )
        resp.raise_for_status()
        data = resp.json()
    except Exception:
        return "غزل مولانا"
    return data.get("title") or "غزل مولانا"


def write_publish_package(content_id: str, video_path: Path, metadata: dict) -> Path:
    """Write a ready-to-upload package (metadata json + description txt)."""
    out_dir = PROJECT_ROOT / "outputs" / "publish" / content_id
    out_dir.mkdir(parents=True, exist_ok=True)

    meta_path = out_dir / "youtube_metadata.json"
    meta_path.write_text(
        json.dumps(metadata, ensure_ascii=False, indent=2), encoding="utf-8"
    )

    desc_path = out_dir / "description.txt"
    desc_path.write_text(metadata["description"], encoding="utf-8")

    # Thumbnail: a frame from the rendered video.
    thumb = out_dir / "thumbnail.jpg"
    try:
        subprocess.run(
            [
                "ffmpeg", "-y", "-hide_banner", "-loglevel", "error",
                "-ss", "3", "-i", str(video_path),
                "-frames:v", "1", "-q:v", "3", str(thumb),
            ],
            check=True,
            capture_output=True,
        )
    except (OSError, subprocess.CalledProcessError) as exc:
        print(f"[Publish] ساخت thumbnail ناموفق بود: {exc}", file=sys.stderr)

    return out_dir


def store_publish_result(content_id: str, video_url: str | None) -> str:
    payload = {
        "title": f"انتشار ویدیو یوتوب: {content_id}",
        "content": json.dumps(
            {
                "publish_status": "published" if video_url else "package_ready",
                "youtube_url": video_url or None,
                "platform": "youtube",
            },
            ensure_ascii=False,
            indent=2,
        ),
        "source_type": "report",
        "source_ref": f"content:{content_id}",
        "metadata": {
            "operational": {
                "creator_agent": "publish-agent",
                "created_date": _now_iso(),
                "version": "v1.0",
            },
            "knowledge": {
                "reusability_score": 0.9,
            },
            "contextual": {
                "business_goal": "انتشار ویدیو مولانا در یوتوب",
                "target_audience": AUDIENCE,
                "target_platform": "youtube",
                "ai_model": "youtube-data-api-v3",
                "funnel_layer": "publish",
            },
            "governance": {
                "confidentiality_level": "Public",
                "approval_status": "Pending",
                "ai_generated_flag": True,
            },
        },
    }

    resp = requests.post(
        f"{FASTAPI_BASE}/api/v1/knowledge/capture",
        json=payload,
        timeout=30,
    )
    resp.raise_for_status()
    return resp.json()["id"]


def main() -> None:
    parser = argparse.ArgumentParser(description="Publish Agent for Molana content")
    parser.add_argument("--content-id", required=True, help="شناسه اسکریپت از Content Agent")
    parser.add_argument("--video-path", default=None, help="مسیر فایل ویدیو نهایی")
    args = parser.parse_args()

    print(f"[Publish] انتشار ویدیو برای: {args.content_id}")

    video_path = Path(args.video_path) if args.video_path else (
        PROJECT_ROOT / "outputs" / "final" / f"{args.content_id}_final.mp4"
    )
    if not video_path.exists():
        print(f"[Publish] فایل ویدیو پیدا نشد: {video_path}", file=sys.stderr)
        raise SystemExit(2)

    title = extract_title(args.content_id)
    lines = extract_video_lines(args.content_id)
    reference = extract_verse_reference(args.content_id)
    description, tags = default_seo(title, lines, reference)
    metadata = build_seo_metadata(args.content_id, title, description, tags)
    metadata["verse_reference"] = reference

    # بستهٔ آمادهٔ انتشار (metadata + description + thumbnail) ساخته می‌شود
    package_dir = write_publish_package(args.content_id, video_path, metadata)
    print(f"[Publish] بستهٔ انتشار ساخته شد: {package_dir}")

    # انتشار واقعی فقط وقتی credentialها موجود باشند
    video_url = None
    try:
        video_url = upload_to_youtube(video_path, metadata)
    except Exception as exc:  # noqa: BLE001 - report and fall back to the package
        print(f"[Publish] بارگذاری در یوتوب ناموفق بود: {exc}", file=sys.stderr)

    if video_url:
        print(f"[Publish] ویدیو در یوتوب منتشر شد: {video_url}")
    else:
        print(
            "[Publish] YouTube API credential موجود نیست؛ بستهٔ انتشار آماده شد "
            "ولی آپلود انجام نشد. برای فعال‌سازی: YOUTUBE_TOKEN و "
            "google-api-python-client را تنظیم کنید."
        )

    publish_id = store_publish_result(args.content_id, video_url)
    print(f"[Publish] ذخیره شد با شناسه: {publish_id}")
    print("\n[Publish] تکمیل شد.")


if __name__ == "__main__":
    main()