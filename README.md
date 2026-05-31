# Cloud-Native Digital Banking Ecosystem

A production-style digital banking backend built with Java 17, Spring Boot, Spring Security, Hibernate/JPA, Kafka, Maven, Docker, Kubernetes, Jenkins, and AWS-oriented deployment patterns.

## Architecture

```mermaid
flowchart LR
  Client[Web or Mobile Client] --> Gateway[API Gateway :8080]
  Gateway --> Auth[Auth Service :8081]
  Gateway --> Accounts[Account Service :8082]
  Gateway --> Transactions[Transaction Service :8083]
  Accounts --> AccountDb[(Account DB)]
  Transactions --> TransactionDb[(Transaction DB)]
  Accounts -- banking.account.created --> Kafka[(Kafka)]
  Transactions -- banking.money.transferred --> Kafka
  Kafka --> Audit[CloudWatch / Event Consumers]
```

## Services

| Service | Responsibility | Port |
| --- | --- | --- |
| `api-gateway` | Routes public API traffic to internal services with Spring Cloud Gateway. | `8080` |
| `auth-service` | Issues signed JWT bearer tokens with Spring Security. | `8081` |
| `account-service` | Opens and lists bank accounts, persists with Hibernate/JPA, publishes account events. | `8082` |
| `transaction-service` | Settles transfers, stores ledger records, publishes transaction events, consumes account events. | `8083` |
| `common` | Shared DTOs, domain events, and JWT helper code. | n/a |

## Tech Stack

- Java 17, Maven multi-module builds
- Spring Boot 3, Spring Security, Spring Cloud Gateway
- Hibernate/JPA with H2 for local development
- Kafka event streaming with JSON serialization
- Docker Compose for local orchestration
- Kubernetes manifests for cloud-native deployment
- Jenkins pipeline for CI/CD to AWS ECR and Kubernetes
- GitHub Actions build verification

## Run Locally

Prerequisites: Java 17, Maven, Docker.

```bash
mvn -B clean package
docker compose up --build
```

Health checks:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```

Login:

```bash
curl -s http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"customer@cloudbank.dev","password":"Customer@123"}'
```

Open an account:

```bash
TOKEN="<paste accessToken>"

curl -s http://localhost:8080/api/v1/accounts \
  -H "Authorization: Bearer ${TOKEN}" \
  -H 'Content-Type: application/json' \
  -d '{"openingBalance":2500.00}'
```

Create a transfer:

```bash
curl -s http://localhost:8080/api/v1/transactions/transfer \
  -H "Authorization: Bearer ${TOKEN}" \
  -H 'Content-Type: application/json' \
  -d '{"fromAccountId":"00000000-0000-0000-0000-000000000001","toAccountId":"00000000-0000-0000-0000-000000000002","amount":150.75}'
```

## CI/CD

`Jenkinsfile` performs the release workflow:

1. Checks out source.
2. Runs `mvn -B clean verify`.
3. Builds one Docker image per microservice.
4. Pushes images to AWS ECR.
5. Applies Kubernetes manifests and waits for rollout status.

Expected Jenkins credentials:

| Credential | Purpose |
| --- | --- |
| `aws-region` | AWS region for ECR and EKS. |
| `aws-ecr-registry` | ECR registry hostname. |

## Kubernetes Deployment

The `k8s/` folder includes namespace, secrets, Kafka, service deployments, and a LoadBalancer for the gateway.

```bash
kubectl apply -f k8s/namespace.yml
kubectl apply -f k8s/
kubectl -n cloudbank get pods
kubectl -n cloudbank get svc api-gateway
```

For AWS, use EKS for Kubernetes, ECR for images, CloudWatch Container Insights for logs and metrics, S3 for artifacts, and Lambda for downstream event automation where needed.

## Security Notes

- JWT tokens are HMAC signed and verified by protected services.
- The default local JWT secret is intentionally replaceable via `JWT_SECRET`.
- Kubernetes uses a `Secret`; production should source it from AWS Secrets Manager through External Secrets Operator or AWS Secrets Store CSI Driver.
- Public APIs should be placed behind an AWS ALB or API Gateway with TLS termination and WAF rules.

## Project Highlights

- Scalable microservice boundaries for authentication, account management, transaction processing, and routing.
- REST APIs with secure authentication and consistent response envelopes.
- Kafka topics for account lifecycle and transaction events.
- CI/CD automation with Maven, Docker, Jenkins, Kubernetes, and AWS deployment targets.
- Operational endpoints through Spring Boot Actuator for health and observability.
