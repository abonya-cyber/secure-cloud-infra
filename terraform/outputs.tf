output "s3_bucket_name" {
  value = aws_s3_bucket.documents.bucket
}

output "dynamodb_table_name" {
  value = aws_dynamodb_table.users.name
}