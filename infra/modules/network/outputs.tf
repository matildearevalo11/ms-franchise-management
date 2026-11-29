output "vpc_id" {
  value = aws_vpc.this.id
}

output "public_subnet_ids" {
  value = aws_subnet.public[*].id
}

output "private_subnet_ids" {
  value = aws_subnet.private[*].id
}

output "nat_public_ip" {
  description = "Outbound IP of the ECS tasks: add it to the MongoDB Atlas IP access list"
  value       = aws_eip.nat.public_ip
}
