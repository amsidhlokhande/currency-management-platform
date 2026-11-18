# Stop Local Runner for Currency Management Platform
Write-Host "[STOP] Terminating all running Java microservices..." -ForegroundColor Yellow

$serviceJars = @(
    "discovery-server-1.0.0.jar",
    "config-server-1.0.0.jar",
    "currency-exchange-service-1.0.0.jar",
    "currency-conversion-service-1.0.0.jar",
    "api-gateway-1.0.0.jar"
)

Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" | ForEach-Object {
    $cmd = $_.CommandLine
    foreach ($jar in $serviceJars) {
        if ($cmd -like "*$jar*") {
            Write-Host "[KILL] Terminating process $($_.ProcessId) running $jar" -ForegroundColor Red
            Stop-Process -Id $_.ProcessId -Force
        }
    }
}

Write-Host "[SUCCESS] Microservices stopped." -ForegroundColor Green
