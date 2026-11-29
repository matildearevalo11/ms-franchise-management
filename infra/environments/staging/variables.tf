variable "aws_region" {
  type    = string
  default = "us-east-1"
}

variable "project_name" {
  type    = string
  default = "ms-franchise-management"
}

variable "vpc_cidr" {
  type = string
}

variable "az_count" {
  type    = number
  default = 2
}

variable "image_tag" {
  description = "Image tag to deploy, e.g. the git commit SHA. Usually passed with -var image_tag=..."
  type        = string
}

variable "task_cpu" {
  type = number
}

variable "task_memory" {
  type = number
}

variable "min_capacity" {
  type = number
}

variable "max_capacity" {
  type = number
}

variable "cpu_target_percent" {
  type    = number
  default = 60
}

variable "memory_target_percent" {
  type    = number
  default = 75
}

variable "log_retention_days" {
  type    = number
  default = 14
}

variable "certificate_arn" {
  description = "Optional ACM certificate to enable HTTPS on the ALB"
  type        = string
  default     = null
}

variable "cors_allowed_origins" {
  type    = string
  default = "http://localhost:4200"
}

variable "atlas_org_id" {
  description = "MongoDB Atlas organization id. Usually passed as TF_VAR_atlas_org_id"
  type        = string
}

variable "atlas_region" {
  type    = string
  default = "US_EAST_1"
}

variable "atlas_instance_size" {
  description = "M0 (free) or M10+"
  type        = string
  default     = "M0"
}
