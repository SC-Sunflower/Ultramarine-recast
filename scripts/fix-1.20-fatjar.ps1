# fix-1.20-fatjar.ps1
# Rewrites this checkout's fat jar so Porting Lib ships as flat nested mods
# (fat jar -> META-INF/jars/<module>.jar) instead of two-level nesting. Module
# metadata is constrained to the exact Minecraft version declared by this project.
#
# Implementation: full extract -> patch files -> re-zip. In-place ZipArchive Update
# corrupted the jar for Java's strict ZipInputStream (invalid entry size).
#
# Usage: powershell -ExecutionPolicy Bypass -File scripts/fix-1.20-fatjar.ps1

[CmdletBinding()]
param(
    [string]$RepoRoot,
    [string]$FatJar,
    [string]$LibDir,
    [switch]$DryRun,
    [switch]$AllowLegacyRewrite
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($RepoRoot)) { $RepoRoot = Split-Path -Parent $PSScriptRoot }
Add-Type -AssemblyName System.IO.Compression.FileSystem

$root = (Resolve-Path -LiteralPath $RepoRoot).Path
$properties = @{}
foreach ($line in Get-Content -LiteralPath (Join-Path $root 'gradle.properties')) {
    if ($line -match '^\s*([A-Za-z0-9_.-]+)\s*=\s*(.*?)\s*$' -and $Matches[1] -notmatch '^#') {
        $properties[$Matches[1]] = $Matches[2]
    }
}
foreach ($required in @('minecraft_version', 'mod_version', 'archives_base_name')) {
    if (-not $properties.ContainsKey($required)) { throw "Missing $required in gradle.properties" }
}
$minecraftVersion = $properties.minecraft_version
$version = $properties.mod_version
if (-not $FatJar) { $FatJar = Join-Path $root "build\libs\$($properties.archives_base_name)-fabric-$minecraftVersion-$version.jar" }
if (-not $LibDir) { $LibDir = Join-Path $root "libs\porting-lib" }
if (-not [IO.Path]::IsPathRooted($FatJar)) { $FatJar = Join-Path $root $FatJar }
if (-not [IO.Path]::IsPathRooted($LibDir)) { $LibDir = Join-Path $root $LibDir }

if (-not (Test-Path $FatJar)) { throw "fat jar not found: $FatJar" }
if (-not (Test-Path -LiteralPath $LibDir -PathType Container)) { throw "Porting Lib modules not found: $LibDir. Run fetch-porting-lib.ps1 first." }
$moduleJars = @(Get-ChildItem -LiteralPath $LibDir -Filter '*.jar' -File | Sort-Object Name)
if ($moduleJars.Count -eq 0) { throw "No Porting Lib module jars found in $LibDir" }
if ($DryRun) { Write-Output "[dry-run] Would flatten $($moduleJars.Count) modules into $FatJar"; exit 0 }
if (-not $AllowLegacyRewrite) { throw 'Legacy archive rewriting is disabled by default. Standard releases must use unmodified remapJar output; -AllowLegacyRewrite is for isolated experiments only.' }

