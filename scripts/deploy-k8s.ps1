# Windows PowerShell Deployment for Docker Desktop Kubernetes
$ErrorActionPreference = "Stop"

$ROOT = Split-Path -Parent $PSScriptRoot
Set-Location $ROOT

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " [K8S] Deploying Currency Platform to Docker Desktop K8s" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Verify kubectl and context
Write-Host "[K8S] Verifying Kubernetes cluster context..." -ForegroundColor Green
$context = kubectl config current-context 2>$null
if ($context -ne "docker-desktop") {
    Write-Host "[K8S] Switching context to 'docker-desktop'..." -ForegroundColor Yellow
    kubectl config use-context docker-desktop
}
Write-Host "[K8S] Connected to context: $(kubectl config current-context)" -ForegroundColor Green

# 2. Package Java JARs with Java 21 LTS
if (Test-Path "C:\Users\amsid\jdks\jdk21") {
    $env:JAVA_HOME = "C:\Users\amsid\jdks\jdk21"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
$prevEAP = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$javaVer = (java -version 2>&1) | Select-Object -First 1
$ErrorActionPreference = $prevEAP
Write-Host "[JAVA] Using Java: $javaVer" -ForegroundColor Green
Write-Host "[MAVEN] Compiling and packaging services with Maven..." -ForegroundColor Cyan
mvn clean package -DskipTests

# 3. Build Docker images into Docker Desktop's shared daemon cache
$modules = @("discovery-server", "config-server", "currency-exchange-service", "currency-conversion-service", "api-gateway")
foreach ($mod in $modules) {
    Write-Host "[DOCKER] Building image for ${mod}:latest..." -ForegroundColor Yellow
    docker build -t "${mod}:latest" "./$mod"
}

# 4. Deploy Kubernetes manifests in dependency order
Write-Host "[K8S] Applying Kubernetes manifests to 'currency-platform' namespace..." -ForegroundColor Cyan
kubectl apply -f k8s/00-namespace.yaml
kubectl apply -f k8s/01-secrets-and-config.yaml
kubectl apply -f k8s/03-infrastructure.yaml

Write-Host "[K8S] Waiting for MySQL, Redis, and Kafka to initialize..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

kubectl apply -f k8s/04-microservices.yaml
kubectl apply -f k8s/02-gateway-and-hpa.yaml
kubectl apply -f k8s/05-kubernetes-dashboard.yaml

Write-Host "`n[SUCCESS] All manifests applied successfully!" -ForegroundColor Green
Write-Host "----------------------------------------------------------"
kubectl get pods -n currency-platform
Write-Host "----------------------------------------------------------"
Write-Host "API Gateway:          http://localhost:8080" -ForegroundColor Cyan
Write-Host "Eureka Dashboard:     http://localhost:8761" -ForegroundColor Cyan
Write-Host "K8s Dashboard:        https://localhost:8443" -ForegroundColor Green
Write-Host "Get Dashboard Token:  powershell -ExecutionPolicy Bypass -File .\scripts\get-dashboard-token.ps1" -ForegroundColor Yellow
Write-Host "To monitor pods:      kubectl get pods -n currency-platform -w" -ForegroundColor Gray
