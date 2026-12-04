#!/usr/bin/env python3
"""
Content Agent — XStudio-AntiGravity YouTube Content Factory
=============================================================

مرحله ۲ کارخانه محتوای یوتوب: تولید اسکریپت ویدیوی مولانا/رومی
از ایده‌های کشف‌شده در Knowledge Store.

ورودی:   ایده‌های ویدیویی (title/description از Discovery Agent)
خروجی:  اسکریپت کامل ویدیو (hook, body, call-to-action, متادیتا سئو)

استفاده:
    python Scripts/content_agent.py --video-id <youtube_video_id> --style "شعر و غزل"

پیش‌نیازها:
    1. FastAPI X OS Service در حال اجرا (پورت ۸۰۰۰)
    2. Ollama فعال (مدل hermes3:3b)
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
from pathlib import Path
from datetime import datetime, timezone

import requests

sys.path.insert(0, str(Path(__file__).resolve().parent))
from factory_common import AUDIENCE  # noqa: E402

PROJECT_ROOT = Path(__file__).resolve().parent.parent
if str(PROJECT_ROOT) not in sys.path:
    sys.path.insert(0, str(PROJECT_ROOT))

OLLAMA_BASE = os.getenv("OLLAMA_BASE", "http://localhost:11434")
OLLAMA_MODEL = os.getenv("OLLAMA_MODEL", "hermes3:3b")
FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")
OLLAMA_TIMEOUT = int(os.getenv("OLLAMA_TIMEOUT", "300"))
# The 6 GB GTX 1060 cannot allocate the default KV cache (a 2.9 GB CUDA
# buffer) and the request dies with HTTP 500. 4096 keeps the prompt plus the
# script comfortably in range while fitting in VRAM.
OLLAMA_NUM_CTX = int(os.getenv("OLLAMA_NUM_CTX", "4096"))


def _now_iso() -> str:
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def get_discovery_item(video_id: str) -> dict | None:
    """Find the discovery record in the Knowledge Store by its source_ref.

    ``GET /api/v1/knowledge/records`` ignores the ``query`` parameter and always
    answers with ``{"records": [...]}`` — so matching ``source_ref`` has to
    happen here, otherwise the lookup silently returns an unrelated record.
    """
    want_ref = f"youtube:{video_id}"
    try:
        resp = requests.get(
            f"{FASTAPI_BASE}/api/v1/knowledge/records",
            params={"limit": 200},
            timeout=30,
        )
        resp.raise_for_status()
        data = resp.json()
        if isinstance(data, list):
            records = data
        else:
            records = data.get("records") or data.get("results") or []
        for record in records:
            if isinstance(record, dict) and record.get("source_ref") == want_ref:
                return record
        print(
            f"[Content] رکورد کشف با source_ref={want_ref} یافت نشد",
            file=sys.stderr,
        )
        return None
    except Exception as exc:  # noqa: BLE001
        print(f"[Content] جستجوی Knowledge Store شکست خورد: {exc}", file=sys.stderr)
        return None


def _extract_bare_json_fields(content: str) -> dict | None:
    """Parse a JSON-object body that is missing its outer braces.

    Local models often emit the fields of a JSON object without the wrapping
    ``{`` / ``}`` (e.g. ``"hook": "...", "verse": [...]``). Wrapping the text
    in braces before parsing recovers the intended structure.
    """
    text = content.strip()
    if not text:
        return None
    # Strip a markdown code fence if present.
    if text.startswith("```"):
        text = re.sub(r"^```[a-zA-Z]*\s*", "", text)
        text = re.sub(r"\s*```$", "", text).strip()
    if not text.startswith("{"):
        text = "{" + text
    if not text.endswith("}"):
        # Trim a trailing incomplete fragment, then close the object.
        text = text.rstrip().rstrip(",") + "}"
    try:
        parsed = json.loads(text)
    except json.JSONDecodeError:
        # Salvage: try again with trailing commas removed inside arrays.
        try:
            parsed = json.loads(re.sub(r",\s*([}\]])", r"\1", text))
        except json.JSONDecodeError:
            return None
    return parsed if isinstance(parsed, dict) else None


def _escape_newlines_inside_strings(blob: str) -> str:
    """Escape raw newlines only *inside* JSON string literals.

    A blanket ``blob.replace("\\n", "\\\\n")`` also rewrites the structural
    whitespace between fields, which corrupts pretty-printed JSON instead of
    repairing it.
    """
    out: list[str] = []
    in_string = False
    escaped = False
    for ch in blob:
        if escaped:
            out.append(ch)
            escaped = False
            continue
        if ch == "\\" and in_string:
            out.append(ch)
            escaped = True
            continue
        if ch == '"':
            in_string = not in_string
            out.append(ch)
            continue
        if in_string and ch == "\n":
            out.append("\\n")
            continue
        if in_string and ch == "\t":
            out.append("\\t")
            continue
        out.append(ch)
    return "".join(out)


def _extract_json_blob(content: str) -> dict | None:
    """Pull a JSON object out of a model response, tolerating prose around it."""
    depth = 0
    start = -1
    in_string = False
    escape = False
    for i, ch in enumerate(content):
        if escape:
            escape = False
            continue
        if ch == "\\":
            escape = True
            continue
        if ch == '"':
            in_string = not in_string
            continue
        if in_string:
            continue
        if ch == "{":
            if depth == 0:
                start = i
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0 and start >= 0:
                blob = content[start:i + 1]
                try:
                    return json.loads(blob)
                except json.JSONDecodeError:
                    try:
                        return json.loads(_escape_newlines_inside_strings(blob))
                    except json.JSONDecodeError:
                        start = -1
    return None


def _extract_yamlish(content: str) -> dict | None:
    """Parse a ``key: value`` / ``key:\n  - item`` style response.

    Local models frequently answer with YAML even when JSON is requested.
    """
    result: dict = {}
    current_key: str | None = None
    for raw_line in content.splitlines():
        line = raw_line.rstrip()
        if not line.strip() or line.strip().startswith("#"):
            continue
        if line[:1] not in (" ", "\t") and ":" in line:
            key, _, value = line.partition(":")
            key = key.strip().strip('"\'')
            value = value.strip()
            current_key = key
            if value.startswith("[") and value.endswith("]"):
                try:
                    result[key] = json.loads(value)
                except json.JSONDecodeError:
                    result[key] = [v.strip().strip('"\'') for v in value[1:-1].split(",") if v.strip()]
                current_key = None
            elif value:
                result[key] = value.strip('"\'')
                current_key = None
            else:
                result[key] = []
        elif current_key and line.strip().startswith("-"):
            item = line.strip()[1:].strip().strip('"\'')
            bucket = result.setdefault(current_key, [])
            if isinstance(bucket, list):
                bucket.append(item)
    return result or None


def _split_verse_lines(body: str) -> list[str]:
    """Split a Persian body into candidate verse lines."""
    lines: list[str] = []
    for raw in body.splitlines():
        line = raw.strip().strip('-*• ').strip()
        line = re.sub(r"^\d+[.)]\s*", "", line)
        line = re.sub(r"^\d+\s*ثانیه[:：]?\s*", "", line)
        if not line or len(line) < 12:
            continue
        if line.endswith(("...", "…")) or line.startswith(("(", "[")):
            continue
        lines.append(line)
    return lines


def parse_script_response(content: str, video_title: str) -> dict:
    """Turn a raw model response into a structured script.

    Handles JSON, YAML-ish output, and plain prose, and always produces the
    keys the downstream video agent needs (including a ``verse`` list).
    """
    data = _extract_json_blob(content)
    if data is None:
        data = _extract_bare_json_fields(content)
    if data is None:
        data = _extract_yamlish(content)

    if not isinstance(data, dict):
        data = {}

    body = str(data.get("body") or "").strip()
    hook = str(data.get("hook") or "").strip()
    cta = str(data.get("cta") or "").strip()

    if not body and not hook:
        # Prose fallback: treat the whole response as the body.
        body = content.strip()
        hook = content.strip()[:200]
        cta = "لایک و اشتراک بگذارید"

    verse = data.get("verse") or data.get("verses") or data.get("lyrics")
    if isinstance(verse, str):
        verse = [ln.strip() for ln in verse.splitlines() if ln.strip()]
    if not isinstance(verse, list) or not verse:
        verse = _split_verse_lines(body) or _split_verse_lines(content)
    verse = [str(v).strip() for v in verse if str(v).strip()][:8]

    tags = data.get("tags")
    if isinstance(tags, str):
        tags = [t.strip() for t in tags.split(",") if t.strip()]
    if not isinstance(tags, list) or not tags:
        tags = ["مولانا", "رومی", "غزل", "شعر فارسی"]

    try:
        duration_estimate = int(data.get("duration_estimate") or 60)
    except (TypeError, ValueError):
        duration_estimate = 60

    # The curated corpus is authoritative for the on-screen verses — the model
    # must never be trusted to invent poetry.
    corpus_ghazal = pick_ghazal_from_corpus(f"{video_title} {body} {hook}")
    corpus_verse: list[str] = []
    if corpus_ghazal:
        limit = max(2, min(4, len(verse) or 4))
        corpus_verse = [ln.strip() for ln in corpus_ghazal.get("lines", []) if ln.strip()][:limit]
        verse = corpus_verse

    return {
        "hook": hook or body[:200],
        "body": body or content.strip(),
        "cta": cta or "لایک و اشتراک بگذارید",
        "title_suggested": clean_title(
            strip_internal_prefix(str(data.get("title_suggested") or video_title))
        ),
        "tags": [str(t) for t in tags][:12],
        "duration_estimate": duration_estimate,
        "verse": verse,
        "verse_source": "curated_corpus" if corpus_verse else "model",
        "verse_reference": (corpus_ghazal or {}).get("reference", ""),
        "verse_source_url": (corpus_ghazal or {}).get("source_url", ""),
        "verse_id": (corpus_ghazal or {}).get("id", ""),
    }

GHZAL_CORPUS_PATH = Path(__file__).parent / "data" / "molana_ghazals.json"


def load_ghazal_corpus() -> list[dict]:
    """Load the curated corpus of real Molana ghazal couplets."""
    try:
        with open(GHZAL_CORPUS_PATH, "r", encoding="utf-8") as fh:
            data = json.load(fh)
    except (OSError, json.JSONDecodeError):
        return []
    return data.get("ghazals", [])


def pick_ghazal_from_corpus(seed_text: str = "") -> dict | None:
    """Return the best-matching corpus ghazal (with its citation metadata)."""
    corpus = load_ghazal_corpus()
    if not corpus:
        return None
    seed = (seed_text or "").strip()
    scored = []
    for ghazal in corpus:
        haystack = " ".join(
            [ghazal.get("title", ""), ghazal.get("theme", ""), ghazal.get("first_hemistich", "")]
            + list(ghazal.get("lines", []))
        )
        overlap = sum(1 for token in seed.split() if token and token in haystack)
        scored.append((overlap, ghazal.get("id", ""), ghazal))
    scored.sort(key=lambda item: (-item[0], item[1]))
    return scored[0][2] if scored else None


def pick_verse_from_corpus(seed_text: str = "", limit: int = 4) -> list[str]:
    """Choose real Molana verse lines from the corpus.

    The corpus is the authoritative source for the on-screen verses; the LLM
    writes the narration, never the poetry itself. This avoids the model
    inventing verses that do not exist.
    """
    chosen = pick_ghazal_from_corpus(seed_text)
    if not chosen:
        return []
    lines = [ln.strip() for ln in chosen.get("lines", []) if ln.strip()]
    return lines[:limit]


def strip_internal_prefix(raw: str) -> str:
    """Remove the internal Discovery label before the title reaches YouTube.

    Discovery stores records as "یوتوب کشف: <title>" — that prefix is an
    internal bookkeeping label and must never appear in a published title.
    """
    title = (raw or "").strip()
    for prefix in ("یوتوب کشف:", "یوتوب کشف -", "یوتوب کشف —"):
        if title.startswith(prefix):
            title = title[len(prefix):].strip()
            break
    return title


def clean_title(raw: str) -> str:
    """Normalise a model-produced title (strip stray separators, cap length)."""
    title = (raw or "").strip()
    title = title.strip("-–—:،|")
    title = re.sub(r"\s*[:：]\s*", " — ", title)
    title = re.sub(r"\s+—\s+—\s+", " — ", title)
    title = re.sub(r"\s{2,}", " ", title).strip()
    if len(title) > 70:
        title = title[:70].rsplit(" ", 1)[0]
    return title or "غزل مولانا"

def generate_script(video_title: str, video_description: str, style: str = "شعر و غزل") -> dict:
    """
    تولید اسکریپت ویدیو با مدل hermes3:3b از طریق Ollama direct /api/chat.
    """
    system_prompt = (
        "تو یک نویسنده محتوای یوتوب حرفه‌ای درباره مولانا/رومی هستی. "
        "فقط و فقط JSON معتبر برگردان — بدون هیچ توضیح اضافه، بدون markdown. "
        "ساختار دقیق:\n"
        '{"hook": "...", "verse": ["بیت اول", "بیت دوم"], '
        '"body": "...", "cta": "...", "title_suggested": "...", '
        '"tags": ["تگ۱"], "duration_estimate": 60}\n'
        "قواعد: hook حداکثر ۲ جمله؛ verse بین ۲ تا ۴ بیت کوتاه فارسی از غزل مولانا؛ "
        "body یک پاراگراف کوتاه؛ tags بین ۵ تا ۸ تگ فارسی. "
        "محتوا کاملاً فارسی و عرفانی باشد."
    )

    user_prompt = (
        f"عنوان ویدیو: {video_title}\n"
        f"توضیحات منبع: {video_description}\n"
        f"سبک: {style}\n"
        "یک اسکریپت ویدیوی ۶۰ ثانیه‌ای درباره مولانا/رومی تولید کن. "
        "فقط JSON."
    )

    payload = {
        "model": OLLAMA_MODEL,
        "messages": [
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": user_prompt},
        ],
        "stream": False,
        "options": {
            "temperature": 0.6,
            "num_predict": 700,
            "num_ctx": OLLAMA_NUM_CTX,
        },
    }

    resp = requests.post(f"{OLLAMA_BASE}/api/chat", json=payload, timeout=OLLAMA_TIMEOUT)
    resp.raise_for_status()
    data = resp.json()
    content = data["message"]["content"]

    script_data = parse_script_response(content, video_title)

    return script_data


def store_content_result(video_id: str, script_data: dict, style: str) -> str:
    """ذخیره اسکریپت تولیدشده در Knowledge Store."""
    payload = {
        "title": f"اسکریپت ویدیو: {script_data.get('title_suggested', video_id)}",
        "content": json.dumps(script_data, ensure_ascii=False, indent=2),
        "source_type": "report",
        # Must NOT collide with the discovery record's "youtube:<video_id>" —
        # otherwise the Content lookup below can pick up its own script.
        "source_ref": f"script:{video_id}",
        "metadata": {
            "operational": {
                "creator_agent": "content-agent",
                "created_date": _now_iso(),
                "version": "v1.0",
            },
            "knowledge": {
                "reusability_score": 0.7,
            },
            "contextual": {
                "business_goal": "تولید اسکریپت ویدیوی مولانا برای کارخانه محتوای یوتوب",
                "target_audience": AUDIENCE,
                "target_platform": "youtube",
                "ai_model": OLLAMA_MODEL,
                "funnel_layer": "content",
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
    parser = argparse.ArgumentParser(description="YouTube Content Agent for Molana videos")
    parser.add_argument("--video-id", required=True, help="شناسه ویدیوی یوتوب منبع (از Discovery Agent)")
    parser.add_argument("--style", default="شعر و غزل", help="سبک تولید محتوا")
    args = parser.parse_args()

    print(f"[Content] شروع تولید اسکریپت برای ویدیو: {args.video_id}")

    # یافتن ایدة منبع در Knowledge Store
    source = get_discovery_item(args.video_id)
    if source:
        video_title = strip_internal_prefix(source.get("title", ""))
        video_description = source.get("content", "")
        print(f"[Content] ایدة منبع یافت شد: {video_title[:60]}")
    else:
        video_title = f"ویدیوی مولانا {args.video_id}"
        video_description = ""
        print(f"[Content] ایدة منبع یافت نشد — استفاده از عنوان پیش‌فرض")

    # تولید اسکریپت
    script_data = generate_script(video_title, video_description, style=args.style)
    print(f"[Content] اسکریپت تولید شد (طرحی: {script_data.get('title_suggested', 'N/A')})")

    # ذخیره در Knowledge Store
    content_id = store_content_result(args.video_id, script_data, style=args.style)
    print(f"[Content] ذخیره شد با شناسه: {content_id}")

    print("\n=== اسکریپت تولیدشده ===")
    print(f"Hook: {script_data.get('hook', '')[:120]}...")
    print(f"Body: {script_data.get('body', '')[:120]}...")
    print(f"CTA: {script_data.get('cta', '')}")
    print(f"Tags: {', '.join(script_data.get('tags', []))}")
    print(f"تخمین زمان: {script_data.get('duration_estimate', 60)} ثانیه")
    print("\n[Content] تکمیل شد.")


if __name__ == "__main__":
    main()