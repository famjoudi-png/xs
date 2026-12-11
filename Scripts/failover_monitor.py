#!/usr/bin/env python3
"""Failover monitor for NVIDIA Build -> Ollama chain."""
from pathlib import Path
import urllib.request, json, time, sys, os
PROJECT_ROOT = str(Path(__file__).resolve().parents[1])

# Config
NVIDIA_BASE = "https://integrate.api.nvidia.com/v1"
OLLAMA_BASE = "http://127.0.0.1:11434/v1"
ERROR_THRESHOLD = 0.03  # 3%
WINDOW_MINUTES = 5

# Simple in-memory state (could persist to file)
state_file = str(Path(__file__).resolve().parents[1] / "scripts" / "failover_state.json")

def load_state():
    try:
        with open(state_file) as f:
            return json.load(f)
    except:
        return {"errors": [], "provider": "nvidia", "fallback_count": 0}

def save_state(state):
    with open(state_file, 'w') as f:
        json.dump(state, f)

def check_provider(provider):
    """Check if provider is healthy."""
    try:
        if provider == "nvidia":
            url = f"{NVIDIA_BASE}/models"
            headers = {"Authorization": f"Bearer {os.environ.get('NVIDIA_API_KEY', '')}"}
            req = urllib.request.Request(url, headers=headers)
            urllib.request.urlopen(req, timeout=10)
        else:
            url = f"{OLLAMA_BASE}/tags"
            urllib.request.urlopen(url, timeout=10)
        return True
    except:
        return False

state = load_state()
now = time.time()

# Clean old errors outside window
state["errors"] = [e for e in state["errors"] if now - e < WINDOW_MINUTES * 60]

# Check current provider
healthy = check_provider(state["provider"])
if not healthy:
    state["errors"].append(now)

error_rate = len(state["errors"]) / (WINDOW_MINUTES * 60 / 10)  # rough rate per check

if error_rate > ERROR_THRESHOLD and state["provider"] != "ollama_qwen":
    # Failover
    if state["provider"] == "nvidia":
        state["provider"] = "ollama_hermes"
    elif state["provider"] == "ollama_hermes":
        state["provider"] = "ollama_qwen"
    state["fallback_count"] += 1
    state["errors"] = []  # reset after failover
    print(f"FAILOVER -> {state['provider']}")
elif error_rate == 0 and state["provider"] != "nvidia" and len(state["errors"]) == 0:
    # Recovery after 10 min clean
    if now - (state.get("last_error", 0) or now) > 600:
        state["provider"] = "nvidia"
        print("RECOVERED -> nvidia")

if not healthy:
    state["last_error"] = now

save_state(state)
print(json.dumps({"provider": state["provider"], "fallback_count": state["fallback_count"], "error_rate": error_rate}, indent=2))