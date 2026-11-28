# Optional maintainer helper; never called by the build or release pipeline.
# Defaults to preview. Select one branch or explicitly select -AllBranches.
[CmdletBinding()]
param(
    [string]$RepoRoot,
    [string]$Branch,
    [switch]$AllBranches,
    [switch]$Apply,
    [switch]$Force,
    [switch]$ConfirmRemoteHistoryRewrite
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($RepoRoot)) { $RepoRoot = Split-Path -Parent $PSScriptRoot }
$repo = (Resolve-Path -LiteralPath $RepoRoot).Path
if ($Branch -and $AllBranches) { throw 'Select -Branch or -AllBranches, not both.' }
if (-not $Branch -and -not $AllBranches) { throw 'Explicitly select -Branch or -AllBranches. No push was attempted.' }
if ($Force -and -not $ConfirmRemoteHistoryRewrite) { throw '-Force requires -ConfirmRemoteHistoryRewrite; remote history may change. No push was attempted.' }
& git -C $repo rev-parse --git-dir | Out-Null
if ($LASTEXITCODE -ne 0) { throw "Not a Git repository: $repo" }
$branches = @($Branch)
if ($AllBranches) {
    $branches = @(& git -C $repo for-each-ref '--format=%(refname:short)' refs/heads)
    if ($LASTEXITCODE -ne 0) { throw 'Could not enumerate local Git branches.' }
}
foreach ($selectedBranch in $branches) {
    & git -C $repo check-ref-format --branch $selectedBranch | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "Invalid branch name: $selectedBranch" }
    $pushArguments = @('push')
    if ($Force) { $pushArguments += '--force-with-lease' }
    $pushArguments += @('--set-upstream', 'origin', "refs/heads/${selectedBranch}:refs/heads/${selectedBranch}")
    if (-not $Apply) { Write-Output "[dry-run] git push to origin: $selectedBranch (force-with-lease: $Force)"; continue }
    & git -C $repo @pushArguments
    if ($LASTEXITCODE -ne 0) { throw "Push failed for branch $selectedBranch" }
}
