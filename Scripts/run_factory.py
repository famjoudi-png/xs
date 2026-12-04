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
import os
import subprocess
import sys
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parent

AGENTS = [
    ("1 discovery", "discovery_agent.py", ["--keywords", None, "--max-results", "10"]),
    ("2 content", "content_agent.py", ["--video-id", None, "--style", "شعر و غزل"]),
    ("3 audio", "audio_agent.py", ["--content-id", None, "--style", "غزل مولانا"]),
    ("4 video", "video_agent.py", ["--content-id", None, "--audio-path", None]),
    ("5 assembly", "assembly_agent.py", ["--content-id", None, "--video-path", None, "--audio-path", None]),
    ("6 publish", "publish_agent.py", ["--content-id", None, "--video-path", None]),
]


def run_agent(name: str, script: str, args: list[str]) -> tuple[int, str]:
    """Run one pipeline stage. Returns (exit_code, stdout)."""
    print(f"\n{'='*60}")
    print(f"▶ مرحله {name}: {script}")
    print(f"{'='*60}\n")
    cmd = [sys.executable, str(SCRIPTS_DIR / script)] + [a for a in args if a is not None]
    # Force UTF-8 on both ends of the pipe: a parent with a cp1252 console
    # otherwise makes the child die with UnicodeEncodeError on Persian text.
    env = dict(os.environ)
    env["PYTHONIOENCODING"] = "utf-8"
    env["PYTHONUTF8"] = "1"
    result = subprocess.run(
        cmd,
        cwd=SCRIPTS_DIR.parent,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        env=env,
    )
    print(result.stdout)
    if result.stderr:
        print("STDERR:", result.stderr, file=sys.stderr)
    return result.returncode, result.stdout


def _path_from_stdout(stdout: str, label: str) -> str | None:
    """Read a machine-readable ``LABEL=<path>`` line out of a stage's stdout."""
    for line in (stdout or "").splitlines():
        if f"{label}=" in line:
            value = line.split(f"{label}=", 1)[1].strip().strip(",;()[]\"'")
            if value:
                return value
    return None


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


class PipelineContext:
    """Values handed from one stage to the next."""

    def __init__(self, args: argparse.Namespace) -> None:
        self.args = args
        self.video_id: str | None = args.video_id
        self.content_id: str | None = args.content_id
        self.audio_path: str | None = None
        self.video_path: str | None = None
        self.final_path: str | None = None


def _stage_args(name: str, cmd_args: list[str], ctx: PipelineContext) -> list[str]:
    """Build the argument list for one stage (always a fresh list)."""
    stage_args = list(cmd_args)
    if "--keywords" in stage_args:
        stage_args[stage_args.index("--keywords") + 1] = ctx.args.keywords
    if "--video-id" in stage_args:
        stage_args[stage_args.index("--video-id") + 1] = ctx.video_id or ""
    if "--content-id" in stage_args:
        stage_args[stage_args.index("--content-id") + 1] = ctx.content_id or ""
    if "--audio-path" in stage_args:
        stage_args[stage_args.index("--audio-path") + 1] = ctx.audio_path or ""
    if "--video-path" in stage_args:
        stage_args[stage_args.index("--video-path") + 1] = ctx.video_path or ""
    if "--style" in stage_args:
        style_flag = stage_args.index("--style") + 1
        if name.startswith("3 "):
            stage_args[style_flag] = "غزل مولانا"
        else:
            stage_args[style_flag] = ctx.args.style
    return stage_args


def _run_stages(stages, ctx: PipelineContext) -> None:
    """Run the given stages in order, chaining ids and paths between them."""
    for name, script, cmd_args in stages:
        stage_args = _stage_args(name, cmd_args, ctx)
        exit_code, stdout = run_agent(name, script, stage_args)
        if exit_code != 0:
            print(f"[Pipeline] شکست در مرحله {name} (exit {exit_code})")
            sys.exit(exit_code)

        if name.startswith("1 "):
            # Prefer the explicit VIDEO_ID handoff; fall back to parsing the URL.
            # Never reuse a knowledge-record uuid here: Content looks records up
            # by "youtube:<video_id>", so a uuid silently finds nothing.
            ctx.video_id = _declared_video_id(stdout) or _youtube_id(stdout)
            ctx.video_id = _require(ctx.video_id, "video_id", "discovery")
            print(f"[Pipeline] video_id مرحله بعد: {ctx.video_id}")
        elif name.startswith("2 "):
            ctx.content_id = _last_id(stdout, "شناسه")
            ctx.content_id = _require(ctx.content_id, "content_id", "content")
            print(f"[Pipeline] content_id مرحله بعد: {ctx.content_id}")
        elif name.startswith("3 "):
            ctx.audio_path = _path_from_stdout(stdout, "AUDIO_PATH")
        elif name.startswith("4 "):
            ctx.video_path = _path_from_stdout(stdout, "VIDEO_PATH")
        elif name.startswith("5 "):
            ctx.final_path = _path_from_stdout(stdout, "FINAL_PATH")


def _report(ctx: PipelineContext) -> None:
    print("\n[Pipeline] تمام مراحل با موفقیت تکمیل شد.")
    if ctx.content_id:
        print(f"[Pipeline] شناسه محتوای نهایی: {ctx.content_id}")
    if ctx.final_path:
        print(f"[Pipeline] فایل نهایی: {ctx.final_path}")


def main() -> None:
    parser = argparse.ArgumentParser(description="YouTube Content Factory Pipeline")
    parser.add_argument("--keywords", default="مولانا غزل,رومی شعر", help="کلمات کلیدی برای Discovery")
    parser.add_argument("--video-id", default=None, help="شناسه ویدیوی یوتوب برای شروع از مرحله ۲")
    parser.add_argument("--content-id", default=None, help="شناسه محتوای ذخیره‌شده برای شروع از مرحله ۳+")
    parser.add_argument("--style", default="شعر و غزل", help="سبک تولید محتوا")
    args = parser.parse_args()

    ctx = PipelineContext(args)

    # اگر content_id داده شده باشد، از مرحله ۳ شروع می‌کنیم
    if args.content_id:
        print(f"[Pipeline] شروع از مرحله ۳ با content_id: {args.content_id}")
        _run_stages(AGENTS[2:], ctx)
        _report(ctx)
        return

    if args.video_id:
        print(f"[Pipeline] شروع از مرحله ۲ با video_id: {args.video_id}")
        _run_stages(AGENTS[1:], ctx)
        _report(ctx)
        return

    # اجرای کامل از مرحله ۱ — مراحل به‌صورت زنجیره‌ای به هم وصل می‌شوند:
    # Discovery → video_id → Content → content_id → Audio/Video/Assembly/Publish
    print("[Pipeline] شروع کامل لوله تولید یوتوب مولانا")
    _run_stages(AGENTS, ctx)
    _report(ctx)


if __name__ == "__main__":
    main()