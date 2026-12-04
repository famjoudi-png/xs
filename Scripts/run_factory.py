#!/usr/bin/env python3
"""
YouTube Content Factory Pipeline — XStudio-AntiGravity
=========================================================

اجرای تمام ۶ مرحله کارخانه محتوای یوتوب به ترتیب:

  ۱. Discovery Agent  — استخراج ایده‌های ویدیویی از یوتوب (نیاز به APIFY_TOKEN)
  ۲. Content Agent    — تولید اسکریپت ویدیو (hermes3:3b via Ollama)
  ۳. Audio Agent      — رندر موزیک/میلودی غزل مولانا با ffmpeg
  ۴. Video Agent      — رندر ویدیوی تایپوگرافیک فارسی با ffmpeg
  ۵. Assembly Agent   — مونتاژ نهایی ویدیو + صوت (ffmpeg)
  ۶. Publish Agent    — انتشار در یوتوب + متادیتا سئو

اجرا:
    python Scripts/run_factory.py --keywords "مولانا غزل,رومی شعر" --style "شعر و غزل"
"""

from __future__ import annotations

import argparse
import subprocess
import sys
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parent

AGENTS = [
    ("1 discovery", "discovery_agent.py", ["--keywords", None, "--max-results", "10"]),
    ("2 content", "content_agent.py", ["--video-id", None, "--style", "شعر و غزل"]),
    ("3 audio", "audio_agent.py", ["--content-id", None, "--style", "غزل مولانا"]),
    ("4 video", "video_agent.py", ["--content-id", None]),
    ("5 assembly", "assembly_agent.py", ["--content-id", None]),
    ("6 publish", "publish_agent.py", ["--content-id", None]),
]


def run_agent(name: str, script: str, args: list[str]) -> tuple[int, str]:
    """Run one pipeline stage. Returns (exit_code, stdout)."""
    print(f"\n{'='*60}")
    print(f"▶ مرحله {name}: {script}")
    print(f"{'='*60}\n")
    cmd = [sys.executable, str(SCRIPTS_DIR / script)] + [a for a in args if a is not None]
    result = subprocess.run(cmd, cwd=SCRIPTS_DIR.parent, capture_output=True, text=True)
    print(result.stdout)
    if result.stderr:
        print("STDERR:", result.stderr, file=sys.stderr)
    return result.returncode, result.stdout


def _last_id(stdout: str, label: str) -> str | None:
    """Pull the last '<label>: <uuid>' identifier out of a stage's stdout."""
    found = None
    for line in stdout.splitlines():
        if label in line:
            for token in line.replace(":", " ").split():
                token = token.strip(",;()[]")
                if len(token) == 32 and all(c in "0123456789abcdef" for c in token.lower()):
                    found = token
    return found


def _youtube_id(stdout: str) -> str | None:
    """Pull a youtube video id (11 chars) out of a stage's stdout."""
    import re

    match = re.search(r"youtube\.com/watch\?v=([A-Za-z0-9_-]{6,})", stdout)
    return match.group(1) if match else None


def _declared_video_id(stdout: str) -> str | None:
    """Read the explicit ``VIDEO_ID=`` line Discovery emits for the next stage."""
    declared = None
    for line in stdout.splitlines():
        if "VIDEO_ID=" in line:
            candidate = line.split("VIDEO_ID=", 1)[1].strip().strip(",;()[]")
            if candidate:
                declared = candidate
    return declared


def _require(value: str | None, what: str, stage: str) -> str:
    """Fail loudly instead of chaining an empty id into the next agent."""
    if not value:
        print(
            f"[Pipeline] خطا: {what} از مرحله {stage} به دست نیامد؛ "
            "ادامه با شناسه خالی ممکن نیست.",
            file=sys.stderr,
        )
        sys.exit(3)
    return value


