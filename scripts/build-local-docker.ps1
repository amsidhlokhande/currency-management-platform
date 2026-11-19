# ==============================================================================
# Script: scripts/build-local-docker.ps1
# Description: Builds and loads Docker images for all microservices directly
#              into the local Docker Desktop daemon using completely independent
#              parallel background processes.
# ==============================================================================
[CmdletBinding()]
param (
    [Parameter(Mandatory = $false)]
    [string]$DockerPrefix = "amsidhlokhande",

    [Parameter(Mandatory = $false)]
    [string]$Version = "1.0.0",

    [Parameter(Mandatory = $false)]
    [switch]$SkipMaven,

    [Parameter(Mandatory = $false)]
    [string[]]$Services = @(
        "discovery-server",
        "config-server",
        "currency-exchange-service",
        "currency-conversion-service",
        "api-gateway"
    )
)

$ErrorActionPreference = "Stop"
$stopwatch = [System.Diagnostics.Stopwatch]::StartNew()

$ROOT = Split-Path -Parent $PSScriptRoot
Set-Location $ROOT

Write-Host "=================================================================" -ForegroundColor Cyan
Write-Host "  Currency Management Platform - Parallel Local Docker Image Build" -ForegroundColor Cyan
Write-Host "  Target: Docker Desktop Daemon" -ForegroundColor Cyan
Write-Host "  Image Prefix: $DockerPrefix | Version: $Version" -ForegroundColor Cyan
Write-Host "=================================================================" -ForegroundColor Cyan

# 1. Verify Docker Desktop daemon connectivity
Write-Host "`n[1/3] Verifying Docker Desktop connectivity..." -ForegroundColor Yellow
try {
    $dockerVer = docker version --format '{{.Server.Version}}' 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "Docker daemon not reachable"
    }
    Write-Host "      Docker Desktop is active (Engine Version: $dockerVer)." -ForegroundColor Green
} catch {
    Write-Error "Docker Desktop is not running or unreachable. Please start Docker Desktop and retry."
    exit 1
}

# 2. Configure Java 21 LTS if locally present
if (Test-Path "C:\Users\amsid\jdks\jdk21") {
    $env:JAVA_HOME = "C:\Users\amsid\jdks\jdk21"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
$prevEAP = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$javaVer = (java -version 2>&1) | Select-Object -First 1
$ErrorActionPreference = $prevEAP
Write-Host "[2/3] Java Environment: $javaVer" -ForegroundColor Green

# 3. Ensure parent POM is cached locally if Maven builds are needed
if (-not $SkipMaven) {
    Write-Host "`n[3/3] Warming up parent POM in local repository..." -ForegroundColor Yellow
    mvn install -N -DskipTests -q
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Failed to install root parent POM. Aborting."
        exit 1
    }
    Write-Host "      Parent POM verified." -ForegroundColor Green
} else {
    Write-Host "`n[3/3] -SkipMaven specified: Reusing pre-built JAR artifacts." -ForegroundColor Yellow
}

# 4. Launch completely independent background jobs for each service
Write-Host "`nSpawning independent parallel background jobs for $($Services.Count) microservices..." -ForegroundColor Cyan

