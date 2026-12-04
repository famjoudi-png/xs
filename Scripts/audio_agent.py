#!/usr/bin/env python3
"""
Audio/Music Agent — XStudio-AntiGravity YouTube Content Factory
===============================================================

مرحله ۳ کارخانه محتوای یوتوب: تولید موزیک/میلودی غزل مولانا

ورودی:   اسکریپت تولیدشده از Content Agent
خروجی:  فایل صوتی (melody/موزیک غزل) + متادیتا صوتی

استفاده:
    python Scripts/audio_agent.py --content-id <content_id> --style "غزل مولانا"

تولید صوتی با ffmpeg انجام می‌شود: لایه‌های سینوسی + tremolo/vibrato + reverb
با لحن غزل مولانا، بدون نیاز به API خارجی.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
import uuid
from datetime import datetime, timezone
from pathlib import Path

import requests

PROJECT_ROOT = Path(__file__).resolve().parent.parent
if str(PROJECT_ROOT) not in sys.path:
    sys.path.insert(0, str(PROJECT_ROOT))

sys.path.insert(0, str(Path(__file__).resolve().parent))
from media_render import MediaRenderError, render_ghazal_melody  # noqa: E402

FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")


def _now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def get_content_item(content_id: str) -> dict | None:
    """دریافت اسکریپت ذخیره‌شده از Knowledge Store."""
    try:
        resp = requests.get(f"{FASTAPI_BASE}/api/v1/knowledge/{content_id}", timeout=30)
        resp.raise_for_status()
        return resp.json()
    except Exception as exc:  # noqa: BLE001
        print(f"[Audio] دریافت محتوای {content_id} شکست خورد: {exc}", file=sys.stderr)
        return None


def generate_melody_prompt(script_data: dict, style: str = "غزل مولانا") -> str:
    """ساخت prompt تولید موزیک بر اساس اسکریپت."""
    title = script_data.get("title_suggested", "محتوا")
    body = script_data.get("body", "")[:300]
    return (
        f"تولید موزیک backgrounds برای ویدیوی 유튜 '{title}' با سبک {style}. "
        f"محتوای ویدیو: {body}. موزیک باید غم‌انگیز، معنوی و مناسب برای غزل مولانا باشد. "
        "ابزارهایuggested: نای، سنتور، تار، کمانچه. بدون vokal، instrumental."
    )


def store_audio_result(content_id: str, audio_path: str | None, melody_prompt: str) -> str:
    """ذخیره نتایج صوتی در Knowledge Store."""
    payload = {
        "title": f"فایل صوتی: {content_id}",
        "content": melody_prompt,
        "source_type": "report",
        "source_ref": f"content:{content_id}",
        "metadata": {
            "operational": {
                "creator_agent": "audio-agent",
                "created_date": _now_iso(),
                "version": "v1.0",
            },
            "knowledge": {
                "reusability_score": 0.6,
            },
            "contextual": {
                "business_goal": "تولید موزیک غزل مولانا برای کارخانه محتوای یوتوب",
                "target_audience": "ضدان Relationship با ادبیات کلاسیک ایرانی",
                "target_platform": "youtube",
                "ai_model": "ffmpeg-synth-molana",
                "funnel_layer": "audio",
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
    parser = argparse.ArgumentParser(description="Audio/Music Agent for Molana content")
    parser.add_argument("--content-id", required=True, help="شناسه اسکریپت از Content Agent")
    parser.add_argument("--style", default="غزل مولانا", help="سبک موزیک")
    parser.add_argument("--duration", type=float, default=30.0, help="طول موزیک (ثانیه)")
    args = parser.parse_args()

    print(f"[Audio] شروع تولید موزیک برای محتوای: {args.content_id}")

    content = get_content_item(args.content_id)
    if content:
        script_data = json.loads(content.get("content", "{}"))
        print(f"[Audio] اسکریپت یافت شد: {script_data.get('title_suggested', 'N/A')[:60]}")
    else:
        script_data = {}
        print(f"[Audio] اسکریپت یافت نشد — استفاده از مقادیر پیش‌فرض")

    melody_prompt = generate_melody_prompt(script_data, style=args.style)
    print(f"[Audio] melody prompt: {melody_prompt[:120]}...")

    # رندر واقعی موزیک/میلودی غزل با ffmpeg (بدون نیاز به API خارجی)
    audio_path = PROJECT_ROOT / "outputs" / "audio" / f"{args.content_id}.mp3"
    duration_s = float(args.duration) if args.duration else 30.0
    try:
        result = render_ghazal_melody(
            audio_path,
            duration_s=duration_s,
            style=args.style,
            seed=abs(hash(args.content_id)) % 997,
        )
    except MediaRenderError as exc:
        print(f"[Audio] شکست در تولید فایل صوتی: {exc}", file=sys.stderr)
        raise SystemExit(2)

    print(
        f"[Audio] فایل صوتی ساخته شد: {result.path} "
        f"({result.duration_s:.1f}s, {result.size_bytes} bytes)"
    )

    audio_id = store_audio_result(args.content_id, str(result.path), melody_prompt)
    print(f"[Audio] ذخیره شد با شناسه: {audio_id}")
    print(f"[Audio] AUDIO_PATH={result.path}")
    print("\n[Audio] تکمیل شد.")


if __name__ == "__main__":
    main()