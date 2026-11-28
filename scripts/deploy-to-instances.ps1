# Deploys this checkout's exact Fabric/Minecraft artifact to explicitly selected instances.
# Defaults to dry-run. This script never runs against a machine path unless -VersionsDir is supplied.

[CmdletBinding()]
param(
    [string]$RepoRoot,
    [string]$ReleaseDir,
    [Parameter(Mandatory = $true)][string]$VersionsDir,
    [switch]$Apply,
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($RepoRoot)) { $RepoRoot = Split-Path -Parent $PSScriptRoot }
$RepoRoot = (Resolve-Path -LiteralPath $RepoRoot).Path
if (-not $ReleaseDir) { $ReleaseDir = Join-Path $RepoRoot 'release' }
if (-not [IO.Path]::IsPathRooted($ReleaseDir)) { $ReleaseDir = Join-Path $RepoRoot $ReleaseDir }
if (-not [IO.Path]::IsPathRooted($VersionsDir)) { $VersionsDir = Join-Path $RepoRoot $VersionsDir }
$ReleaseDir = [IO.Path]::GetFullPath($ReleaseDir)
$VersionsDir = [IO.Path]::GetFullPath($VersionsDir)
if ($Apply -and $DryRun) { throw 'Choose either -Apply or -DryRun, not both.' }
$ShouldWrite = [bool]$Apply -and -not $DryRun

$propertiesPath = Join-Path $RepoRoot 'gradle.properties'
$properties = @{}
foreach ($line in Get-Content -LiteralPath $propertiesPath) {
    if ($line -match '^\s*([A-Za-z0-9_.-]+)\s*=\s*(.*?)\s*$' -and $Matches[1] -notmatch '^#') {
        $properties[$Matches[1]] = $Matches[2]
    }
}
foreach ($required in @('minecraft_version', 'mod_version', 'archives_base_name', 'mod_id')) {
    if (-not $properties.ContainsKey($required)) { throw "Missing $required in $propertiesPath" }
}
$mcVersion = $properties.minecraft_version
$artifact = "$($properties.archives_base_name)-fabric-$mcVersion-$($properties.mod_version).jar"
$sourceJar = Join-Path $ReleaseDir $artifact
if (-not (Test-Path -LiteralPath $VersionsDir -PathType Container)) { throw "Instance versions directory not found: $VersionsDir" }
if (-not (Test-Path -LiteralPath $sourceJar -PathType Leaf)) { throw "Release jar not found: $sourceJar" }

# Validate the source artifact before making any changes. Deployment reads the
# prepared release copy, so its structural checks do not require a build path.
. (Join-Path $PSScriptRoot 'release-validation.ps1')
Assert-ReleaseArchive -JarPath $sourceJar -ProjectRoot $RepoRoot
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [IO.Compression.ZipFile]::OpenRead($sourceJar)
try {
    $entry = $archive.GetEntry('fabric.mod.json')
    if ($null -eq $entry) { throw "fabric.mod.json missing from $sourceJar" }
    $reader = [IO.StreamReader]::new($entry.Open())
    try { $fabricMetadata = $reader.ReadToEnd() | ConvertFrom-Json -ErrorAction Stop }
    finally { $reader.Dispose() }
}
finally { $archive.Dispose() }
if ($fabricMetadata.id -ne $properties.mod_id) { throw "Source artifact has unexpected mod id '$($fabricMetadata.id)'" }
if ([string]$fabricMetadata.version -ne $properties.mod_version) { throw 'Source artifact version does not match gradle.properties.' }
if ([string]$fabricMetadata.depends.minecraft -ne $mcVersion) { throw "Source artifact targets '$($fabricMetadata.depends.minecraft)', expected '$mcVersion'." }

