"""Tests for the Persian title auto-fit logic in ``Scripts/media_render.py``.

A fixed drawtext font size pushed long Persian titles outside the video
frame (the text is centred, so it bled off both edges).  ``_fit_fontsize``
measures the rendered width and shrinks the font until the text fits.

The measurement itself needs ffmpeg, so it is stubbed here: the unit under
test is the shrink/verify loop, not ffmpeg's rasteriser.
"""

from __future__ import annotations

import sys
from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parents[1]
SCRIPTS_DIR = ROOT / "Scripts"
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import media_render  # noqa: E402


class _FakeMeasurer:
    """Records the requested font sizes and returns a proportional width."""

    def __init__(self, width_at_base: int, base_size: int = 54):
        self.width_at_base = width_at_base
        self.base_size = base_size
        self.calls: list[int] = []

    def __call__(self, text: str, font: str, fontsize: int, probe_dir: Path) -> int:
        self.calls.append(int(fontsize))
        return int(round(self.width_at_base * fontsize / self.base_size))


def test_short_text_keeps_base_size(monkeypatch, tmp_path):
    fake = _FakeMeasurer(width_at_base=200)
    monkeypatch.setattr(media_render, "_measure_text_px", fake)
    size = media_render._fit_fontsize("مولانا", "font.ttf", 54, 1140, tmp_path)
    assert size == 54
    assert fake.calls == [54]


def test_long_text_is_shrunk_to_fit(monkeypatch, tmp_path):
    fake = _FakeMeasurer(width_at_base=1500)
    monkeypatch.setattr(media_render, "_measure_text_px", fake)
    size = media_render._fit_fontsize("عنوان بلند فارسی", "font.ttf", 54, 1140, tmp_path)
    assert size < 54
    # 1500 * size / 54 must land inside the budget after the 0.98 safety factor.
    assert 1500 * size / 54 <= 1140


def test_text_that_cannot_fit_stops_at_minimum(monkeypatch, tmp_path):
    """Even an unshrinkable title keeps the minimum size (never 0 or negative)."""
    fake = _FakeMeasurer(width_at_base=3000)
    monkeypatch.setattr(media_render, "_measure_text_px", fake)
    size = media_render._fit_fontsize(
        "عنوان بسیار بلند", "font.ttf", 54, 1140, tmp_path, min_size=22
    )
    assert size == 22


def test_fit_never_exceeds_minimum_size(monkeypatch, tmp_path):
    monkeypatch.setattr(
        media_render, "_measure_text_px", lambda *a, **k: 100000
    )
    size = media_render._fit_fontsize(
        "متن بسیار بلند", "font.ttf", 54, 200, tmp_path, min_size=30
    )
    assert size == 30


def test_empty_text_is_untouched(monkeypatch, tmp_path):
    def boom(*args, **kwargs):  # pragma: no cover - must never be called
        raise AssertionError("empty text must not be measured")

    monkeypatch.setattr(media_render, "_measure_text_px", boom)
    assert media_render._fit_fontsize("", "font.ttf", 54, 1140, tmp_path) == 54
    assert media_render._fit_fontsize("   ", "font.ttf", 54, 1140, tmp_path) == 54


def test_measurement_failure_falls_back_to_base_size(monkeypatch, tmp_path):
    monkeypatch.setattr(media_render, "_measure_text_px", lambda *a, **k: 0)
    assert media_render._fit_fontsize("مولانا", "font.ttf", 54, 1140, tmp_path) == 54


@pytest.mark.skipif(
    media_render.shutil.which("ffmpeg") is None, reason="ffmpeg not installed"
)
def test_real_measurement_of_persian_title(tmp_path):
    """The real ffmpeg probe must report a plausible width for Persian text."""
    try:
        font = media_render.pick_font()
    except media_render.MediaRenderError:
        pytest.skip("no Persian-capable font on this machine")
    width = media_render._measure_text_px(
        "کز بخت یکی ماه رخی خوب درافتاد", font, 40, tmp_path
    )
    assert 200 < width < 2000
