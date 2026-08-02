# HireFlow

**A full-stack recruitment application** — employees submit job applications with a profile photo; recruiters browse and open application details. No authentication required.

[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Flutter](https://img.shields.io/badge/Flutter-3.x-02569B.svg)](https://flutter.dev/)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1.svg)](https://www.mysql.com/)
[![AWS S3](https://img.shields.io/badge/AWS-S3-FF9900.svg)](https://aws.amazon.com/s3/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## Short overview

HireFlow demonstrates a clean end-to-end flow:

1. An **employee** fills out an application form and uploads a profile photo.
2. The **Spring Boot API** saves the photo in **Amazon S3** and the application fields in **MySQL** (only the S3 URL is stored in the database — never the image binary).
3. A **recruiter** lists all applications and opens any one for full details.
4. Photos are shown in the Flutter UI through a small **backend photo proxy**, so private S3 buckets still work in the browser.

---

## Features

| Role | Capabilities |
|------|----------------|
| **Employee** | Submit name, DOB, email, phone, position, and profile photo |
| **Recruiter** | View all applications; open detail view with photo and metadata |
| **API** | Full CRUD for employees; multipart upload; S3 upload/delete/replace |
| **Security hygiene** | Secrets via environment variables; never committed to Git |

---

## Tech stack

### Frontend (`hireflow-frontend`)
| Technology | Purpose |
|------------|---------|
| **Flutter / Dart** | Cross-platform UI (Chrome / mobile / desktop) |
| **http** | REST + multipart networking |
| **image_picker** | Gallery photo selection |
| **intl** | Date formatting |
| **http_parser** | Correct image MIME types on web uploads |

### Backend (`hireflow-backend`)
| Technology | Purpose |
|------------|---------|
| **Java 25** | Runtime |
| **Spring Boot 4.1.0** | REST API, DI, embedded Tomcat |
| **Spring Data JPA / Hibernate** | ORM + `ddl-auto=update` schema |
| **MySQL Connector/J** | JDBC driver |
| **Validation** | Request field checks |
| **Lombok** | Boilerplate reduction |
| **AWS SDK v2 (S3)** | Upload, download, delete objects |

### Infrastructure
| Service | Purpose |
|---------|---------|
| **MySQL** | Application records |
| **Amazon S3** | Profile photo binaries |

---

## Architecture

```
┌─────────────────┐     multipart / JSON      ┌──────────────────────┐
│  Flutter UI     │ ─────────────────────────▶│  EmployeeController  │
│  ApiService     │◀───────────────────────── │                      │
└─────────────────┘     JSON / image bytes    └──────────┬───────────┘
                                                         │
                                              EmployeeService
                                                         │
                         ┌───────────────────────────────┼───────────────────────────────┐
                         ▼                               ▼                               ▼
                   S3Service                      EmployeeRepository              (response DTOs)
                         │                               │
                         ▼                               ▼
                  Amazon S3                         MySQL
              (photo bytes)                   (fields + photoUrl)
```

### Photo data flow

```
Select photo (Flutter)
        │
        ▼
POST /employees  (multipart)
        │
        ▼
S3Service.uploadImage()  ──▶  S3 object
        │
        ▼
MySQL employees.photo_url = https://bucket.s3.region.amazonaws.com/employees/photos/<uuid>.png

Recruiter list / detail
        │
        ▼
GET /employees/{id}/photo  ──▶  S3 GetObject  ──▶  image bytes to Flutter
```

> **Why a photo proxy?** Direct S3 URLs often return `403` for private buckets. The API streams the object so Flutter Web can display photos without making the bucket public.

---

## Repository layout

```
HireFlow/
├── README.md
├── LICENSE
├── .gitignore
├── hireflow-backend/          # Spring Boot REST API (Maven)
│   ├── pom.xml
│   ├── ENV_SETUP.md
│   ├── scripts/
│   │   └── set-env.ps1.example
│   └── src/main/java/com/hireflow/
│       ├── controller/
│       ├── service/
│       ├── repository/
│       ├── entity/
│       ├── dto/
│       ├── config/
│       ├── exception/
│       └── util/
└── hireflow-frontend/         # Flutter client
    ├── pubspec.yaml
    └── lib/
        ├── main.dart
        ├── config/
        ├── models/
        ├── services/
        ├── screens/
        └── widgets/
```

---

## REST API

Base URL (local): `http://localhost:8080`

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/employees` | Create application (multipart: `name`, `dob`, `email`, `phone`, `position`, `photo`) |
| `GET` | `/employees` | List all applications |
| `GET` | `/employees/{id}` | Get one application |
| `GET` | `/employees/{id}/photo` | Stream profile photo from S3 |
| `PUT` | `/employees/{id}` | Update application (photo optional; replaces S3 object if sent) |
| `DELETE` | `/employees/{id}` | Delete row + S3 object |

Typical JSON envelope:

```json
{
  "success": true,
  "message": "Employees retrieved",
  "data": [ /* EmployeeResponse */ ]
}
```

### Database schema (`employees`)

| Column | Type | Notes |
|--------|------|--------|
| `id` | BIGINT PK | Auto-increment |
| `name` | VARCHAR | Applicant name |
| `dob` | DATE | Date of birth |
| `email` | VARCHAR | Unique |
| `phone` | VARCHAR | |
| `position` | VARCHAR | Role applied for |
| `photo_url` | VARCHAR | S3 URL only |
| `created_at` | DATETIME | Set on insert |

---

## Flutter screen flow

```
HomeScreen
 ├── "I'm an Employee"  →  EmployeeScreen  →  POST /employees
 └── "I'm a Recruiter"  →  RecruiterScreen →  GET /employees
                              └── tap row  →  EmployeeDetailScreen → GET /employees/{id}
                                                                  → GET /employees/{id}/photo
```

UI stays free of HTTP details — all networking lives in `ApiService`.

---

## Getting started

### Prerequisites

- Java 25+
- Maven 3.9+
- Flutter 3.x stable
- MySQL database named `hireflow`
- AWS S3 bucket + IAM user with `s3:PutObject`, `s3:GetObject`, `s3:DeleteObject`

### 1. Clone

```bash
git clone https://github.com/itsprakashpoojary/HireFlow.git
cd HireFlow
```

### 2. Configure secrets (local only)

```powershell
cd hireflow-backend
Copy-Item .\scripts\set-env.ps1.example .\scripts\set-env.ps1
```

Edit `scripts/set-env.ps1` and set MySQL + AWS values.  
**Do not commit this file** — it is gitignored.

See [hireflow-backend/ENV_SETUP.md](hireflow-backend/ENV_SETUP.md) for details.

### 3. Run the backend

```powershell
cd hireflow-backend
. .\scripts\set-env.ps1
mvn -DskipTests spring-boot:run
```

API: `http://localhost:8080`

### 4. Run the frontend

```powershell
cd hireflow-frontend
flutter pub get
flutter run -d chrome
```

Useful overrides:

```powershell
# Android emulator
flutter run -d chrome --dart-define=API_BASE_URL=http://10.0.2.2:8080

# Physical device (use your PC LAN IP)
flutter run --dart-define=API_BASE_URL=http://192.168.x.x:8080
```

---

## How the layers work

| Layer | Responsibility |
|-------|----------------|
| **Flutter screens** | Forms, lists, navigation |
| **ApiService** | HTTP client; multipart upload with correct MIME type |
| **Controller** | Maps HTTP ↔ DTOs / multipart |
| **Service** | Business rules (unique email, photo required, S3 + DB orchestration) |
| **S3Service** | Upload / download / delete; URL generation |
| **Repository** | JPA CRUD against MySQL |
| **Entity** | Table mapping; `photoUrl` string only |

---

## Security notes

- AWS keys and DB passwords are **environment variables only**.
- `scripts/set-env.ps1` and `application-local.properties` are **gitignored**.
- This project intentionally has **no login** — do not deploy as-is to production.
- Prefer a private S3 bucket; use the `/employees/{id}/photo` proxy for display.

---

## License

MIT — see [LICENSE](LICENSE).
