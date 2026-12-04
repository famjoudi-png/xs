# Gateway Recovery Reference (Windows MSIX + npm CLI)

Use when `openclaw gateway start` fails with:
- "Could not free port X: port X is still busy after --force"
- "Config health-state write failed: OpenClaw state at ... is undergoing offline maintenance"
- Connectivity probe fails despite `gateway status` reporting `running`

## Root Causes on Windows

1. **Dual installation conflict**: MSIX gateway (system service) + npm CLI config point to different users' state databases
2. **SQLite offline maintenance lock**: Gateway node.exe holds the session host user's DB in maintenance mode; cross-session kill fails with "Access is denied"
3. **Stale process holds the port**: Old gateway PID (e.g., 24352) stays in LISTENING state; `taskkill /PID /F` fails with "Access is denied" because it runs as a different service account
4. **Config validation failure**: Deprecated keys (`capability`, `execAllowlist`, `exec`) in `openclaw.json` prevent `--config` from working

## Recovery Steps (Tested 2026-10-22)

```bash
# 1. Use the npm CLI (not MSIX openclaw.exe)
OPENCLAW="C:/Users/Mohan/AppData/Local/npm-cache/_npx/87115a8ab6c363bd/node_modules/.bin/openclaw.cmd"

# 2. Check actual port usage
netstat -ano | findstr "6483[68]"

# 3. Clean config — remove deprecated keys from ~/.openclaw/openclaw.json
#    Remove from agents.entries.<name>: capability, execAllowlist
#    Remove root: exec

# 4. Backup and nuke state directory
mv "C:/Users/Mohan/.openclaw/state" "C:/Users/Mohan/.openclaw/state.bak.$(date +%s)"

# 5. Reinitialize databases
$OPENCLAW doctor --fix

# 6. Reinstall gateway scheduled task
$OPENCLAW gateway install --force

# 7. If old port still stuck, change port in config and reinstall
#    Edit ~/.openclaw/openclaw.json: gateway.port = 64838 (or any free port)
#    $OPENCLAW gateway install --force

# 8. Start and verify
$OPENCLAW gateway start
curl -s http://127.0.0.1:64838/health  # expect 200
```

## Verification Checklist

- [ ] `openclaw gateway status` shows `Runtime: running` with a PID
- [ ] `Connectivity probe: ok`
- [ ] `curl /health` returns 200
- [ ] `openclaw agent exec --isolated ...` works (bypasses gateway entirely)
- [ ] `openclaw agent exec ...` works (through gateway)

## Notes

- The old stuck process (PID 24352) may remain in `netstat` output but won't interfere once the gateway runs on a different port
- Reboot is the only reliable way to clear the unkillable process; changing ports avoids the need
- `--isolated` mode with `--state-dir` is a reliable fallback when gateway is unrecoverable
- Always set `OLLAMA_API_KEY=dummy` for local Ollama models
