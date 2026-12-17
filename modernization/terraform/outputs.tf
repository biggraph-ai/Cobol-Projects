output "data_bucket" {
  value = aws_s3_bucket.batch_data.bucket
}

output "task_definition_family" {
  value = aws_ecs_task_definition.job.family
}
