# Build/release helper. It packages the current checkout only; deployment is an
# explicit follow-up command because it writes into launcher-managed game folders.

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
$scriptPath = Join-Path $RepoRoot 'scripts\make-versioned-jars.ps1'
if (-not (Test-Path -LiteralPath $scriptPath -PathType Leaf)) { throw "Packaging script missing: $scriptPath" }

$arguments = @{ RepoRoot = $RepoRoot }
if ($SourceJar) { $arguments.SourceJar = $SourceJar }
if ($ReleaseDir) { $arguments.ReleaseDir = $ReleaseDir }
if ($DryRun) { $arguments.DryRun = $true }

Write-Output 'Packaging current Minecraft target...'
& $scriptPath @arguments
if (-not $?) { throw 'Packaging script failed.' }
if ($DryRun) { Write-Output '[dry-run] Deployment was not attempted.'; exit 0 }
Write-Output 'Release artifact prepared. To deploy, run deploy-to-instances.ps1 with explicit -VersionsDir and -Apply.'
