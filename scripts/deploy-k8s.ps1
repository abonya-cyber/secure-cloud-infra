Write-Host "Deploying application to Kubernetes..." -ForegroundColor Cyan

Set-Location ..

kubectl apply -f k8s/

Write-Host "Waiting for application pods..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

kubectl get pods
kubectl get deployment
kubectl get service
kubectl get serviceaccount
kubectl get networkpolicy

Write-Host "Application is available at http://localhost:30080" -ForegroundColor Green