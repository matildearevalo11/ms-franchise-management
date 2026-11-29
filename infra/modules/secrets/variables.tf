variable "secret_name" {
  description = "Name of the secret that stores {\"uri\": \"mongodb+srv://...\"}"
  type        = string
}

variable "recovery_window_in_days" {
  description = "Days the secret can be restored after deletion (0 deletes it immediately)"
  type        = number
  default     = 7
}
