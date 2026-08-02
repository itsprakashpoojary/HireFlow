# HireFlow Backend — Environment Setup

Secrets are loaded from **environment variables** only.  
Never put Access Keys or DB passwords in `application.properties` or Git.

## Quick start

```powershell
cd hireflow-backend
Copy-Item .\scripts\set-env.ps1.example .\scripts\set-env.ps1
# Edit set-env.ps1 and paste your real values
. .\scripts\set-env.ps1
mvn -DskipTests spring-boot:run
```

`scripts/set-env.ps1` is gitignored and will not be committed.

## Environment variables

| Variable | Purpose | Required |
|----------|---------|----------|
| `DB_HOST` | MySQL host | Yes |
| `DB_PORT` | MySQL port (default `3306`) | No |
| `DB_NAME` | Database name (default `hireflow`) | No |
| `DB_USER` | MySQL username | Yes |
| `DB_PASSWORD` | MySQL password | Yes |
| `AWS_REGION` | S3 region (e.g. `us-east-1`) | Yes |
| `AWS_S3_BUCKET` | S3 bucket name | Yes |
| `AWS_ACCESS_KEY_ID` | IAM access key | Yes |
| `AWS_SECRET_ACCESS_KEY` | IAM secret key | Yes |

## IAM permissions (minimum)

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": ["s3:PutObject", "s3:DeleteObject", "s3:GetObject"],
      "Resource": "arn:aws:s3:::YOUR_BUCKET_NAME/*"
    }
  ]
}
```

## How photo storage works

1. Flutter uploads the image as multipart to `POST /employees`.
2. `S3Service` stores the bytes in S3 under `employees/photos/`.
3. MySQL stores **only** the S3 object URL (`photo_url`).
4. Flutter displays photos via `GET /employees/{id}/photo`, which streams the object from S3 through the API (works with private buckets).