$candidateInstances = Get-ChildItem -LiteralPath $VersionsDir -Directory | Sort-Object Name
$plans = @()
foreach ($instance in $candidateInstances) {
    $jsonPath = Join-Path $instance.FullName ($instance.Name + '.json')
    if (-not (Test-Path -LiteralPath $jsonPath -PathType Leaf)) { continue }
    try { $metadata = Get-Content -LiteralPath $jsonPath -Raw -Encoding UTF8 | ConvertFrom-Json -ErrorAction Stop }
    catch { Write-Warning "Skipping '$($instance.Name)': invalid version JSON ($($_.Exception.Message))"; continue }

    # Only explicit Fabric instances are eligible. Never touch Forge/NeoForge or unknown profiles.
    $loaderText = @($metadata.id, $metadata.inheritsFrom, $metadata.type, $metadata.mainClass) -join ' '
    $fabricDetected = ($loaderText -match '(?i)fabric') -or ($metadata.libraries.name -match '^net\.fabricmc:fabric-loader:')
    $otherLoaderDetected = ($loaderText -match '(?i)forge|neoforge|quilt') -or ($metadata.libraries.name -match '^(?:net\.minecraftforge|net\.neoforged|org\.quiltmc):')
    if (-not $fabricDetected -or $otherLoaderDetected) { continue }

    $declaredMc = $null
    foreach ($value in @($metadata.clientVersion, $metadata.minecraftVersion, $metadata.inheritsFrom)) {
        if ($null -ne $value -and [string]$value -match '^1\.\d+(?:\.\d+)?$') {
            if ($null -ne $declaredMc -and $declaredMc -ne [string]$value) { $declaredMc = 'conflicting-version-metadata'; break }
            $declaredMc = [string]$value
        }
    }
    if ($null -eq $declaredMc -and [string]$metadata.id -match '(?<!\d)1\.\d+(?:\.\d+)?(?!\d)') {
        $declaredMc = $Matches[0]
    }
    if ($declaredMc -ne $mcVersion) { continue }
    $modsDir = Join-Path $instance.FullName 'mods'
    if (-not (Test-Path -LiteralPath $modsDir -PathType Container)) { continue }
    $oldJars = @()
    foreach ($candidateJar in Get-ChildItem -LiteralPath $modsDir -File -Filter '*.jar') {
        try {
            $candidateArchive = [IO.Compression.ZipFile]::OpenRead($candidateJar.FullName)
            try {
                $candidateEntry = $candidateArchive.GetEntry('fabric.mod.json')
                if ($null -eq $candidateEntry) { continue }
                $candidateReader = [IO.StreamReader]::new($candidateEntry.Open())
                try { $candidateMetadata = $candidateReader.ReadToEnd() | ConvertFrom-Json -ErrorAction Stop }
                finally { $candidateReader.Dispose() }
                if ($candidateMetadata.id -eq $properties.mod_id) { $oldJars += $candidateJar }
            }
            finally { $candidateArchive.Dispose() }
        }
        catch { Write-Warning "Skipping unreadable mod archive '$($candidateJar.Name)'." }
    }
    if ($oldJars.Count -eq 0) { continue }
    $plans += [pscustomobject]@{ Instance = $instance; ModsDir = $modsDir; OldJars = $oldJars }
}

Write-Output "Artifact: $sourceJar"
Write-Output "Eligible matching Fabric $mcVersion instances: $($plans.Count)"
if (-not $ShouldWrite) { Write-Output '[dry-run] No instance files will be changed. Pass -Apply to deploy.' }
$failed = 0
foreach ($plan in $plans) {
    $destination = Join-Path $plan.ModsDir $artifact
    Write-Output "[$(if ($ShouldWrite) { 'deploy' } else { 'dry-run' })] $($plan.Instance.Name): replace $($plan.OldJars.Count) matching mod jar(s) with $artifact"
    if (-not $ShouldWrite) { continue }

    $tempPath = Join-Path $plan.ModsDir ('.' + $artifact + '.' + [guid]::NewGuid().ToString('N') + '.tmp')
    $backupDir = Join-Path $plan.ModsDir ('.ultramarine-backup-' + (Get-Date -Format 'yyyyMMdd-HHmmss-fff'))
    $newArtifactInstalled = $false
    try {
        Copy-Item -LiteralPath $sourceJar -Destination $tempPath
        if ((Get-ReleaseFileHash -LiteralPath $sourceJar) -ne (Get-ReleaseFileHash -LiteralPath $tempPath)) {
            throw 'Temporary copy failed SHA-256 verification.'
        }
        New-Item -ItemType Directory -Path $backupDir | Out-Null
        foreach ($oldJar in $plan.OldJars) { Move-Item -LiteralPath $oldJar.FullName -Destination $backupDir }
        Move-Item -LiteralPath $tempPath -Destination $destination -Force
        $newArtifactInstalled = $true
        Write-Output "  deployed; backup retained at $backupDir"
    }
    catch {
        if ($newArtifactInstalled -and (Test-Path -LiteralPath $destination -PathType Leaf)) { Remove-Item -LiteralPath $destination -Force -ErrorAction SilentlyContinue }
        if (Test-Path -LiteralPath $backupDir -PathType Container) {
            Get-ChildItem -LiteralPath $backupDir -File | ForEach-Object { Move-Item -LiteralPath $_.FullName -Destination $plan.ModsDir -Force }
            Remove-Item -LiteralPath $backupDir -Force -ErrorAction SilentlyContinue
        }
        Remove-Item -LiteralPath $tempPath -Force -ErrorAction SilentlyContinue
        Write-Warning "Deployment failed for '$($plan.Instance.Name)' and was rolled back: $($_.Exception.Message)"
        $failed++
    }
}
if ($failed -gt 0) { throw "$failed instance deployment(s) failed." }
