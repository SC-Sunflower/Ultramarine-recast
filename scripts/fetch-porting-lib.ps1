# Fetches the Porting Lib version declared in gradle.properties and extracts its nested modules.
#
# Why: the Modrinth/CurseForge distribution of Porting Lib is a "parent" jar whose
# module jars live under META-INF/jars/. Fabric Loom only puts the parent jar itself
# on the compile classpath, so the nested modules are extracted to libs/ and included
# via `fileTree(dir: 'libs/porting-lib')` in build.gradle.
#
# Usage:  powershell -File scripts/fetch-porting-lib.ps1

[CmdletBinding()]
param(
    [string]$RepoRoot = (Split-Path -Parent $PSScriptRoot),
    [string]$OutputDir,
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $RepoRoot).Path
$properties = @{}
foreach ($line in Get-Content -LiteralPath (Join-Path $root 'gradle.properties')) {
    if ($line -match '^\s*([A-Za-z0-9_.-]+)\s*=\s*(.*?)\s*$' -and $Matches[1] -notmatch '^#') {
        $properties[$Matches[1]] = $Matches[2]
    }
}
if (-not $properties.ContainsKey('porting_lib_version')) { throw 'porting_lib_version missing from gradle.properties.' }
$version = $properties.porting_lib_version
if (-not $OutputDir) { $OutputDir = Join-Path $root 'libs/porting-lib' }
if (-not [IO.Path]::IsPathRooted($OutputDir)) { $OutputDir = Join-Path $root $OutputDir }
$OutputDir = [IO.Path]::GetFullPath($OutputDir)

# Query Modrinth by the declared version instead of embedding an opaque download URL.
$projectId = 'tEJPA4Ty'
$versionList = Invoke-RestMethod -Uri "https://api.modrinth.com/v2/project/$projectId/version" -Method Get
$release = @($versionList | Where-Object { $_.version_number -eq $version }) | Select-Object -First 1
if ($null -eq $release) { throw "Porting Lib version '$version' was not found on Modrinth." }
$jarFile = @($release.files | Where-Object { $_.filename -like '*.jar' -and $_.primary }) | Select-Object -First 1
if ($null -eq $jarFile) { $jarFile = @($release.files | Where-Object { $_.filename -like '*.jar' }) | Select-Object -First 1 }
if ($null -eq $jarFile) { throw "Modrinth version '$version' has no jar file." }
if ($DryRun) {
    Write-Output "[dry-run] Would download $($jarFile.url) and extract modules to $OutputDir"
    exit 0
}

$tempRoot = Join-Path ([IO.Path]::GetTempPath()) ('porting-lib-' + [guid]::NewGuid().ToString('N'))
$tempJar = Join-Path $tempRoot $jarFile.filename
$stageDir = Join-Path $tempRoot 'modules'
try {
    New-Item -ItemType Directory -Force -Path $stageDir | Out-Null
    Invoke-WebRequest -Uri $jarFile.url -OutFile $tempJar
    if ($jarFile.hashes.sha512 -and (Get-FileHash -LiteralPath $tempJar -Algorithm SHA512).Hash.ToLowerInvariant() -ne [string]$jarFile.hashes.sha512) {
        throw 'Downloaded Porting Lib jar failed Modrinth SHA-512 verification.'
    }
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $zip = [IO.Compression.ZipFile]::OpenRead($tempJar)
    try {
        foreach ($entry in $zip.Entries) {
            if ($entry.FullName -like 'META-INF/jars/*.jar') {
                $name = [IO.Path]::GetFileName($entry.FullName)
                $dest = Join-Path $stageDir $name
                $inputStream = $entry.Open()
                try {
                    $outputStream = [IO.File]::Create($dest)
                    try { $inputStream.CopyTo($outputStream) } finally { $outputStream.Dispose() }
                }
                finally { $inputStream.Dispose() }
            }
        }
    }
    finally { $zip.Dispose() }
    $modules = @(Get-ChildItem -LiteralPath $stageDir -Filter '*.jar' -File)
    if ($modules.Count -eq 0) { throw "No nested module jars found in $($jarFile.filename)." }
    New-Item -ItemType Directory -Force -Path $OutputDir | Out-Null
    # Replace only jars owned by this generated dependency directory; leave unrelated files intact.
    Get-ChildItem -LiteralPath $OutputDir -Filter '*.jar' -File | Remove-Item -Force
    foreach ($module in $modules) { Copy-Item -LiteralPath $module.FullName -Destination $OutputDir -Force }
    Write-Output "Extracted $($modules.Count) module jars to $OutputDir"
}
finally {
    Remove-Item -LiteralPath $tempRoot -Recurse -Force -ErrorAction SilentlyContinue
}
