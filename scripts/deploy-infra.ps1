Write-Host "Deploying infrastructure with Terraform..." -ForegroundColor Cyan

Set-Location ..\terraform

terraform init
terraform apply -auto-approve

Write-Host "Checking S3 buckets..." -ForegroundColor Cyan
aws --endpoint-url=http://localhost:4566 s3 ls

Write-Host "Checking DynamoDB tables..." -ForegroundColor Cyan
aws --endpoint-url=http://localhost:4566 dynamodb list-tables

Set-Location ..

Write-Host "Infrastructure deployed." -ForegroundColor Green