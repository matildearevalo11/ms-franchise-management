variable "project_name" {
  type    = string
  default = "ms-franchise-management"
}

variable "environment" {
  description = "dev, staging or prod"
  type        = string

  validation {
    condition     = contains(["dev", "staging", "prod"], var.environment)
    error_message = "environment must be dev, staging or prod."
  }
}

variable "vpc_cidr" {
  type = string
}

variable "az_count" {
  type    = number
  default = 2
}

variable "image_tag" {
  description = "Tag of the image in ECR to deploy (immutable)"
  type        = string
}

variable "container_port" {
  type    = number
  default = 8080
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
  type    = string
  default = null
}

variable "atlas_org_id" {
  description = "MongoDB Atlas organization id"
  type        = string
}

variable "atlas_region" {
  description = "Atlas region, e.g. US_EAST_1"
  type        = string
  default     = "US_EAST_1"
}

variable "atlas_instance_size" {
  description = "Atlas tier: M0 (free) or M10+"
  type        = string
  default     = "M0"
}

variable "cors_allowed_origins" {
  type    = string
  default = "http://localhost:4200"
}
