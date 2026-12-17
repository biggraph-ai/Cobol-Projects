# Landing zone for one modernized COBOL batch job (BDS0702: read the employee file, list name and birth date).
# Plan-only demo: the provider uses mock credentials and skips every AWS call, so `terraform plan`
# shows what would be created without an AWS account. Nothing here is ever applied by CI.

terraform {
  required_version = ">= 1.6"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region                      = var.region
  access_key                  = "mock"
  secret_key                  = "mock"
  skip_credentials_validation = true
  skip_requesting_account_id  = true
  skip_metadata_api_check     = true
  default_tags {
    tags = {
      project = "cobol-modernization-demo"
      job     = var.job_name
    }
  }
}

locals {
  name = "${var.prefix}-${lower(var.job_name)}"
}

# Replaces the input dataset (GO.EMPFILE DD, HERC03.CH7.EMPLOYEE) and the SYSOUT report.
resource "aws_s3_bucket" "batch_data" {
  bucket = "${local.name}-data"
}

resource "aws_s3_bucket_public_access_block" "batch_data" {
  bucket                  = aws_s3_bucket.batch_data.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_server_side_encryption_configuration" "batch_data" {
  bucket = aws_s3_bucket.batch_data.id
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

# Replaces SYSOUT=* (job log).
resource "aws_cloudwatch_log_group" "batch" {
  name              = "/batch/${local.name}"
  retention_in_days = 30
}

resource "aws_iam_role" "task" {
  name = "${local.name}-task"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "ecs-tasks.amazonaws.com" }
      Action    = "sts:AssumeRole"
    }]
  })
}

resource "aws_iam_role_policy" "task_data" {
  name = "batch-data"
  role = aws_iam_role.task.id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = ["s3:GetObject", "s3:PutObject"]
      Resource = "${aws_s3_bucket.batch_data.arn}/*"
    }]
  })
}

resource "aws_ecs_cluster" "batch" {
  name = "${local.name}-cluster"
}

# Replaces the JOB/EXEC step: the transformed Java program runs as a one-shot Fargate task.
resource "aws_ecs_task_definition" "job" {
  family                   = local.name
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = "256"
  memory                   = "512"
  task_role_arn            = aws_iam_role.task.arn
  execution_role_arn       = aws_iam_role.task.arn
  container_definitions = jsonencode([{
    name      = lower(var.job_name)
    image     = var.container_image
    essential = true
    environment = [
      { name = "EMPFILE_URI", value = "s3://${aws_s3_bucket.batch_data.bucket}/input/employee.dat" },
      { name = "REPORT_URI", value = "s3://${aws_s3_bucket.batch_data.bucket}/output/report.txt" }
    ]
    logConfiguration = {
      logDriver = "awslogs"
      options = {
        awslogs-group         = aws_cloudwatch_log_group.batch.name
        awslogs-region        = var.region
        awslogs-stream-prefix = "job"
      }
    }
  }])
}
