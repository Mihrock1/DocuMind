# DocuMind
## Project Context & Engineering Specification

### 1. Project Overview

DocuMind is an AI-powered, enterprise-grade document intelligence and workflow automation platform.

The platform enables organizations to upload, organize, process, search, analyze, and interact with business documents using generative AI.

Users can upload documents, automatically extract structured information, search across document collections using natural language, and interact with an AI assistant that can retrieve information and execute authorized application operations through backend tools.

Although commercial lending and financial document analysis will serve as the initial demonstration use case, the platform must be designed to support other enterprise domains, including insurance, legal, procurement, compliance, and general enterprise knowledge management.

**The objective is to build a realistic enterprise software product, not merely an AI chatbot or an LLM API demonstration.**

### 2. Product Vision

DocuMind should provide five core capabilities:

1. Enterprise document management.
2. Asynchronous document processing and intelligence extraction.
3. Retrieval-Augmented Generation (RAG).
4. AI-powered assistant with application tool calling.
5. Enterprise security, auditability, and operational monitoring.

The product should demonstrate how traditional enterprise software can incorporate modern AI capabilities while maintaining security, reliability, scalability, and maintainability.

### 3. Core Functional Requirements

#### 3.1 Identity and Organization Management

- User registration and authentication.
- Organization management.
- Organization membership.
- Role-based access control.
- Organization-level data isolation.
- Support for multiple users within an organization.

Initial roles:

- ORGANIZATION_ADMIN
- USER

A user may belong to multiple organizations.

#### 3.2 Document Management

Users should be able to:

- Upload PDF documents.
- Organize documents into collections.
- View document metadata.
- Download documents.
- Search and filter documents.
- View processing status.
- Access document versions.

Original documents must be stored in object storage rather than directly in PostgreSQL.

PostgreSQL should store document metadata, processing information, and relationships.

#### 3.3 Document Intelligence

Documents should be processed asynchronously after upload.

The processing pipeline should support:

- Document text extraction.
- Document classification.
- Structured information extraction.
- Document summarization.
- Embedding generation.
- Persistence of extracted information.

Use Apache Tika for document parsing and Spring AI for LLM integration.

AI-generated information must be validated before persistence. Do not blindly trust model-generated JSON or structured output.

#### 3.4 Retrieval-Augmented Generation

Users should be able to ask natural-language questions about their documents.

The RAG pipeline should:

1. Retrieve relevant document chunks.
2. Apply organization and authorization filters.
3. Construct the appropriate context.
4. Invoke the LLM.
5. Return an answer supported by retrieved evidence.
6. Include document references and page information where available.

Use PostgreSQL with pgvector for vector storage and similarity search.

The retrieval system must enforce access permissions independently of the LLM.

#### 3.5 AI Assistant

DocuMind should provide an AI assistant capable of interacting with application functionality through Java backend tools.

Initial tools:

- SearchDocuments
- GetDocumentDetails
- SearchCollection
- CompareDocuments
- GetProcessingStatus
- CreateReviewTask

The assistant should be capable of:

- Answering questions about documents.
- Searching document collections.
- Summarizing collections.
- Comparing documents.
- Retrieving application information.
- Suggesting operational actions.

The LLM must never directly access the database or object storage.

All tool calls must execute through controlled Java services with authorization and input validation.

Any operation that changes application state must require explicit user approval.

#### 3.6 Audit and Operational Monitoring

The application should maintain information about:

- User activity.
- Document uploads and processing.
- AI requests.
- AI tool invocations.
- Processing failures.
- Model usage and token consumption.
- Important administrative operations.

Operational monitoring should provide visibility into application health, background processing, and AI integration performance.

---

### 4. Technology Stack

Use the following technology stack unless a documented architectural reason justifies a change.

| Layer | Technology |
|---|---|
| Backend language | Java 25 |
| Backend framework | Spring Boot 4.x |
| Web framework | Spring MVC |
| Security | Spring Security |
| Persistence | Spring Data JPA / Hibernate |
| Database | PostgreSQL 17 |
| Vector database | PostgreSQL + pgvector |
| Database migrations | Flyway |
| AI integration | Spring AI |
| Document parsing | Apache Tika |
| Frontend | Angular |
| Frontend language | TypeScript |
| Frontend styling | SCSS |
| Object storage | Amazon S3 |
| Messaging | Amazon SQS |
| Event routing | Amazon EventBridge (when justified) |
| AI inference | Amazon Bedrock |
| Local AI inference | LM Studio |
| Testing | JUnit 5, Mockito, Testcontainers |
| API documentation | OpenAPI |
| Containerization | Docker |
| Local AWS emulation | LocalStack |
| CI/CD | GitHub Actions |
| Observability | Micrometer, OpenTelemetry |

