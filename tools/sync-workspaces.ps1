<#
  sync-workspaces.ps1 — XStudio dual-workspace synchroniser (two-way)
  Canonical (source-of-truth) : C:\Users\Mohan\Documents\XStudio\XStudio-AntiGravity
  Mirror   (tooling sandbox)   : D:\XStudio-AntiGravity

  Ownership rules (never clobber the other agent's newer work):
    * "xstudio-core"   -> core team owns : root source, web/server, web/public,
                                        xos_services/scraper, xos_services/main.py,
                                        memory, hooks, .github, ai-studio-web
    * "hermes-factory" -> Hermes owns    : xos_services/video_factory,
                                        Scripts\*.py (content factory),
                                        outputs\, storage\, web\data\, knowledge_router.py

  Usage:
    .\tools\sync-workspaces.ps1              # mirror -> canonical (core) + canonical -> mirror (hermes)
    .\tools\sync-workspaces.ps1 -Reverse     # canonical -> mirror (core) + canonical -> mirror (hermes)
    .\tools\sync-workspaces.ps1 -CoreOnly    # core-owned paths only (never touches Hermes-owned files)
    .\tools\sync-workspaces.ps1 -DryRun      # preview only
  Overwritten files are backed up under <destination>\.sync-backup\<timestamp>\.
#>
param(
  [switch]$DryRun,
  [switch]$Reverse,
  [switch]$CoreOnly,
  [string]$Canonical = 'C:\Users\Mohan\Documents\XStudio\XStudio-AntiGravity',
  [string]$Mirror    = 'D:\XStudio-AntiGravity'
)
$ErrorActionPreference = 'Stop'
$ts = Get-Date -Format 'yyyyMMdd-HHmmss'
New-Item -ItemType Directory -Force -Path (Join-Path $Canonical '.sync-backup') | Out-Null
$log = Join-Path $Canonical ".sync-backup\sync-$ts.log"

function Say($m) {
  $line = "[$(Get-Date -Format 'HH:mm:ss')] $m"
  Write-Host $line
  Add-Content -Path $log -Value $line
}

function Copy-FileSafe($rel, $from, $to, $backupRoot) {
  $src = Join-Path $from $rel
  $dst = Join-Path $to $rel
  if (-not (Test-Path $src)) { Say "SKIP (missing src): $rel"; return }
  if (Test-Path $dst) {
    $h1 = (Get-FileHash $src -Algorithm MD5).Hash
    $h2 = (Get-FileHash $dst -Algorithm MD5).Hash
    if ($h1 -eq $h2) { Say "SAME : $rel"; return }
    $bk = Join-Path $backupRoot $rel
    New-Item -ItemType Directory -Force -Path (Split-Path $bk) | Out-Null
    Copy-Item $dst $bk -Force
    Say "OVERWRITE (backed up): $rel"
  } else {
    New-Item -ItemType Directory -Force -Path (Split-Path $dst) | Out-Null
    Say "NEW  : $rel"
  }
  if (-not $DryRun) { Copy-Item $src $dst -Force }
}

function Copy-FileSafeIfOlder($rel, $from, $to, $backupRoot) {
  # Like Copy-FileSafe but never overwrites a destination file that is NEWER
  # than the source (protects the other agent's concurrent edits).
  $src = Join-Path $from $rel
  $dst = Join-Path $to $rel
  if (-not (Test-Path $src)) { Say "SKIP (missing src): $rel"; return }
  if (Test-Path $dst) {
    $h1 = (Get-FileHash $src -Algorithm MD5).Hash
    $h2 = (Get-FileHash $dst -Algorithm MD5).Hash
    if ($h1 -eq $h2) { Say "SAME : $rel"; return }
    $srcTime = (Get-Item $src).LastWriteTimeUtc
    $dstTime = (Get-Item $dst).LastWriteTimeUtc
    if ($dstTime -gt $srcTime) {
      Say "SKIP (destination newer - concurrent edit kept): $rel"
      return
    }
    $bk = Join-Path $backupRoot $rel
    New-Item -ItemType Directory -Force -Path (Split-Path $bk) | Out-Null
    Copy-Item $dst $bk -Force
    Say "OVERWRITE (backed up): $rel"
  } else {
    New-Item -ItemType Directory -Force -Path (Split-Path $dst) | Out-Null
    Say "NEW  : $rel"
  }
  if (-not $DryRun) { Copy-Item $src $dst -Force }
}

function Copy-TreeSafe($sub, $from, $to, $backupRoot, $exclude = @()) {
  $srcDir = Join-Path $from $sub
  if (-not (Test-Path $srcDir)) { Say "SKIP tree (missing): $sub"; return }
  Get-ChildItem $srcDir -Recurse -File -Force | ForEach-Object {
    $rel = $_.FullName.Substring($from.Length + 1)
    if ($exclude | Where-Object { $rel -like $_ }) { return }
    Copy-FileSafe $rel $from $to $backupRoot
  }
}

Say "=== XStudio workspace sync === canonical=$Canonical mirror=$Mirror reverse=$Reverse dryRun=$DryRun ==="

$coreFiles = @(
  'main.py','agent.py','app.py','config.py','guard.py','ingest.py','service_config.py',
  '.env','.env.local','.env.txt','package.json','package-lock.json',
  'start-all.bat','run-build.bat','check-out.ps1',
  'AGENTS.md','SOUL.md','USER.md','MEMORY.md','IDENTITY.md','DREAMS.md','DESIGN.md',
  'DECISIONS_G1-G5.md','OPENCLAW_MASTER_PROMPT.md','INTEGRATION_GUIDE.md','README.md',
  'README_IMPLEMENTATION.md','PROJECT_DEVELOPMENT_REPORT.md','PROJECT_ACTIONS_REPORT.md',
  'Dockerfile','.dockerignore','.gitignore','.gitattributes',
  'requirements.txt','requirements-api.txt','requirements-cognitive.txt',
  'netlify.toml','index.html','deep_analysis.md',
  'xos_services\main.py','tools\sync-workspaces.ps1','SYNC_STATE.md'
)
$coreTrees = @(
  @{ path = 'web\server';          exclude = @('*\node_modules\*') },
  @{ path = 'web\public';          exclude = @() },
  @{ path = 'web\package.json';    exclude = @() },
  @{ path = 'web\package-lock.json'; exclude = @() },
  @{ path = 'xos_services\scraper'; exclude = @('*\__pycache__\*') },
  @{ path = 'ai-studio-web';       exclude = @('*\node_modules\*','*\.next\*','*\out\*','*.zip') },
  @{ path = 'hooks';               exclude = @() },
  @{ path = '.github';             exclude = @() },
  @{ path = 'memory';              exclude = @('*\dreaming\*') }
)

if ($Reverse) {
  Say "--- Phase A': canonical -> mirror (core) ---"
  $backupRoot = Join-Path $Mirror ".sync-backup\$ts"
  foreach ($f in $coreFiles) { Copy-FileSafe $f $Canonical $Mirror $backupRoot }
  foreach ($t in $coreTrees) { Copy-TreeSafe $t.path $Canonical $Mirror $backupRoot $t.exclude }
} else {
  Say "--- Phase A: mirror -> canonical (core) ---"
  $backupRoot = Join-Path $Canonical ".sync-backup\$ts"
  foreach ($f in $coreFiles) { Copy-FileSafe $f $Mirror $Canonical $backupRoot }
  foreach ($t in $coreTrees) { Copy-TreeSafe $t.path $Mirror $Canonical $backupRoot $t.exclude }
}

Say "--- Phase B: canonical -> mirror (hermes-factory) ---"
if ($CoreOnly) {
  Say "SKIP Phase B (-CoreOnly): Hermes-owned paths are not touched."
} else {
  $hermesFiles = @(
    'xos_services\video_factory\__init__.py',
    'xos_services\video_factory\discovery.py',
    'xos_services\video_factory\engine.py',
    'xos_services\video_factory\router.py',
    'xos_services\video_factory\schemas.py',
    'xos_services\knowledge_router.py',
    'Scripts\assembly_agent.py','Scripts\audio_agent.py','Scripts\content_agent.py',
    'Scripts\discovery_agent.py','Scripts\media_render.py','Scripts\publish_agent.py',
    'Scripts\run_factory.py','Scripts\video_agent.py','Scripts\factory_common.py',
    'Scripts\data\molana_ghazals.json',
    'tests\_crawlee_probe.py','tests\_crawlee_raw.py','tests\_pw_raw.py','tests\_pw_raw2.py',
    'tests\factory_probe.py','tests\test_factory_agents.py','tests\test_media_render_fit.py'
  )
  $hermesBackup = Join-Path $Mirror ".sync-backup\$ts"
  foreach ($f in $hermesFiles) { Copy-FileSafeIfOlder $f $Canonical $Mirror $hermesBackup }
  Copy-TreeSafe 'outputs'  $Canonical $Mirror $hermesBackup
  Copy-TreeSafe 'storage'  $Canonical $Mirror $hermesBackup
  Copy-TreeSafe 'web\data\factory' $Canonical $Mirror $hermesBackup
}

Say "=== sync complete (dryRun=$DryRun). log=$log ==="
if (-not $DryRun) { Say "backups: $backupRoot" }

