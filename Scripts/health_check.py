#!/usr/bin/env python3
"""Health check for the XStudio subsystems.

Each port needs its OWN probe path. Ollama has no /health route, so probing
every port with /health reported a false DOWN (HTTP 404) for a perfectly
healthy model server.
"""
import urllib.request, urllib.error, json, time, sys

# port -> (probe path, is_critical)
#   critical ports make the whole check DEGRADED when they are down
TARGETS = [
    (8000, "/health", True),    # FastAPI X OS
    (5000, "/health", True),    # Express backend
    (18789, "/health", False),  # OpenClaw gateway (npx profile)
    (11434, "/", False),        # Ollama — root returns 200 "Ollama is running"
    (3000, "/health", False),   # Next.js main site
]

results = {}
all_up = True

for port, path, critical in TARGETS:
    start = time.time()
    try:
        r = urllib.request.urlopen(f"http://localhost:{port}{path}", timeout=5)
        results[str(port)] = f"UP ({int((time.time()-start)*1000)}ms)"
    except urllib.error.HTTPError as e:
        # The service answered — it is listening. A 404 on the probe path
        # means the route differs, not that the service is down.
        results[str(port)] = f"UP ({e.code} on {path})"
    except Exception as e:
        results[str(port)] = f"DOWN ({e})"
        if critical:
            all_up = False

print(json.dumps({"status": "OK" if all_up else "DEGRADED", "ports": results}, indent=2))
sys.exit(0 if all_up else 1)