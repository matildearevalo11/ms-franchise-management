variable "name_prefix" {
  description = "Prefix for resource names"
  type        = string
}

variable "vpc_id" {
  type = string
}

variable "private_subnet_ids" {
  type = list(string)
}

variable "alb_security_group_id" {
  type = string
}

variable "target_group_arn" {
  type = string
}

variable "execution_role_arn" {
  type = string
}

variable "task_role_arn" {
  type = string
}

variable "container_name" {
  type    = string
  default = "app"
}

variable "container_image" {
  description = "Full image URI, e.g. <account>.dkr.ecr.us-east-2.amazonaws.com/ms-franchise-management:1.0.0"
  type        = string
}

variable "container_port" {
  type    = number
  default = 8080
}

variable "task_cpu" {
  description = "Fargate CPU units (256 = 0.25 vCPU)"
  type        = number
  default     = 512
}

variable "task_memory" {
  description = "Fargate memory in MiB"
  type        = number
  default     = 1024
}

variable "desired_count" {
  description = "Initial number of tasks (afterwards Auto Scaling decides)"
  type        = number
  default     = 1
}

variable "min_capacity" {
  type    = number
  default = 1
}

variable "max_capacity" {
  type    = number
  default = 3

  validation {
    condition     = var.max_capacity >= 1
    error_message = "max_capacity must be at least 1."
  }
}

variable "cpu_target_percent" {
  description = "Average CPU the scaling policy tries to keep"
  type        = number
  default     = 60
}

variable "memory_target_percent" {
  description = "Average memory the scaling policy tries to keep"
  type        = number
  default     = 75
}

variable "log_group_name" {
  type = string
}

variable "log_retention_days" {
  type    = number
  default = 14
}

variable "db_secret_name" {
  description = "Name of the Secrets Manager secret read by the application"
  type        = string
}

variable "cors_allowed_origins" {
  description = "Comma separated list of allowed CORS origins"
  type        = string
  default     = "http://localhost:4200"
}