# Use the system temp directory instead of a hardcoded drive path so the
# script works on any machine / checkout location.
$tempRoot = Join-Path ([System.IO.Path]::GetTempPath()) 'umtmp'
New-Item -ItemType Directory -Force -Path $tempRoot | Out-Null
$work = Join-Path $tempRoot ("umfat-" + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Force -Path $work | Out-Null

# Re-zip a directory into a jar with forward slashes (required by zip spec).
function New-JarFromDirectory([string]$dir, [string]$jarPath) {
    if (Test-Path $jarPath) { Remove-Item $jarPath -Force }
    $zip = [System.IO.Compression.ZipFile]::Open($jarPath, [System.IO.Compression.ZipArchiveMode]::Create)
    try {
        Get-ChildItem $dir -Recurse -File | ForEach-Object {
            $rel = $_.FullName.Substring($dir.Length + 1) -replace '\\', '/'
            [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $_.FullName, $rel) | Out-Null
        }
    }
    finally { $zip.Dispose() }
}

try {
    # 1. extract the fat jar
    $fatDir = Join-Path $work 'fat'
    [System.IO.Compression.ZipFile]::ExtractToDirectory($FatJar, $fatDir)
    Write-Output "extracted fat jar"

    # 2. drop every existing nested jar
    $jarsDir = Join-Path $fatDir 'META-INF\jars'
    if (Test-Path $jarsDir) { Remove-Item $jarsDir -Recurse -Force }
    New-Item -ItemType Directory -Force -Path $jarsDir | Out-Null
    Write-Output "cleared META-INF/jars"

    # 3. for each module: extract, patch fabric.mod.json, re-zip into META-INF/jars
    $patchPattern = '("minecraft"\s*:\s*")[^"]*(")'
    foreach ($m in $moduleJars) {
        $mdir = Join-Path $work ("m-" + [guid]::NewGuid().ToString('N'))
        [System.IO.Compression.ZipFile]::ExtractToDirectory($m.FullName, $mdir)
        $fmj = Join-Path $mdir 'fabric.mod.json'
        if (Test-Path $fmj) {
            $t = [System.IO.File]::ReadAllText($fmj)
            $n = [regex]::Replace($t, $patchPattern, ('${1}' + $minecraftVersion + '${2}'))
            if ($n -ne $t) {
                [System.IO.File]::WriteAllText($fmj, $n, (New-Object System.Text.UTF8Encoding($false)))
            }
        }
        New-JarFromDirectory -dir $mdir -jarPath (Join-Path $jarsDir $m.Name)
        Remove-Item $mdir -Recurse -Force
    }
    Write-Output ("flattened {0} module jars (Minecraft dependency: {1})" -f $moduleJars.Count, $minecraftVersion)

    # 4. rewrite the top-level fabric.mod.json "jars" array
    $topFmj = Join-Path $fatDir 'fabric.mod.json'
    $metadata = [System.IO.File]::ReadAllText($topFmj) | ConvertFrom-Json -ErrorAction Stop
    $nestedJars = @($moduleJars | ForEach-Object { [pscustomobject]@{ file = ('META-INF/jars/' + $_.Name) } })
    $metadata | Add-Member -NotePropertyName 'jars' -NotePropertyValue $nestedJars -Force
    $json = $metadata | ConvertTo-Json -Depth 100
    [System.IO.File]::WriteAllText($topFmj, $json, (New-Object System.Text.UTF8Encoding($false)))
    $declared = $nestedJars.Count
    Write-Output ("fabric.mod.json jars entries: {0}" -f $declared)

    # 5. re-zip the fat jar
    $outJar = Join-Path $work 'out.jar'
    New-JarFromDirectory -dir $fatDir -jarPath $outJar
    $verify = [System.IO.Compression.ZipFile]::OpenRead($outJar)
    try {
        $verifyEntry = $verify.GetEntry('fabric.mod.json')
        if ($null -eq $verifyEntry) { throw 'Rebuilt jar is missing fabric.mod.json.' }
        $verifyReader = [IO.StreamReader]::new($verifyEntry.Open())
        try { $verifyMetadata = $verifyReader.ReadToEnd() | ConvertFrom-Json -ErrorAction Stop }
        finally { $verifyReader.Dispose() }
        if ([string]$verifyMetadata.depends.minecraft -ne $minecraftVersion) { throw 'Rebuilt jar declares an unexpected Minecraft dependency.' }
        if (@($verifyMetadata.jars).Count -ne $moduleJars.Count) { throw 'Rebuilt jar nested-module list is incomplete.' }
    }
    finally { $verify.Dispose() }
    $backup = "$FatJar.bak"
    Copy-Item -LiteralPath $FatJar -Destination $backup -Force
    try {
        Copy-Item -LiteralPath $outJar -Destination $FatJar -Force
        $verifyInstalled = [System.IO.Compression.ZipFile]::OpenRead($FatJar)
        $verifyInstalled.Dispose()
        Remove-Item -LiteralPath $backup -Force
    }
    catch {
        Copy-Item -LiteralPath $backup -Destination $FatJar -Force
        throw
    }
    Write-Output ("fat jar rebuilt: {0} MB" -f [Math]::Round((Get-Item $FatJar).Length / 1MB, 2))
}
finally {
    Remove-Item $work -Recurse -Force -ErrorAction SilentlyContinue
}
