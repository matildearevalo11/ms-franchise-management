terraform {
  backend "s3" {
    key          = "ms-franchise-management/dev/terraform.tfstate"
    region       = "us-east-1"
    encrypt      = true
    use_lockfile = true
  }
}
