Write-Host "Building Docker image..." -ForegroundColor Cyan

Set-Location ..

docker build -t secure-cloud-infra:1.0 .

docker images secure-cloud-infra

Write-Host "Docker image built successfully." -ForegroundColor Green