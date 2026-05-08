Write-Host "Checking project status..." -ForegroundColor Cyan

Write-Host "`nDocker containers:" -ForegroundColor Yellow
docker ps

Write-Host "`nS3 buckets:" -ForegroundColor Yellow
aws --endpoint-url=http://localhost:4566 s3 ls

Write-Host "`nDynamoDB tables:" -ForegroundColor Yellow
aws --endpoint-url=http://localhost:4566 dynamodb list-tables

Write-Host "`nDynamoDB users:" -ForegroundColor Yellow
aws --endpoint-url=http://localhost:4566 dynamodb scan --table-name users

Write-Host "`nKubernetes pods:" -ForegroundColor Yellow
kubectl get pods

Write-Host "`nKubernetes deployments:" -ForegroundColor Yellow
kubectl get deployment

Write-Host "`nKubernetes services:" -ForegroundColor Yellow
kubectl get service

Write-Host "`nNetwork policies:" -ForegroundColor Yellow
kubectl get networkpolicy

Write-Host "`nProject check completed." -ForegroundColor Green