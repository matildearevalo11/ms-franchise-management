terraform {
  backend "s3" {
    key          = "ms-franchise-management/staging/terraform.tfstate"
    region       = "us-east-2"
    encrypt      = true
    use_lockfile = true
  }
}
