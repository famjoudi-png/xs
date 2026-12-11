#!/usr/bin/env python3
"""Git sync + secret scan before commit."""
from pathlib import Path
import subprocess, sys, json, re, os
PROJECT_ROOT = str(Path(__file__).resolve().parents[1])

# Secret patterns
PATTERNS = [
    r'nvapi-[A-Za-z0-9\-_]+',
    r'sk-[A-Za-z0-9\-_]+',
    r'AIza[A-Za-z0-9\-_]+',
    r'sk-or-[A-Za-z0-9\-_]+',
    r'SECRET\s*=\s*["\'][^"\']+["\']',
    r'API_KEY\s*=\s*["\'][^"\']+["\']',
]

def scan_file(path):
    try:
        with open(path, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except:
        return []
    matches = []
    for i, line in enumerate(content.split('\n'), 1):
        for pattern in PATTERNS:
            if re.search(pattern, line):
                matches.append({"file": path, "line": i, "pattern": pattern, "snippet": line[:100]})
    return matches

# Get staged files
result = subprocess.run(["git", "diff", "--cached", "--name-only"], capture_output=True, text=True, cwd=PROJECT_ROOT)
staged = result.stdout.strip().split('\n') if result.stdout.strip() else []

all_matches = []
for f in staged:
    full = os.path.join(PROJECT_ROOT, f)
    if os.path.exists(full) and not any(skip in f for skip in ['.git/', 'node_modules/', '.venv/']):
        all_matches.extend(scan_file(full))

output = {
    "secrets_found": len(all_matches) > 0,
    "matches": all_matches,
    "staged_files": staged
}
print(json.dumps(output, indent=2))
sys.exit(1 if all_matches else 0)