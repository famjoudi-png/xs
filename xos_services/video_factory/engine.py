"""Video Factory pipeline engine.

Runs the six-stage content factory (Discovery → Content → Audio → Video →
Assembly → Publish) on top of the existing ``Scripts/*_agent.py`` agents.

Contract with the agents (they are the source of truth)
--------------------------------------------------------
Each agent takes ``--content-id`` plus a few optional flags, reads the
Knowledge Store over HTTP, and writes a new record back with
``source_ref="content:<id>"``. The engine therefore:

* discovers an idea, stores it in the Knowledge Store with
  ``source_ref="youtube:<video_id>"`` so ``content_agent.py`` can find it,
* chains ``content_id`` through audio → video → assembly → publish,
* parses ``content_id`` / record ids back out of the agents' stdout.

Stage failures are isolated: the failed stage is recorded and the run ends
``partial`` — artefacts from the stages that already succeeded are kept.
"""

from __future__ import annotations

import json
import os
import re
import shutil
import subprocess
import sys
import time
import uuid
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

# Repo root: <repo>/xos_services/video_factory/engine.py -> <repo>
REPO_ROOT = Path(__file__).resolve().parents[2]
SCRIPTS_DIR = REPO_ROOT / "Scripts"
OUTPUT_DIR = REPO_ROOT / "web" / "data" / "factory"
PYTHON = sys.executable or "python"

FASTAPI_BASE = os.getenv("FASTAPI_BASE", "http://localhost:8000")

# Same audience string as Scripts/factory_common.py — one source of truth for
# the metadata written by every stage.
AUDIENCE = "علاقه‌مندان به ادبیات کلاسیک ایرانی"

STAGE_ORDER = ["discovery", "content", "audio", "video", "assembly", "publish"]


def _now() -> str:
    return datetime.now(timezone.utc).isoformat()


class StageFailure(RuntimeError):
    """Raised internally when a stage fails; caught by the orchestrator."""


