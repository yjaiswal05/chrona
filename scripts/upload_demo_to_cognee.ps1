Param(
    [string]$DatasetName,
    [switch]$NoCognify
)

$endpoint = $env:COGNEE_ENDPOINT
$key = $env:COGNEE_API_KEY
if (-not $endpoint -or -not $key) {
    Write-Error "Environment variables COGNEE_ENDPOINT and COGNEE_API_KEY must be set."
    exit 1
}

if (-not $DatasetName) { $DatasetName = "chrona-demo-$(Get-Date -Format 'yyyyMMddHHmmss')" }

Write-Host "Creating dataset '$DatasetName'..."
try {
    $create = Invoke-RestMethod -Uri "$endpoint/api/v1/datasets" -Method Post -Headers @{ "X-Api-Key" = $key } -ContentType "application/json" -Body (@{ name = $DatasetName } | ConvertTo-Json)
} catch {
    Write-Error "Failed to create dataset: $_"
    exit 1
}

$datasetId = $create.id
Write-Host "Dataset id: $datasetId"

#$demoDir is repo-root/demo-data relative to this script
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$demoDir = Join-Path $scriptDir "..\demo-data"

if (-not (Test-Path $demoDir)) {
    Write-Warning "demo-data directory not found at $demoDir"
    exit 0
}

$files = Get-ChildItem -Path (Resolve-Path $demoDir) -File -ErrorAction SilentlyContinue
if (-not $files) { Write-Warning "No files found in demo-data"; exit 0 }

foreach ($f in $files) {
    Write-Host "Uploading $($f.FullName)..."
    $resp = & curl.exe -sS -X POST "$endpoint/api/v1/remember" -H "X-Api-Key: $key" -F "data=@$($f.FullName)" -F "datasetName=$DatasetName" -F "run_in_background=false"
    Write-Host $resp
    Start-Sleep -Milliseconds 200
}

if (-not $NoCognify) {
    Write-Host "Triggering cognify for dataset id $datasetId..."
    $body = @{ datasets = @($datasetId); run_in_background = $false } | ConvertTo-Json
    try {
        $cresp = Invoke-RestMethod -Uri "$endpoint/api/v1/cognify" -Method Post -Headers @{ "X-Api-Key" = $key } -ContentType "application/json" -Body $body
        Write-Host "Cognify response:"; Write-Output $cresp
    } catch {
        Write-Warning "Cognify request failed: $_"
    }
}

Write-Host "Done."
