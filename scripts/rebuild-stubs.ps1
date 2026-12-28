<#
.SYNOPSIS
Re-apply the whole-method WASM-GC stubs after a fresh generateWasmGC.

.DESCRIPTION
Based on Eag190's scripts/rebuild-stubs.sh. Every generateWasmGC produces a new
classes.wasm, which wipes the stubs and shifts code indices, so indices are
always re-measured from the artifact in front of us.

With no arguments the script sweeps for failures, derives the stub kind from the
module's own type section, stubs, validates, and re-sweeps. You may also pass
explicit specs, e.g. -Specs 25476:none 33798:none (comma-separated also works).
#>
param(
    [string[]]$Specs = @()
)

$ErrorActionPreference = "Stop"

if ($Specs.Count -gt 0) {
    $Specs = @($Specs -join ' ' -split '[\s,]+' | Where-Object { $_ })
}

$Root = Split-Path -Parent $PSScriptRoot
$JsDir = Join-Path $Root "target_teavm_wasm_gc\javascript"
$Wasm = Join-Path $JsDir "classes.wasm"
$Teadbg = Join-Path $JsDir "classes.wasm.teadbg"
$TempDir = Join-Path $env:TEMP "opencode"
New-Item -ItemType Directory -Path $TempDir -Force | Out-Null

$PythonCmd = Get-Command python -ErrorAction SilentlyContinue

$Backup = Join-Path $TempDir "classes-unstubbed.wasm"
$SweepInputOut = Join-Path $TempDir "sweep-fresh.out.wasm"
$SweepFinalOut = Join-Path $TempDir "sweep-stubbed.out.wasm"
$SweepFreshLog = Join-Path $TempDir "sweep-fresh.log"
$SweepFinalLog = Join-Path $TempDir "sweep-stubbed.log"

if (-not (Test-Path $Wasm)) {
    throw "No $Wasm - run :target_teavm_wasm_gc:generateWasmGC first"
}

Copy-Item $Wasm $Backup -Force
$freshSize = (Get-Item $Wasm).Length
Write-Host "=== fresh build: size=$freshSize ==="
Write-Host "backup: $Backup"

Write-Host "=== sweep of the fresh (unstubbed) build ==="
$sweepText = (& node (Join-Path $PSScriptRoot "wasm-error-sweep.mjs") $Backup $SweepInputOut 500 600 2>&1 | Tee-Object -FilePath $SweepFreshLog | Out-String)
Write-Host $sweepText

$codeIndices = @([regex]::Matches($sweepText, "code#(\d+)") | ForEach-Object { [int]$_.Groups[1].Value } | Sort-Object -Unique)
if ($codeIndices.Count -eq 0) {
    Write-Host "No failing bodies; validating as-is."
} else {
    if ($Specs.Count -eq 0) {
        Write-Host "=== deriving stub kinds from the module type section ==="
        if ($PythonCmd) {
            $derived = (& python (Join-Path $PSScriptRoot "derive-stub-kinds.py") $Backup $codeIndices 2>$null | Out-String)
        } else {
            Write-Host "python not found; using Node.js stub helpers"
            $derived = (& node (Join-Path $PSScriptRoot "derive-stub-kinds.mjs") $Backup $codeIndices 2>$null | Out-String)
        }
        $derived = $derived.Trim()
        if ($derived -notmatch '^\d+:(none|i32|trap)') {
            throw "Expected derived specs, got:`n$derived"
        }
        $Specs = @($derived -split '\s+')
    }

    Write-Host "=== stubbing: $($Specs -join ' ') ==="
    if ($PythonCmd) {
        & python (Join-Path $PSScriptRoot "stub-wasm-funcs.py") $Backup $Wasm @Specs
        if ($LASTEXITCODE -ne 0) { throw "stub-wasm-funcs.py failed" }
    } else {
        & node (Join-Path $PSScriptRoot "stub-wasm-funcs.mjs") $Backup $Wasm @Specs
        if ($LASTEXITCODE -ne 0) { throw "stub-wasm-funcs.mjs failed" }
    }

    $stubbedSize = (Get-Item $Wasm).Length
    if ($stubbedSize -ne $freshSize) {
        throw "FATAL: size changed ($freshSize -> $stubbedSize) - .teadbg offsets would shift"
    }
}

Write-Host "=== validating ==="
$validation = & node -e "const fs=require('fs');try{new WebAssembly.Module(fs.readFileSync(process.argv[1]));console.log('VALID')}catch(e){console.log(e.toString());process.exit(1)}" $Wasm 2>&1
if ($LASTEXITCODE -ne 0) { throw $validation }
Write-Host $validation

Write-Host "=== sweep of the installed build (must be clean) ==="
$sweepFinal = (& node (Join-Path $PSScriptRoot "wasm-error-sweep.mjs") $Wasm $SweepFinalOut 500 600 2>&1 | Tee-Object -FilePath $SweepFinalLog | Out-String)
Write-Host $sweepFinal
if ($sweepFinal -notmatch "status=clean masked=0") {
    throw "FATAL: installed build is not clean - STOP, do not chain a fix onto this"
}

Write-Host "=== installed ==="
$hash = (Get-FileHash $Wasm -Algorithm SHA256).Hash
Write-Host "size=$((Get-Item $Wasm).Length) sha256=$hash"
Write-Host "teadbg=$Teadbg"
