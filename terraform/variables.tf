variable "s3_bucket_name" {
  description = "S3 bucket name for document storage"
  type        = string
  default     = "documents-bucket"
}

variable "dynamodb_table_name" {
  description = "DynamoDB table name for users and roles"
  type        = string
  default     = "users"
}