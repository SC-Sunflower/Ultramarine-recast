# Creates the release artifact for the Minecraft version this checkout actually targets.
# It deliberately does not rewrite fabric.mod.json to claim compatibility with other versions.

[CmdletBinding()]
param(
    [string]$RepoRoot = (Split-Path -Parent $PSScriptRoot),
    [string]$SourceJar,
    [string]$ReleaseDir,
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
$RepoRoot = (Resolve-Path -LiteralPath $RepoRoot).Path
if (-not $ReleaseDir) { $ReleaseDir = Join-Path $RepoRoot 'release' }
if (-not [IO.Path]::IsPathRooted($ReleaseDir)) { $ReleaseDir = Join-Path $RepoRoot $ReleaseDir }

$propertiesPath = Join-Path $RepoRoot 'gradle.properties'
if (-not (Test-Path -LiteralPath $propertiesPath -PathType Leaf)) { throw "gradle.properties not found: $propertiesPath" }
$properties = @{}
foreach ($line in Get-Content -LiteralPath $propertiesPath) {
    if ($line -match '^\s*([A-Za-z0-9_.-]+)\s*=\s*(.*?)\s*$' -and $Matches[1] -notmatch '^#') {
        $properties[$Matches[1]] = $Matches[2]
    }
}
foreach ($required in @('minecraft_version', 'mod_version', 'archives_base_name')) {
    if (-not $properties.ContainsKey($required)) { throw "Missing $required in $propertiesPath" }
}

$minecraftVersion = $properties.minecraft_version
$modVersion = $properties.mod_version
$artifactBase = $properties.archives_base_name
$expectedName = "$artifactBase-fabric-$minecraftVersion-$modVersion.jar"
if (-not $SourceJar) { $SourceJar = Join-Path $RepoRoot "build\libs\$expectedName" }
if (-not [IO.Path]::IsPathRooted($SourceJar)) { $SourceJar = Join-Path $RepoRoot $SourceJar }
$SourceJar = [IO.Path]::GetFullPath($SourceJar)
$ReleaseDir = [IO.Path]::GetFullPath($ReleaseDir)
if ($DryRun -and -not (Test-Path -LiteralPath $SourceJar -PathType Leaf)) {
    Write-Output "Minecraft target: $minecraftVersion"
    Write-Output "Artifact: $(Join-Path $ReleaseDir $expectedName)"
    Write-Output "[dry-run] Expected build input: $SourceJar"
    Write-Output '[dry-run] No files were written; run the build to create the artifact.'
    exit 0
}
if (-not (Test-Path -LiteralPath $SourceJar -PathType Leaf)) { throw "Built jar not found: $SourceJar. Run the project build first." }

Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [IO.Compression.ZipFile]::OpenRead($SourceJar)
try {
    $entry = $archive.GetEntry('fabric.mod.json')
    if ($null -eq $entry) { throw "fabric.mod.json missing from $SourceJar" }
    $reader = [IO.StreamReader]::new($entry.Open())
    try { $metadata = $reader.ReadToEnd() | ConvertFrom-Json -ErrorAction Stop }
    finally { $reader.Dispose() }
}
finally { $archive.Dispose() }
if ($metadata.id -ne $properties.mod_id) { throw "Unexpected mod id '$($metadata.id)' in $SourceJar" }
if ([string]$metadata.version -ne $modVersion) { throw "Jar mod version '$($metadata.version)' does not match gradle.properties ($modVersion)" }
$mcDependency = [string]$metadata.depends.minecraft
if ([string]::IsNullOrWhiteSpace($mcDependency)) { throw 'fabric.mod.json does not declare a Minecraft dependency.' }
if ($mcDependency -ne $minecraftVersion) { throw "Jar Minecraft target '$mcDependency' does not match gradle.properties ($minecraftVersion)." }

$destination = Join-Path $ReleaseDir $expectedName
Write-Output "Minecraft target: $minecraftVersion"
Write-Output "Artifact: $destination"
Write-Output "Declared Minecraft dependency: $mcDependency"
if ($DryRun) {
    Write-Output '[dry-run] No files were written.'
    exit 0
}

New-Item -ItemType Directory -Force -Path $ReleaseDir | Out-Null
Copy-Item -LiteralPath $SourceJar -Destination $destination -Force
if ((Get-FileHash -LiteralPath $SourceJar -Algorithm SHA256).Hash -ne (Get-FileHash -LiteralPath $destination -Algorithm SHA256).Hash) {
    Remove-Item -LiteralPath $destination -Force -ErrorAction SilentlyContinue
    throw 'Copied artifact failed SHA-256 verification.'
}
Write-Output "Created $destination"