$jobs = @()
$logDir = Join-Path $ROOT ".target-docker-logs"
if (-not (Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir -Force | Out-Null
}

foreach ($svc in $Services) {
    $logFile = Join-Path $logDir "$svc-build.log"
    if (Test-Path $logFile) { Remove-Item $logFile -Force }

    Write-Host "  [LAUNCH] Spawning background worker for: $svc" -ForegroundColor Cyan

    $job = Start-Job -Name "docker-build-$svc" -ArgumentList $ROOT, $svc, $DockerPrefix, $Version, $SkipMaven, $env:JAVA_HOME, $env:Path, $logFile -ScriptBlock {
        param($rootPath, $serviceName, $prefix, $ver, $skipMvn, $javaHome, $pathEnv, $logPath)

        if ($javaHome) {
            $env:JAVA_HOME = $javaHome
            $env:Path = "$pathEnv"
        }

        Set-Location $rootPath
        $start = [System.Diagnostics.Stopwatch]::StartNew()
        $logOutput = @()

        # Step A: Compile and Package JAR independently if not skipped
        if (-not $skipMvn) {
            $mvnCmd = "mvn package -f $serviceName/pom.xml -DskipTests"
            $mvnRes = cmd.exe /c "$mvnCmd 2>&1"
            $logOutput += $mvnRes
            if ($LASTEXITCODE -ne 0) {
                $start.Stop()
                $logOutput | Out-File -FilePath $logPath -Encoding ascii
                return [PSCustomObject]@{
                    Service  = $serviceName
                    ExitCode = 1
                    Step     = "Maven Package"
                    Duration = [math]::Round($start.Elapsed.TotalSeconds, 1)
                }
            }
        }

        # Step B: Build and tag Docker image into local Docker Desktop daemon
        $verTag = "$prefix/${serviceName}:$ver"
        $latestTag = "$prefix/${serviceName}:latest"
        $dockerCmd = "docker build -t `"$verTag`" -t `"$latestTag`" ./$serviceName"
        $dockerRes = cmd.exe /c "$dockerCmd 2>&1"
        $logOutput += $dockerRes
        $exitCode = $LASTEXITCODE

        $start.Stop()
        $logOutput | Out-File -FilePath $logPath -Encoding ascii

        return [PSCustomObject]@{
            Service  = $serviceName
            ExitCode = $exitCode
            Step     = if ($exitCode -eq 0) { "Complete" } else { "Docker Build" }
            Duration = [math]::Round($start.Elapsed.TotalSeconds, 1)
        }
    }

    $jobs += @{
        Service = $svc
        Job     = $job
        LogFile = $logFile
    }
}

Write-Host "`nAll $($jobs.Count) processes running concurrently in parallel. Monitoring progress..." -ForegroundColor Yellow

# Monitor jobs until all complete
$completed = @{}
while ($completed.Count -lt $jobs.Count) {
    Start-Sleep -Milliseconds 600
    foreach ($item in $jobs) {
        $svc = $item.Service
        $j = $item.Job
        if (-not $completed.ContainsKey($svc) -and ($j.State -eq 'Completed' -or $j.State -eq 'Failed')) {
            $result = Receive-Job -Job $j
            $completed[$svc] = $result

            if ($result.ExitCode -eq 0) {
                Write-Host "  [OK] [$svc] Built and loaded into Docker Desktop in $($result.Duration)s" -ForegroundColor Green
            } else {
                Write-Host "  [FAIL] [$svc] FAILED at step '$($result.Step)' after $($result.Duration)s (Log: $($item.LogFile))" -ForegroundColor Red
            }
        }
    }
}

# Cleanup background jobs
$jobs | ForEach-Object { Remove-Job -Job $_.Job -Force }

$stopwatch.Stop()
$totalSec = [math]::Round($stopwatch.Elapsed.TotalSeconds, 1)

Write-Host "`n=================================================================" -ForegroundColor Cyan
Write-Host "  Summary: Parallel Docker Image Build & Load" -ForegroundColor Cyan
Write-Host "=================================================================" -ForegroundColor Cyan

$summary = foreach ($item in $jobs) {
    $res = $completed[$item.Service]
    [PSCustomObject]@{
        Microservice = $item.Service
        Status       = if ($res.ExitCode -eq 0) { "SUCCESS" } else { "FAILED" }
        FailedStep   = if ($res.ExitCode -ne 0) { $res.Step } else { "-" }
        Duration     = "$($res.Duration)s"
        LogFile      = $item.LogFile
    }
}
$summary | Format-Table -AutoSize

$anyFailed = ($summary | Where-Object { $_.Status -eq "FAILED" }).Count -gt 0

if ($anyFailed) {
    Write-Host "[ERROR] Some services failed to build. Check the log files listed above." -ForegroundColor Red
    exit 1
} else {
    Write-Host "[SUCCESS] All $($Services.Count) microservices built and loaded into Docker Desktop in ${totalSec}s!" -ForegroundColor Green
    Write-Host "`nLocal Docker Desktop Images:" -ForegroundColor Cyan
    docker images $DockerPrefix/*
}
