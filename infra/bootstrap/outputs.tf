output "state_bucket_name" {
  description = "Use this value as \"bucket\" in environments/<env>/backend.tf"
  value       = aws_s3_bucket.terraform_state.bucket
}
