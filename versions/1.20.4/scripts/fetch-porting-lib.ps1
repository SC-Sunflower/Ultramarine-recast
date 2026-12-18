[CmdletBinding()]
param(
    [string]$RepoRoot,
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'

function Get-ProjectProperties {
    param([string]$Path)

    $properties = @{}
    foreach ($line in Get-Content -LiteralPath $Path) {
        if ($line -match '^\s*([A-Za-z0-9_.-]+)\s*=\s*(.*?)\s*$' -and $Matches[1] -notmatch '^#') {
            $properties[$Matches[1]] = $Matches[2]
        }
    }
    return $properties
}

function Get-ModrinthFile {
    param([string]$Version)

    $projectId = 'tEJPA4Ty'
    $versionList = Invoke-RestMethod -Uri "https://api.modrinth.com/v2/project/$projectId/version" -Method Get
    $release = @($versionList | Where-Object { $_.version_number -eq $Version }) | Select-Object -First 1
    if ($null -eq $release) {
        throw "Porting Lib version '$Version' was not found on Modrinth."
    }

    $artifact = @($release.files | Where-Object { $_.filename -like '*.jar' -and $_.primary }) | Select-Object -First 1
    if ($null -eq $artifact) {
        $artifact = @($release.files | Where-Object { $_.filename -like '*.jar' }) | Select-Object -First 1
    }
    if ($null -eq $artifact) {
        throw "Modrinth version '$Version' has no JAR file."
    }
    return $artifact
}

function Get-NestedPortingLibModules {
    param(
        [string]$ArchivePath,
        [string]$ExpectedNestedFile,
        [string]$Destination
    )

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [IO.Compression.ZipFile]::OpenRead($ArchivePath)
    $names = [Collections.Generic.HashSet[string]]::new([StringComparer]::OrdinalIgnoreCase)
    $moduleCount = 0
    $expectedEntryFound = $false

    try {
        foreach ($entry in $archive.Entries) {
            if ($entry.FullName -notlike 'META-INF/jars/*.jar') {
                continue
            }

            $name = [IO.Path]::GetFileName($entry.FullName)
            if ([string]::IsNullOrWhiteSpace($name) -or -not $names.Add($name)) {
                throw "Porting Lib archive has an empty or duplicate nested module name: $($entry.FullName)"
            }
            if ($entry.FullName -eq $ExpectedNestedFile) {
                $expectedEntryFound = $true
            }

            $destinationPath = Join-Path $Destination $name
            $inputStream = $entry.Open()
            try {
                $outputStream = [IO.File]::Create($destinationPath)
                try {
                    $inputStream.CopyTo($outputStream)
                }
                finally {
                    $outputStream.Dispose()
                }
            }
            finally {
                $inputStream.Dispose()
            }
            $moduleCount++
        }
    }
    finally {
        $archive.Dispose()
    }

    if (-not $expectedEntryFound) {
        throw "Porting Lib archive is missing the locked nested file '$ExpectedNestedFile'."
    }
    if ($moduleCount -eq 0) {
        throw 'Porting Lib archive does not contain nested module JARs.'
    }
    return $moduleCount
}

function Publish-PortingLibModules {
    param(
        [string]$Root,
        [string]$StagedModules
    )

    $libsRoot = Join-Path $Root 'libs'
    $target = Join-Path $libsRoot 'porting-lib'
    $runId = [guid]::NewGuid().ToString('N')
    $mergedDirectory = Join-Path $libsRoot ('.porting-lib-stage-' + $runId)
    $backupDirectory = Join-Path $libsRoot ('.porting-lib-backup-' + $runId)
    $targetMoved = $false

    New-Item -ItemType Directory -Path $libsRoot -Force | Out-Null
    if (Test-Path -LiteralPath $target -PathType Leaf) {
        throw "Porting Lib output path is a file, expected a directory: $target"
    }
    if (Test-Path -LiteralPath $target -PathType Container) {
        $targetItem = Get-Item -LiteralPath $target -Force
        if (($targetItem.Attributes -band [IO.FileAttributes]::ReparsePoint) -ne 0) {
            throw "Porting Lib output directory cannot be a reparse point: $target"
        }
    }

    try {
        New-Item -ItemType Directory -Path $mergedDirectory | Out-Null
        if (Test-Path -LiteralPath $target -PathType Container) {
            foreach ($item in Get-ChildItem -LiteralPath $target -Force) {
                Copy-Item -LiteralPath $item.FullName -Destination $mergedDirectory -Recurse -Force
            }
        }
        foreach ($module in Get-ChildItem -LiteralPath $StagedModules -Filter '*.jar' -File) {
            Copy-Item -LiteralPath $module.FullName -Destination $mergedDirectory -Force
        }

        if (Test-Path -LiteralPath $target -PathType Container) {
            [IO.Directory]::Move($target, $backupDirectory)
            $targetMoved = $true
        }
        try {
            [IO.Directory]::Move($mergedDirectory, $target)
        }
        catch {
            if ($targetMoved -and -not (Test-Path -LiteralPath $target)) {
                [IO.Directory]::Move($backupDirectory, $target)
                $targetMoved = $false
            }
            throw
        }

        if ($targetMoved) {
            try {
                Remove-Item -LiteralPath $backupDirectory -Recurse -Force
            }
            catch {
                Write-Warning "The new Porting Lib modules are installed, but the private backup could not be removed: $backupDirectory"
            }
            $targetMoved = $false
        }
    }
    finally {
        if (Test-Path -LiteralPath $mergedDirectory) {
            Remove-Item -LiteralPath $mergedDirectory -Recurse -Force -ErrorAction SilentlyContinue
        }
        if ($targetMoved -and -not (Test-Path -LiteralPath $target) -and (Test-Path -LiteralPath $backupDirectory)) {
            [IO.Directory]::Move($backupDirectory, $target)
        }
    }
}

if ([string]::IsNullOrWhiteSpace($RepoRoot)) {
    $RepoRoot = Split-Path -Parent $PSScriptRoot
}
$root = (Resolve-Path -LiteralPath $RepoRoot).Path
$propertiesPath = Join-Path $root 'gradle.properties'
$lockPath = Join-Path $root 'scripts/release-dependencies.json'
if (-not (Test-Path -LiteralPath $propertiesPath -PathType Leaf)) {
    throw "Project properties file was not found: $propertiesPath"
}
if (-not (Test-Path -LiteralPath $lockPath -PathType Leaf)) {
    throw "Porting Lib dependency lock was not found: $lockPath"
}

$properties = Get-ProjectProperties -Path $propertiesPath
if (-not $properties.ContainsKey('porting_lib_version')) {
    throw 'porting_lib_version is missing from gradle.properties.'
}
$expectedVersion = '2.3.8+1.20.1'
$version = [string]$properties.porting_lib_version
if ($version -ne $expectedVersion) {
    throw "This dependency preparation script supports only Porting Lib $expectedVersion."
}

$dependencyLock = Get-Content -LiteralPath $lockPath -Raw | ConvertFrom-Json
if ([string]$dependencyLock.porting_lib_version -ne $version) {
    throw 'Porting Lib project version does not match dependency lock.'
}
if ([string]$dependencyLock.modrinth_filename -ne 'porting_lib-2.3.8+1.20.1.jar') {
    throw 'Porting Lib Modrinth filename does not match the locked 1.20.1 artifact.'
}
if ([string]$dependencyLock.required_nested_file -ne 'META-INF/jars/porting_lib_core-2.3.8+1.20.1.jar') {
    throw 'Porting Lib nested file path does not match the locked 1.20.1 artifact.'
}
$expectedHash = [string]$dependencyLock.sha512
if ($expectedHash -notmatch '^[0-9a-fA-F]{128}$') {
    throw 'Porting Lib lock sha512 must contain exactly 128 hexadecimal characters.'
}

$artifact = Get-ModrinthFile -Version $version
if ([string]$artifact.filename -ne [string]$dependencyLock.modrinth_filename) {
    throw "Modrinth returned an unexpected Porting Lib file '$($artifact.filename)'."
}
$artifactUri = $null
if (-not [Uri]::TryCreate([string]$artifact.url, [UriKind]::Absolute, [ref]$artifactUri)) {
    throw 'Modrinth returned a malformed artifact URL.'
}
if ($artifactUri.Scheme -ne 'https' -or $artifactUri.Host -ne 'cdn.modrinth.com' -or -not $artifactUri.AbsolutePath.StartsWith('/data/', [StringComparison]::Ordinal)) {
    throw 'Modrinth returned an artifact URL outside the locked HTTPS CDN host.'
}
$apiHash = [string]$artifact.hashes.sha512
if ($apiHash -notmatch '^[0-9a-fA-F]{128}$' -or $apiHash -ine $expectedHash) {
    throw 'Modrinth SHA-512 does not match the repository Porting Lib dependency lock.'
}

$target = Join-Path $root 'libs/porting-lib'
if ($DryRun) {
    Write-Output "[dry-run] Verified Porting Lib $version ($($artifact.filename), SHA-512 $expectedHash)."
    Write-Output "[dry-run] Would extract nested modules to $target."
    return
}

$tempRoot = Join-Path ([IO.Path]::GetTempPath()) ('porting-lib-' + [guid]::NewGuid().ToString('N'))
$downloadedJar = Join-Path $tempRoot ([string]$artifact.filename)
$stagedModules = Join-Path $tempRoot 'modules'
try {
    New-Item -ItemType Directory -Path $stagedModules -Force | Out-Null
    Invoke-WebRequest -Uri ([string]$artifact.url) -OutFile $downloadedJar -UseBasicParsing
    $downloadHash = (Get-FileHash -LiteralPath $downloadedJar -Algorithm SHA512).Hash
    if ($downloadHash -ine $apiHash -or $downloadHash -ine $expectedHash) {
        throw 'Downloaded Porting Lib JAR failed Modrinth and repository SHA-512 verification.'
    }

    $moduleCount = Get-NestedPortingLibModules -ArchivePath $downloadedJar -ExpectedNestedFile ([string]$dependencyLock.required_nested_file) -Destination $stagedModules
    Publish-PortingLibModules -Root $root -StagedModules $stagedModules
    Write-Output "Extracted $moduleCount Porting Lib module JARs to $target."
}
finally {
    $resolvedTemp = [IO.Path]::GetFullPath($tempRoot)
    $expectedTempParent = [IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd([IO.Path]::DirectorySeparatorChar)
    if ([IO.Path]::GetDirectoryName($resolvedTemp) -eq $expectedTempParent -and [IO.Path]::GetFileName($resolvedTemp) -like 'porting-lib-*') {
        Remove-Item -LiteralPath $resolvedTemp -Recurse -Force -ErrorAction SilentlyContinue
    }
}
