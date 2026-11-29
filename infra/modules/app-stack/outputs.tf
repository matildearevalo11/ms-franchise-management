output "api_url" {
  description = "Public base URL of the API"
  value       = "http://${module.alb.alb_dns_name}"
}

output "swagger_url" {
  value = "http://${module.alb.alb_dns_name}/swagger-ui.html"
}

output "ecr_repository_url" {
  value = module.ecr.repository_url
}

output "db_secret_name" {
  description = "Secret that holds the MongoDB URI (written by Terraform)"
  value       = module.secrets.secret_name
}

output "nat_public_ip" {
  description = "Outbound IP of the ECS tasks, allowed in the Atlas access list"
  value       = module.network.nat_public_ip
}

output "atlas_cluster_name" {
  value = module.mongodb_atlas.cluster_name
}

output "atlas_srv_host" {
  value = module.mongodb_atlas.srv_host
}

output "ecs_cluster_name" {
  value = module.ecs.cluster_name
}

output "ecs_service_name" {
  value = module.ecs.service_name
}

output "log_group_name" {
  value = module.ecs.log_group_name
}
