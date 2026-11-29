locals {
  is_shared_tier = var.instance_size == "M0"
}

resource "mongodbatlas_project" "this" {
  name   = var.name_prefix
  org_id = var.atlas_org_id
}

resource "mongodbatlas_advanced_cluster" "this" {
  project_id   = mongodbatlas_project.this.id
  name         = var.name_prefix
  cluster_type = "REPLICASET"

  replication_specs = [{
    region_configs = [{
      provider_name         = local.is_shared_tier ? "TENANT" : "AWS"
      backing_provider_name = local.is_shared_tier ? "AWS" : null
      region_name           = var.atlas_region
      priority              = 7

      electable_specs = {
        instance_size = var.instance_size
        node_count    = local.is_shared_tier ? null : 3
      }
    }]
  }]

  backup_enabled = local.is_shared_tier ? null : true
}

resource "random_password" "db_user" {
  length  = 32
  special = false
}

resource "mongodbatlas_database_user" "app" {
  project_id         = mongodbatlas_project.this.id
  auth_database_name = "admin"
  username           = "${var.name_prefix}-app"
  password           = random_password.db_user.result

  roles {
    role_name     = "readWrite"
    database_name = var.database_name
  }

  scopes {
    name = mongodbatlas_advanced_cluster.this.name
    type = "CLUSTER"
  }
}

resource "mongodbatlas_project_ip_access_list" "nat" {
  project_id = mongodbatlas_project.this.id
  ip_address = var.allowed_ip
  comment    = "NAT gateway of ${var.name_prefix}"
}

locals {
  srv_host = trimprefix(mongodbatlas_advanced_cluster.this.connection_strings.standard_srv, "mongodb+srv://")
  uri = format(
    "mongodb+srv://%s:%s@%s/%s?retryWrites=true&w=majority",
    mongodbatlas_database_user.app.username,
    random_password.db_user.result,
    local.srv_host,
    var.database_name,
  )
}

resource "aws_secretsmanager_secret_version" "mongodb" {
  secret_id     = var.secret_id
  secret_string = jsonencode({ uri = local.uri })
}
