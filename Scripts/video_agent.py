#!/usr/bin/env python3
"""
Video Agent — XStudio-AntiGravity YouTube Content Factory
=========================================================

مرحله ۴ کارخانه محتوای یوتوب: تولید محتوای بصری برای ویدیوی مولانا

ورودی:   اسکریپت + فایل صوتی
خروجی:  فایل ویدیو (visual) + متادیتا بصری

استفاده:
    python Scripts/video_agent.py --content-id <content_id> --audio-path <mp3_path>
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from datetime import datetime, timezone
from pathlib import Path

import requests

PROJECT_ROOT = Path(__file__).resolve().parent.parent
if str(PROJECT_ROOT) not in sys.path:
    sys.path.insert(0, str(PROJECT_ROOT))

sys.path.insert(0, str(Path(__file__).resolve().parent))
from media_render import MediaRenderError, render_persian_video  # noqa: E402
from factory_common import (  # noqa: E402
    AUDIENCE,
    probe_media_duration,
    safe_json_loads,
    stable_seed,
)

FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")


def _now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def get_content_item(content_id: str) -> dict | None:
    """Fetch the stored script record.

    ``GET /api/v1/knowledge/{id}`` answers with the *normalized* SOP shape,
    which drops the raw ``content`` payload of a capture record. The agents
    need the raw script, so use ``/api/v1/knowledge/records/{id}``.
    """
    try:
        resp = requests.get(
            f"{FASTAPI_BASE}/api/v1/knowledge/records/{content_id}", timeout=30
        )
        if resp.status_code == 404:
            print(f"[Video] رکورد محتوا یافت نشد: {content_id}", file=sys.stderr)
            return None
        resp.raise_for_status()
        data = resp.json()
        return data if isinstance(data, dict) else None
    except Exception as exc:  # noqa: BLE001
        print(f"[Video] دریافت محتوا شکست خورد: {exc}", file=sys.stderr)
        return None


def generate_video_plan(script_data: dict, style: str = "غزل مولانا") -> dict:
    """طرح تولید بصری بر اساس اسکریپت."""
    return {
        "visual_style": style or "cinematic_persian_poetry",
        "scenes": [
            {"time": "0-10s", "visual": "تصویر مولانا + متن قلاب"},
            {"time": "10-40s", "visual": "تایپوگرافی خوشنویسی فارسی + متن غزل"},
            {"time": "40-60s", "visual": "صفحهٔ دعوت به اقدام + لوگوی کانال"},
        ],
        "music_sync": True,
        "duration_estimate": script_data.get("duration_estimate", 60),
        "verse_reference": script_data.get("verse_reference", ""),
        "verse_source_url": script_data.get("verse_source_url", ""),
    }


def extract_verse_lines(script_data: dict, limit: int = 5) -> list[str]:
    """Pull the displayable Persian lines out of a content script.

    Tries the common field names used by the Content Agent and falls back to
    splitting the body on newlines / sentence boundaries.
    """
    candidates: list[str] = []
    for key in ("verse", "verses", "poem", "poem_lines", "lyrics", "lines"):
        value = script_data.get(key)
        if isinstance(value, list):
            candidates.extend(str(v) for v in value if v)
        elif isinstance(value, str) and value.strip():
            candidates.extend(value.splitlines())
    if not candidates:
        body = script_data.get("body") or script_data.get("content") or ""
        if isinstance(body, str):
            candidates = [ln.strip() for ln in body.splitlines() if ln.strip()]
    return candidates[:limit]


def script_title(script_data: dict) -> str:
    return script_data.get("title_suggested") or script_data.get("title") or "مولانا"


def store_video_result(content_id: str, video_path: str | None, plan: dict) -> str:
    payload = {
        "title": f"فایل ویدیو: {content_id}",
        "content": json.dumps(plan, ensure_ascii=False, indent=2),
        "source_type": "report",
        "source_ref": f"content:{content_id}",
        "metadata": {
            "operational": {
                "creator_agent": "video-agent",
                "created_date": _now_iso(),
                "version": "v1.0",
            },
            "knowledge": {
                "reusability_score": 0.5,
            },
            "contextual": {
                "business_goal": "تولید محتوای بصری مولانا برای کارخانه محتوای یوتوب",
                "target_audience": AUDIENCE,
                "target_platform": "youtube",
                "ai_model": "ffmpeg-render-typography",
                "funnel_layer": "video",
            },
            "governance": {
                "confidentiality_level": "Internal",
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
    parser = argparse.ArgumentParser(description="Video Agent for Molana content")
    parser.add_argument("--content-id", required=True, help="شناسه اسکریپت از Content Agent")
    parser.add_argument("--audio-path", default=None, help="مسیر فایل صوتی تولیدشده")
    parser.add_argument(
        "--duration",
        type=float,
        default=0.0,
        help="طول ویدیو (ثانیه). پیش‌فرض: هم‌طول فایل صوتی",
    )
    parser.add_argument(
        "--allow-missing-content",
        action="store_true",
        help="با نبود اسکریپت هم ادامه بده (پیش‌فرض: خطا و توقف)",
    )
    args = parser.parse_args()

    print(f"[Video] تولید محتوای بصری برای: {args.content_id}")

    content = get_content_item(args.content_id)
    script_data: dict = {}
    if content:
        # One malformed record must not abort the whole factory run.
        loaded = safe_json_loads(content.get("content", ""), default={})
        script_data = loaded if isinstance(loaded, dict) else {}
        print(f"[Video] اسکریپت یافت شد: {script_data.get('title_suggested', 'N/A')[:60]}")
    elif args.allow_missing_content:
        print("[Video] اسکریپت یافت نشد — ادامه با مقادیر پیش‌فرض", file=sys.stderr)
    else:
        print(
            f"[Video] خطا: اسکریپت {args.content_id} در Knowledge Store نیست. "
            "برای رندر بدون اسکریپت از --allow-missing-content استفاده کنید.",
            file=sys.stderr,
        )
        raise SystemExit(3)

    plan = generate_video_plan(script_data)
    print(f"[Video] طرح بصری تولید شد (به‌روزرسانی {len(plan['scenes'])} صحنه)")

    # رندر واقعی ویدیو با ffmpeg: گرادیان متحرک + تایپوگرافی فارسی
    video_path = PROJECT_ROOT / "outputs" / "video" / f"{args.content_id}.mp4"

    lines = extract_verse_lines(script_data)
    if not lines:
        lines = [
            "غزل مولانا — کارخانه محتوای یوتوب",
            "سنگها در سکوت می‌خوانند، ما نیز گوش می‌دهیم",
        ]

    # The assembly step muxes with -shortest, so a video shorter than the
    # audio would truncate the music. Derive the length from the real audio
    # file when it is available.
    duration_s = float(args.duration) if args.duration else 0.0
    if duration_s <= 0 and args.audio_path:
        probed = probe_media_duration(args.audio_path, default=0.0)
        if probed > 0:
            duration_s = probed
            print(f"[Video] مدت ویدیو از فایل صوتی: {duration_s:.1f}s")
    if duration_s <= 0:
        duration_s = max(
            30.0,
            min(180.0, float(script_data.get("duration_estimate") or 60.0)),
        )
        print(f"[Video] مدت ویدیو از تخمین اسکریپت: {duration_s:.1f}s")
    try:
        result = render_persian_video(
            video_path,
            lines=lines,
            duration_s=duration_s,
            title=script_title(script_data),
            footer="XStudio-AntiGravity · Video Factory",
        )
    except MediaRenderError as exc:
        print(f"[Video] شکست در تولید ویدیو: {exc}", file=sys.stderr)
        raise SystemExit(2)

    print(
        f"[Video] فایل ویدیو ساخته شد: {result.path} "
        f"({result.duration_s:.1f}s, {result.size_bytes} bytes)"
    )

    plan["render"] = result.as_dict()
    plan["display_lines"] = lines

    video_id = store_video_result(args.content_id, str(result.path), plan)
    print(f"[Video] ذخیره شد با شناسه: {video_id}")
    print(f"[Video] VIDEO_PATH={result.path}")
    print("\n[Video] تکمیل شد.")


if __name__ == "__main__":
    main()