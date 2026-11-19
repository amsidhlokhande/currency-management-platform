# Teardown script for Docker Desktop Kubernetes
$ErrorActionPreference = "Continue"

Write-Host "🗑️ Deleting currency-platform Kubernetes resources..." -ForegroundColor Yellow
kubectl delete -f k8s/05-kubernetes-dashboard.yaml --ignore-not-found
kubectl delete -f k8s/02-gateway-and-hpa.yaml
kubectl delete -f k8s/04-microservices.yaml
kubectl delete -f k8s/03-infrastructure.yaml
kubectl delete -f k8s/01-secrets-and-config.yaml
kubectl delete -f k8s/00-namespace.yaml

Write-Host "✅ Kubernetes cluster cleaned up successfully!" -ForegroundColor Green
