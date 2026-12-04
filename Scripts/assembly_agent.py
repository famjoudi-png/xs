#!/usr/bin/env python3
"""
Assembly Agent — XStudio-AntiGravity YouTube Content Factory
=============================================================

مرحله ۵ کارخانه محتوای یوتوب: ترکیب و مونتاژ نهایی (video + audio + captions)

ورودی:   فایل ویدیو + فایل صوتی
خروجی:  فایل ویدیو نهایی آماده انتشار

استفاده:
    python Scripts/assembly_agent.py --content-id <content_id> --video-path <mp4> --audio-path <mp3>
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
from media_render import MediaRenderError, assemble_final  # noqa: E402
from factory_common import AUDIENCE, probe_media_duration  # noqa: E402

FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")


def _now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def store_assembly_result(content_id: str, final_path: str | None) -> str:
    payload = {
        "title": f"ویدیو نهایی آماده انتشار: {content_id}",
        "content": json.dumps(
            {
                "assembly_status": "assembled",
                "final_video_path": final_path,
                "components": ["video", "audio", "captions"],
            },
            ensure_ascii=False,
            indent=2,
        ),
        "source_type": "report",
        "source_ref": f"content:{content_id}",
        "metadata": {
            "operational": {
                "creator_agent": "assembly-agent",
                "created_date": _now_iso(),
                "version": "v1.0",
            },
            "knowledge": {
                "reusability_score": 0.4,
            },
            "contextual": {
                "business_goal": "ترکیب و مونتاژ ویدیوی مولانا برای کارخانه محتوای یوتوب",
                "target_audience": AUDIENCE,
                "target_platform": "youtube",
                "ai_model": "ffmpeg/assembly-local",
                "funnel_layer": "assembly",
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
    parser = argparse.ArgumentParser(description="Assembly Agent for Molana content")
    parser.add_argument("--content-id", required=True, help="شناسه اسکریپت از Content Agent")
    parser.add_argument("--video-path", default=None, help="مسیر فایل ویدیو")
    parser.add_argument("--audio-path", default=None, help="مسیر فایل صوتی")
    args = parser.parse_args()

    print(f"[Assembly] ترکیب نهایی برای: {args.content_id}")

    final_path = PROJECT_ROOT / "outputs" / "final" / f"{args.content_id}_final.mp4"

    video_path = Path(args.video_path) if args.video_path else (
        PROJECT_ROOT / "outputs" / "video" / f"{args.content_id}.mp4"
    )
    audio_path = Path(args.audio_path) if args.audio_path else (
        PROJECT_ROOT / "outputs" / "audio" / f"{args.content_id}.mp3"
    )

    if not video_path.exists():
        print(f"[Assembly] فایل ویدیو پیدا نشد: {video_path}", file=sys.stderr)
        raise SystemExit(2)
    if not audio_path.exists():
        print(f"[Assembly] فایل صوتی پیدا نشد: {audio_path}", file=sys.stderr)
        raise SystemExit(2)

    video_s = probe_media_duration(video_path, default=0.0)
    audio_s = probe_media_duration(audio_path, default=0.0)
    if video_s and audio_s and abs(video_s - audio_s) > 1.0:
        # assemble_final muxes with -shortest, so the longer track gets cut.
        print(
            f"[Assembly] هشدار: مدت ویدیو ({video_s:.1f}s) و صوت ({audio_s:.1f}s) "
            "برابر نیست — بخشی از فایل بلندتر بریده می‌شود.",
            file=sys.stderr,
        )

    try:
        result = assemble_final(video_path, audio_path, final_path)
    except MediaRenderError as exc:
        print(f"[Assembly] شکست در مونتاژ: {exc}", file=sys.stderr)
        raise SystemExit(2)

    print(
        f"[Assembly] فایل نهایی ساخته شد: {result.path} "
        f"({result.duration_s:.1f}s, {result.size_bytes} bytes)"
    )

    assembly_id = store_assembly_result(args.content_id, str(result.path))
    print(f"[Assembly] ذخیره شد با شناسه: {assembly_id}")
    print(f"[Assembly] FINAL_PATH={result.path}")
    print("\n[Assembly] تکمیل شد.")


if __name__ == "__main__":
    main()