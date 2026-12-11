#!/usr/bin/env python3
"""Rollback guard - triggers on deploy failure to verify rollback works."""
import sys, json, os
from pathlib import Path

project_root = Path(__file__).resolve().parents[1]

# This would typically be triggered by a deploy failure event
# For now, we'll check if there are recent deployment artifacts and verify rollback capability

results = {
    "checked_at": str(project_root),
    "checks": {}
}

# Check Docker image exists (from xos-deploy CI)
docker_dir = project_root / ".docker"
if docker_dir.exists():
    results["checks"]["docker_build_dir"] = "exists"
else:
    results["checks"]["docker_build_dir"] = "missing"

# Check for CI artifacts
github_actions = project_root / ".github" / "workflows"
if github_actions.exists():
    workflows = list(github_actions.glob("*.yml"))
    results["checks"]["github_workflows"] = [w.name for w in workflows]

# Check for rollback scripts or procedures
rollback_scripts = list(project_root.glob("*rollback*"))
results["checks"]["rollback_scripts"] = [s.name for s in rollback_scripts]

# Check if we can build docker image (basic check)
dockerfile = project_root / "Dockerfile"
results["checks"]["dockerfile"] = "exists" if dockerfile.exists() else "missing"

# Check if k8s/compose configs exist
k8s_dir = project_root / "k8s"
compose_file = project_root / "docker-compose.yml"
results["checks"]["k8s_dir"] = "exists" if k8s_dir.exists() else "missing"
results["checks"]["docker_compose"] = "exists" if compose_file.exists() else "missing"

# Summary
all_good = all(
    v != "missing" 
    for v in results["checks"].values() 
    if isinstance(v, str)
)

results["status"] = "OK" if all_good else "ROLLBACK_CAPABILITY_LIMITED"
results["message"] = "Manual verification recommended for full rollback test"

print(json.dumps(results, indent=2))
sys.exit(0 if all_good else 1)