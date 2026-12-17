# COBOL modernization demo

Target job: `Mainframe/MVS/herc03` program **BDS0702** with its JCL. It reads the employee file
(`HERC03.CH7.EMPLOYEE`) and lists each employee's name and date of birth.

- `terraform/` is the cloud landing zone for that job: an encrypted, private S3 bucket for the input
  file and report, a CloudWatch log group for the job log, and an ECS Fargate task for the
  transformed program.
- Every pull request that changes `terraform/` runs **terraform plan** in GitHub Actions and posts the
  plan on the pull request. The plan uses mock credentials, so it needs no cloud account, and nothing is
  ever applied.
- IBM watsonx Orchestrate agents (thecobol.ai) open the pull requests. Plans and cut-overs are
  governed by TREL workflows (MigrationPlan, MigrationWave) with a human approval.
