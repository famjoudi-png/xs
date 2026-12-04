# -*- coding: utf-8 -*-
"""Shared helpers for the Molana video factory agents.

Kept dependency-free (stdlib only) so every agent can import it without
pulling in requests / heavy stacks, and so unit tests stay fast.
"""
from __future__ import annotations

import hashlib
import json
import re
from urllib.parse import urlparse, parse_qs

# Single source of truth for the channel audience string.
AUDIENCE = "علاقه‌مندان به ادبیات کلاسیک ایرانی"

# YouTube ids are exactly 11 chars from this alphabet.
_YT_ID_RE = re.compile(r"^[A-Za-z0-9_-]{11}$")


def extract_video_id(url: str | None) -> str:
    """Return the canonical 11-char YouTube id from any YouTube URL form.

    Handles watch?v=..., youtu.be/..., /shorts/..., /embed/..., /live/...,
    music.youtube.com, URLs with extra query params, and bare ids.
    Returns "" when nothing valid can be extracted (never a wrong id).
    """
    if not url:
        return ""
    url = str(url).strip()
    if _YT_ID_RE.match(url):
        return url

    parsed = urlparse(url if "://" in url else "https://" + url.lstrip("/"))
    host = (parsed.netloc or "").lower().split(":")[0]
    path = parsed.path or ""

    if host.endswith("youtu.be"):
        candidate = path.strip("/").split("/")[0]
        return candidate if _YT_ID_RE.match(candidate) else ""

    # watch?v=ID (also covers music.youtube.com/watch)
    qs = parse_qs(parsed.query)
    if qs.get("v"):
        candidate = qs["v"][0]
        return candidate if _YT_ID_RE.match(candidate) else ""

    # /shorts/ID, /embed/ID, /live/ID, /v/ID
    parts = [p for p in path.split("/") if p]
    if len(parts) >= 2 and parts[0] in {"shorts", "embed", "live", "v"}:
        candidate = parts[1]
        return candidate if _YT_ID_RE.match(candidate) else ""

    return ""


def safe_json_loads(raw, default=None):
    """json.loads that tolerates non-str input, code fences and bad payloads."""
    if default is None:
        default = {}
    if isinstance(raw, (dict, list)):
        return raw
    if not isinstance(raw, str) or not raw.strip():
        return default
    text = raw.strip()
    if text.startswith("```"):
        text = re.sub(r"^```[a-zA-Z0-9_-]*\s*", "", text)
        text = re.sub(r"\s*```$", "", text)
    try:
        return json.loads(text)
    except (json.JSONDecodeError, ValueError, TypeError):
        match = re.search(r"\{.*\}", text, re.S)
        if match:
            try:
                return json.loads(match.group(0))
            except (json.JSONDecodeError, ValueError):
                return default
        return default


def stable_seed(text: str, modulo: int = 997) -> int:
    """Deterministic seed. Built-in hash() is salted per process -> unusable."""
    digest = hashlib.sha256((text or "").encode("utf-8")).hexdigest()
    return int(digest[:8], 16) % modulo


def clip_duration(count: int, minimum: float = 60.0, maximum: float = 240.0) -> float:
    return max(minimum, min(maximum, float(count) * 12.0))