class PipelineEngine:
    """Executes and tracks factory runs."""

    def __init__(self, output_dir: Path | None = None) -> None:
        self.output_dir = Path(output_dir or OUTPUT_DIR)
        self.output_dir.mkdir(parents=True, exist_ok=True)
        self.runs: dict[str, dict[str, Any]] = {}

    # -- persistence ------------------------------------------------------
    def _run_dir(self, run_id: str) -> Path:
        d = self.output_dir / run_id
        d.mkdir(parents=True, exist_ok=True)
        return d

    def _persist(self, run: dict[str, Any]) -> None:
        path = self._run_dir(run["id"]) / "run.json"
        try:
            path.write_text(json.dumps(run, ensure_ascii=False, indent=2), encoding="utf-8")
        except OSError:
            pass

    # -- public API -------------------------------------------------------
    def list_runs(self) -> list[dict[str, Any]]:
        rows = []
        for run in self.runs.values():
            stages = run.get("stages", [])
            rows.append({
                "id": run["id"],
                "status": run.get("status"),
                "keywords": run.get("keywords", []),
                "style": run.get("style", ""),
                "source": run.get("source", ""),
                "stage_count": len(stages),
                "succeeded": sum(1 for s in stages if s.get("status") == "succeeded"),
                "failed": sum(1 for s in stages if s.get("status") == "failed"),
                "started_at": run.get("started_at"),
                "finished_at": run.get("finished_at"),
                "duration_ms": run.get("duration_ms"),
            })
        rows.sort(key=lambda r: r.get("started_at") or "", reverse=True)
        return rows

    def get_run(self, run_id: str) -> dict[str, Any] | None:
        return self.runs.get(run_id)

    # -- metadata contract (MTE v1 — Scripts/COS.md) -----------------------
    def _init_metadata(self, run: dict[str, Any], request: dict[str, Any]) -> None:
        """Resolve the pre-filled metadata profile of a run (before stage 1)."""
        from .metadata import build_context, resolve_profile

        overrides = request.get("metadata") or {}
        tags = request.get("tags") or []
        run["metadata_request"] = {"metadata": overrides, "tags": tags}
        context = build_context(
            run={
                "id": run["id"],
                "keywords": run.get("keywords", []),
                "style": run.get("style", ""),
                "source": run.get("source", ""),
            },
            content={"content_type": "ghazal"},
        )
        profile = resolve_profile(context, overrides=overrides, tags=tags)
        run["metadata_profile"] = profile
        self._write_metadata_files(run, profile)

    def _enrich_metadata(self, run: dict[str, Any], script_text: Any) -> None:
        """Re-resolve the profile once the content stage produced the script."""
        from .metadata import build_context, resolve_profile

        if isinstance(script_text, str):
            try:
                content = json.loads(script_text)
            except (TypeError, ValueError):
                content = {}
        elif isinstance(script_text, dict):
            content = dict(script_text)
        else:
            content = {}
        if not isinstance(content, dict):
            content = {}

        request = run.get("metadata_request") or {}
        context = build_context(
            run={
                "id": run["id"],
                "keywords": run.get("keywords", []),
                "style": run.get("style", ""),
                "source": run.get("source", ""),
            },
            content=content,
        )
        profile = resolve_profile(
            context,
            overrides=request.get("metadata") or {},
            tags=request.get("tags") or [],
        )
        run["metadata_profile"] = profile
        self._write_metadata_files(run, profile)
        self._persist(run)

    def _write_metadata_files(self, run: dict[str, Any], profile: dict[str, Any]) -> None:
        """Write the resolved profile + publish payload next to the run."""
        run_dir = self._run_dir(run["id"])
        values = (profile or {}).get("values") or {}
        gate = ((profile or {}).get("validation") or {}).get("gate") or {}
        publish = {
            "title": values.get("title"),
            "description": values.get("description"),
            "tags": (profile or {}).get("tags") or [],
            "category_id": str(values.get("category_id", "10|Music")).split("|")[0],
            "language": values.get("language", "fa"),
            "privacy_status": values.get("privacy_status", "public"),
            "made_for_kids": values.get("made_for_kids", False),
            "publish_at": values.get("publish_at"),
            "end_card_slogan": values.get("end_card_slogan"),
            "verse_reference": values.get("verse_reference"),
            "metadata_contract": (profile or {}).get("version"),
            "qa_score": gate.get("score"),
            "decision_gate": gate.get("status"),
        }
        try:
            (run_dir / "metadata_profile.json").write_text(
                json.dumps(profile, ensure_ascii=False, indent=2), encoding="utf-8")
            (run_dir / "publish_metadata.json").write_text(
                json.dumps(publish, ensure_ascii=False, indent=2), encoding="utf-8")
        except OSError:
            pass

    def _capture_metadata(self, run: dict[str, Any], content_id: str | None) -> str | None:
        """Store the enriched profile in the Knowledge Store (Evolution step)."""
        from .metadata import profile_to_buckets

        profile = run.get("metadata_profile") or {}
        if not profile or not content_id:
            return None
        payload = {
            "title": f"متادیتای کارخانه محتوا: {content_id}",
            "content": json.dumps(profile, ensure_ascii=False, indent=2),
            "source_type": "report",
            "source_ref": f"metadata:{content_id}",
            "metadata": profile_to_buckets(profile),
        }
        try:
            import requests
            resp = requests.post(f"{FASTAPI_BASE}/api/v1/knowledge/capture",
                                 json=payload, timeout=30)
            resp.raise_for_status()
            data = resp.json()
            return data.get("id") if isinstance(data, dict) else None
        except Exception:  # noqa: BLE001 — capturing is best-effort
            return None

    def get_metadata(self, run_id: str) -> dict[str, Any] | None:
        """The resolved metadata profile of a run (MTE v1)."""
        run = self.runs.get(run_id)
        if not run:
            return None
        return run.get("metadata_profile")

    # -- pipeline ---------------------------------------------------------
    def start(self, request: dict[str, Any]) -> dict[str, Any]:
        """Kick off a run. Returns the run dict immediately (status=running)."""
        run_id = f"run_{datetime.now().strftime('%Y%m%d_%H%M%S')}_{uuid.uuid4().hex[:6]}"
        run: dict[str, Any] = {
            "id": run_id,
            "status": "running",
            "keywords": request.get("keywords") or ["مولانا غزل"],
            "style": request.get("style") or "شعر و غزل",
            "source": request.get("source") or "auto",
            "stages": [],
            "started_at": _now(),
            "finished_at": None,
            "duration_ms": None,
            "error": None,
            "metadata_profile": None,
        }
        self.runs[run_id] = run
        self._init_metadata(run, request)
        self._persist(run)

        if request.get("async_run"):
            import threading
            t = threading.Thread(target=self._execute, args=(run_id, request), daemon=True)
            t.start()
        else:
            self._execute(run_id, request)
        return run

    def _execute(self, run_id: str, request: dict[str, Any]) -> None:
        run = self.runs[run_id]
        started = time.time()
        start_stage = request.get("start_stage") or "discovery"
        try:
            start_idx = STAGE_ORDER.index(start_stage)
        except ValueError:
            start_idx = 0

        context: dict[str, Any] = {
            "run_id": run_id,
            "keywords": run["keywords"],
            "style": run["style"],
            "source": run["source"],
            "content_id": request.get("content_id"),
            "max_results": request.get("max_results") or 5,
            "dir": str(self._run_dir(run_id)),
        }

        for idx, stage_key in enumerate(STAGE_ORDER):
            if idx < start_idx:
                run["stages"].append({
                    "key": stage_key, "status": "skipped", "duration_ms": 0,
                    "output": {}, "error": None, "record_id": None,
                })
                continue

            stage_started = time.time()
            try:
                output = self._run_stage(stage_key, context)
            except Exception as exc:  # noqa: BLE001 — isolate stage failures
                run["stages"].append({
                    "key": stage_key,
                    "status": "failed",
                    "duration_ms": int((time.time() - stage_started) * 1000),
                    "output": {},
                    "error": f"{type(exc).__name__}: {exc}",
                    "record_id": None,
                })
                run["status"] = "partial"
                run["error"] = f"stage '{stage_key}' failed: {exc}"
                break
            run["stages"].append({
                "key": stage_key,
                "status": "succeeded",
                "duration_ms": int((time.time() - stage_started) * 1000),
                "output": output,
                "error": None,
                "record_id": output.get("record_id"),
            })
            self._persist(run)
            context.update(self._context_from_output(stage_key, output))
            # MTE v1: the profile is enriched with the produced script and the
            # final profile is written back to the Knowledge Store (learn step).
            if stage_key == "content":
                self._enrich_metadata(run, output.get("script"))
            elif stage_key == "publish":
                metadata_record_id = self._capture_metadata(run, context.get("content_id"))
                if metadata_record_id:
                    run["stages"][-1]["output"]["metadata_record_id"] = metadata_record_id
                    self._persist(run)

        if run["status"] == "running":
            failed = any(s["status"] == "failed" for s in run["stages"])
            run["status"] = "partial" if failed else "succeeded"
        run["finished_at"] = _now()
        run["duration_ms"] = int((time.time() - started) * 1000)
        self._persist(run)

    @staticmethod
    def _context_from_output(stage_key: str, output: dict[str, Any]) -> dict[str, Any]:
        """Carry a stage's result into the next stage's context."""
        if stage_key == "discovery":
            items = output.get("items") or []
            return {"discovery_items": items,
                    "video_id": (items[0].get("video_id") if items else None)}
        if stage_key == "content":
            return {"script_text": output.get("script", ""),
                    "content_id": output.get("content_id")}
        if stage_key == "audio":
            return {"audio_path": output.get("audio_path")}
        if stage_key == "video":
            return {"video_path": output.get("video_path")}
        if stage_key == "assembly":
            return {"final_video": output.get("final_video")}
        return {}

    # -- stage execution --------------------------------------------------
    def _run_stage(self, stage_key: str, context: dict[str, Any]) -> dict[str, Any]:
        handlers = {
            "discovery": self._stage_discovery,
            "content": self._stage_content,
            "audio": self._stage_audio,
            "video": self._stage_video,
            "assembly": self._stage_assembly,
            "publish": self._stage_publish,
        }
        return handlers[stage_key](context)

    def _agent(self, name: str, args: list[str], timeout: int = 900) -> subprocess.CompletedProcess:
        script = SCRIPTS_DIR / name
        if not script.exists():
            raise StageFailure(f"agent missing: {script}")
        # Force UTF-8 on both ends of the pipe. A parent started with a
        # cp1252 console (e.g. uvicorn on Windows) otherwise makes the child
        # die with UnicodeEncodeError while printing Persian text.
        env = dict(os.environ)
        env["PYTHONIOENCODING"] = "utf-8"
        env["PYTHONUTF8"] = "1"
        return subprocess.run(
            [PYTHON, str(script), *args],
            capture_output=True, text=True, encoding="utf-8", errors="replace",
            timeout=timeout, cwd=str(REPO_ROOT), env=env,
        )

    # Stage 1 — Discovery
    def _stage_discovery(self, context: dict[str, Any]) -> dict[str, Any]:
        from .discovery import discover

        result = discover(
            keywords=context["keywords"],
            max_results=int(context.get("max_results") or 5),
            source=context.get("source") or "auto",
            out_dir=Path(context["dir"]),
        )
        items = result["items"]
        if not items:
            raise StageFailure("no discovery results")

        # Publish each idea into the Knowledge Store so content_agent.py can
        # find it by source_ref="youtube:<video_id>".
        stored: list[dict[str, Any]] = []
        for item in items:
            record_id = self._store_discovery(item)
            stored.append({**item, "record_id": record_id})

        return {
            "items": stored,
            "count": result["count"],
            "source": result["source"],
            "provider_status": result["provider_status"],
            "record_id": stored[0].get("record_id") if stored else None,
        }

    def _store_discovery(self, item: dict[str, Any]) -> str | None:
        """Store one discovered idea in the Knowledge Store."""
        try:
            import requests
            title = (item.get("title") or "").strip() or f"YouTube {item.get('video_id', '')}"
            # CaptureRequest requires content >= 20 chars — build a usable body
            # from whatever the discovery provider gave us.
            body_text = (item.get("description") or "").strip()
            if len(body_text) < 20:
                body_text = (
                    f"ایدهٔ محتوای یوتیوب: {title}\n"
                    f"ناوری: {item.get('channel', '')}\n"
                    f"تعداد بازدید: {item.get('views', 0)}\n"
                    f"مدت: {item.get('duration', '')}\n"
                    f"لینک: {item.get('url', '')}"
                )
            prompt_text = (
                f"برگزینش محتوای فارسی بر پایهٔ شعر مولانا بر اساس هر کلید "
                f"{item.get('keyword', '')}"
            )
            payload = {
                "title": title,
                "content": body_text,
                "source_type": "report",
                "source_ref": f"youtube:{item.get('video_id', '')}",
                "metadata": {
                    "operational": {
                        "creator_agent": "discovery-agent",
                        "created_date": _now(),
                        "version": "v1.0",
                    },
                    "knowledge": {
                        "reusability_score": 0.6,
                    },
                    "contextual": {
                        "business_goal": "کشف ایدهٔ محتوای یوتیوب برای کارخانه محتوا",
                        "target_audience": AUDIENCE,
                        "target_platform": "youtube",
                        "funnel_layer": "discovery",
                        "prompt_text": prompt_text,
                    },
                    "governance": {
                        "confidentiality_level": "Internal",
                        "approval_status": "Pending",
                        "ai_generated_flag": True,
                    },
                },
            }
            resp = requests.post(f"{FASTAPI_BASE}/api/v1/knowledge/capture",
                                 json=payload, timeout=30)
            resp.raise_for_status()
            data = resp.json()
            return data.get("id") if isinstance(data, dict) else None
        except Exception:  # noqa: BLE001 — storing is best-effort
            return None

    # Stage 2 — Content
    def _stage_content(self, context: dict[str, Any]) -> dict[str, Any]:
        video_id = context.get("video_id")
        if not video_id:
            items = context.get("discovery_items") or []
            video_id = items[0].get("video_id") if items else ""
        if not video_id:
            raise StageFailure("no video_id from discovery")

        proc = self._agent("content_agent.py", [
            "--video-id", str(video_id),
            "--style", context.get("style") or "شعر و غزل",
        ])
        content_id = self._extract_id(proc.stdout, r"ذخیره شد با شناسه:\s*(\S+)")
        if not content_id:
            raise StageFailure(
                f"content_agent did not report a content_id "
                f"(exit={proc.returncode}): {(proc.stderr or proc.stdout)[-400:]}")

        script = self._fetch_record_content(content_id) or ""
        return {
            "content_id": content_id,
            "video_id": video_id,
            "script": script,
            "record_id": content_id,
            "stdout": (proc.stdout or "")[-1500:],
        }

    @staticmethod
    def _extract_id(text: str, pattern: str) -> str | None:
        m = re.search(pattern, text or "")
        if m:
            return m.group(1).strip().rstrip(".,")
        # Fallback: the last uuid-looking token in the output.
        uuids = re.findall(r"[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}",
                           text or "", re.I)
        return uuids[-1] if uuids else None

    @staticmethod
    def _fetch_record_content(record_id: str) -> str | None:
        """Read a Knowledge Store record's content field."""
        try:
            import requests
            resp = requests.get(f"{FASTAPI_BASE}/api/v1/knowledge/records/{record_id}", timeout=30)
            if resp.status_code != 200:
                return None
            data = resp.json()
            return data.get("content") if isinstance(data, dict) else None
        except Exception:  # noqa: BLE001
            return None

    # Stage 3 — Audio
    def _stage_audio(self, context: dict[str, Any]) -> dict[str, Any]:
        content_id = context.get("content_id")
        if not content_id:
            raise StageFailure("no content_id for audio stage")

        proc = self._agent("audio_agent.py", [
            "--content-id", content_id,
            "--style", context.get("style") or "غزل مولانا",
        ])
        audio_path = self._path_from_stdout(proc.stdout, "AUDIO_PATH")
        if not audio_path:
            audio_path = self._extract_path(proc.stdout, r"مسیر فایل صوتی[^:]*:\s*(\S+)")
        if not audio_path:
            audio_path = f"outputs/audio/{content_id}.mp3"
        record_id = self._extract_id(proc.stdout, r"ذخیره شد با شناسه:\s*(\S+)")
        if proc.returncode != 0 and not record_id:
            raise StageFailure(
                f"audio_agent exit={proc.returncode}: {(proc.stderr or proc.stdout)[-400:]}")
        return {
            "content_id": content_id,
            "audio_path": audio_path,
            "record_id": record_id,
            "stdout": (proc.stdout or "")[-1500:],
        }

    @staticmethod
    def _extract_path(text: str, pattern: str) -> str | None:
        m = re.search(pattern, text or "")
        return m.group(1).strip() if m else None

    @staticmethod
    def _path_from_stdout(stdout: str, label: str) -> str | None:
        """Read a machine-readable ``LABEL=<path>`` line out of a stage's stdout.

        The agents print ``AUDIO_PATH=`` / ``VIDEO_PATH=`` / ``FINAL_PATH=``;
        the Persian prose patterns used elsewhere never match those lines, so
        without this helper every stage silently fell back to a guessed path.
        """
        for line in (stdout or "").splitlines():
            if f"{label}=" in line:
                value = line.split(f"{label}=", 1)[1].strip().strip(",;()[]\"'")
                if value:
                    return value
        return None

    # Stage 4 — Video
    def _stage_video(self, context: dict[str, Any]) -> dict[str, Any]:
        content_id = context.get("content_id")
        if not content_id:
            raise StageFailure("no content_id for video stage")

        args = ["--content-id", content_id]
        if context.get("audio_path"):
            args += ["--audio-path", str(context["audio_path"])]
        proc = self._agent("video_agent.py", args)

        video_path = self._path_from_stdout(proc.stdout, "VIDEO_PATH")
        if not video_path:
            video_path = self._extract_path(proc.stdout, r"مسیر ویدیو[^:]*:\s*(\S+)")
        if not video_path:
            video_path = f"outputs/video/{content_id}.mp4"
        record_id = self._extract_id(proc.stdout, r"ذخیره شد با شناسه:\s*(\S+)")
        if proc.returncode != 0 and not record_id:
            raise StageFailure(
                f"video_agent exit={proc.returncode}: {(proc.stderr or proc.stdout)[-400:]}")
        return {
            "content_id": content_id,
            "video_path": video_path,
            "record_id": record_id,
            "stdout": (proc.stdout or "")[-1500:],
        }

    # Stage 5 — Assembly
    def _stage_assembly(self, context: dict[str, Any]) -> dict[str, Any]:
        content_id = context.get("content_id")
        if not content_id:
            raise StageFailure("no content_id for assembly stage")

        args = ["--content-id", content_id]
        if context.get("video_path"):
            args += ["--video-path", str(context["video_path"])]
        if context.get("audio_path"):
            args += ["--audio-path", str(context["audio_path"])]
        proc = self._agent("assembly_agent.py", args, timeout=1800)

        final = self._path_from_stdout(proc.stdout, "FINAL_PATH")
        if not final:
            final = self._extract_path(proc.stdout, r"(outputs/final/\S+\.mp4)")
        if not final:
            final = f"outputs/final/{content_id}_final.mp4"
        record_id = self._extract_id(proc.stdout, r"ذخیره شد با شناسه:\s*(\S+)")
        if proc.returncode != 0 and not record_id:
            raise StageFailure(
                f"assembly_agent exit={proc.returncode}: {(proc.stderr or proc.stdout)[-400:]}")
        return {
            "content_id": content_id,
            "final_video": final,
            "ffmpeg": shutil.which("ffmpeg"),
            "record_id": record_id,
            "stdout": (proc.stdout or "")[-1500:],
        }

    # Stage 6 — Publish
    def _stage_publish(self, context: dict[str, Any]) -> dict[str, Any]:
        content_id = context.get("content_id")
        if not content_id:
            raise StageFailure("no content_id for publish stage")

        run = self.runs.get(str(context.get("run_id") or "")) or {}
        gate = ((run.get("metadata_profile") or {}).get("validation") or {}).get("gate") or {}
        if gate.get("status") != "approved":
            status = gate.get("status") or "missing"
            raise StageFailure(
                f"metadata decision gate is '{status}'; approval is required before publish"
            )

        args = ["--content-id", content_id]
        if context.get("final_video"):
            args += ["--video-path", str(context["final_video"])]
        proc = self._agent("publish_agent.py", args, timeout=600)

        record_id = self._extract_id(proc.stdout, r"ذخیره شد با شناسه:\s*(\S+)")
        metadata = self._fetch_record_content(record_id) if record_id else None
        if proc.returncode != 0 and not record_id:
            raise StageFailure(
                f"publish_agent exit={proc.returncode}: {(proc.stderr or proc.stdout)[-400:]}")
        return {
            "content_id": content_id,
            "record_id": record_id,
            "metadata": metadata,
            "final_video": context.get("final_video"),
            "published": bool(record_id),
            "stdout": (proc.stdout or "")[-1500:],
        }


_engine: PipelineEngine | None = None


def get_engine() -> PipelineEngine:
    global _engine
    if _engine is None:
        _engine = PipelineEngine()
    return _engine
