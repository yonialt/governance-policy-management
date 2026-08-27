# Governance Policy Management System with Audit Logging

A backend system that manages governance policies and records governance actions in an audit log using event-driven communication.

## Architecture Overview

The system consists of two microservices connected via Apache Kafka:

```
┌──────────────────┐     ┌──────────────────────┐     ┌──────────────────┐
│   Client Apps    │────▶│  Governance Service  │────▶│   PostgreSQL     │
│                  │     │      (REST API)      │     │  (governance_db) │
└──────────────────┘     └──────────┬───────────┘     └──────────────────┘
                                    │
                                    ▼ Kafka Topic: governance-events
                                    │
┌──────────────────┐     ┌──────────┴───────────┐     ┌──────────────────┐
│  Audit Queries   │────▶│    Audit Service     │────▶│   PostgreSQL     │
│   (REST API)     │     │  (Event Consumer)    │     │   (audit_db)     │
└──────────────────┘     └──────────────────────┘     └──────────────────┘
```

### Governance Service (Port 8080)
- Manages governance policies and their lifecycle
- Provides REST APIs for CRUD operations
- Publishes events to Kafka when policy actions occur

### Audit Service (Port 8081)
- Consumes governance events from Kafka
- Stores events as immutable audit records
- Provides REST APIs for querying audit logs

### Policy Lifecycle
```
DRAFT ──▶ PENDING_APPROVAL ──▶ APPROVED
DRAFT ──▶ PENDING_APPROVAL ──▶ REJECTED
```

## Tech Stack
- **Java 17** + **Spring Boot 3.2**
- **Apache Kafka** for event-driven communication
- **PostgreSQL** for data persistence
- **SpringDoc OpenAPI** for API documentation

## Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose

## Getting Started

### 1. Start Infrastructure

```bash
docker-compose up -d
```

This starts:
- PostgreSQL (governance_db on port 5432, audit_db on port 5433)
- Zookeeper (port 2181)
- Kafka (port 9092)

### 2. Build the Project

```bash
mvn clean install
```

### 3. Start the Services

Open two terminals:

```bash
# Terminal 1 - Governance Service
cd governance-service
mvn spring-boot:run
```

```bash
# Terminal 2 - Audit Service
cd audit-service
mvn spring-boot:run
```

## API Endpoints

### Governance Service (http://localhost:8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/policies` | Create a new policy |
| GET | `/policies` | Get all policies |
| GET | `/policies/{id}` | Get policy by ID |
| POST | `/policies/{id}/submit` | Submit for approval |
| POST | `/policies/{id}/approve` | Approve a policy |
| POST | `/policies/{id}/reject` | Reject a policy |

### Audit Service (http://localhost:8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/audit-logs` | Get all audit logs |
| GET | `/audit-logs/policy/{policyId}` | Get logs for a policy |
| GET | `/audit-logs/event/{eventType}` | Get logs by event type |

## Usage Examples

### Create a Policy
```bash
curl -X POST http://localhost:8080/policies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Data Retention Policy",
    "description": "All data must be deleted after two years",
    "createdBy": "admin"
  }'
```

### Submit Policy for Approval
```bash
curl -X POST http://localhost:8080/policies/1/submit \
  -H "Content-Type: application/json" \
  -d '{"actor": "manager"}'
```

### Approve Policy
```bash
curl -X POST http://localhost:8080/policies/1/approve \
  -H "Content-Type: application/json" \
  -d '{"actor": "manager"}'
```

### View Audit Logs
```bash
curl http://localhost:8081/audit-logs
```

### View Audit Logs for a Specific Policy
```bash
curl http://localhost:8081/audit-logs/policy/1
```

## Swagger Documentation

Once running, access the interactive API docs:
- Governance Service: http://localhost:8080/swagger-ui.html
- Audit Service: http://localhost:8081/swagger-ui.html

## Kafka Events

| Event Type | Description |
|------------|-------------|
| `policy-created` | When a new policy is created |
| `policy-submitted` | When a policy is submitted for approval |
| `policy-approved` | When a policy is approved |
| `policy-rejected` | When a policy is rejected |

### Event Payload
```json
{
  "eventType": "policy-approved",
  "policyId": 15,
  "actor": "manager",
  "timestamp": "2026-03-14T10:30:00"
}
```

## Database Schema

### Governance Service (governance_db)

**policies** table:
| Column | Type | Description |
|--------|------|-------------|
| id | BIGSERIAL | Primary key |
| title | VARCHAR | Policy title |
| description | TEXT | Policy description |
| status | VARCHAR | Policy status (DRAFT, PENDING_APPROVAL, APPROVED, REJECTED) |
| created_by | VARCHAR | Creator of the policy |
| created_at | TIMESTAMP | Creation timestamp |

### Audit Service (audit_db)

**audit_logs** table:
| Column | Type | Description |
|--------|------|-------------|
| id | BIGSERIAL | Primary key |
| event_type | VARCHAR | Event type |
| policy_id | BIGINT | Associated policy ID |
| actor | VARCHAR | Actor who performed the action |
| timestamp | TIMESTAMP | Event timestamp |
| created_at | TIMESTAMP | Record creation timestamp |

## Project Structure

```
governance-audit-system/
├── pom.xml                          # Root Maven POM
├── docker-compose.yml               # Infrastructure setup
├── README.md
├── governance-service/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/governance/governanceservice/
│       │   ├── GovernanceServiceApplication.java
│       │   ├── controller/
│       │   │   └── PolicyController.java
│       │   ├── event/
│       │   │   ├── PolicyEvent.java
│       │   │   └── PolicyEventPublisher.java
│       │   ├── model/
│       │   │   ├── Policy.java
│       │   │   └── PolicyStatus.java
│       │   ├── repository/
│       │   │   └── PolicyRepository.java
│       │   └── service/
│       │       └── PolicyService.java
│       └── main/resources/
│           └── application.yml
└── audit-service/
    ├── pom.xml
    └── src/
        ├── main/java/com/governance/auditservice/
        │   ├── AuditServiceApplication.java
        │   ├── config/
        │   │   └── KafkaConsumerConfig.java
        │   ├── controller/
        │   │   └── AuditLogController.java
        │   ├── event/
        │   │   └── PolicyEvent.java
        │   ├── listener/
        │   │   └── PolicyEventListener.java
        │   ├── model/
        │   │   └── AuditLog.java
        │   ├── repository/
        │   │   └── AuditLogRepository.java
        │   └── service/
        │       └── AuditLogService.java
        └── main/resources/
            └── application.yml
```
