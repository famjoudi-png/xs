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

FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")


def _now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def get_content_item(content_id: str) -> dict | None:
    try:
        resp = requests.get(f"{FASTAPI_BASE}/api/v1/knowledge/{content_id}", timeout=30)
        resp.raise_for_status()
        return resp.json()
    except Exception as exc:  # noqa: BLE001
        print(f"[Video] دریافت محتوا شکست خورد: {exc}", file=sys.stderr)
        return None


def generate_video_plan(script_data: dict, style: str = "م encontraron متن") -> dict:
    """طرح تولید بصری بر اساس اسکریپت."""
    return {
        "visual_style": "cinematic_persian_poetry",
        "scenes": [
            {"time": "0-10s", "visual": "تصویرMolana + متن hook"},
            {"time": "10-40s", "visual": "انیمیشن خط ایران + متن body"},
            {"time": "40-60s", "visual": " Screen CTA + ل لوگوی کانال"},
        ],
        "music_sync": True,
        "duration_estimate": script_data.get("duration_estimate", 60),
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
                "target_audience": "ضدان Relationship با ادبیات کلاسیک ایرانی",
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
    parser.add_argument("--duration", type=float, default=30.0, help="طول ویدیو (ثانیه)")
    args = parser.parse_args()

    print(f"[Video] تولید محتوای بصری برای: {args.content_id}")

    content = get_content_item(args.content_id)
    script_data = json.loads(content.get("content", "{}")) if content else {}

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

    duration_s = float(args.duration) if args.duration else 30.0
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