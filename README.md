# Enterprise AI Operations Platform

An enterprise-grade backend platform built with Java, Spring Boot, and PostgreSQL. The platform is designed to evolve into an AI-powered operations system with secure APIs, intelligent automation, and agent-based capabilities.

## Technology Stack

- Java 21
- Spring Boot 4.0.0
- Spring Data JPA
- PostgreSQL 17
- Maven
- Spring Security (planned)
- REST APIs
- Swagger / OpenAPI
- Spring Boot Actuator
- JUnit 5 and Mockito
- JaCoCo

## Current Features

- Customer management REST APIs
- Create, retrieve, update, and delete customers
- Email validation and duplicate-email handling
- Centralized exception handling
- Pagination and sorting
- Standardized API response structure
- PostgreSQL database integration
- API documentation with Swagger UI
- Application health and metrics monitoring
- Structured application logging
- Unit and integration testing
- Code coverage reporting

## API Endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/customers` | Create a customer |
| GET | `/api/customers` | Retrieve customers |
| GET | `/api/customers/{id}` | Retrieve a customer |
| PUT | `/api/customers/{id}` | Update a customer |
| DELETE | `/api/customers/{id}` | Delete a customer |

## API Documentation

Once the application is running, access Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

## Monitoring

- Health: `/actuator/health`
- Application information: `/actuator/info`
- Metrics: `/actuator/metrics`

## Running Locally

### Prerequisites

- Java 21
- PostgreSQL 17
- Git

### Start the application

Configure your PostgreSQL database and set the `DB_PASSWORD` environment variable.

Run:

```bash
DB_PASSWORD="$(sed -n 's/^DB_PASSWORD=//p' .env)" ./mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

### Run tests

```bash
./mvnw clean verify
```

## Project Roadmap

- [x] Customer management REST APIs
- [x] PostgreSQL integration
- [x] Validation and exception handling
- [x] Logging and monitoring
- [x] Unit and integration testing
- [ ] Spring Security and JWT authentication
- [ ] Role-based access control
- [ ] Audit logging
- [ ] AI integration using LLMs
- [ ] Retrieval-Augmented Generation (RAG)
- [ ] Vector database integration
- [ ] Model Context Protocol (MCP)
- [ ] AI agents and workflow automation
- [ ] Cloud deployment and observability

## Project Goal

Build a scalable enterprise AI operations platform combining backend engineering, cloud-native architecture, and practical AI capabilities.