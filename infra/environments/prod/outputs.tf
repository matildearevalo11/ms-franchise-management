output "api_url" {
  value = module.stack.api_url
}

output "swagger_url" {
  value = module.stack.swagger_url
}

output "ecr_repository_url" {
  value = module.stack.ecr_repository_url
}

output "db_secret_name" {
  value = module.stack.db_secret_name
}

output "nat_public_ip" {
  value = module.stack.nat_public_ip
}

output "ecs_cluster_name" {
  value = module.stack.ecs_cluster_name
}

output "ecs_service_name" {
  value = module.stack.ecs_service_name
}

output "log_group_name" {
  value = module.stack.log_group_name
}

output "atlas_cluster_name" {
  value = module.stack.atlas_cluster_name
}

output "atlas_srv_host" {
  value = module.stack.atlas_srv_host
}
