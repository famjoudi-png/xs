#!/usr/bin/env python3
"""Health check for 6 XStudio subsystems."""
import urllib.request, json, time, sys

ports = [8000, 5000, 18789, 11434, 3000]
results = {}
all_up = True

for p in ports:
    start = time.time()
    try:
        r = urllib.request.urlopen(f'http://localhost:{p}/health', timeout=5)
        results[p] = f'UP ({int((time.time()-start)*1000)}ms)'
    except Exception as e:
        results[p] = f'DOWN ({e})'
        if p in (8000, 5000):  # critical ports
            all_up = False

print(json.dumps({"status": "OK" if all_up else "DEGRADED", "ports": results}, indent=2))
sys.exit(0 if all_up else 1)