---
name: openclaw-agent-setup
description: Bind a project workspace to an OpenClaw agent via CLI.
version: 1.0.0
author: Hermes Agent (Nous Research)
license: MIT
platforms: [linux, macos, windows]
metadata:
  hermes:
    tags: [OpenClaw, Agents, Gateway, Approvals, Workspace]
    related_skills: [openclaw-migration]
---

# OpenClaw Agent Setup

Bind a project directory to a named OpenClaw agent so that agent can read and
work the project through the OpenClaw gateway, with full exec access. This is
the agent-binding direction (Hermes/user -> OpenClaw agent); for moving an
OpenClaw setup INTO Hermes, use `openclaw-migration`.

## When to Use

- "Connect / attach / bind this project to OpenClaw and give it full access"
- A workspace needs its own OpenClaw agent (own model, own session state)
- Re-binding a project after a gateway reinstall or config wipe

Don't use for: migrating memories/skills/persona into Hermes (`openclaw-migration`).

## Prerequisites

- `openclaw` CLI on PATH (check with `openclaw --version`)
  - **Pitfall — Windows has TWO installations**: MSIX (WindowsApps, `openclaw.exe`) and npm CLI (`openclaw.cmd` in npm-cache). The MSIX version reads config from the **installing user's profile** (`C:\Users\<installing-user>\.openclaw\openclaw.json`), not the current user. **Use the npm CLI** (`C:\Users\Mohan\AppData\Local\npm-cache\_npx\...\node_modules\.bin\openclaw.cmd`) which respects `OPENCLAW_CONFIG_PATH` and `--config`.
- `~/.openclaw/openclaw.json` exists (gateway bind + agent defaults live here)
- The gateway service exists (on Windows it runs as a Scheduled Task)

- **Ollama provider requires `OLLAMA_API_KEY` env var** (any value works, e.g., `OLLAMA_API_KEY=dummy`). Without it, model resolution fails with "Unknown model: ollama/... Ollama requires authentication to be registered as a provider."

## Procedure

