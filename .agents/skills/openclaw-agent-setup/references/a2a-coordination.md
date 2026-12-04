# A2A Coordination Channels

Set up an Agent-to-Agent (A2A) channel for coordinating between Hermes and an OpenClaw agent (e.g., xstudio).

## Create the channel

```
openclaw channels add --channel a2a --agent <agent-name> --name <channel-display-name>
```

Example:
```
openclaw channels add --channel a2a --agent xstudio --name hermes-xstudio-sync
```

Done when `openclaw channels list` shows the channel as `enabled` (it may show `not configured, stopped` — that is normal for A2A; it still accepts `send`/`broadcast` actions).

## Deliver a message through the channel

```
openclaw agent --agent <agent-name> --channel a2a --deliver -m "<message>" --timeout 120 --json
```

Done when the response payload contains the agent's reply.

## Verify channel

```
openclaw channels capabilities --channel a2a
openclaw channels status --channel a2a
```

A2A supports `chatTypes=direct` with actions `send` and `broadcast`.

## MCP conversation vs agent session

Agent sessions created via `agent --session-key <key>` are tracked by the agent harness (`agent:<name>:<key>`), NOT by the MCP conversation store. `mcp__openclaw__conversations_list` may return `0` even when agent sessions exist and respond.

To expose an agent session to MCP `messages_send`:
1. Create the A2A channel: `channels add --channel a2a --agent <name>`
2. Deliver through it: `agent --agent <name> --channel a2a --deliver -m "<msg>"`
3. Then `mcp__openclaw__conversations_list` should show the conversation.

Agent sessions alone do not register as MCP conversations — a configured channel is required for MCP visibility.

## Pitfalls

- `channels login` does not work for A2A (`Channel "a2a" does not support login`) — A2A is configured via `channels add`, not login.
- A2A channel may show `stopped` status even when `agent --channel a2a --deliver` works — status and delivery are independent.
- If `messages_send` returns `Conversation not found`, the agent session was not created through a configured channel; deliver through the channel first, then retry MCP.

## Related

- `openclaw channels list --all` — see installable channel catalog
- `openclaw agents list --bindings` — see which agents have A2A provider configured
