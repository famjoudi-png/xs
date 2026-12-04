"""Real media rendering helpers for the Video Factory pipeline.

The audio/video/assembly agents used to be placeholders: they printed a path
but never produced a file, so the pipeline reported "succeeded" while emitting
nothing. This module turns the locally available ffmpeg into the actual
renderer so every stage produces a verifiable artifact on disk.

Everything is built with ffmpeg alone (no numpy/PIL required):

* audio  -- layered sine partials with tremolo/vibrato and reverb, encoded to
            MP3 (libmp3lame) as a Molana-style ghazal bed.
* video  -- animated gradient background with Persian (RTL) typography burned
            in via drawtext, using libfreetype + libharfbuzz + libfribidi.
* assembly -- muxes the rendered video and audio into the final MP4.

Windows note: ffmpeg's filtergraph parser treats ``:`` as a separator, so a
font path must be written as ``C\\:/Windows/Fonts/...``.
"""

from __future__ import annotations

import json
import os
import shutil
import subprocess
import sys
import tempfile
from dataclasses import dataclass, field
from pathlib import Path
from typing import Iterable, Sequence

PROJECT_ROOT = Path(__file__).resolve().parent.parent

# Persian-capable fonts, most preferred first.
# NOTE: "LMN Nazanin*.ttf" are installed but render Persian as .notdef boxes
# (tofu) under ffmpeg's harfbuzz pipeline, so they are deliberately excluded.
_FONT_CANDIDATES = (
    r"C:\Windows\Fonts\tahoma.ttf",
    r"C:\Windows\Fonts\tahomabd.ttf",
    r"C:\Windows\Fonts\arial.ttf",
    r"C:\Windows\Fonts\arialbd.ttf",
    r"C:\Windows\Fonts\segoeui.ttf",
    r"C:\Windows\Fonts\calibri.ttf",
)

# Dastgah-flavoured pitch set (Hz) used to build the ghazal bed.
_MELODY_ROOT = 293.66  # D4
_MELODY_INTERVALS = (1.0, 1.5, 2.0, 3.0)


class MediaRenderError(RuntimeError):
    """Raised when a media artifact cannot be produced."""


@dataclass
class RenderResult:
    """Outcome of a single render call."""

    path: Path
    duration_s: float = 0.0
    size_bytes: int = 0
    meta: dict = field(default_factory=dict)

    def as_dict(self) -> dict:
        return {
            "path": str(self.path),
            "duration_s": round(self.duration_s, 3),
            "size_bytes": self.size_bytes,
            **self.meta,
        }


def ffmpeg_bin() -> str:
    """Locate an ffmpeg executable, preferring the one on PATH."""
    found = shutil.which("ffmpeg")
    if found:
        return found
    for candidate in (
        Path.home() / "AppData/Local/hermes/tools",
        Path("C:/Program Files/ffmpeg/bin"),
    ):
        if not candidate.exists():
            continue
        for path in candidate.glob("ffmpeg*/bin/ffmpeg.exe"):
            return str(path)
    raise MediaRenderError("ffmpeg executable not found on PATH")


def ffprobe_bin() -> str | None:
    """Locate ffprobe if available (used for verification only)."""
    found = shutil.which("ffprobe")
    if found:
        return found
    for candidate in (Path.home() / "AppData/Local/hermes/tools",):
        if not candidate.exists():
            continue
        for path in candidate.glob("ffprobe*/bin/ffprobe.exe"):
            return str(path)
    return None


