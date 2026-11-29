variable "name_prefix" {
  description = "Used for the Atlas project, cluster and database user names"
  type        = string
}

variable "atlas_org_id" {
  description = "MongoDB Atlas organization id (not a secret)"
  type        = string
}

variable "atlas_region" {
  description = "Atlas region name, e.g. US_EAST_1 (the closest region to the ECS service that offers the chosen tier)"
  type        = string
  default     = "US_EAST_1"
}

variable "instance_size" {
  description = "Atlas tier: M0 (free, shared) for dev, M10 or higher for staging and prod"
  type        = string
  default     = "M0"

  validation {
    condition     = can(regex("^M[0-9]+$", var.instance_size))
    error_message = "instance_size must be an Atlas tier such as M0, M10 or M20."
  }
}

variable "database_name" {
  description = "Database used by the application"
  type        = string
  default     = "franchises"
}

variable "allowed_ip" {
  description = "Public IP allowed in the Atlas access list (the VPC NAT gateway IP)"
  type        = string
}

variable "secret_id" {
  description = "ARN of the Secrets Manager secret that receives the connection URI"
  type        = string
}
