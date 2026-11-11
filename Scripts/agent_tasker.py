#!/usr/bin/env python3
"""Agent tasker - triggers sub-agents for routine tasks."""
import json, sys

# This automation demonstrates how to trigger sub-agent tasks
# For now, it just reports available tasks that could be automated

tasks = [
    {"id": "build-ai-studio", "description": "Build ai-studio-web Next.js app", "script": "cd D:\\\\XStudio-AntiGravity\\\\ai-studio-web && npm run build"},
    {"id": "test-web", "description": "Run Express web tests", "script": "cd D:\\\\XStudio-AntiGravity\\\\web && node tests/api.test.js"},
    {"id": "test-backend", "description": "Run Firestore backend tests", "script": "cd D:\\\\XStudio-AntiGravity\\\\backend && npx vitest run"},
    {"id": "pytest", "description": "Run Python pytest suite", "script": "cd D:\\\\XStudio-AntiGravity && .venv\\\\Scripts\\\\python.exe -m pytest tests/ -q"},
]

print(json.dumps({"available_tasks": tasks, "note": "Use openclaw sessions_spawn to trigger sub-agents"}, indent=2))