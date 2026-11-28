# Creates the release artifact for the Minecraft version this checkout actually targets.
# It deliberately does not rewrite fabric.mod.json to claim compatibility with other versions.

[CmdletBinding()]
param(
    [string]$RepoRoot,
    [string]$SourceJar,
    [string]$ReleaseDir,
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($RepoRoot)) { $RepoRoot = Split-Path -Parent $PSScriptRoot }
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

. (Join-Path $PSScriptRoot 'release-validation.ps1')
Assert-ReleaseArchive -JarPath $SourceJar -ProjectRoot $RepoRoot -RequireReceipt

$destination = Join-Path $ReleaseDir $expectedName
Write-Output "Minecraft target: $minecraftVersion"
Write-Output "Artifact: $destination"
Write-Output "Declared Minecraft dependency: $minecraftVersion"
if ($DryRun) {
    Write-Output '[dry-run] No files were written.'
    exit 0
}

New-Item -ItemType Directory -Force -Path $ReleaseDir | Out-Null
$temporaryDestination = Join-Path $ReleaseDir ('.' + $expectedName + '.' + [guid]::NewGuid().ToString('N') + '.tmp')
try {
    Copy-Item -LiteralPath $SourceJar -Destination $temporaryDestination
    if ((Get-ReleaseFileHash -LiteralPath $SourceJar) -ne (Get-ReleaseFileHash -LiteralPath $temporaryDestination)) {
        throw 'Copied artifact failed SHA-256 verification.'
    }
    if (Test-Path -LiteralPath $destination -PathType Leaf) {
        $replacementBackup = $temporaryDestination + '.backup'
        [IO.File]::Replace($temporaryDestination, $destination, $replacementBackup)
        Remove-Item -LiteralPath $replacementBackup -Force
    }
    else { Move-Item -LiteralPath $temporaryDestination -Destination $destination }
}
finally {
    if (Test-Path -LiteralPath $temporaryDestination) { Remove-Item -LiteralPath $temporaryDestination -Force }
}
Write-Output "Created $destination"
