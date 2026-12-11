[CmdletBinding()]
param(
    [ValidateRange(1, 365)]
    [int]$RetainDays = 14,
    [string]$Destination = ''
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
if (-not $Destination) {
    $Destination = Join-Path $root 'artifacts/backups'
}
$destinationFull = [System.IO.Path]::GetFullPath($Destination)
$backupRoot = [System.IO.Path]::GetFullPath((Join-Path $root 'artifacts/backups'))
if (-not $destinationFull.StartsWith($backupRoot, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "Destination must stay inside artifacts/backups (got: $destinationFull)"
}

$timestamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$targetDir = Join-Path $destinationFull "platform-$timestamp"
New-Item -ItemType Directory -Path $targetDir -Force | Out-Null

$files = @(
    @{ Name = 'store.json'; Path = (Join-Path $root 'web/data/store.json') },
    @{ Name = 'users.json'; Path = (Join-Path $root 'web/data/users.json') }
)
$manifestFiles = @()
foreach ($file in $files) {
    if (-not (Test-Path -LiteralPath $file.Path)) {
        $manifestFiles += @{ name = $file.Name; present = $false }
        continue
    }

    # Validate JSON before preserving it; a corrupt live file must not be
    # reported as a successful backup.
    $null = Get-Content -LiteralPath $file.Path -Raw | ConvertFrom-Json
    $targetFile = Join-Path $targetDir $file.Name
    Copy-Item -LiteralPath $file.Path -Destination $targetFile -Force
    $manifestFiles += @{
        name = $file.Name
        present = $true
        bytes = (Get-Item -LiteralPath $targetFile).Length
        sha256 = (Get-FileHash -LiteralPath $targetFile -Algorithm SHA256).Hash
    }
}

$manifest = @{
    createdAt = (Get-Date).ToString('o')
    root = $root
    files = $manifestFiles
}
$manifestPath = Join-Path $targetDir 'manifest.json'
$manifest | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath $manifestPath -Encoding utf8

# Retention is deliberately limited to timestamped platform-* directories
# inside artifacts/backups, never arbitrary user paths.
$cutoff = (Get-Date).AddDays(-$RetainDays)
Get-ChildItem -LiteralPath $destinationFull -Directory -Filter 'platform-*' |
    Where-Object { $_.CreationTime -lt $cutoff -and $_.FullName -ne $targetDir } |
    ForEach-Object { Remove-Item -LiteralPath $_.FullName -Recurse -Force }

Write-Output (@{
    status = 'ok'
    backup = $targetDir
    manifest = $manifestPath
    files = $manifestFiles.Count
    retainDays = $RetainDays
} | ConvertTo-Json -Depth 4)
