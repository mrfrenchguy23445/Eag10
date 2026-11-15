<#
  port.ps1 - mechanical 1.10 -> Eaglercraft porting steps for the Eag10 workspace.
  Run from the repo root (the folder that contains src\ and build.gradle.kts).

    .\port.ps1                  report only, changes nothing
    .\port.ps1 -Apply           back up, apply the rewrites, write the report, compile
    .\port.ps1 -Apply -NoCompile

  If scripts are blocked:
    powershell -ExecutionPolicy Bypass -File .\port.ps1 -Apply

  Dry-run counts are approximate: each rule is counted against the files on disk,
  so a rule that depends on an earlier rule's output can be under-counted.
#>
param([switch]$Apply, [switch]$NoCompile)

$ErrorActionPreference = 'Stop'
$root   = (Get-Location).Path
$utf8   = New-Object System.Text.UTF8Encoding $false
$stamp  = Get-Date -Format 'yyyyMMdd-HHmmss'
$backup = Join-Path $root "_port_backup\$stamp"
$report = New-Object System.Collections.Generic.List[string]
function Log($s) { $report.Add([string]$s); Write-Host $s }

$mcRoot = "$root\src\main\java\net\minecraft\"
if (-not (Test-Path $mcRoot)) { throw "Run this from the repo root (src\main\java\net\minecraft not found)." }

Log ("Mode: " + $(if ($Apply) { 'APPLY' } else { 'DRY RUN (no files changed)' }))

# ---------------------------------------------------------------- file sets
$allJava  = @(Get-ChildItem "$root\src" -Recurse -Filter *.java | Where-Object { $_.FullName -notlike "$root\src\game\*" })
$mcJava   = @($allJava | Where-Object { $_.FullName -like "$mcRoot*" })
$glueJava = @($allJava | Where-Object { $_.FullName -notlike "$mcRoot*" })
if ($mcJava.Count -eq 0) { throw "No .java files found under $mcRoot" }
Log ("Found {0} game files (net\minecraft) and {1} other source files." -f $mcJava.Count, $glueJava.Count)

