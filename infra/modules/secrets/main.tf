resource "aws_secretsmanager_secret" "mongodb" {
  name                    = var.secret_name
  description             = "MongoDB connection URI for ${var.secret_name}"
  recovery_window_in_days = var.recovery_window_in_days
}
