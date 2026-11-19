# Helper script to retrieve admin bearer token for Kubernetes Dashboard
$ErrorActionPreference = "Stop"

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " [K8S] Kubernetes Dashboard Access & Authentication" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# Check if dashboard pod is running
$pod = kubectl get pods -n kubernetes-dashboard -l k8s-app=kubernetes-dashboard -o jsonpath='{.items[0].status.phase}' 2>$null
if ($pod -ne "Running") {
    Write-Host "[WARNING] Kubernetes Dashboard pod is currently not running. Status: $pod" -ForegroundColor Yellow
    Write-Host "[INFO] Deploying dashboard manifest..." -ForegroundColor Cyan
    kubectl apply -f "$PSScriptRoot\..\k8s\05-kubernetes-dashboard.yaml"
}

Write-Host "[AUTH] Generating admin-user bearer token (duration: 24h)..." -ForegroundColor Green
$token = (kubectl -n kubernetes-dashboard create token admin-user --duration=24h).Trim()

if (-not [string]::IsNullOrWhiteSpace($token)) {
    try {
        Set-Clipboard -Value $token
        Write-Host " Token has been COPIED to your Windows clipboard!" -ForegroundColor Green
    } catch {
        # Fallback if clipboard access is unavailable in background session
    }

    Write-Host "`n------------------- KUBERNETES DASHBOARD TOKEN -------------------" -ForegroundColor Yellow
    Write-Host $token -ForegroundColor White
    Write-Host "------------------------------------------------------------------`n" -ForegroundColor Yellow

    Write-Host " Access URL: https://localhost:8443" -ForegroundColor Cyan
    Write-Host " Instructions:" -ForegroundColor White
    Write-Host "  1. Open https://localhost:8443 in your browser (Chrome/Edge/Firefox)." -ForegroundColor Gray
    Write-Host "  2. Accept the self-signed TLS certificate warning (Click 'Advanced' -> 'Proceed to localhost')." -ForegroundColor Gray
    Write-Host "  3. Select 'Token' authentication mode." -ForegroundColor Gray
    Write-Host "  4. Paste the token from clipboard (Ctrl+V) and click 'Sign In'." -ForegroundColor Gray
} else {
    Write-Host "[ERROR] Failed to generate token for admin-user." -ForegroundColor Red
}