Prefer Spring MVC for the initial backend architecture. Do not introduce WebFlux unless a concrete requirement justifies reactive programming.

Do not introduce Spring Cloud simply for the sake of using it. Evaluate individual components based on actual architectural needs.

### 5. Architecture Principles

#### 5.1 Modular Monolith

The initial application must use a modular monolithic architecture.

Avoid prematurely introducing microservices.

Organize the backend around business capabilities:

```text
com.documind
├── identity
├── organization
├── document
├── collection
├── processing
├── ai
│   ├── extraction
│   ├── embeddings
│   ├── rag
│   ├── assistant
│   └── tools
├── audit
└── infrastructure
```

Each module should have clear responsibilities and controlled dependencies.

Avoid unnecessary coupling between modules.

#### 5.2 Asynchronous Processing

Document processing must be asynchronous.

The intended flow:

1. User uploads a document.
2. Backend stores the original document in S3.
3. Backend persists document metadata and a processing job.
4. Backend publishes a processing message to SQS.
5. A worker consumes the message.
6. The worker extracts and processes document content.
7. Processing results are persisted.
8. Document status is updated.

The processing architecture must account for:

- At-least-once message delivery.
- Duplicate messages.
- Idempotency.
- Retries.
- Dead-letter queues.
- Worker failures.
- Processing timeouts.
- Concurrency limits.

The worker may initially run as a separate deployment using the same codebase.

#### 5.3 AI Provider Abstraction

Do not tightly couple business logic to a particular LLM provider.

Support local development using Ollama and cloud inference using Amazon Bedrock.

Use Spring AI abstractions where appropriate.

Model selection should be configurable.

Business services should not need substantial changes when switching between supported model providers.

#### 5.4 Data Isolation

All organization-owned business data must be associated with an organization.

Authorization must be enforced in backend services and data-access operations.

Never rely exclusively on frontend filtering or LLM instructions for data isolation.

Tenant isolation must be covered by automated integration tests.

#### 5.5 Storage Separation

Use PostgreSQL for:

- Business entities.
- Document metadata.
- Processing jobs.
- Extracted structured information.
- Audit records.
- Document chunks and embeddings.

Use S3 for original document files.

Do not store large document binaries directly in relational database tables.

---

### 6. Development Environment

The project should support local development using Docker Compose.

Expected infrastructure:

```text
Docker Compose
│
├── PostgreSQL + pgvector
│
└── LocalStack
    ├── S3
    ├── SQS
    └── EventBridge (when required)
```

Existing PostgreSQL configuration:

- Database: documind
- User: documind
- Image: pgvector/pgvector:pg17
- Container: documind-postgres
- Database migrations: Flyway

Existing environment variables and credentials must remain outside source control.

Use `.env` for local configuration and provide `.env.example` without real credentials.

The application must support separate configuration profiles for local development, testing, and production.

### 7. Engineering Standards

The primary objective is to build maintainable, production-oriented software.

#### Backend

- Follow SOLID principles.
- Use constructor-based dependency injection.
- Prefer immutable DTOs and Java records where appropriate.
- Use Bean Validation for request validation.
- Use proper transaction boundaries.
- Avoid business logic inside controllers.
- Avoid unnecessarily complex abstractions.
- Use appropriate database indexes.
- Avoid N+1 query problems.
- Implement consistent exception handling.
- Use pagination for potentially large result sets.
- Keep API contracts independent of persistence entities.

#### Frontend

- Use standalone Angular components.
- Follow Angular's recommended project conventions.
- Use typed models and services.
- Keep API communication inside Angular services.
- Implement reusable UI components.
- Handle loading, error, and empty states.
- Avoid putting business logic inside templates.
- Keep components maintainable and focused.

#### Database

- Use Flyway for schema migrations.
- Never rely on Hibernate schema generation in production.
- Explicitly define database relationships and constraints.
- Consider indexing based on actual query patterns.
- Avoid unnecessary denormalization.
- Use appropriate PostgreSQL data types.

#### API Design

- Follow REST conventions.
- Use appropriate HTTP status codes.
- Maintain consistent error responses.
- Document APIs using OpenAPI.
- Implement pagination and filtering.
- Validate all incoming data.
- Avoid exposing internal entity structures.

#### Testing

Use multiple testing levels:

1. Unit tests for business logic.
2. Repository integration tests.
3. API integration tests.
4. Testcontainers for database-dependent tests.
5. Integration tests for S3 and SQS interactions.
6. Security and tenant-isolation tests.
7. AI integration tests using controlled test responses.
8. End-to-end tests for critical user workflows.

