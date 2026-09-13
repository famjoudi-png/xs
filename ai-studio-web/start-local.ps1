#!/usr/bin/env pwsh
# X Studio Web - Local Deployment Server
# Usage: .\start-local.ps1

Write-Host "=" * 60
Write-Host "X Studio Web - Local Deployment Server"
Write-Host "=" * 60
Write-Host ""

# Change to project directory
$projectDir = "C:\Users\Mohan\Open code\ai-studio-web"
if (Test-Path $projectDir) {
    Set-Location $projectDir
    Write-Host "📁 Project directory: $projectDir" -ForegroundColor Green
} else {
    Write-Host "❌ Project directory not found!" -ForegroundColor Red
    return
}

# Check if out/ folder exists
$outFolder = Join-Path $projectDir "out"
if (Test-Path $outFolder) {
    Write-Host "📦 Static export folder: $outFolder" -ForegroundColor Green
    Write-Host "🌐 Starting HTTP server on port 3000..." -ForegroundColor Cyan
    
    # Start Python HTTP server
    $process = Start-Process -FilePath "python" -ArgumentList "-m", "http.server", "3000", "--directory", $outFolder -PassThru
    
    Write-Host ""
    Write-Host "=" * 60
    Write-Host "Server started successfully!" -ForegroundColor Green
    Write-Host "🌐 Access your site at: http://localhost:3000" -ForegroundColor Yellow
    Write-Host "📄 Total: 30 static HTML pages" -ForegroundColor Yellow
    Write-Host "=" * 60
    Write-Host ""
    Write-Host "Available key pages:" -ForegroundColor Cyan
    Write-Host "  /  - Home page" -ForegroundColor White
    Write-Host "  /login  - Login page" -ForegroundColor White
    Write-Host "  /dashboard  - Dashboard" -ForegroundColor White
    Write-Host "  /hubs/X_CREATIVE  - Creative Hub" -ForegroundColor White
    Write-Host "  /portfolio  - Portfolio" -ForegroundColor White
    Write-Host "  /nexus  - Cost Calculator" -ForegroundColor White
    Write-Host "  /academy  - Academy" -ForegroundColor White
    Write-Host "  /blog  - Blog" -ForegroundColor White
    Write-Host "  /store  - Store" -ForegroundColor White
    Write-Host "  /contact  - Contact" -ForegroundColor White
    Write-Host ""
    Write-Host "Press Ctrl+C to stop the server" -ForegroundColor DarkYellow
} else {
    Write-Host "❌ 'out/' folder not found! Run 'npm run build' first." -ForegroundColor Red
}