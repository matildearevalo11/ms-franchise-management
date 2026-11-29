output "project_id" {
  value = mongodbatlas_project.this.id
}

output "cluster_name" {
  value = mongodbatlas_advanced_cluster.this.name
}

output "srv_host" {
  description = "Cluster host, without credentials"
  value       = local.srv_host
}

output "database_user" {
  value = mongodbatlas_database_user.app.username
}
