Write-Host "Deploying Prometheus monitoring..." -ForegroundColor Cyan

Set-Location ..

kubectl apply -f monitoring/

Write-Host "Waiting for Prometheus pod..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

kubectl get pods
kubectl get service

Write-Host "Prometheus is available at http://localhost:30090" -ForegroundColor Green