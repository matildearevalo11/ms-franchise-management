module "stack" {
  source = "../../modules/app-stack"

  project_name          = var.project_name
  environment           = "staging"
  vpc_cidr              = var.vpc_cidr
  az_count              = var.az_count
  image_tag             = var.image_tag
  task_cpu              = var.task_cpu
  task_memory           = var.task_memory
  min_capacity          = var.min_capacity
  max_capacity          = var.max_capacity
  cpu_target_percent    = var.cpu_target_percent
  memory_target_percent = var.memory_target_percent
  log_retention_days    = var.log_retention_days
  certificate_arn       = var.certificate_arn
  cors_allowed_origins  = var.cors_allowed_origins
  atlas_org_id          = var.atlas_org_id
  atlas_region          = var.atlas_region
  atlas_instance_size   = var.atlas_instance_size
}
