#!/usr/bin/env python3
"""Weekly dependency updater - checks for outdated packages."""
import subprocess, sys, json
from pathlib import Path

project_root = Path(str(Path(__file__).resolve().parents[1]))

results = {}

# Check Python packages
venv_python = project_root / "python_embed" / "python.exe"
if venv_python.exists():
    try:
        result = subprocess.run(
            [str(venv_python), "-m", "pip", "list", "--outdated", "--format=json"],
            capture_output=True, text=True, timeout=60
        )
        if result.returncode == 0:
            results["python"] = json.loads(result.stdout)
        else:
            results["python"] = {"error": result.stderr}
    except Exception as e:
        results["python"] = {"error": str(e)}

# Check Node packages (ai-studio-web)
ai_studio = project_root / "ai-studio-web"
if (ai_studio / "package.json").exists():
    try:
        result = subprocess.run(
            ["npm", "outdated", "--json"],
            cwd=str(ai_studio),
            capture_output=True, text=True, timeout=60
        )
        # npm outdated returns non-zero when updates available
        if result.stdout:
            results["ai-studio-web"] = json.loads(result.stdout)
        else:
            results["ai-studio-web"] = {"status": "up_to_date"}
    except Exception as e:
        results["ai-studio-web"] = {"error": str(e)}

# Check Node packages (web)
web = project_root / "web"
if (web / "package.json").exists():
    try:
        result = subprocess.run(
            ["npm", "outdated", "--json"],
            cwd=str(web),
            capture_output=True, text=True, timeout=60
        )
        if result.stdout:
            results["web"] = json.loads(result.stdout)
        else:
            results["web"] = {"status": "up_to_date"}
    except Exception as e:
        results["web"] = {"error": str(e)}

# Check Node packages (backend)
backend = project_root / "backend"
if (backend / "package.json").exists():
    try:
        result = subprocess.run(
            ["npm", "outdated", "--json"],
            cwd=str(backend),
            capture_output=True, text=True, timeout=60
        )
        if result.stdout:
            results["backend"] = json.loads(result.stdout)
        else:
            results["backend"] = {"status": "up_to_date"}
    except Exception as e:
        results["backend"] = {"error": str(e)}

# Check Android (remix-x-studio)
android = project_root / "remix-x-studio"
if (android / "build.gradle.kts").exists() or (android / "build.gradle").exists():
    try:
        result = subprocess.run(
            ["./gradlew", "dependencyUpdates", "--no-daemon"],
            cwd=str(android),
            capture_output=True, text=True, timeout=120
        )
        results["android"] = {"raw_output": result.stdout[-5000:] if result.stdout else ""}
    except Exception as e:
        results["android"] = {"error": str(e)}

# Summary
total_outdated = 0
for key, val in results.items():
    if isinstance(val, list):
        total_outdated += len(val)
    elif isinstance(val, dict) and "error" not in val and val.get("status") != "up_to_date":
        total_outdated += len(val) if isinstance(val, dict) else 0

summary = {
    "checked_at": str(Path(project_root).resolve()),
    "results": results,
    "total_outdated_packages": total_outdated,
    "status": "OK" if total_outdated == 0 else "UPDATES_AVAILABLE"
}

print(json.dumps(summary, indent=2))
sys.exit(0)