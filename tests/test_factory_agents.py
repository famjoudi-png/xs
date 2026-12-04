"""Unit tests for the Molana video-factory agent helpers.

Covers the bugs found in the double-check pass:
* handoff parsing between pipeline stages (VIDEO_ID / AUDIO_PATH / ...),
* the ``source_ref`` split between discovery (``youtube:``) and content
  (``script:``) records,
* safe JSON parsing of a malformed stored script,
* the YouTube id extractor and the deterministic seed.
"""

from __future__ import annotations

import sys
from pathlib import Path

import pytest

SCRIPTS_DIR = Path(__file__).resolve().parents[1] / "Scripts"
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import factory_common  # noqa: E402
import run_factory  # noqa: E402


# --- factory_common -------------------------------------------------------

@pytest.mark.parametrize(
    "url,expected",
    [
        ("https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ"),
        ("https://youtu.be/dQw4w9WgXcQ", "dQw4w9WgXcQ"),
        ("https://www.youtube.com/shorts/dQw4w9WgXcQ", "dQw4w9WgXcQ"),
        ("https://music.youtube.com/watch?v=dQw4w9WgXcQ&list=PL123", "dQw4w9WgXcQ"),
        ("watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ"),
        ("watch?v=dQw4w9WgXcQ&t=42", "dQw4w9WgXcQ"),
        ("dQw4w9WgXcQ", "dQw4w9WgXcQ"),
        ("https://example.com/not-youtube", ""),
        ("", ""),
        (None, ""),
    ],
)
def test_extract_video_id(url, expected):
    assert factory_common.extract_video_id(url) == expected


def test_extract_video_id_never_returns_watch_prefix():
    # url.split("/")[-1] used to yield "watch?v=ID" and corrupt the handoff.
    assert "?" not in factory_common.extract_video_id(
        "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
    )


def test_safe_json_loads_tolerates_bad_payload():
    assert factory_common.safe_json_loads("not json", default={}) == {}
    assert factory_common.safe_json_loads("", default={"x": 1}) == {"x": 1}
    assert factory_common.safe_json_loads('```json\n{"a": 1}\n```') == {"a": 1}
    assert factory_common.safe_json_loads('{"a": 1}') == {"a": 1}
    assert factory_common.safe_json_loads(None, default=[]) == []


def test_stable_seed_is_deterministic_across_processes():
    # hash() is salted per process; stable_seed must not be.
    assert factory_common.stable_seed("content-abc") == factory_common.stable_seed("content-abc")
    assert factory_common.stable_seed("content-abc") != factory_common.stable_seed("content-xyz")


def test_audience_is_shared_constant():
    assert factory_common.AUDIENCE == "علاقه‌مندان به ادبیات کلاسیک ایرانی"


# --- run_factory handoff --------------------------------------------------

def test_declared_video_id_wins_over_url_parse():
    stdout = (
        "[Discovery]   • نمونه | https://youtube.com/watch?v=AAAAAAAAAAA\n"
        "[Discovery] VIDEO_ID=BBBBBBBBBBB\n"
    )
    assert run_factory._declared_video_id(stdout) == "BBBBBBBBBBB"


def test_declared_video_id_absent_returns_none():
    assert run_factory._declared_video_id("[Discovery] هیچ شناسه‌ای نیست") is None


def test_path_from_stdout_reads_agent_handoff_lines():
    stdout = "[Audio] AUDIO_PATH=C:/tmp/out/abc.mp3\n[Audio] تکمیل شد.\n"
    assert run_factory._path_from_stdout(stdout, "AUDIO_PATH") == "C:/tmp/out/abc.mp3"
    assert run_factory._path_from_stdout(stdout, "VIDEO_PATH") is None


def test_last_id_finds_32_hex_content_id():
    stdout = "[Content] ذخیره شد با شناسه: 0123456789abcdef0123456789abcdef\n"
    assert run_factory._last_id(stdout, "شناسه") == "0123456789abcdef0123456789abcdef"


def test_require_exits_when_id_missing():
    with pytest.raises(SystemExit) as exc:
        run_factory._require(None, "video_id", "discovery")
    assert exc.value.code == 3


def test_stage_args_builds_fresh_list_and_chains_paths():
    class Args:
        keywords = "مولانا غزل"
        style = "شعر و غزل"
        video_id = None
        content_id = "cid123"

    ctx = run_factory.PipelineContext(Args())
    ctx.audio_path = "C:/tmp/a.mp3"
    ctx.video_path = "C:/tmp/v.mp4"

    spec = ["--content-id", None, "--video-path", None, "--audio-path", None]
    stage_args = run_factory._stage_args("5 assembly", spec, ctx)
    assert stage_args == [
        "--content-id", "cid123",
        "--video-path", "C:/tmp/v.mp4",
        "--audio-path", "C:/tmp/a.mp3",
    ]
    # The global AGENTS table must never be mutated.
    assert spec == ["--content-id", None, "--video-path", None, "--audio-path", None]


def test_stage_args_uses_molana_style_for_audio_stage():
    class Args:
        keywords = "x"
        style = "شعر و غزل"
        video_id = None
        content_id = "cid"

    ctx = run_factory.PipelineContext(Args())
    stage_args = run_factory._stage_args(
        "3 audio", ["--content-id", None, "--style", "غزل مولانا"], ctx
    )
    assert stage_args[stage_args.index("--style") + 1] == "غزل مولانا"


def test_agents_table_declares_path_handoffs():
    table = {name: args for name, _script, args in run_factory.AGENTS}
    assert "--audio-path" in table["4 video"]
    assert "--video-path" in table["5 assembly"]
    assert "--audio-path" in table["5 assembly"]
    assert "--video-path" in table["6 publish"]


# --- source_ref separation ------------------------------------------------

def test_content_record_source_ref_does_not_collide_with_discovery():
    source = (SCRIPTS_DIR / "content_agent.py").read_text(encoding="utf-8")
    assert '"source_ref": f"script:{video_id}"' in source
    # The discovery record owns the "youtube:" prefix.
    assert '"source_ref": f"youtube:{video_id}"' not in source


def test_agents_lookup_the_raw_record_endpoint():
    for agent in ("audio_agent.py", "video_agent.py", "publish_agent.py"):
        text = (SCRIPTS_DIR / agent).read_text(encoding="utf-8")
        assert "/api/v1/knowledge/records/" in text
        # The normalized SOP endpoint drops the raw script payload.
        assert 'f"{FASTAPI_BASE}/api/v1/knowledge/{content_id}"' not in text


def test_no_agent_carries_a_corrupted_target_audience():
    for agent in ("discovery_agent.py", "content_agent.py", "audio_agent.py",
                  "video_agent.py", "assembly_agent.py", "publish_agent.py"):
        text = (SCRIPTS_DIR / agent).read_text(encoding="utf-8")
        assert "ضدان" not in text
        assert "Relationship" not in text