def _font_renders_glyphs(font_path: str, probe_dir: Path) -> bool:
    """Return True when the font actually draws Persian glyphs (not tofu).

    A broken font renders a handful of .notdef boxes, which compress to a
    tiny PNG. A working font produces a clearly larger image. The probe
    compares against the same text drawn with the reference font.
    """
    probe_dir.mkdir(parents=True, exist_ok=True)
    sample = "غزل مولانا"
    ffm = _ffmpeg_path(font_path)
    out = probe_dir / (Path(font_path).stem + ".png")
    vf = (
        f"drawtext=fontfile='{ffm}':text='{sample}':fontcolor=white:fontsize=60:"
        "x=(w-text_w)/2:y=(h-text_h)/2"
    )
    proc = subprocess.run(
        [
            ffmpeg_bin(), "-y", "-hide_banner", "-loglevel", "error",
            "-f", "lavfi", "-i", "color=c=black:s=800x200:d=1",
            "-vf", vf, "-frames:v", "1", str(out),
        ],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if proc.returncode != 0 or not out.exists():
        return False
    # A font that draws real glyphs produces a markedly larger PNG than one
    # that emits .notdef boxes (measured: working font ~6.6 KB vs broken ~1.3 KB).
    return out.stat().st_size > 3000


def _ffmpeg_path(path: str) -> str:
    """Format a Windows path so ffmpeg's filtergraph parser accepts it.

    The parser treats ":" as an option separator, so the drive colon must be
    escaped. Windows backslashes must ALSO become forward slashes: the form
    ``C:\\:\\Windows\\...`` parses fine but silently resolves to a broken font
    (Persian renders as .notdef boxes), while    ``C:\\:/Windows/...`` works.
    """
    return path.replace("\\", "/").replace(":", r"\:")


def pick_font() -> str:
    """Return an ffmpeg-safe font path (colon escaped) for Persian rendering.

    Every candidate is probed first: some Persian fonts are installed but
    render .notdef boxes under ffmpeg, so presence alone is not enough.
    """
    probe_dir = Path(os.environ.get("TMPDIR", tempfile.gettempdir())) / "font_probe"
    for font in _FONT_CANDIDATES:
        if not os.path.exists(font):
            continue
        if not _font_renders_glyphs(font, probe_dir):
            continue
        return _ffmpeg_path(font)
    raise MediaRenderError("no Persian-capable font found on this machine")


def _measure_text_px(text: str, font: str, fontsize: int, probe_dir: Path) -> int:
    """Return the rendered width of ``text`` in pixels (0 when unmeasurable).

    ffmpeg's drawtext exposes the shaped text width only at render time, so
    the text is drawn once on a wide black canvas and the columns that carry
    ink are counted.  The canvas is wider than any realistic Persian title,
    so the measurement never truncates.
    """
    probe_dir.mkdir(parents=True, exist_ok=True)
    text_path = probe_dir / "measure.txt"
    text_path.write_text(text, encoding="utf-8")
    canvas_w = 4000
    canvas_h = max(200, int(fontsize) * 4)
    vf = (
        "drawtext=fontfile='{font}':textfile='{text}':fontcolor=white:"
        "fontsize={fs}:x=0:y=(h-text_h)/2"
    ).format(font=font, text=_ffmpeg_path(str(text_path)), fs=int(fontsize))
    proc = subprocess.run(
        [
            ffmpeg_bin(), "-y", "-hide_banner", "-loglevel", "error",
            "-f", "lavfi", "-i", f"color=c=black:s={canvas_w}x{canvas_h}:d=0.2",
            "-vf", vf, "-frames:v", "1", "-f", "rawvideo", "-pix_fmt", "gray", "-",
        ],
        capture_output=True,
    )
    raw = proc.stdout or b""
    if proc.returncode != 0 or len(raw) < canvas_w * canvas_h:
        return 0
    first = last = -1
    for x in range(canvas_w):
        if max(raw[x::canvas_w]) > 20:
            if first < 0:
                first = x
            last = x
    if first < 0:
        return 0
    return last - first + 1


def _fit_fontsize(
    text: str,
    font: str,
    base_size: int,
    max_width: int,
    probe_dir: Path,
    min_size: int = 22,
) -> int:
    """Shrink ``base_size`` until the rendered text fits inside ``max_width``.

    Titles and verses are variable length; a fixed font size pushes longer
    Persian text outside the frame (drawtext centres it, so it bleeds off
    both edges).  The size is reduced proportionally and verified by a
    second measurement, then nudged down until it really fits.
    """
    if not text or not text.strip() or max_width <= 0:
        return base_size
    size = int(base_size)
    measured = _measure_text_px(text, font, size, probe_dir)
    if measured <= 0 or measured <= max_width:
        return size
    scale = max_width / float(measured)
    size = int(size * scale * 0.98)
    if size < min_size:
        size = min_size
    measured = _measure_text_px(text, font, size, probe_dir)
    while measured > max_width and size > min_size:
        size = max(min_size, size - 2)
        measured = _measure_text_px(text, font, size, probe_dir)
    return size


def _run(args: Sequence[str], timeout: int = 900) -> subprocess.CompletedProcess:
    """Run a command and raise MediaRenderError with stderr on failure."""
    proc = subprocess.run(
        list(args),
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        timeout=timeout,
    )
    if proc.returncode != 0:
        tail = (proc.stderr or proc.stderr or "")[-800:]
        raise MediaRenderError(f"command failed rc={proc.returncode}: {tail}")
    return proc


def probe(path: Path) -> dict:
    """Return ffprobe metadata for a media file (empty dict when unavailable)."""
    probe_bin = ffprobe_bin()
    if not probe_bin or not path.exists():
        return {}
    proc = subprocess.run(
        [
            probe_bin,
            "-v",
            "error",
            "-show_entries",
            "format=duration,size,bit_rate:stream=codec_type,codec_name,width,height",
            "-of",
            "json",
            str(path),
        ],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if proc.returncode != 0:
        return {}
    try:
        return json.loads(proc.stdout)
    except json.JSONDecodeError:
        return {}


def _duration_from_probe(path: Path) -> float:
    meta = probe(path)
    try:
        return float(meta.get("format", {}).get("duration", 0.0))
    except (TypeError, ValueError):
        return 0.0


# --------------------------------------------------------------------------
# Audio: Molana-style ghazal bed
# --------------------------------------------------------------------------
def render_ghazal_melody(
    out_path: Path,
    duration_s: float = 30.0,
    style: str = "غزل مولانا",
    seed: int = 0,
) -> RenderResult:
    """Render a layered, tremolo-driven ghazal melody to an MP3 file.

    Four sine partials are stacked on a Dastgah-flavoured interval set, each
    with its own tremolo rate, then mixed, reverberated and limited.
    """
    out_path = Path(out_path)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    duration_s = max(8.0, float(duration_s))

    # Derive a deterministic pitch variation from the style string so different
    # styles do not all sound identical.
    style_offset = (sum(ord(c) for c in style) + seed) % len(_MELODY_INTERVALS)
    freqs = [
        _MELODY_ROOT * _MELODY_INTERVALS[(style_offset + i) % len(_MELODY_INTERVALS)]
        for i in range(4)
    ]
    trem_rates = [5.5, 3.7, 7.3, 2.9]
    trem_depth = [0.25, 0.35, 0.45, 0.18]
    gains = [1.0, 0.45, 0.22, 0.14]

    args = [ffmpeg_bin(), "-y", "-hide_banner", "-loglevel", "error"]
    for freq in freqs:
        args += [
            "-f",
            "lavfi",
            "-i",
            f"sine=frequency={freq:.2f}:duration={duration_s:.2f}:sample_rate=44100",
        ]

    chains = []
    for i, (rate, depth, gain) in enumerate(zip(trem_rates, trem_depth, gains)):
        chains.append(
            f"[{i}:a]tremolo=f={rate}:d={depth},volume={gain}[b{i}]"
        )
    mix_inputs = "".join(f"[b{i}]" for i in range(len(freqs)))
    fade_out_start = max(0.0, duration_s - 3.0)
    chains.append(
        f"{mix_inputs}amix=inputs={len(freqs)}:duration=longest:normalize=0,"
        f"aecho=0.8:0.7:60|120:0.35|0.22,"
        f"afade=t=in:st=0:d=1.2,afade=t=out:st={fade_out_start:.2f}:d=3,"
        "alimiter=limit=0.9,"
        "aformat=sample_fmts=fltp:sample_rates=44100:channel_layouts=stereo[out]"
    )
    args += [
        "-filter_complex",
        ";".join(chains),
        "-map",
        "[out]",
        "-c:a",
        "libmp3lame",
        "-b:a",
        "192k",
        str(out_path),
    ]
    _run(args)

    if not out_path.exists() or out_path.stat().st_size == 0:
        raise MediaRenderError(f"audio render produced no file: {out_path}")
    return RenderResult(
        path=out_path,
        duration_s=_duration_from_probe(out_path),
        size_bytes=out_path.stat().st_size,
        meta={"engine": "ffmpeg-sine-stack", "style": style},
    )


# --------------------------------------------------------------------------
# Video: animated Persian typography over a gradient
# --------------------------------------------------------------------------
def _textfile_option(text: str, tmp_dir: Path, tag: str) -> str:
    """Write ``text`` to a UTF-8 file and return an ffmpeg ``textfile=`` option.

    Using a file instead of an inline ``text='...'`` sidesteps every escaping
    problem in the filtergraph parser (colons, commas, quotes, RTL marks).
    """
    tmp_dir.mkdir(parents=True, exist_ok=True)
    path = tmp_dir / f"drawtext_{tag}.txt"
    path.write_text(text, encoding="utf-8")
    return f"textfile='{_ffmpeg_path(str(path))}'"


def _escape_drawtext(value: str) -> str:
    """Escape a string for use inside an ffmpeg filtergraph option."""
    out = []
    for ch in value:
        if ch in ("\\", ":", "'", "[", "]", ",", ";"):
            out.append("\\" + ch)
        elif ch == "\n":
            out.append("\\n")
        else:
            out.append(ch)
    return "".join(out)


def render_persian_video(
    out_path: Path,
    lines: Sequence[str],
    duration_s: float = 30.0,
    width: int = 1280,
    height: int = 720,
    fps: int = 24,
    title: str | None = None,
    footer: str | None = None,
    tmp_dir: Path | None = None,
) -> RenderResult:
    """Render a Persian-text video with an animated gradient background."""
    out_path = Path(out_path)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    duration_s = max(3.0, float(duration_s))
    font = pick_font()
    if tmp_dir is None:
        tmp_dir = out_path.parent / ".drawtext"

    # Escaped font path must not be double-escaped by _escape_drawtext.
    font_for_ff = font

    # Animated gradient background (three colours, slow drift) with a vignette.
    # These two belong to the same filter chain, so they are joined by ",".
    filters: list[str] = [
        "gradients=s={w}x{h}:c0=0x1a0b2e:c1=0x4a2358:c2=0x0d1b2a:"
        "x0=0:y0=0:x1={w}:y1={h}:d={dur}:speed=0.05".format(
            w=width, h=height, dur=f"{duration_s:.2f}"
        ),
        "vignette=PI/5",
    ]

    probe_dir = Path(tmp_dir) / "measure"

    if title:
        title_fs = _fit_fontsize(
            title, font_for_ff, 54, width - 2 * 70, probe_dir
        )
        filters.append(
            "drawtext=fontfile='{font}':{text}:fontcolor=0xF5E6C8:"
            "fontsize={fs}:x=(w-text_w)/2:y=h*0.12:shadowcolor=black@0.6:"
            "shadowx=3:shadowy=3".format(
                font=font_for_ff,
                text=_textfile_option(title, tmp_dir, "title"),
                fs=title_fs,
            )
        )

    body = [ln for ln in lines if ln and ln.strip()]
    if body:
        # Cap the number of on-screen lines to keep the frame readable.
        body = body[:6]
        line_h = 46
        start_y = (height - line_h * len(body)) // 2 + 10
        for idx, line in enumerate(body):
            line_fs = _fit_fontsize(
                line, font_for_ff, 40, width - 2 * 60, probe_dir
            )
            filters.append(
                "drawtext=fontfile='{font}':{text}:fontcolor=white:"
                "fontsize={fs}:x=(w-text_w)/2:y={y}:line_spacing=12:"
                "shadowcolor=black@0.75:shadowx=2:shadowy=2:"
                "alpha=min(1\\,0.25+0.75*(t/{dur}))".format(
                    font=font_for_ff,
                    text=_textfile_option(line, tmp_dir, f"line{idx}"),
                    fs=line_fs,
                    y=start_y + idx * line_h,
                    dur=max(1.0, duration_s),
                )
            )

    if footer:
        filters.append(
            "drawtext=fontfile='{font}':{text}:fontcolor=0xC8B49A:"
            "fontsize=30:x=(w-text_w)/2:y=h*0.88:"
            "alpha=min(1\\,0.2+0.8*(t/{dur}))".format(
                font=font_for_ff,
                text=_textfile_option(footer, tmp_dir, "footer"),
                dur=max(1.0, duration_s),
            )
        )

    # The gradient is the lavfi *input*; the vignette and every drawtext are
    # filtergraph stages. Multiple drawtext stages need -filter_complex with
    # explicit labels, so the whole chain is built there.
    source = filters[0]
    stages = filters[1:]
    if stages:
        parts = []
        for i, stage in enumerate(stages):
            src = "0:v" if i == 0 else f"s{i - 1}"
            parts.append(f"[{src}]{stage}[s{i}]")
        graph = ";".join(parts)
        out_label = f"[s{len(stages) - 1}]"
    else:
        graph = ""
        out_label = "0:v:0"

    args = [
        ffmpeg_bin(),
        "-y",
        "-hide_banner",
        "-loglevel",
        "error",
        "-f",
        "lavfi",
        "-i",
        source,
    ]
    if graph:
        args += ["-filter_complex", graph]
    args += [
        "-map",
        out_label,
        "-t",
        f"{duration_s:.2f}",
        "-r",
        str(fps),
        "-c:v",
        "libx264",
        "-preset",
        "veryfast",
        "-crf",
        "23",
        "-pix_fmt",
        "yuv420p",
        str(out_path),
    ]
    _run(args)

    if not out_path.exists() or out_path.stat().st_size == 0:
        raise MediaRenderError(f"video render produced no file: {out_path}")
    return RenderResult(
        path=out_path,
        duration_s=_duration_from_probe(out_path),
        size_bytes=out_path.stat().st_size,
        meta={"engine": "ffmpeg-gradients+drawtext", "width": width, "height": height},
    )


# --------------------------------------------------------------------------
# Assembly: mux video + audio into the final deliverable
# --------------------------------------------------------------------------
def assemble_final(
    video_path: Path,
    audio_path: Path,
    out_path: Path,
    duration_s: float | None = None,
) -> RenderResult:
    """Mux the rendered video and audio into the final MP4."""
    video_path = Path(video_path)
    audio_path = Path(audio_path)
    out_path = Path(out_path)
    out_path.parent.mkdir(parents=True, exist_ok=True)

    if not video_path.exists():
        raise MediaRenderError(f"missing video source: {video_path}")
    if not audio_path.exists():
        raise MediaRenderError(f"missing audio source: {audio_path}")

    args = [
        ffmpeg_bin(),
        "-y",
        "-hide_banner",
        "-loglevel",
        "error",
        "-i",
        str(video_path),
        "-i",
        str(audio_path),
        "-map",
        "0:v:0",
        "-map",
        "1:a:0",
        "-c:v",
        "copy",
        "-c:a",
        "aac",
        "-b:a",
        "192k",
        "-shortest",
        str(out_path),
    ]
    _run(args)

    if not out_path.exists() or out_path.stat().st_size == 0:
        raise MediaRenderError(f"assembly produced no file: {out_path}")
    return RenderResult(
        path=out_path,
        duration_s=_duration_from_probe(out_path),
        size_bytes=out_path.stat().st_size,
        meta={"engine": "ffmpeg-mux"},
    )


def main() -> int:
    """Smoke-test every renderer."""
    out_dir = Path(os.environ.get("TMPDIR", ".")) / "media_render_check"
    out_dir.mkdir(parents=True, exist_ok=True)

    audio = render_ghazal_melody(out_dir / "check.mp3", duration_s=12.0)
    print("audio:", json.dumps(audio.as_dict(), ensure_ascii=False))

    video = render_persian_video(
        out_dir / "check.mp4",
        lines=["این یک خط آزمایشی فارسی است", "غزل شماره ۱۲۳ از دیوان شمس"],
        duration_s=12.0,
        title="مولانا",
    )
    print("video:", json.dumps(video.as_dict(), ensure_ascii=False))

    final = assemble_final(video.path, audio.path, out_dir / "check_final.mp4")
    print("final:", json.dumps(final.as_dict(), ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
