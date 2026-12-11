#!/usr/bin/env python3
"""Docs validator - validates Markdown/docs on file changes."""
import sys, json, os
from pathlib import Path

project_root = Path(__file__).resolve().parents[1]

# Files to check
check_paths = [
    project_root / "README.md",
    project_root / "AGENTS.md",
    project_root / "SOUL.md",
    project_root / "USER.md",
    project_root / "MEMORY.md",
    project_root / "PROJECT_DEVELOPMENT_REPORT.md",
]

issues = []
checked = 0

for path in check_paths:
    if path.exists():
        checked += 1
        try:
            content = path.read_text(encoding='utf-8')
            # Basic checks
            if not content.strip():
                issues.append(f"{path.name}: Empty file")
            if len(content) > 100000:
                issues.append(f"{path.name}: Very large file (>100KB)")
            # Check for broken markdown links (basic)
            import re
            links = re.findall(r'\[([^\]]+)\]\(([^)]+)\)', content)
            for text, url in links:
                if url.startswith('./') or url.startswith('../'):
                    target = (path.parent / url).resolve()
                    if not target.exists():
                        issues.append(f"{path.name}: Broken relative link: {url}")
        except Exception as e:
            issues.append(f"{path.name}: Read error - {e}")
    else:
        issues.append(f"{path.name}: Missing")

result = {
    "checked_files": checked,
    "total_files": len(check_paths),
    "issues": issues,
    "status": "OK" if not issues else "ISSUES_FOUND"
}

print(json.dumps(result, indent=2))
sys.exit(0 if not issues else 1)