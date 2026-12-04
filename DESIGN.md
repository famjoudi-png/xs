# DESIGN.md — HyperFrames Homepage Composition

## Style Prompt
Dark canvas, technical/cinematic motion graphics for an AI video composition platform (HeyGen / HyperFrames). Slate navy background with cyan accent, crisp typography, subtle glow effects, entrance-driven reveals. No default blue (#3b82f6), no Roboto, no grey (#333) body text.

## Colors (bound to :root)
- `--bg`: `#0f172a` (slate-900) — canvas background
- `--panel`: `#1e293b` (slate-800) — card/surface panels
- `--accent`: `#22d3ee` (cyan-400) — primary accent, CTAs, highlights
- `--accent-dim`: `#0891b2` (cyan-600) — hover/active accent
- `--text`: `#f8fafc` (slate-50) — primary body text
- `--text-muted`: `#94a3b8` (slate-400) — secondary labels, captions
- `--glow`: `rgba(34, 211, 238, 0.35)` — accent glow for cards/borders

## Typography
- Headlines: `system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif` (bold, tracking-tight)
- Body: `ui-sans-serif, system-ui, sans-serif` (medium, leading-relaxed)
- Mono (data labels, timestamps): `"SF Mono", "Menlo", monospace` (sm, tabular-nums)

## What NOT to Do
1. Do NOT use `#3b82f6` (default blue) — use `--accent` (#22d3ee) instead.
2. Do NOT use `#333` for body text — use `--text` (#f8fafc) or `--text-muted` (#94a3b8).
3. Do NOT use `Roboto` as a named font — use system-ui font stack.
4. Do NOT use full-screen linear gradients on dark backgrounds (H.264 banding) — use solid bg + localized radial glow.
5. Do NOT animate `visibility` or `display` — use `autoAlpha`.
6. Do NOT use `repeat: -1` — finite repeats only.
7. Do NOT use `position: absolute` on content containers — padding + flex only.

## Motion Character
Technical / cinematic — entrances start at 0.1–0.3s offset, at least 3 different eases per scene (ease-out, back, power2), no infinite loops, all GSAP timelines `paused: true` and registered on `window.__timelines`.
