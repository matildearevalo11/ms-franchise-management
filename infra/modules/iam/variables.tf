variable "name_prefix" {
  description = "Prefix for resource names"
  type        = string
}

variable "ecr_repository_arn" {
  description = "The only ECR repository the execution role can pull from"
  type        = string
}

variable "secret_arn" {
  description = "The only secret the application can read"
  type        = string
}

variable "log_group_name" {
  description = "The only CloudWatch log group the containers can write to"
  type        = string
}
