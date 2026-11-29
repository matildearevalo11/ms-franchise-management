variable "repository_name" {
  description = "Name of the ECR repository"
  type        = string
}

variable "images_to_keep" {
  description = "Number of images kept by the lifecycle policy"
  type        = number
  default     = 15
}

variable "force_delete" {
  description = "Allow deleting the repository even if it still contains images (only for non-production)"
  type        = bool
  default     = false
}
