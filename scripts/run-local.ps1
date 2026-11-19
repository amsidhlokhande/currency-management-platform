# Windows Local Runner for Currency Management Platform
$ErrorActionPreference = "Stop"

$ROOT = Split-Path -Parent $PSScriptRoot
Write-Host "Launching Currency Management Platform on Windows..." -ForegroundColor Cyan
Set-Location $ROOT

# Configure Java 21 LTS
if (Test-Path "C:\Users\amsid\jdks\jdk21") {
    $env:JAVA_HOME = "C:\Users\amsid\jdks\jdk21"
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}
$prevEAP = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$javaVer = (java -version 2>&1) | Select-Object -First 1
$ErrorActionPreference = $prevEAP
Write-Host "[JAVA] Using Java: $javaVer" -ForegroundColor Green

# 1. Start Infrastructure Containers
Write-Host "[INFRA] Checking / Starting MySQL, Redis and Kafka..." -ForegroundColor Green
docker run -d --name currency-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=currency_db mysql:8.0 2>$null
docker run -d --name currency-redis -p 6379:6379 redis:7-alpine 2>$null
docker run -d --name currency-kafka -p 9092:9092 -e KAFKA_ENABLE_KRAFT=yes -e KAFKA_CFG_PROCESS_ROLES=broker,controller -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 -e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 -e KAFKA_BROKER_ID=1 -e KAFKA_CFG_NODE_ID=1 -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@localhost:9093 -e ALLOW_PLAINTEXT_LISTENER=yes bitnami/kafka:3.7 2>$null

# 2. Compile and Package
Write-Host "[MAVEN] Building all microservices..." -ForegroundColor Cyan
mvn clean package -DskipTests

# 3. Start Services in strict dependency order
$services = @(
    @{ Name = "discovery-server"; Jar = "discovery-server/target/discovery-server-1.0.0.jar"; Port = 8761; Delay = 15 },
    @{ Name = "config-server"; Jar = "config-server/target/config-server-1.0.0.jar"; Port = 8888; Delay = 10 },
    @{ Name = "currency-exchange-service"; Jar = "currency-exchange-service/target/currency-exchange-service-1.0.0.jar"; Port = 8000; Delay = 10 },
    @{ Name = "currency-conversion-service"; Jar = "currency-conversion-service/target/currency-conversion-service-1.0.0.jar"; Port = 8100; Delay = 10 },
    @{ Name = "api-gateway"; Jar = "api-gateway/target/api-gateway-1.0.0.jar"; Port = 8080; Delay = 5 }
)

foreach ($svc in $services) {
    Write-Host "[START] Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Yellow
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$env:JAVA_HOME = '$env:JAVA_HOME'; `$env:Path = '$env:Path'; java -jar -Dspring.profiles.active=dev $($svc.Jar)"
    Start-Sleep -Seconds $svc.Delay
}

Write-Host "[SUCCESS] All 5 services successfully launched!" -ForegroundColor Green
Write-Host "API Gateway accessible at: http://localhost:8080" -ForegroundColor Cyan
Write-Host "Eureka Registry at:        http://localhost:8761" -ForegroundColor Cyan
