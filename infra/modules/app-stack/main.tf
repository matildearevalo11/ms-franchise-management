locals {
  name_prefix    = "${var.project_name}-${var.environment}"
  log_group_name = "/ecs/${local.name_prefix}"
}

module "network" {
  source = "../network"

  name_prefix = local.name_prefix
  vpc_cidr    = var.vpc_cidr
  az_count    = var.az_count
}

module "ecr" {
  source = "../ecr"

  repository_name = local.name_prefix
  force_delete    = var.environment != "prod"
}

module "secrets" {
  source = "../secrets"

  secret_name             = "${var.project_name}/${var.environment}/mongodb"
  recovery_window_in_days = var.environment == "prod" ? 30 : 0
}

module "mongodb_atlas" {
  source = "../mongodb-atlas"

  name_prefix   = local.name_prefix
  atlas_org_id  = var.atlas_org_id
  atlas_region  = var.atlas_region
  instance_size = var.atlas_instance_size
  allowed_ip    = module.network.nat_public_ip
  secret_id     = module.secrets.secret_arn
}

module "iam" {
  source = "../iam"

  name_prefix        = local.name_prefix
  ecr_repository_arn = module.ecr.repository_arn
  secret_arn         = module.secrets.secret_arn
  log_group_name     = local.log_group_name
}

module "alb" {
  source = "../alb"

  name_prefix       = local.name_prefix
  vpc_id            = module.network.vpc_id
  vpc_cidr          = var.vpc_cidr
  public_subnet_ids = module.network.public_subnet_ids
  container_port    = var.container_port
  certificate_arn   = var.certificate_arn
}

module "ecs" {
  source = "../ecs"

  name_prefix           = local.name_prefix
  vpc_id                = module.network.vpc_id
  private_subnet_ids    = module.network.private_subnet_ids
  alb_security_group_id = module.alb.security_group_id
  target_group_arn      = module.alb.target_group_arn
  execution_role_arn    = module.iam.execution_role_arn
  task_role_arn         = module.iam.task_role_arn
  container_image       = "${module.ecr.repository_url}:${var.image_tag}"
  container_port        = var.container_port
  task_cpu              = var.task_cpu
  task_memory           = var.task_memory
  desired_count         = var.min_capacity
  min_capacity          = var.min_capacity
  max_capacity          = var.max_capacity
  cpu_target_percent    = var.cpu_target_percent
  memory_target_percent = var.memory_target_percent
  log_group_name        = local.log_group_name
  log_retention_days    = var.log_retention_days
  db_secret_name        = module.secrets.secret_name
  cors_allowed_origins  = var.cors_allowed_origins

  depends_on = [module.alb, module.mongodb_atlas]
}
