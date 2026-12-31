# LeaveFlow

An event-driven employee leave management backend built with **Java 25**, **Spring Boot**, **Apache Kafka**, and **MySQL**. LeaveFlow decouples core leave-approval workflows from asynchronous email notifications using a standalone notification microservice.

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Event--Driven-231F20?logo=apachekafka)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![GitHub Actions](https://img.shields.io/badge/CI%2FCD-GHCR-2088FF?logo=githubactions)

---

## Architecture

LeaveFlow follows an event-driven microservice pattern. When a leave request is approved and committed to MySQL, the core service publishes a `LeaveApprovedEvent` to Kafka (keyed by employee email) using an `AFTER_COMMIT` transactional listener. The standalone `notification-service` consumes the event independently and dispatches an email via SMTP—ensuring database consistency and zero tight coupling between services.

```mermaid
flowchart LR
    Client([Client / REST API]) -->|JWT Auth| Core[leaveflow<br/>Spring Boot 4.1.0]
    Core -->|JPA / Hibernate| DB[(MySQL)]
    Core -->|AFTER_COMMIT<br/>LeaveApprovedEvent| Kafka[(Apache Kafka<br/>topic: leave-approved)]
    Kafka -->|Consumer Group:<br/>notification-group| Notif[notification-service<br/>Spring Boot 4.2.1]
    Notif -->|Gmail SMTP| Email([Employee Email])
```

---

## Key Features

- **JWT Authentication & Security:** Stateless authentication and authorization implemented with Spring Security filter chains.
- **Transactional Event Publishing:** Uses `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` so Kafka events are only emitted after database transactions succeed.
- **Decoupled Notification Microservice:** `notification-service` has no dependency on the core application or MySQL; it deserializes JSON payloads via `JacksonJsonDeserializer` and sends formatted emails using Gmail SMTP.
- **Centralized Exception Handling:** Consistent API error responses powered by `@ControllerAdvice`.
- **Containerized Local Environment:** Docker Compose setup for MySQL, Kafka, and the core application, with environment-based configuration overrides.
- **Automated CI/CD:** GitHub Actions workflow builds and pushes Docker images for `leaveflow` to GitHub Container Registry (GHCR).

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Core Service (`leaveflow`)** | Java 25, Spring Boot 4.1.0, Spring Security (JWT), Spring Data JPA, Hibernate, Spring Kafka, MySQL |
| **Notification Service (`notification-service`)** | Java 25, Spring Boot 4.2.1, Spring Kafka, Spring Boot Mail (Gmail SMTP), Jackson, Lombok |
| **Messaging & Database** | Apache Kafka, MySQL |
| **DevOps & Tooling** | Maven, Docker, Docker Compose, GitHub Actions, GHCR |

---

## Repository Structure

```text
leaveflow/
├── leaveflow/               # Core leave management REST API & Kafka producer
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
├── notification-service/    # Standalone Kafka consumer & email notification service
│   ├── src/
│   └── pom.xml
├── .github/workflows/       # CI/CD pipeline pushing images to GHCR
├── docker-compose.yml       # Local infrastructure (MySQL, Kafka, LeaveFlow)
└── .gitignore
```

---

## Getting Started

### Prerequisites

- **Java 25** & **Maven 3.9+**
- **Docker** & **Docker Compose**
- A **Gmail App Password** (for SMTP email delivery in `notification-service`)

### 1. Clone the Repository

```bash
git clone [https://github.com/SUDHEESH23/leaveflow.git](https://github.com/SUDHEESH23/leaveflow.git)
cd leaveflow
```

### 2. Configure Environment Variables

Create a `.env` file in the root directory (or configure environment variables directly). Do not commit `.env` to version control.

```env
# Database
MYSQL_DATABASE=leaveflow
MYSQL_USER=your_db_user
MYSQL_PASSWORD=your_db_password
MYSQL_ROOT_PASSWORD=your_root_password

# Security
JWT_SECRET=your_base64_encoded_jwt_secret

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_TOPIC=leave-approved

# Mail (notification-service)
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_gmail_app_password
```

### 3. Start Core Services with Docker Compose

```bash
docker compose up --build -d
```

This starts `mysql-db`, `kafka`, and `leaveflow-app`.

### 4. Run the Notification Service

```bash
cd notification-service
./mvnw spring-boot:run
```

> **Tip:** To run locally with a specific Spring profile, pass `SPRING_PROFILES_ACTIVE=dev` in your environment or Docker Compose configuration.

---

## Event Contract

When a leave request is approved, `leaveflow` publishes the following JSON payload to the `leave-approved` Kafka topic (keyed by `employeeEmail`):

```json
{
  "leaveRequestId": 101,
  "employeeEmail": "employee@example.com",
  "startDate": "2026-01-10",
  "endDate": "2026-01-12"
}
```

---

## API Overview

| Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Register a new user | No |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT | No |
| `POST` | `/api/leaves` | Submit a new leave request | Yes |
| `GET` | `/api/leaves` | List leave requests | Yes |
| `PATCH` | `/api/leaves/{id}/approve` | Approve a leave request & emit Kafka event | Yes (Manager/Admin) |

---

## CI/CD Pipeline

The GitHub Actions workflow runs against `./leaveflow` on pushes to the main branch, building the application container and publishing the image to **GitHub Container Registry (GHCR)**.

---

## Author

**Sudheesh Patwardhan**  
[GitHub](https://github.com/SUDHEESH23) · [LinkedIn](https://www.linkedin.com/in/sudheesh23/)
