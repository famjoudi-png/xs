---
name: secret-scan
description: اسکن قبل از کامیت برای رازهای لو رفته (nvapi-, sk-, AIza-, key-) در کل ریپازیتوری. Trigger: pre-commit hook. Policy: zero-tolerance.
version: 1.0.0
author: X Studio
preferred_model: none (regex-based deterministic)
fallback_model: none
tags: [security, secrets, precommit, anticipated-sa5]
---

# Secret Scan Skill — X Studio

## Goal
Pre-commit secret scanning to prevent leaking API keys and credentials into git history.

## Input
- staged files (`git diff --cached --name-only`)
- regex patterns: `nvapi-`, `sk-`, `AIza`, `sk-or-`, `nvidia-`, `API_KEY=`, `SECRET=`
- paths to ignore: `.git/`, `node_modules/`, `.venv/`

## Output
- `CLEAN` if no secrets found
- `SECRETS_FOUND` with file paths and line numbers
- Block commit if SECRETS_FOUND

## Rules
- Run before every `git commit` (pre-commit hook)
- Zero-tolerance: any match blocks the commit
- Never commit actual key values, only SecretRefs
- Log result in `openclaw automations scratch secret-precommit`

## System Prompt
You are the Secret Scan Agent of X Studio.
Scan staged files for API key patterns. Block commit on any match. Report CLEAN or SECRETS_FOUND with locations.

## Automation Integration
- jobId: `secret-precommit`
- اجرا: قبل از هر `git commit`
- scratch: `secrets_found`, `clean_status`, `blocked_commits`