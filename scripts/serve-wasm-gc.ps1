param(
    [int]$Port = 8765
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$WebRoot = Join-Path $Root "target_teavm_wasm_gc\javascript_dist"

if (-not (Test-Path (Join-Path $WebRoot "index.html"))) {
    throw "No built WASM-GC client found at $WebRoot. Build the bundle first."
}

$PythonCmd = Get-Command python -ErrorAction SilentlyContinue
if (-not $PythonCmd) {
    throw "Python was not found on PATH; install Python or run 'python -m http.server' manually."
}

$AlreadyListening = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
if ($AlreadyListening) {
    throw "Port $Port is already in use. Stop its listener or choose another port with -Port."
}

$LogDir = Join-Path $env:TEMP "eag10-wasm-serve"
New-Item -ItemType Directory -Path $LogDir -Force | Out-Null
$Stdout = Join-Path $LogDir "http-server.log"
$Stderr = Join-Path $LogDir "http-server-error.log"
$Proc = Start-Process -FilePath $PythonCmd.Source `
    -ArgumentList @("-m", "http.server", "$Port", "--bind", "127.0.0.1", "--directory", $WebRoot) `
    -WindowStyle Hidden -PassThru -RedirectStandardOutput $Stdout -RedirectStandardError $Stderr

Start-Sleep -Milliseconds 500
if ($Proc.HasExited) {
    Get-Content $Stderr -ErrorAction SilentlyContinue
    throw "HTTP server exited during startup."
}

Write-Host "Serving WASM-GC build at http://127.0.0.1:$Port/"
Write-Host "Server PID: $($Proc.Id)"
Write-Host "Logs: $LogDir"
