variable "region" {
  type    = string
  default = "us-east-1"
}

variable "prefix" {
  type    = string
  default = "cobol-demo"
}

variable "job_name" {
  description = "Mainframe job/program being modernized."
  type        = string
  default     = "BDS0702"
}

variable "container_image" {
  description = "Image holding the transformed program. Placeholder until the code PR builds one."
  type        = string
  default     = "public.ecr.aws/docker/library/eclipse-temurin:21-jre"
}
