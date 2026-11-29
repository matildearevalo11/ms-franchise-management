variable "aws_region" {
  description = "AWS region where the state bucket is created"
  type        = string
  default     = "us-east-2"
}

variable "project_name" {
  description = "Prefix used to name the state bucket"
  type        = string
  default     = "ms-franchise-management"
}
