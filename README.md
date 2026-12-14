# Employee Management System — REST API

A production-style **HR backend** built with **Java 17 & Spring Boot 3**. It manages employees, departments, salaries and employee documents, secured with **JWT authentication (access + refresh tokens)** and **role-based access control**. It ships with **Docker Compose**, **Swagger UI** and **ready-to-use demo accounts**.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![JWT](https://img.shields.io/badge/Auth-JWT-black)

![Swagger overview](docs/screenshots/01-swagger-overview.png)

---

## Live demo

The API is deployed and ready to test in your browser, no setup needed:

**Swagger UI: [http://13.53.212.231:8081/swagger-ui/swagger-ui/index.html](http://13.53.212.231:8081/swagger-ui/swagger-ui/index.html)**

Log in with one of the [demo accounts](#demo-accounts) below, e.g. `admin@demo.com` / `Admin123!`.

## Run it locally

```bash
git clone https://github.com/Qoxxoraliyev/employee-management.git
cd employee-management
docker compose up -d --build
```

Open **http://localhost:8081/swagger-ui/index.html**

### Demo accounts

They are created automatically on startup, along with sample departments, employees and salary records.

| Role | Email | Password | What it can do |
|------|-------|----------|----------------|
| **ADMIN** | `admin@demo.com` | `Admin123!` | Full access: create / update / delete everything, manage users |
| **MANAGER** (demo user) | `user@demo.com` | `User123!` | Read-only: view employees, departments, statistics |

1. Call `POST /api/users/login` with one of the accounts above.
2. Copy `accessToken` from the response.
3. Click **Authorize** in Swagger and paste the token.

Log in as the demo user and try `POST /api/departments/create`: you get **403 Forbidden**. That is role-based access control at work.

![Authorized request](docs/screenshots/02-authorized-request.png)

---

## Features

**Authentication & security**
- JWT access tokens + refresh tokens (`/login`, `/refresh`, `/logout`)
- Role-based authorization: `ADMIN`, `HR`, `MANAGER`
- BCrypt password hashing, stateless Spring Security filter chain
- Consistent JSON error responses (400 / 401 / 403 / 404) via a global exception handler
- Demo accounts are protected from being modified or deleted

**Employees (23 endpoints)**
- CRUD with validation
- Advanced search with JPA Specifications: name, department, status, gender, age range, salary
- Pagination & sorting
- Statistics: total count, active percentage, new hires this month, top salaries, age calculation

**Departments (10 endpoints)**
- CRUD, search, employee count per department
- Salary statistics (min / max / avg), yearly stats, filter by manager

**Salaries (19 endpoints)**
- Salary records with bonuses and currency
- Top 10 salaries / bonuses, monthly stats, date and amount range queries
- Per-employee and per-department analytics

**Employee documents (5 endpoints)**
- Upload, list, download and delete files (multipart, 10 MB limit)
- Persistent storage through a Docker volume

**68 REST endpoints in total**, all documented with OpenAPI 3 / Swagger UI.

---

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 (Web, Data JPA, Security, Validation) |
| Database | PostgreSQL 15, Hibernate |
| Auth | JWT (jjwt), BCrypt |
| API docs | SpringDoc OpenAPI 3 / Swagger UI |
| Testing | JUnit 5, Mockito, Testcontainers |
| Build | Gradle |
| DevOps | Docker (multi-stage build, non-root user), Docker Compose with health checks |

---

## Architecture

```
controller  →  service  →  repository  →  PostgreSQL
    │             │
   DTOs        mappers, business validation
    │
security (JWT filter, UserDetailsService, role rules)
```

- **Layered architecture** with DTOs and mappers, so entities are never exposed directly
- **JPA Specifications** for dynamic filtering
- **Global exception handling** with custom domain exceptions
- **Data seeder** (`DemoDataSeeder`) for instant demos; disable it with `APP_DEMO_ENABLED=false`

```
src/main/java/com/muhammadali/employee_management
├── config/          # demo data seeder
├── controller/      # REST controllers
├── dto/             # request / response DTOs
├── entity/          # JPA entities
├── exceptions/      # custom exceptions + global handler
├── mapper/          # entity <-> DTO mappers
├── repository/      # Spring Data JPA repositories
├── security/        # JWT, Spring Security, OpenAPI config
├── service/         # business logic
└── specification/   # dynamic search queries
```

---

## Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/employee_management` | Database URL |
| `SPRING_DATASOURCE_USERNAME` / `PASSWORD` | set in `docker-compose.yml` | DB credentials |
| `APP_DEMO_ENABLED` | `true` | Seed demo accounts and sample data |

---

## Author

**Muhammadali Qoxxoraliyev**, Java Backend Developer (Spring Boot, PostgreSQL, Docker)

- GitHub: [@Qoxxoraliyev](https://github.com/Qoxxoraliyev)

I build secure, well-documented REST APIs and backend systems. If you need a similar backend for your business, feel free to reach out on Upwork.
