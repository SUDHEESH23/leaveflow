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