def main() -> None:
    parser = argparse.ArgumentParser(description="YouTube Content Factory Pipeline")
    parser.add_argument("--keywords", default="مولانا غزل,رومی شعر", help="کلمات کلیدی برای Discovery")
    parser.add_argument("--video-id", default=None, help="شناسه ویدیوی یوتوب برای شروع از مرحله ۲")
    parser.add_argument("--content-id", default=None, help="شناسه محتوای ذخیره‌شده برای شروع از مرحله ۳+")
    parser.add_argument("--style", default="شعر و غزل", help="سبک تولید محتوا")
    args = parser.parse_args()

    # اگر content_id داده شده باشد، از مرحله ۳ شروع می‌کنیم
    if args.content_id:
        print(f"[Pipeline] شروع از مرحله ۳ با content_id: {args.content_id}")
        for name, script, cmd_args in AGENTS[2:]:
            stage_args = list(cmd_args)
            stage_args[stage_args.index("--content-id") + 1] = args.content_id
            exit_code, _ = run_agent(name, script, stage_args)
            if exit_code != 0:
                print(f"[Pipeline] شکست در مرحله {name} (exit {exit_code})")
                sys.exit(exit_code)
        return

    if args.video_id:
        print(f"[Pipeline] شروع از مرحله ۲ با video_id: {args.video_id}")
        content_id = args.content_id
        for name, script, cmd_args in AGENTS[1:]:
            stage_args = list(cmd_args)
            if "--video-id" in stage_args:
                stage_args[stage_args.index("--video-id") + 1] = args.video_id
            elif "--content-id" in stage_args:
                stage_args[stage_args.index("--content-id") + 1] = content_id or ""
            exit_code, stdout = run_agent(name, script, stage_args)
            if exit_code != 0:
                print(f"[Pipeline] شکست در مرحله {name} (exit {exit_code})")
                sys.exit(exit_code)
            if name.startswith("2 "):
                content_id = _last_id(stdout, "شناسه") or content_id
                content_id = _require(content_id, "content_id", "content")
        return

    # اجرای کامل از مرحله ۱ — مراحل به‌صورت زنجیره‌ای به هم وصل می‌شوند:
    # Discovery → video_id → Content → content_id → Audio/Video/Assembly/Publish
    print("[Pipeline] شروع کامل لوله تولید یوتوب مولانا")

    video_id = None
    content_id = None

    for name, script, cmd_args in AGENTS:
        stage_args = list(cmd_args)
        if "--keywords" in stage_args:
            stage_args[stage_args.index("--keywords") + 1] = args.keywords
        if "--video-id" in stage_args:
            stage_args[stage_args.index("--video-id") + 1] = video_id or ""
        if "--content-id" in stage_args:
            stage_args[stage_args.index("--content-id") + 1] = content_id or ""
        if "--style" in stage_args:
            style_flag = stage_args.index("--style") + 1
            if name.startswith("3 "):
                stage_args[style_flag] = "غزل مولانا"
            else:
                stage_args[style_flag] = args.style

        exit_code, stdout = run_agent(name, script, stage_args)
        if exit_code != 0:
            print(f"[Pipeline] شکست در مرحله {name} (exit {exit_code})")
            sys.exit(exit_code)

        if name.startswith("1 "):
            # Prefer the explicit VIDEO_ID handoff; fall back to parsing the URL.
            # Never reuse a knowledge-record uuid here: Content looks records up
            # by "youtube:<video_id>", so a uuid silently finds nothing.
            video_id = _declared_video_id(stdout) or _youtube_id(stdout)
            video_id = _require(video_id, "video_id", "discovery")
            print(f"[Pipeline] video_id مرحله بعد: {video_id}")
        elif name.startswith("2 "):
            content_id = _last_id(stdout, "شناسه")
            content_id = _require(content_id, "content_id", "content")
            print(f"[Pipeline] content_id مرحله بعد: {content_id}")

    print("\n[Pipeline] تمام مراحل با موفقیت تکمیل شد.")
    if content_id:
        print(f"[Pipeline] شناسه محتوای نهایی: {content_id}")


if __name__ == "__main__":
    main()