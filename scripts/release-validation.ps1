# Shared by packaging and deployment. Python's ZIP implementation validates CRCs
# for every entry, including the recursively nested dependency archives.
function Get-ReleaseFileHash {
    param([string]$LiteralPath, [ValidateSet('SHA256', 'SHA512')][string]$Algorithm = 'SHA256')
    $hasher = [Security.Cryptography.HashAlgorithm]::Create($Algorithm)
    $stream = [IO.File]::OpenRead($LiteralPath)
    try { return [BitConverter]::ToString($hasher.ComputeHash($stream)).Replace('-', '').ToLowerInvariant() }
    finally { $stream.Dispose(); $hasher.Dispose() }
}

function Assert-ReleaseArchive {
    param([string]$JarPath, [string]$ProjectRoot, [switch]$RequireReceipt)
    $python = $null
    foreach ($candidateName in @('python', 'python3')) {
        $candidate = Get-Command $candidateName -ErrorAction SilentlyContinue
        if (-not $candidate) { continue }
        # Windows Store aliases can exist without an installed interpreter.
        & $candidate.Source -c 'import sys; sys.exit(0 if sys.version_info >= (3, 9) else 1)' 2>$null
        if ($LASTEXITCODE -eq 0) { $python = $candidate; break }
    }
    if (-not $python) { throw 'Python 3.9+ is required for release archive validation; ensure python or python3 is on PATH.' }
    $validator = Join-Path $PSScriptRoot 'validate-release.py'
    $validatorArguments = @($validator, '--jar', $JarPath, '--root', $ProjectRoot)
    if ($RequireReceipt) { $validatorArguments += '--require-receipt' }
    & $python.Source @validatorArguments
    if ($LASTEXITCODE -ne 0) { throw 'Release archive validation failed; no release/deployment files were changed.' }
}