# ---------------------------------------------------------------- backup
if ($Apply) {
    New-Item -ItemType Directory -Force $backup | Out-Null
    Copy-Item "$root\src\main\java" "$backup\java" -Recurse
    foreach ($k in Get-ChildItem $root -Recurse -Depth 2 -Filter *.gradle.kts) {
        $rel = $k.FullName.Substring($root.Length).TrimStart('\')
        $dst = Join-Path "$backup\gradle" $rel
        New-Item -ItemType Directory -Force (Split-Path $dst) | Out-Null
        Copy-Item $k.FullName $dst
    }
    Log "Backup written to $backup"
}

# ---------------------------------------------------------------- helpers
function Rewrite($files, $rule, [scriptblock]$fn) {
    $n = 0
    foreach ($f in $files) {
        $t = [IO.File]::ReadAllText($f.FullName)
        $r = & $fn $t
        if ($r -ne $t) {
            $n++
            if ($Apply) { [IO.File]::WriteAllText($f.FullName, $r, $utf8) }
        }
    }
    Log ("{0,-52} {1,4} file(s)" -f $rule, $n)
}

function Prune-PacketBuffer($t) {
    $nl    = if ($t.Contains("`r`n")) { "`r`n" } else { "`n" }
    $lines = $t -split "`r?`n"
    $out   = New-Object System.Collections.Generic.List[string]
    $sig   = 'ByteBufAllocator|ByteBufProcessor|GatheringByteChannel|ScatteringByteChannel'
    $i = 0
    while ($i -lt $lines.Count) {
        $l = $lines[$i]
        if ($l -match '^\s*import .*(ByteBufAllocator|ByteBufProcessor);' -or $l -match '^\s*import java\.nio\.channels\.') { $i++; continue }
        if ($l -match '^\s*public\b.*\(' -and $l -match $sig) {
            if ($out.Count -gt 0 -and $out[$out.Count - 1].Trim() -eq '@Override') { $out.RemoveAt($out.Count - 1) }
            $depth = 0; $started = $false
            while ($i -lt $lines.Count) {
                foreach ($c in $lines[$i].ToCharArray()) {
                    if ($c -eq '{') { $depth++; $started = $true } elseif ($c -eq '}') { $depth-- }
                }
                $i++
                if ($started -and $depth -le 0) { break }
            }
            continue
        }
        $out.Add($l); $i++
    }
    return ($out -join $nl)
}

# ================================================================ REWRITES
Log ''
Log '== Rewrites =='

# 1. Netty buffer classes that Eaglercraft re-implements
Rewrite $mcJava 'io.netty.buffer.* -> eaglercraft netty' {
    param($t)
    [regex]::Replace($t, 'io\.netty\.buffer\.(ByteBuf|ByteBufInputStream|ByteBufOutputStream|Unpooled)\b', 'net.lax1dude.eaglercraft.v1_8.netty.$1')
}

# 2. Decoder/EncoderException (small replacements, created if missing)
$nettyDir = "$root\src\main\java\net\lax1dude\eaglercraft\v1_8\netty"
foreach ($ex in 'DecoderException', 'EncoderException') {
    $already = @($allJava | Where-Object { $_.Name -eq "$ex.java" })
    if ($already.Count -eq 0) {
        if (Test-Path $nettyDir) {
            Log ("create netty\{0}.java" -f $ex)
            if ($Apply) {
                $body = @"
package net.lax1dude.eaglercraft.v1_8.netty;

public class $ex extends RuntimeException {
	public $ex() { }
	public $ex(String message) { super(message); }
	public $ex(String message, Throwable cause) { super(message, cause); }
	public $ex(Throwable cause) { super(cause); }
}
"@
                [IO.File]::WriteAllText("$nettyDir\$ex.java", $body, $utf8)
            }
        } else {
            Log "WARNING: $nettyDir not found, cannot create $ex"
        }
    }
}
Rewrite $mcJava 'io.netty.handler.codec.*Exception -> eaglercraft' {
    param($t)
    [regex]::Replace($t, 'io\.netty\.handler\.codec\.(DecoderException|EncoderException)\b', 'net.lax1dude.eaglercraft.v1_8.netty.$1')
}

# 3. PacketBuffer: drop channel / processor / allocator overloads
$bb = "$nettyDir\ByteBuf.java"
$bbDeclares = (Test-Path $bb) -and (Select-String -Path $bb -Pattern 'ByteBufAllocator|ByteBufProcessor|GatheringByteChannel|ScatteringByteChannel' -Quiet)
$pb = @($mcJava | Where-Object { $_.FullName -like '*\net\minecraft\network\PacketBuffer.java' })
if ($bbDeclares) {
    Log 'SKIPPED PacketBuffer pruning: the eaglercraft ByteBuf declares channel/processor/allocator methods, check PacketBuffer by hand.'
} else {
    Rewrite $pb 'PacketBuffer: drop channel/processor/allocator' { param($t) Prune-PacketBuffer $t }
}

# 4. Client files: vanilla NetworkManager -> EaglercraftNetworkManager
$retarget = @('client\Minecraft.java', 'client\multiplayer\GuiConnecting.java', 'client\network\NetHandlerLoginClient.java', 'client\network\NetHandlerPlayClient.java')
$rt = @($mcJava | Where-Object { $retarget -contains $_.FullName.Substring($mcRoot.Length) })
Rewrite $rt 'NetworkManager -> EaglercraftNetworkManager' {
    param($t)
    $imp = 'import net.lax1dude.eaglercraft.v1_8.socket.EaglercraftNetworkManager;'
    $n = $t.Replace('import net.minecraft.network.NetworkManager;', $imp)
    $n = [regex]::Replace($n, '(?<![\w.])NetworkManager\b', 'EaglercraftNetworkManager')
    if ($n -ne $t -and -not $n.Contains($imp)) {
        $n = (New-Object System.Text.RegularExpressions.Regex '(package [^;]+;)').Replace($n, ('${1}' + "`n" + $imp), 1)
    }
    $n
}

# 5. 1.8.8 chat class names in the eaglercraft glue code -> 1.10 names
$qual = @(
    @('net\.minecraft\.util\.IChatComponent',         'net.minecraft.util.text.ITextComponent'),
    @('net\.minecraft\.util\.ChatComponentText',      'net.minecraft.util.text.TextComponentString'),
    @('net\.minecraft\.util\.ChatComponentTranslation','net.minecraft.util.text.TextComponentTranslation'),
    @('net\.minecraft\.util\.ChatStyle',              'net.minecraft.util.text.Style'),
    @('net\.minecraft\.util\.EnumChatFormatting',     'net.minecraft.util.text.TextFormatting')
)
$simple = @(
    @('IChatComponent', 'ITextComponent'), @('ChatComponentText', 'TextComponentString'),
    @('ChatComponentTranslation', 'TextComponentTranslation'), @('ChatStyle', 'Style'),
    @('EnumChatFormatting', 'TextFormatting')
)
Rewrite $glueJava '1.8.8 chat names -> 1.10 (non-game code)' {
    param($t)
    foreach ($q in $qual)   { $t = [regex]::Replace($t, $q[0] + '\b', $q[1]) }
    foreach ($s in $simple) { $t = [regex]::Replace($t, '\b' + $s[0] + '\b', $s[1]) }
    $t
}

# 6. Gradle: gson dependency, redstudio exclude, stale src/game excludes, show all compile errors
$rsDir = "$root\src\main\java\dev\redstudio"
$rsUsers = @()
if (Test-Path $rsDir) {
    $rsUsers = @(Select-String -Path ($allJava | Where-Object { $_.FullName -notlike "$rsDir\*" }).FullName -Pattern 'import dev\.redstudio' | Select-Object -ExpandProperty Path -Unique)
}
$rootKts = "$root\build.gradle.kts"
if (Test-Path $rootKts) {
    $t = [IO.File]::ReadAllText($rootKts); $n = $t
    if ($rsUsers.Count -eq 0) { $n = $n.Replace('"src/main/java/dev/redstudio/**"', '"dev/redstudio/**"') }
    if ($n -notmatch 'com\.google\.code\.gson') {
        $n = $n.Replace('implementation(libs.bundles.common)', "implementation(libs.bundles.common)`n`timplementation(`"com.google.code.gson:gson:2.2.4`")")
    }
    if ($n -notmatch 'Xmaxerrs') {
        $n += "`ntasks.withType<JavaCompile> {`n`toptions.compilerArgs.addAll(listOf(`"-Xmaxerrs`", `"100000`"))`n}`n"
    }
    if ($n -ne $t) {
        Log 'build.gradle.kts: gson dependency / redstudio exclude / -Xmaxerrs patched'
        if ($Apply) { [IO.File]::WriteAllText($rootKts, $n, $utf8) }
    } else {
        Log 'build.gradle.kts: nothing to patch'
    }
} else {
    Log 'WARNING: root build.gradle.kts not found, skipped gradle patches'
}
$kts = @(Get-ChildItem $root -Recurse -Depth 2 -Filter *.gradle.kts)
Rewrite $kts 'gradle: remove "../src/game/**" exclude lines' {
    param($t)
    [regex]::Replace($t, '(?m)^[ \t]*"\.\./src/game/\*\*",?[ \t]*\r?\n', '')
}

# 7. src\game is not part of the build: move it into the backup
if (Test-Path "$root\src\game") {
    if ($Apply) { Move-Item "$root\src\game" "$backup\game"; Log 'src\game moved to backup (restore it from there if needed)' }
    else { Log 'src\game would be moved to backup' }
}

# ================================================================ REPORT
Log ''
Log '== Still needs manual work =='

Log ''
Log 'Netty imports left in net\minecraft (no replacement exists):'
$left = @(Select-String -Path $mcJava.FullName -CaseSensitive -Pattern '^import io\.netty\.')
Log ("  {0} import(s) in {1} file(s). Files, most imports first:" -f $left.Count, @($left | Select-Object -ExpandProperty Path -Unique).Count)
$left | Group-Object Path | Sort-Object Count -Descending | ForEach-Object { Log ("  {0,4}  {1}" -f $_.Count, $_.Name.Substring($mcRoot.Length)) }
Log '  Distinct classes:'
$left | ForEach-Object { ($_.Line -replace 'import ', '' -replace ';', '').Trim() } | Group-Object | Sort-Object Count -Descending | ForEach-Object { Log ("  {0,4}  {1}" -f $_.Count, $_.Name) }

Log ''
Log 'Files still referencing the vanilla NetworkManager class:'
$nm = @(Select-String -Path $mcJava.FullName -CaseSensitive -Pattern '\bNetworkManager\b')
$nm | Group-Object Path | Sort-Object Count -Descending | ForEach-Object { Log ("  {0,4}  {1}" -f $_.Count, $_.Name.Substring($mcRoot.Length)) }

Log ''
$gs = @(Select-String -Path $mcJava.FullName -CaseSensitive -Pattern '^import com\.google\.gson' | Select-Object -ExpandProperty Path -Unique)
Log ("Game files importing Gson: {0} (resolved through the temporary gson dependency; trim/vendor it before the TeaVM build)" -f $gs.Count)

Log ''
$jt = @(Select-String -Path $allJava.FullName -CaseSensitive -Pattern 'JSONTypeProvider' | Select-Object -ExpandProperty Path -Unique)
Log ("Files referencing JSONTypeProvider: {0}" -f $jt.Count)
Log '  JSONTypeProvider.registerType rejects objects that are not JSONTypeSerializer/Deserializer, and the 1.10'
Log '  adapters implement Gson interfaces, so its static initializer will fail at runtime. It also still names 1.8.8'
Log '  inner classes. Stub it or stop registering the game adapters there.'
$jt | ForEach-Object { Log ("  " + $_.Substring($root.Length + 1)) }

if ($rsUsers.Count -gt 0) {
    Log ''
    Log 'dev.redstudio is imported by other files, so its exclude was NOT fixed:'
    $rsUsers | ForEach-Object { Log ("  " + $_.Substring($root.Length + 1)) }
}

$stale = @(Select-String -Path $kts.FullName -Pattern 'src/game' -SimpleMatch)
if ($stale.Count -gt 0) {
    Log ''
    Log 'Gradle files that still mention src/game:'
    $stale | ForEach-Object { Log ("  {0}:{1}" -f $_.Path.Substring($root.Length + 1), $_.LineNumber) }
}

Log ''
Log 'Manual list:'
Log '  - Server-side handlers still take the vanilla NetworkManager: NetHandlerPlayServer, NetHandlerLoginServer,'
Log '    NetHandlerStatusServer, INetHandlerHandshakeServer, PlayerList (needs the integrated-server glue under sp\).'
Log '  - Delete or stub: NettyPacketEncoder/Decoder, NetworkSystem, NetHandlerHandshakeTCP, NetHandlerHandshakeMemory,'
Log '    RealmsConnect; rewrite ServerPinger on top of IServerQuery; delete NetworkManager last.'
Log '  - sendPacket(packet, GenericFutureListener) call sites: drop the listener or invoke it yourself.'
Log '  - Base64, ThreadLocalRandom, ResourceLeakDetector, CorruptedFrameException: swap for JDK/own equivalents.'
Log '  - Protocol: 1.10 (210) differs from the 1.8.8 protocol (47) the eaglercraft servers speak.'

# ================================================================ COMPILE
if ($Apply -and -not $NoCompile -and (Test-Path "$root\gradlew.bat")) {
    Log ''
    Log '== TeaVM WebAssembly GC client build (output in build.log) =='
    $logFile = "$root\build.log"
    $prev = $ErrorActionPreference; $ErrorActionPreference = 'Continue'
    & "$root\gradlew.bat" :target_teavm_wasm_gc:makeMainWasmClientBundle --console=plain 2>&1 | Out-File $logFile -Encoding utf8
    $buildExitCode = $LASTEXITCODE
    $ErrorActionPreference = $prev
    Log ("  Gradle exit code: {0}" -f $buildExitCode)
    $txt = Get-Content $logFile -Raw
    Log ("  Java compiler errors reported: {0}" -f ([regex]::Matches($txt, ' error: ').Count))
    Log '  Most common missing symbols:'
    [regex]::Matches($txt, 'symbol:\s+(?:class|variable)\s+(\w+)') | ForEach-Object { $_.Groups[1].Value } |
        Group-Object | Sort-Object Count -Descending | Select-Object -First 25 | ForEach-Object { Log ("  {0,4}  {1}" -f $_.Count, $_.Name) }
    Log '  Most common missing packages:'
    [regex]::Matches($txt, 'package ([\w.]+) does not exist') | ForEach-Object { $_.Groups[1].Value } |
        Group-Object | Sort-Object Count -Descending | Select-Object -First 25 | ForEach-Object { Log ("  {0,4}  {1}" -f $_.Count, $_.Name) }
}

$reportFile = "$root\port-report.txt"
[IO.File]::WriteAllLines($reportFile, $report, $utf8)
Write-Host ''
Write-Host "Report saved to $reportFile"
