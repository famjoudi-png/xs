#!/usr/bin/env python3
"""Monthly budget watcher - tracks API costs and token usage."""
import os, json, sys
from datetime import datetime, timedelta
from pathlib import Path

project_root = Path(str(Path(__file__).resolve().parents[1]))
log_file = project_root / "scripts" / "budget_log.json"

# Load existing log
if log_file.exists():
    try:
        with open(log_file, 'r') as f:
            content = f.read().strip()
            if content:
                log = json.loads(content)
            else:
                log = {"monthly": [], "total_tokens": 0, "total_cost_usd": 0.0}
    except json.JSONDecodeError:
        log = {"monthly": [], "total_tokens": 0, "total_cost_usd": 0.0}
else:
    log = {"monthly": [], "total_tokens": 0, "total_cost_usd": 0.0}

now = datetime.now()
month_key = now.strftime("%Y-%m")

# Find or create current month entry
month_entry = next((e for e in log["monthly"] if e["month"] == month_key), None)
if not month_entry:
    month_entry = {"month": month_key, "tokens": 0, "cost_usd": 0.0, "requests": 0}
    log["monthly"].append(month_entry)

# In a real implementation, you'd query actual API usage
# For now, this is a placeholder that reports current status
month_entry["last_checked"] = now.isoformat()

# Save log
with open(log_file, 'w') as f:
    json.dump(log, indent=2, fp=f)

# Report
print(json.dumps({
    "month": month_key,
    "tokens_this_month": month_entry["tokens"],
    "cost_usd_this_month": month_entry["cost_usd"],
    "requests_this_month": month_entry["requests"],
    "total_tokens_all_time": log["total_tokens"],
    "total_cost_usd_all_time": log["total_cost_usd"],
    "status": "OK"
}, indent=2))