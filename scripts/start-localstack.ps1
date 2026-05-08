Write-Host "Starting LocalStack..." -ForegroundColor Cyan

docker compose up -d

Write-Host "Waiting for LocalStack to become healthy..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

docker ps

Write-Host "Checking LocalStack health..." -ForegroundColor Cyan
curl.exe http://localhost:4566/_localstack/health

Write-Host "LocalStack started." -ForegroundColor Green