1. **Bring the gateway up.** `openclaw gateway status` — if the runtime is
   stopped, `openclaw gateway start`, wait a few seconds, then probe:
   `curl -s -m 5 http://127.0.0.1:<port>/health -o /dev/null -w "%{http_code}"`
   using the port from `openclaw.json`. Done when the probe returns 200.

   Pitfall: trust the probe, not `gateway status` alone — status can report
   `state Ready` while the runtime is stopped and the connectivity probe
   failed.

   **MSIX-specific note**: On Windows, if the gateway was installed via MSIX
   and you suspect version mismatch or corruption, reinstall the latest
   development MSIX from GitHub releases:
   - Download `OpenClaw-Dev-x64.msix` and `OpenClaw-Dev.cer` from
     https://github.com/openclaw/openclaw-windows-node/releases/latest
   - Import the certificate to trusted store:
     `powershell -Command "Import-Certificate -FilePath 'path\to\OpenClaw-Dev.cer' -CertStoreLocation Cert:\CurrentUser\TrustedPeople"`
   - Install/upgrade the MSIX:
     `powershell -Command "Add-AppxPackage -Path 'path\to\OpenClaw-Dev-x64.msix'"`
   - After installation, the gateway will auto-start; repeat the health probe
     above to verify.

   **MSIX session config location**: The sandbox session.json lives at
   `C:\Users\<installing-user>\AppData\Local\Packages\OpenClawFoundation.OpenClawGateway_*\LocalState\OpenClawGatewayMSIX\session.json`
   (not under the running user's profile). It contains `agentUserName` (the
   session host account), `workspacePath` (the session user's workspace root),
   and `sandboxId`. Update this file when changing workspace path or capabilities.

   **Session host binary staging**: The gateway expects `openclaw-session-host.exe`
   at `<workspace>/.openclaw-session-host/<version>/openclaw-session-host.exe`.
   Source is in the MSIX package at `Program Files\WindowsApps\OpenClawFoundation.OpenClawGateway_*\session-host\x64\`. Copy with admin rights or run
   `openclaw gateway install` which stages it automatically.

2. **On Windows: determine the session host user and accessible paths.**
   The gateway runs as a scheduled task but the session host runs as a
   dedicated service account (e.g., `J9-E3`). Check `C:\Users\<user>\AppData\Local\Packages\OpenClawFoundation.OpenClawGateway_*\LocalState\OpenClawGatewayMSIX\session.json` for `agentUserName` and `workspacePath`. **All agent workspaces and agentDirs MUST be under that user's profile.** Typical accessible roots:
   - `C:\Users\<session-user>\Shared\` (primary workspace root)
   - `C:\Users\<session-user>\.openclaw\workspace\`
   - `C:\Users\<session-user>\.openclaw\agents\<name>\agent` (agent directory)

   Copy project files to the session user's workspace manually (Explorer drag-drop or robocopy as admin) — CLI copy from another user fails with "Access is denied".

3. **Register the agent non-interactively with session-user paths.**
   ```
   openclaw agents add --non-interactive \
     --workspace "C:\\Users\\<session-user>\\Shared\\<project>" \
     --agent-dir "C:\\Users\\<session-user>\\.openclaw\\agents\\<name>\\agent" \
     --model "<provider/model>" <name> --json
   ```
   Done when `openclaw agents list` shows the agent with the right workspace.

   Pitfall: interactive `agents add` prompts hang a non-TTY terminal — always
   pass `--non-interactive` from an agent session.

4. **Grant full exec access.**
   `openclaw approvals allowlist add --agent "*" "**" --json`
   The `**` pattern allowlists every command for every agent. Done when the
   allowlist entry exists and `openclaw approvals pending` / MCP
   `permissions_list_open` reports no open approvals.

   Without this, every command the agent runs queues for human approval and
   long runs stall silently.

5. **Verify MCP connectivity.** Call the `mcp__openclaw__conversations_list`
   tool with empty args. Done when it returns JSON with a conversations count.
   A gateway-connection error means step 1 did not actually finish.

6. **Smoke-test end to end.**
   `openclaw agent --agent <name> -m "<one trivial task>" --timeout 900 --json`
   and parse the output: find the first `{` (the CLI prints a warning line
   before the JSON when it times out), read `status` and `result.payloads[]`.
   Done when `status: ok` and a payload carries the agent's answer.

   **Model override without config changes.** `agent --agent <name> --model <provider/model>` overrides the agent's configured model for that call only. Use this when the agent's model fails auth (e.g., ollama without `OLLAMA_API_KEY`) but a cloud model (nvidia/nemotron-3-ultra-550b-a55b) is available.

   **Persistent agent sessions.** `agent --agent <name> --session-key <key>` creates a durable session (`agent:<name>:<key>`) that survives across CLI calls. Use a fixed key (e.g., `hermes-xstudio-sync`) when you need the same session state for coordination.

   **Deliver through a channel.** `agent --agent <name> --channel a2a --deliver -m "<msg>"` sends through the configured A2A channel and returns the agent's response.

7. **Give slow models room.** For a local model on a small GPU, raise
   `agents.defaults.timeoutSeconds` in `~/.openclaw/openclaw.json` (e.g. 600)
   and pass `--timeout <seconds>` on CLI calls.

8. **Switch to a cloud provider for speed (optional).** If local models are
   too slow on the available GPU, configure an OpenAI-compatible cloud provider:

   ```bash
   # Add provider to models.providers in ~/.openclaw/openclaw.json
   # Example for NVIDIA Nemotron:
   {
     "api": "openai-completions",          # NOT "ollama" — must be OpenAI-compatible
     "baseUrl": "https://integrate.api.nvidia.com/v1",
     "apiKey": "<actual key or env reference>"
   }
   # Register model under that provider, then update agent's model field.
   # Restart gateway reliably: `schtasks /end /tn "OpenClaw Gateway"` then `schtasks /run /tn "OpenClaw Gateway"`
   ```

   Pitfall: provider `api` type MUST match the API style (`openai-completions`
   for chat completions, `openai-chatgpt-responses` for responses API).
   `ollama` type only works for local Ollama endpoints.

9. **Prefer small local models for smoke tests.** On GPUs <8GB VRAM, use
   `hermes3:3b` (~4.3GB) or `qwen2.5:3b` instead of `qwen3:8b` (~5.2GB).
   Large models offload to CPU and take 60–200s/call; small models stay in
   VRAM at ~20–30s/call. Set via `AI_MODEL=hermes3:3b` env var if the test
   runner respects it, or change the agent's model in `openclaw.json`.

10. **Local execution without gateway (--isolated mode).** When gateway is unavailable or config mismatches block CLI access, use the npm CLI with `--isolated`:
    ```bash
    OLLAMA_API_KEY=dummy openclaw agent exec --isolated \
      --cwd "<workspace>" \
      --state-dir "<temp-state-dir>" \
      --model "ollama/hermes3:3b" \
      "<prompt>"
    ```
    - `--isolated` ignores ambient config and runs a local embedded agent
    - `--state-dir` creates/uses a local SQLite state (no gateway conflict)
    - Requires `OLLAMA_API_KEY` set (any value)
    - **Current OpenClaw version rejects config keys**: `capability`, `execAllowlist`, `exec` — these must be removed from `openclaw.json` for `--config` to work

## Pitfalls

- **Windows gateway command jobs need cmd.exe argv, not sh.** `automations add --command "..."` wraps as `sh -lc` which fails with `spawn sh ENOENT` on the Windows gateway service. Create with `--command-argv '["cmd.exe","/c","<abs python.exe>","<abs script.py>"]'` + `--command-cwd <abs dir>` (the pattern the working XStudio Test Suite automation uses). Verify with `automations run <id>` then `automations list` showing `ok`, not `error`.
- **A CLI timeout does not stop the run.** When the CLI times out, the gateway
  may still be executing the turn — check `openclaw gateway status` and the
  session transcript before retrying or rerunning with `--local`, or the task
  runs twice.
- **Run long agent calls in the background** and poll, not in a foreground
  terminal wait — foreground waits are capped well below a slow model's
  per-call latency.
- **Pick a model that fits VRAM for smoke tests.** A model larger than the GPU
  offloads to CPU and takes minutes per call; smoke-test with a small model,
  save the big one for real work.
- **Agent registration drops persona files into the workspace root**
  (`AGENTS.md`, `IDENTITY.md`, `SOUL.md`, `USER.md`). They stay untracked in
  git — surface them to the user or gitignore them; never commit silently.
- **MSIX gateway trust failures on Windows.** If you see errors about
  "isolated-session contract" or signature trust after MSIX installation,
  the development certificate (`OpenClaw-Dev.cer`) must be trusted in the
  appropriate certificate store. For per-user installs, trust to
  `CurrentUser\TrustedPeople`; for system-wide, use `LocalMachine\TrustedPeople`
  (requires admin). After trusting, reinstall the MSIX and verify with
  `curl -s http://127.0.0.1:<port>/health`.
- **Windows gateway runs agents as a DIFFERENT user (isolated session).** The gateway scheduled task runs under the installing user (e.g., Mohan) but spawns the session host as a dedicated service account (e.g., J9-E3, A2-X6). Agents CANNOT access the CLI user's files — they only see the session host user's profile: `C:\Users\<session-user>\Shared\...` or `C:\Users\<session-user>\.openclaw\workspace\...`. **Workspace and agentDir MUST point inside the session host user's profile.** Copy project files there manually (Explorer drag-drop or robocopy as admin) — CLI copy fails with "Access is denied".
- **Gateway CLI stop/start is broken on Windows.** `openclaw gateway stop/start` and `--force` variants fail. Restart reliably with: `schtasks /end /tn "OpenClaw Gateway"` (ignore exit 125 if not running), then `schtasks /run /tn "OpenClaw Gateway"`.
- **Allowlist has no `list` subcommand.** Grant full exec with: `openclaw approvals allowlist add --agent "*" "**" --json` (pattern `**` for all commands).
- **Agent dir must be readable by session host.** The `agentDir` in registration must exist in the session host user's profile (`C:\Users\<session-user>\.openclaw\agents\<name>\agent`). If created in CLI user's profile, agent registration succeeds but invocation fails with "unknown agent id" because session host can't read the agent database.
- **Dual SQLite databases on Windows MSIX.** The gateway maintains state in TWO databases:
  1. Installing user's DB: `~/.openclaw/state/openclaw.sqlite` (CLI tools read this)
  2. Session host user's DB: `C:\Users\<session-user>\.openclaw\state\openclaw.sqlite` (gateway runtime reads this)
  Both must be updated when changing workspace paths. Key tables:
  - `workspace_setup_state`: stores `workspace_path` and `workspace_key` (SHA256 of lowercase path)
  - `config_machine_state`: JSON blob at `state_key='plugins.installedIndex'` contains `workspaceDir`
  Update both DBs or the gateway will fail to find the workspace.
- **Offline maintenance lock contention.** When the gateway process (node.exe) holds the session host user's database in "offline maintenance" mode, it renews a lock every few seconds. Cross-session kill attempts fail with "Access is denied". The only reliable fix is a **reboot**. After reboot, run `openclaw doctor --fix` to complete maintenance, then `openclaw gateway install` to reinstall the scheduled task, then start the gateway.
- **Config_machine_state JSON blob update.** The `plugins.installedIndex` value is a JSON string, not a flat column. Update by parsing JSON, modifying `workspaceDir`, and writing back — string REPLACE on the blob corrupts it.
- **workspace_setup_state hash.** The `workspace_key` is `lower(hex(sha256(lowercase(path))))`. When changing workspace path, compute the new hash and update both `workspace_path` and `workspace_key`.
- **Dual OpenClaw installations on Windows (MSIX + npm CLI).** Two `openclaw` binaries exist:
  1. **MSIX**: `C:\Users\Mohan\AppData\Local\Microsoft\WindowsApps\openclaw.exe` — reads config from **installing user's profile** (`C:\Users\N7-C6\.openclaw\openclaw.json` — missing on this machine). **Can be reconfigured via `OPENCLAW_CONFIG_PATH` env var** — set it to point to a user-writable `openclaw.json` when the MSIX reads from an inaccessible profile. The env var is honored by the MSIX CLI and overrides the profile default.
  2. **npm CLI**: `C:\Users\Mohan\AppData\Local\npm-cache\_npx\...\node_modules\.bin\openclaw.cmd` — respects `--config`, `OPENCLAW_CONFIG_PATH`, `--state-dir`, and `--isolated`. **Always use the npm CLI** (run `npx openclaw@latest` or use the full path).
- **Ollama requires `OLLAMA_API_KEY` env var.** Any value works (`OLLAMA_API_KEY=dummy`). Without it, `ollama/...` models fail with "Unknown model... Ollama requires authentication to be registered as a provider."
- **Config validation rejects deprecated keys.** Current OpenClaw version (2026.10.4) rejects: `agents.entries.<name>.capability`, `agents.entries.<name>.execAllowlist`, and root `exec` key. Remove these from `openclaw.json` before using `--config`.

- **Gateway recovery recipe (Windows, MSIX + npm CLI dual install):** When the gateway fails to start with "Could not free port" or "offline maintenance" errors:
  1. Kill any accessible node.exe processes for the gateway port
  2. Clean the config: remove `capability`, `execAllowlist`, `exec` from `~/.openclaw/openclaw.json`
  3. Backup and delete the state directory: `mv ~/.openclaw/state ~/.openclaw/state.bak.$(date +%s)`
  4. Run `openclaw doctor --fix` to reinitialize databases
  5. Run `openclaw gateway install --force` to reinstall the Scheduled Task
  6. If the old port is still held by an unkillable process (PID 24352 in our case), change `gateway.port` in config to a new port (e.g., 64838) and repeat step 5
  7. Verify with `openclaw gateway status` and `curl http://127.0.0.1:<port>/health`
- **Gateway port mismatch.** The xstudio-antigravity config uses port 18789, but the running gateway was on 64836. Verify with `openclaw gateway status` and `curl /health` on the actual port.

## References

- `references/gateway-recovery.md` — step-by-step recovery when the Windows gateway won't start due to port conflicts, SQLite locks, or config validation errors
- `references/a2a-coordination.md` — setting up A2A channels for agent-to-agent coordination (Hermes <-> xstudio)

## Verification

- [ ] Gateway probe returns 200 on the configured port
- [ ] `openclaw agents list` shows the agent bound to the project workspace
- [ ] Allowlist entry `**` present; no open approvals
- [ ] MCP `conversations_list` returns JSON without a connection error

   **Agent sessions are not MCP conversations.** Agent sessions created via `agent --session-key` are tracked by the agent harness, not by the MCP conversation store. `conversations_list` may return `0` even when agent sessions exist and respond. To expose an agent session to MCP `messages_send`, configure a channel first (`channels add --channel a2a --agent <name>`) and deliver through it; agent sessions alone do not register as MCP conversations.
- [ ] End-to-end smoke test returns `status: ok` with a payload
- [ ] Timeout config matches the model's real per-call latency
