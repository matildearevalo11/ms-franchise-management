variable "name_prefix" {
  description = "Prefix for resource names, e.g. ms-franchise-management-dev"
  type        = string
}

variable "vpc_cidr" {
  description = "CIDR block of the VPC"
  type        = string
}

variable "az_count" {
  description = "Number of availability zones (one public and one private subnet each)"
  type        = number
  default     = 2

  validation {
    condition     = var.az_count >= 2
    error_message = "The ALB requires at least two availability zones."
  }
}
