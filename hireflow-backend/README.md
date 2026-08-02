# HireFlow Backend

Spring Boot 4.1 REST API for HireFlow.

## Stack

- Java 25, Maven
- Spring Web, Data JPA, Validation
- MySQL
- AWS SDK v2 S3
- Lombok

## Run

```powershell
Copy-Item .\scripts\set-env.ps1.example .\scripts\set-env.ps1
# fill secrets
. .\scripts\set-env.ps1
mvn -DskipTests spring-boot:run
```

See [ENV_SETUP.md](ENV_SETUP.md) and the root [README](../README.md).
