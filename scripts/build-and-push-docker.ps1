# Automation Script: Build and Push Docker Images to Docker Hub
[CmdletBinding()]
param (
    [Parameter(Mandatory = $false, HelpMessage = "Enter your Docker Hub username")]
    [string]$DockerHubUsername,

    [Parameter(Mandatory = $false)]
    [string]$Version = "1.0.0"
)

$ErrorActionPreference = "Stop"

# If username is not passed via parameter, prompt the user
if (-not $DockerHubUsername) {
    $DockerHubUsername = Read-Host "Please enter your Docker Hub username"
}

if (-not $DockerHubUsername) {
    Write-Error "Docker Hub username is required. Aborting."
    exit 1
}

$ROOT = Split-Path -Parent $PSScriptRoot
Set-Location $ROOT

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " [DOCKER] Build & Push to Docker Hub Registry" -ForegroundColor Cyan
Write-Host " Docker Hub Account: $DockerHubUsername" -ForegroundColor Cyan
Write-Host " Version Tag:        $Version" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Check Docker authentication
Write-Host "`n[AUTH] Verifying Docker CLI login..." -ForegroundColor Yellow
docker login

# 2. Configure Java 21 LTS
if (Test-Path "C:\Users\amsid\jdks\jdk21") {
    $env:JAVA_HOME = "C:\Users\amsid\jdks\jdk21"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
$prevEAP = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$javaVer = (java -version 2>&1) | Select-Object -First 1
$ErrorActionPreference = $prevEAP
Write-Host "[JAVA] Using Java: $javaVer" -ForegroundColor Green

# 3. Compile and package fat JARs using Maven
Write-Host "`n[MAVEN] Compiling and packaging services with Maven..." -ForegroundColor Cyan
mvn clean package -DskipTests

# 4. List of microservices
$services = @(
    "discovery-server",
    "config-server",
    "currency-exchange-service",
    "currency-conversion-service",
    "api-gateway"
)

# 5. Build and tag images
foreach ($svc in $services) {
    $versionTag = "${DockerHubUsername}/${svc}:${Version}"
    $latestTag = "${DockerHubUsername}/${svc}:latest"
    Write-Host "`n[BUILD] Building ${svc} ($versionTag)..." -ForegroundColor Cyan
    docker build -t $versionTag -t $latestTag "./$svc"
}

# 6. Push images to Docker Hub
foreach ($svc in $services) {
    $versionTag = "${DockerHubUsername}/${svc}:${Version}"
    $latestTag = "${DockerHubUsername}/${svc}:latest"
    Write-Host "`n[PUSH] Pushing $versionTag to Docker Hub..." -ForegroundColor Green
    docker push $versionTag
    Write-Host "[PUSH] Pushing $latestTag to Docker Hub..." -ForegroundColor Green
    docker push $latestTag
}

Write-Host "`n==========================================================" -ForegroundColor Green
Write-Host " [SUCCESS] All 5 microservices successfully built, tagged, and pushed!" -ForegroundColor Green
Write-Host " Images available at: https://hub.docker.com/u/$DockerHubUsername" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Green
