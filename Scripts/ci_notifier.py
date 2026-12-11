#!/usr/bin/env python3
"""CI notifier - checks GitHub Actions workflow status."""
from pathlib import Path
import urllib.request, json, sys, os

GITHUB_TOKEN = os.environ.get("GITHUB_TOKEN", "")
REPO = "XStudio-AntiGravity"
OWNER = "your-github-username"

# Get repo info from git
import subprocess
PROJECT_ROOT = str(Path(__file__).resolve().parents[1])
result = subprocess.run(["git", "config", "--get", "remote.origin.url"], capture_output=True, text=True, cwd=PROJECT_ROOT)
remote_url = result.stdout.strip()
if "github.com" in remote_url:
    parts = remote_url.split("github.com")[-1].replace(".git", "").strip("/")
    OWNER, REPO = parts.split("/")[:2]

# If not configured, exit cleanly (not an error)
if OWNER == "your-github-username" or not GITHUB_TOKEN:
    print(json.dumps({"status": "skipped", "reason": "GitHub not configured (no remote origin or GITHUB_TOKEN)"}))
    sys.exit(0)

headers = {"Accept": "application/vnd.github+json"}
if GITHUB_TOKEN:
    headers["Authorization"] = f"Bearer {GITHUB_TOKEN}"

url = f"https://api.github.com/repos/{OWNER}/{REPO}/actions/runs?per_page=5&branch=main"
req = urllib.request.Request(url, headers=headers)

try:
    with urllib.request.urlopen(req, timeout=10) as r:
        data = json.load(r)

    runs = data.get("workflow_runs", [])
    output = {"repo": f"{OWNER}/{REPO}", "recent_runs": []}
    for run in runs:
        output["recent_runs"].append({
            "workflow": run["name"],
            "status": run["status"],
            "conclusion": run["conclusion"],
            "branch": run["head_branch"],
            "created_at": run["created_at"],
            "url": run["html_url"]
        })
    print(json.dumps(output, indent=2))
except Exception as e:
    print(json.dumps({"error": str(e)}))
    sys.exit(1)