External AI calls should not be required for ordinary CI test execution.

---

### 8. Security Requirements

Security must be treated as a core architectural requirement.

Implement:

- Authentication.
- Role-based authorization.
- Organization-level authorization.
- Secure document access.
- Input validation.
- File upload restrictions.
- Secure secrets management.
- Audit logging.
- Protection against unauthorized tool execution.
- Protection against prompt injection and malicious document content.

Do not expose AWS credentials, API keys, passwords, or other secrets in source code.

Do not allow the LLM to bypass application authorization.

Treat document contents as untrusted input.

---

### 9. Performance and Reliability Goals

The application should be designed with production engineering principles in mind.

Focus on:

- Efficient database access.
- Asynchronous processing.
- Controlled worker concurrency.
- Connection pooling.
- Caching where justified.
- Efficient document chunking.
- Vector search performance.
- LLM request timeouts.
- Retry strategies.
- Graceful failure handling.

Introduce performance testing using k6.

Measure actual results rather than inventing performance claims.

Important metrics include:

- API latency.
- p50, p95 and p99 response times.
- Database query latency.
- Document processing duration.
- Queue backlog.
- Worker throughput.
- LLM latency.
- Token consumption.
- Vector search latency.

---

### 10. CI/CD and Deployment

Use GitHub Actions to implement automated pipelines.

Expected pipeline stages:

1. Checkout source.
2. Set up Java and Node.js.
3. Compile backend.
4. Execute backend unit tests.
5. Execute integration tests.
6. Build Angular application.
7. Run code quality checks.
8. Build Docker images.
9. Publish container images.
10. Deploy to the target environment.

The initial development environment should use LocalStack.

The final application should be deployable to AWS.

Potential production services:

- S3.
- ECS Fargate.
- RDS PostgreSQL.
- SQS.
- Amazon Bedrock.
- CloudWatch.
- ECR.
- CloudFront.

Keep infrastructure costs controlled. Avoid leaving unnecessary cloud resources running.

---

### 11. Development Roadmap

The initial MVP is planned over eight weeks.

| Week | Primary Objective |
|---|---|
| 1 | Project foundation and infrastructure |
| 2 | Core document management |
| 3 | Asynchronous document processing |
| 4 | AI integration and structured extraction |
| 5 | RAG and semantic search |
| 6 | AI assistant and tool calling |
| 7 | Security, reliability, testing and observability |
| 8 | AWS deployment, CI/CD and portfolio release |

The priority is to complete a coherent end-to-end application.

Avoid adding features that are not necessary for the MVP.

---

### 12. Instructions for AI Coding Agents

When working on this repository, follow these instructions.

1. Read this document before implementing significant features.
2. Inspect the existing project structure and code before proposing changes.
3. Respect existing dependencies, versions, conventions and configurations.
4. Do not rewrite working components unnecessarily.
5. Do not introduce additional frameworks or dependencies without justification.
6. Do not introduce microservices or Kubernetes prematurely.
7. Do not introduce Kafka when SQS satisfies the requirement.
8. Do not introduce reactive programming without a concrete requirement.
9. Do not hardcode configuration or secrets.
10. Write tests alongside implementation.
11. Update Flyway migrations when changing database schemas.
12. Maintain backward compatibility where practical.
13. Document significant architectural decisions.
14. Prefer straightforward, maintainable implementations over unnecessary abstraction.
15. Explain important trade-offs when proposing architectural changes.

**Implementation workflow:**

Before implementing a substantial feature:

1. Inspect relevant existing code.
2. Identify affected modules.
3. Explain the proposed design.
4. Identify database and API changes.
5. Identify security implications.
6. Implement incrementally.
7. Add automated tests.
8. Verify the implementation.
9. Update relevant documentation.

Do not implement large features by generating multiple unrelated files without first understanding the existing architecture.

When uncertain about an architectural decision, explain the alternatives and recommend one rather than silently introducing complexity.

### 13. Project Success Criteria

DocuMind v1.0 should demonstrate the following:

- A functioning enterprise document management application.
- Secure multi-organization architecture.
- Asynchronous document processing.
- Reliable messaging and failure recovery.
- AI-powered structured document extraction.
- RAG with document citations.
- AI tool calling against real application services.
- Secure and auditable operations.
- Automated testing.
- CI/CD.
- AWS deployment.
- Meaningful performance and reliability measurements.

The ultimate goal is to demonstrate strong engineering capabilities in Java, enterprise application architecture, distributed systems, cloud infrastructure, databases, security, and AI integration.

**DocuMind should be developed as a product that could realistically evolve into a commercial enterprise SaaS platform.**