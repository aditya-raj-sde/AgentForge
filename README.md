# Distributed Lovable — Backend (Microservices)

A production-grade, distributed clone of [Lovable.dev](https://lovable.dev) — an AI-powered React app builder. This system accepts natural-language prompts from users, generates complete React codebases in real time via a streaming LLM, persists every file, and instantly serves a live preview in the user's browser — all running on Kubernetes.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [High-Level Architecture](#2-high-level-architecture)
3. [Repository Structure](#3-repository-structure)
4. [Services](#4-services)
   - 4.1 [API Gateway](#41-api-gateway)
   - 4.2 [Account Service](#42-account-service)
   - 4.3 [Workspace Service](#43-workspace-service)
   - 4.4 [Intelligence Service](#44-intelligence-service)
   - 4.5 [Config Service](#45-config-service)
   - 4.6 [Discovery Service](#46-discovery-service)
   - 4.7 [Common Library](#47-common-library)
5. [Data Layer](#5-data-layer)
   - 5.1 [PostgreSQL (pg-vector)](#51-postgresql-pg-vector)
   - 5.2 [Apache Kafka](#52-apache-kafka)
   - 5.3 [Redis](#53-redis)
   - 5.4 [MinIO](#54-minio)
6. [Live Preview System](#6-live-preview-system)
   - 6.1 [Runner-Pool Architecture](#61-runner-pool-architecture)
   - 6.2 [Kubernetes Deployment Service](#62-kubernetes-deployment-service)
   - 6.3 [Proxy Service and Routing](#63-proxy-service-and-routing)
7. [AI Generation Pipeline](#7-ai-generation-pipeline)
   - 7.1 [LLM Integration via OpenRouter](#71-llm-integration-via-openrouter)
   - 7.2 [System Prompt and Interaction Protocol](#72-system-prompt-and-interaction-protocol)
   - 7.3 [Tool Calling — Code Generation Tools](#73-tool-calling--code-generation-tools)
   - 7.4 [Tool Calling — Dependency Prompt Tools](#74-tool-calling--dependency-prompt-tools)
   - 7.5 [LLM Response Parser](#75-llm-response-parser)
   - 7.6 [Streaming Pipeline](#76-streaming-pipeline)
8. [File Storage Saga (Kafka)](#8-file-storage-saga-kafka)
9. [Security and Authentication](#9-security-and-authentication)
10. [Subscription and Plan Management](#10-subscription-and-plan-management)
11. [Project and Member Management](#11-project-and-member-management)
12. [Kubernetes Infrastructure](#12-kubernetes-infrastructure)
    - 12.1 [Namespaces](#121-namespaces)
    - 12.2 [Ingress](#122-ingress)
    - 12.3 [Stripe Webhook Integration](#123-stripe-webhook-integration)
13. [Configuration Management](#13-configuration-management)
14. [Technology Stack](#14-technology-stack)
15. [Getting Started](#15-getting-started)

---

## 1. Project Overview

Distributed Lovable is a full-stack SaaS platform that lets users describe a web application in plain English and receive a running React preview within seconds. At its core it is an orchestration system that connects:

- A **streaming LLM** (accessed through OpenRouter) that reasons about the codebase and generates structured XML output containing file changes and messages.
- A **Kubernetes runner pool** of pre-warmed pods, each capable of running a Vite dev server, that serve live previews for individual projects.
- A **distributed microservice backend** (Spring Boot) handling authentication, subscription gating, file persistence, and AI orchestration.
- A **Kafka-based saga** that guarantees every AI-generated file is durably written to object storage even under partial failure.

The system is built as a microservices monorepo deployed on Google Kubernetes Engine (GKE), with each service containerised via Jib and managed through a centralised Spring Cloud Config Server backed by a Git repository.

[Back to top](#table-of-contents)

---

## 2. High-Level Architecture

![Architecture Diagram](./architecture_diagram.jpg)

> For the full interactive version with annotations, import the [Excalidraw file in this repository](https://github.com/aditya-raj-sde/AgentForge/blob/main/lovable_project_architecture_v5.excalidraw) on your browser or see it [here](https://excalidraw.com/#json=xQqDg9rKZewHLH0-pdaHi,NgEnJhEpA-FCrPDqs1xR4Q).

[Back to top](#table-of-contents)

---

## 3. Repository Structure

```
DISTRIBUTED-LOVABLE/
├── account-service/        # User auth, subscriptions, plan management
├── api-gateway/            # Spring Cloud Gateway, JWT validation filter
├── common-lib/             # Shared DTOs, events, enums, security utilities
├── config-service/         # Spring Cloud Config Server
├── discovery-service/      # Eureka Service Registry
├── intelligence-service/   # LLM orchestration, streaming, AI tool calling
├── workspace-service/      # Projects, members, files, Kubernetes deployments
└── k8s/
    ├── infra/              # Kafka, Redis, MinIO, pg-vector StatefulSets
    ├── proxy/              # Node.js proxy deployment and service
    ├── services/           # Deployments for each Spring Boot microservice
    └── stateful/           # Persistent volume claims and stateful workloads
```

Each service is an independent Maven module with its own `pom.xml`, Jib Docker build configuration, and Spring Boot application class. Services communicate either through the API Gateway (external clients) or directly via Feign clients for internal service-to-service calls.

[Back to top](#table-of-contents)

---

## 4. Services

### 4.1 API Gateway

**Technology:** Spring Cloud Gateway (reactive, WebFlux)

The gateway is the single entry point for all API traffic. It performs two responsibilities:

**JWT Authentication Filter (`GatewayJwtAuthFilter`):** A `GlobalFilter` that runs at order `-1` (before any route filter). For every incoming request it checks whether the path matches a configured public route pattern using `AntPathMatcher`. If the route is protected and no valid `Bearer` token is present, the filter short-circuits with a structured JSON error response using a custom `ApiError` type. If the token is present it delegates to `JwtGatewayService` for signature and expiry validation. On success the request is forwarded downstream with the original headers untouched — downstream services re-extract claims from the same token.

**Route Configuration:** Routes are defined in `application.yml` and loaded from the Config Server. Each route maps a path prefix (`/api/v1/account/**`, `/api/v1/workspace/**`, `/api/v1/intelligence/**`) to the corresponding service's Kubernetes service DNS name.

Public routes (registration, login, Stripe webhooks) are declared in `SecurityProperties` and bypass the JWT filter entirely.

[Back to Services](#4-services) | [Back to top](#table-of-contents)

---

### 4.2 Account Service

**Technology:** Spring Boot, Spring Security, Spring Data JPA, PostgreSQL

The account service manages the full user lifecycle:

- **Registration and login** — password hashing via BCrypt, JWT issuance on successful authentication.
- **User profile** — stores `AppUser` entities in the `account-db` PostgreSQL database.
- **Plan management** — `AppPlan` entities define tier limits such as `maxProjects` and daily token quotas.
- **Subscription management** — `AppSubscription` tracks the active Stripe subscription per user. The `AppSubscriptionServiceImpl` handles the full Stripe event lifecycle: `activateSubscription`, `updateSubscription`, `cancelSubscription`, `renewSubscriptionPeriod`, and `markSubscriptionPastDue`. All state transitions are idempotent — duplicate gateway subscription IDs are detected and skipped.
- **Internal API** — exposes endpoints consumed by the Workspace Service via a Feign `AccountClient`, such as `getCurrentSubscribedPlanByUser` and `getUserByEmail`.

[Back to Services](#4-services) | [Back to top](#table-of-contents)

---

### 4.3 Workspace Service

**Technology:** Spring Boot, Spring Data JPA, MinIO Java SDK, Fabric8 Kubernetes Client, Kafka, Redis

The workspace service is the most operationally complex service. It owns three distinct domains:

**Project Management (`ProjectServiceImpl`):** Creates projects, enforces plan-gated project limits by calling the Account Service via Feign, manages soft deletion, and seeds new projects from a template via `ProjectTemplateService`. All project mutations are guarded by Spring Security's `@PreAuthorize` expressions that delegate to a `SecurityExpressions` bean — e.g., `@security.canEditProject(#id)`.

**Member Management (`ProjectMemberServiceImpl`):** Handles invitations, role changes, and removals using a composite `ProjectMemberId(projectId, userId)` primary key. Role-based access control (OWNER, EDITOR, VIEWER) is enforced at the service layer via pre-authorization.

**File Service (`ProjectFileServiceImpl`):** Files are stored in MinIO under the key pattern `{projectId}/{filePath}`. Metadata (path, MinIO object key, timestamps) is persisted in PostgreSQL via `ProjectFile` entities. The service also serves the project file tree to the Intelligence Service so the LLM knows which files already exist.

**Deployment Service (`KubernetesDeploymentServiceImpl`):** Described in detail in the [Live Preview System](#6-live-preview-system) section.

**Kafka Consumer (`FileStorageConsumer`):** Receives `FileStoreRequestEvent` from the `file-storage-request-event` topic, saves the file, and publishes a `FileStoreResponseEvent`. Idempotency is guaranteed via a `ProcessedEvent` table keyed by `sagaId`.

[Back to Services](#4-services) | [Back to top](#table-of-contents)

---

### 4.4 Intelligence Service

**Technology:** Spring Boot, Spring AI (ChatClient), Reactor (WebFlux), Kafka, PostgreSQL

The intelligence service is the AI brain of the platform. It orchestrates the LLM conversation, streams tokens back to the frontend, parses the structured XML response, and initiates the file persistence saga. The full pipeline is described in [AI Generation Pipeline](#7-ai-generation-pipeline).

Additional responsibilities:

- Maintains `AppChatSession` (one per project per user), `AppChatMessage` (user and assistant turns), and `AppChatMessageAssistantEvent` (individual parsed events such as file edits, messages, and tool logs).
- Tracks token usage per user per day via `UsageService` to enforce plan limits.
- Consumes `FileStoreResponseEvent` from Kafka via `IntelligenceSagaResponseHandler` to confirm or fail individual file events in the database.

[Back to Services](#4-services) | [Back to top](#table-of-contents)

---

### 4.5 Config Service

**Technology:** Spring Cloud Config Server

A thin service that serves externalised configuration to all other services. It pulls YAML files from a dedicated configuration repository on GitHub and exposes them at `/{application}/{profile}`. Each microservice bootstraps by fetching its configuration from this server before starting, which means database URLs, Kafka brokers, MinIO endpoints, JWT secrets, and all other environment-specific values are managed in one place rather than baked into container images.

[Back to Services](#4-services) | [Back to top](#table-of-contents)

---

### 4.6 Discovery Service

**Technology:** Netflix Eureka

A Eureka Server that all microservices register with on startup. While Kubernetes DNS handles most internal routing in production, Eureka provides a service registry that Spring Cloud Gateway and Feign clients can use for load-balanced discovery by service name. This also enables local development without Kubernetes.

[Back to Services](#4-services) | [Back to top](#table-of-contents)

---

### 4.7 Common Library

**Package:** `common-lib` (published as a local Maven dependency)

Shared types used across all services, preventing duplication and ensuring wire-format compatibility:

- **DTOs:** `AppPlanDto`, `AppUserDto`, `ProjectFileNode`, `ProjectFileTreeDto`
- **Events:** `FileStoreRequestEvent` and `FileStoreResponseEvent` (Java records used as Kafka message payloads)
- **Enums:** `AppSubscriptionStatus`, `AppChatMessageAssistantEventStatus`, `AppChatMessageAssistantEventType`, `MessageRole`, `ProjectRole`, `ProjectPermission`
- **Security:** `AuthUtil` — a utility that extracts `userId` and other claims from the `SecurityContext`, making it available to any service without re-parsing the JWT.
- **Error types:** `AppBadRequestException`, `AppResourceNotFoundException` — structured exceptions that map to HTTP responses via a global handler.

[Back to Services](#4-services) | [Back to top](#table-of-contents)

---

## 5. Data Layer

### 5.1 PostgreSQL (pg-vector)

Four separate databases run as a `pg-vector` StatefulSet in Kubernetes (pg-vector is used to enable future embedding/similarity search features):

| Database          | Owned By             | Key Tables                                                                 |
| ----------------- | -------------------- | -------------------------------------------------------------------------- |
| `account-db`      | Account Service      | `app_user`, `app_plan`, `app_subscription`                                 |
| `workspace-db`    | Workspace Service    | `project`, `project_member`, `project_file`, `processed_event`             |
| `intelligence-db` | Intelligence Service | `app_chat_session`, `app_chat_message`, `app_chat_message_assistant_event` |
| `pgvector-db`     | Intelligence Service | Reserved for embedding storage                                             |

Each service has its own schema and credentials; no cross-database queries occur.

[Back to Data Layer](#5-data-layer) | [Back to top](#table-of-contents)

---

### 5.2 Apache Kafka

Kafka runs as a StatefulSet and carries a single event flow between the Intelligence Service and the Workspace Service:

- **Topic `file-storage-request-event`:** Published by the Intelligence Service after parsing an LLM response. Each `FileStoreRequestEvent` record carries a `projectId`, a `sagaId` (UUID), the relative `filePath`, and the full file `content`. Messages are keyed by `"project-{projectId}"` to ensure ordering per project.
- **Topic `file-storage-response-event`:** Published by the Workspace Service after attempting to persist a file. The `FileStoreResponseEvent` carries the same `sagaId` and a `success` boolean.

This two-topic pattern forms a choreography-based saga described in [File Storage Saga](#8-file-storage-saga-kafka).

[Back to Data Layer](#5-data-layer) | [Back to top](#table-of-contents)

---

### 5.3 Redis

Redis serves two independent use cases:

**Deployment routing:** When a project preview is deployed, `KubernetesDeploymentServiceImpl` writes a route entry: `route:{domain} -> {podIP}:5173` with a 6-hour TTL. The Node.js proxy service reads this key on every incoming request to determine which runner pod to forward to. This avoids needing Kubernetes API access from the proxy.

**Deployment status:** A second key pattern `deploy-status:{domain}` tracks the lifecycle of a deployment (`DEPLOYING`, `READY`, `FAILED`) so the frontend can poll for readiness without hitting the Kubernetes API.

[Back to Data Layer](#5-data-layer) | [Back to top](#table-of-contents)

---

### 5.4 MinIO

MinIO is an S3-compatible object store running as a StatefulSet. It holds all project source files under the bucket `projects`, keyed as `{projectId}/{filePath}` (e.g., `42/src/App.tsx`).

Files are written here by the Workspace Service on every Kafka-confirmed `FileStoreRequestEvent`. Runner pods in the preview namespace use the `mc` (MinIO Client) CLI tool to mirror files from MinIO into their local `/app` directory before starting the Vite server, and a background watcher process continuously re-syncs changes as new files arrive.

[Back to Data Layer](#5-data-layer) | [Back to top](#table-of-contents)

---

## 6. Live Preview System

### 6.1 Runner-Pool Architecture

The preview system is one of the most architecturally distinctive parts of this project. Rather than spinning up a fresh container on every deploy request (which would take tens of seconds due to `npm install`), the system maintains a pool of **pre-warmed runner pods** in the `distributed-lovable-previews` namespace.

Each runner pod has two containers:

- **`runner`** — runs Node.js and has the Vite toolchain pre-installed. It executes `npm install` and starts the Vite dev server.
- **`syncer`** — has the MinIO Client (`mc`) installed. It syncs files from MinIO into `/app` and runs a background watcher loop.

Pods are labelled with `status: idle` or `status: busy`. When a deployment is requested, the system claims an idle pod by atomically updating its label to `busy` and adding a `project-id` label. When the pod is released (on error or explicit teardown), the labels are reverted.

This pool model means a preview can be live within a few seconds of the deploy request — the cost of `npm install` is paid only once per pod lifecycle, not once per user request.

[Back to Live Preview System](#6-live-preview-system) | [Back to top](#table-of-contents)

---

### 6.2 Kubernetes Deployment Service

`KubernetesDeploymentServiceImpl` (Workspace Service) is the orchestrator for the full deploy lifecycle. It uses the Fabric8 Kubernetes Java client to interact with the Kubernetes API directly from within the cluster.

The deploy flow for a given `projectId`:

1. **Check for an existing active pod** — if a pod is already labelled with this project and Vite is listening on port 5173, the existing route is registered and the function returns immediately.
2. **Claim an idle pod** — a `ReentrantLock` serialises pod claiming to prevent two concurrent deploys from grabbing the same pod. The method polls every 2 seconds for up to 60 seconds before failing.
3. **Sync project files** — runs `mc mirror` via `execShellCommand` to copy all project files from MinIO into `/app`.
4. **Install dependencies** — runs `npm install` with retry flags inside the runner container.
5. **Verify dependencies** — checks that `node_modules/.bin/vite` is executable.
6. **Start Vite** — runs `npm run dev` as a background process (nohup).
7. **Start sync watcher** — starts a background `mc mirror` loop in the syncer container so future file saves are reflected without re-deploying.
8. **Wait for port 5173** — polls a Node.js TCP connect script until Vite is accepting connections or the timeout is reached.
9. **Register route** — writes the pod IP and port to Redis for the proxy to discover.

Command execution (`execShellCommand`) works by wrapping shell scripts in a sentinel pattern: the exit code is printed as `__EXIT_CODE__:{n}` and parsed out of stdout, since Kubernetes exec doesn't expose exit codes directly via the Fabric8 API.

[Back to Live Preview System](#6-live-preview-system) | [Back to top](#table-of-contents)

---

### 6.3 Proxy Service and Routing

A Node.js reverse proxy runs in the `distributed-lovable-core` namespace and is exposed at `preview-<x>.YOUR_DOMAIN.dev`. On every incoming HTTP request it reads the route from Redis using the request's hostname as the key, then proxies the request to the corresponding runner pod IP on port 5173.

This design decouples the routing table from Kubernetes Ingress configuration — adding a new preview requires only writing to Redis, not modifying any cluster resources.

[Back to Live Preview System](#6-live-preview-system) | [Back to top](#table-of-contents)

---

## 7. AI Generation Pipeline

### 7.1 LLM Integration via OpenRouter

The Intelligence Service connects to [OpenRouter](https://openrouter.ai/) rather than directly to a single LLM provider. OpenRouter is an LLM gateway that exposes a unified OpenAI-compatible API and forwards requests to the appropriate provider (OpenAI, Anthropic, Google Gemini, Mistral, Nvidia NIM, and others). This means the model can be swapped by changing a single configuration value without any code changes, and OpenRouter handles provider failover.

The Spring AI `ChatClient` is configured to point at OpenRouter's base URL with an API key. Responses are consumed as a `Flux<ChatResponse>` stream, with each chunk appended to a `StringBuilder` buffer. When the stream completes, the full accumulated response is parsed.

[Back to AI Generation Pipeline](#7-ai-generation-pipeline) | [Back to top](#table-of-contents)

---

### 7.2 System Prompt and Interaction Protocol

The LLM is given a detailed system prompt (`SystemPrompts.getBasePrompt()`) that defines both the AI's persona and a strict structured output contract. Key elements:

**Tech stack declaration:** The LLM is told it is generating code for a React 18 + TypeScript + Vite + Tailwind CSS v4 + DaisyUI v5 project. Locked scaffold files (e.g., `package.json`, `vite.config.ts`, `index.html`) are explicitly listed and the model is forbidden from regenerating them.

**Interaction protocol:** Every response must follow a four-phase sequence: Analyze (read files if needed), Plan (list files to be created or modified), Execute (output file tags), Stop (emit a completion message). The model must perform a final import audit before completing.

**XML output format:** All output is wrapped in typed XML tags:

- `<message phase="start|planning|completed">` — human-readable commentary in Markdown.
- `<file path="src/App.tsx">` — complete file content. Each path may appear at most once per response.
- `<tool args="src/App.tsx">` — precedes a `read_files` tool call to declare which files will be read.

**Design standards:** The prompt instructs the model to avoid generic AI aesthetics, choose distinctive fonts, commit to a cohesive colour palette using CSS variables, and use animations deliberately.

**Coding standards:** TypeScript strict mode, no `any`, maximum 100 lines per file, extract custom hooks, use Zod for external data validation, prefer TanStack Query for server state.

**Dependency protocol:** Before using any library the model must call `getBaseDependencyGuidelines` in a single batched call. It must never guess export names, must never import from non-existent paths, and must never introduce a new dependency when an existing one can solve the problem.

[Back to AI Generation Pipeline](#7-ai-generation-pipeline) | [Back to top](#table-of-contents)

---

### 7.3 Tool Calling — Code Generation Tools

`CodeGenerationTools` is a Spring AI tool-annotated class instantiated per request (not a Spring bean, because it carries per-request state: `projectId` and a `WorkspaceClient` reference).

**`read_files(List<String> paths)`** — accepts a list of relative file paths and returns their contents from MinIO via the `WorkspaceClient` Feign client. Each result is wrapped with `--- START OF FILE: {path} ---` and `--- END OF FILE ---` delimiters so the LLM can unambiguously identify boundaries. This is the mechanism by which the LLM reads the current state of the codebase before deciding what to change.

The tool description explicitly instructs the model to only pass paths present in the `FILE_TREE` context block (injected by `FileTreeContextAdvisor`) and to use full relative paths.

[Back to AI Generation Pipeline](#7-ai-generation-pipeline) | [Back to top](#table-of-contents)

---

### 7.4 Tool Calling — Dependency Prompt Tools

`DependencyPromptTools` is a Spring-managed bean that provides the LLM with curated, opinionated guidelines for specific frontend libraries. These are not documentation excerpts — they are concise do/don't constraint lists stored as prompt files on the classpath.

Four tools are exposed:

- **`getAvailableDependencies()`** — returns the list of dependency types that have stored guidelines. The model is instructed to call this at most once per response and only if it is unsure what guidelines exist.
- **`getBaseDependencyGuidelines(List<DependencyType> dependencies)`** — the primary tool. Accepts all needed dependency types in one call and returns the concatenated base guidelines. The model is forbidden from calling this more than once per response.
- **`getAvailableGuidelinesByDependency(DependencyType type)`** — lists named topic-specific guidelines for one dependency (e.g., `TAILWIND_CSS_ANIMATIONS`). Only called when the base guidelines are insufficient.
- **`getSpecificDependencyGuideline(DependencyType type, String promptName)`** — fetches one named guideline after confirming its existence via the previous tool.

This layered structure minimises token consumption: the model fetches only what it needs, in the order it needs it.

[Back to AI Generation Pipeline](#7-ai-generation-pipeline) | [Back to top](#table-of-contents)

---

### 7.5 LLM Response Parser

`LlmResponseParser` processes the complete buffered LLM response after streaming finishes. It uses a single compiled `Pattern` (`GENERIC_TAG_PATTERN`) that matches `<message>`, `<file>`, and `<tool>` tags and extracts their attributes and inner content in one pass over the string.

For each matched tag:

- **`<message>`** tags become `AppChatMessageAssistantEvent` records of type `MESSAGE` with `CONFIRMED` status.
- **`<file>`** tags become `FILE_EDIT` events with `PENDING` status. The `path` attribute is stored in `filePath`. These events are the triggers for the Kafka saga.
- **`<tool>`** tags become `TOOL_LOG` events. The `args` attribute (comma-separated file paths) is stored in `metadata` for display in the UI.

A `THOUGHT` event is prepended to every event list with the time-to-first-token duration in seconds, providing users with visible reasoning time feedback.

[Back to AI Generation Pipeline](#7-ai-generation-pipeline) | [Back to top](#table-of-contents)

---

### 7.6 Streaming Pipeline

`AiGenerationServiceImpl.streamResponse()` returns a `Flux<StreamResponse>` that is consumed by the frontend via Server-Sent Events.

The reactive pipeline:

1. `chatClient.prompt()...stream().chatResponse()` — establishes the streaming connection to OpenRouter.
2. `doOnNext` — appends each text chunk to `fullResponseBuffer` and records time-to-first-token.
3. `doOnComplete` — schedules `finalizeChats()` on a `boundedElastic` scheduler (off the event loop) to perform all blocking database and Kafka operations.
4. `map` — transforms each `ChatResponse` into a `StreamResponse(text)` DTO for SSE delivery.
5. `doOnError` — logs errors with the `projectId` for traceability.

The `finalizeChats` method saves both the user and assistant messages, calls the parser, prepends the thought event, publishes Kafka events for all `FILE_EDIT` entries with unique `sagaId` values, and saves all events to the database.

[Back to AI Generation Pipeline](#7-ai-generation-pipeline) | [Back to top](#table-of-contents)

---

## 8. File Storage Saga (Kafka)

The file storage saga is a choreography-based distributed transaction that guarantees every AI-generated file reaches MinIO and PostgreSQL even if the Workspace Service is temporarily unavailable.

```
Intelligence Service                    Workspace Service
       |                                        |
       |-- FileStoreRequestEvent (sagaId) ----> |
       |   (topic: file-storage-request-event)  |
       |                                        |-- Save file to MinIO
       |                                        |-- Save metadata to PostgreSQL
       |                                        |-- Mark sagaId as processed
       |                                        |
       | <-- FileStoreResponseEvent (sagaId) ---|
       |   (topic: file-storage-response-event) |
       |                                        |
  Update event status                           |
  PENDING -> CONFIRMED or FAILED                |
```

**Idempotency in Workspace Service (`FileStorageConsumer`):** Before processing, the consumer checks whether `sagaId` already exists in the `processed_event` table. If it does, it resends the previous acknowledgement without re-saving the file. This handles Kafka redelivery after a consumer restart.

**Idempotency in Intelligence Service (`IntelligenceSagaResponseHandler`):** Before updating an event's status, it checks whether the status is still `PENDING`. If it has already been updated (by a previous delivery of the same response event), it skips processing.

**Message ordering:** Kafka messages are keyed by `"project-{projectId}"`, ensuring all file events for a project go to the same partition and are processed in order.

[Back to top](#table-of-contents)

---

## 9. Security and Authentication

**JWT-based stateless authentication:** The Account Service issues JWTs on login. All subsequent requests carry the token in the `Authorization: Bearer {token}` header. The API Gateway validates the token's signature and expiry. Downstream services re-parse the token to extract the `userId` using `AuthUtil`, which reads from the Spring `SecurityContext` populated by each service's own security filter.

**Per-service security filters:** Each microservice (Account, Workspace, Intelligence) has its own Spring Security configuration and JWT filter. This means even internal Feign calls between services that bypass the gateway are still authenticated.

**Method-level authorisation:** Spring Security's `@PreAuthorize` with SpEL expressions is used extensively. Custom security beans (`SecurityExpressions`) implement business-level checks such as `canViewProject(id)`, `canEditProject(id)`, `canManageMembers(projectId)` by querying the `ProjectMember` table to check the requesting user's role.

**Public routes:** Registration, login, Stripe webhook endpoints, and health checks are declared in `SecurityProperties.publicRoutes` and bypass the JWT filter at the gateway level.

[Back to top](#table-of-contents)

---

## 10. Subscription and Plan Management

Subscription state is managed entirely in the Account Service and driven by Stripe webhook events.

**Stripe integration flow:** The Stripe CLI (or production webhook endpoint) authenticates with the Stripe server and receives push events over the established connection. These events hit the Account Service webhook controller, which dispatches to `AppSubscriptionServiceImpl` based on event type:

| Stripe Event                    | Handler Method            |
| ------------------------------- | ------------------------- |
| `customer.subscription.created` | `activateSubscription`    |
| `customer.subscription.updated` | `updateSubscription`      |
| `customer.subscription.deleted` | `cancelSubscription`      |
| `invoice.paid`                  | `renewSubscriptionPeriod` |
| `invoice.payment_failed`        | `markSubscriptionPastDue` |

All handlers are idempotent by checking the `gatewaySubscriptionId` before applying changes.

**Plan enforcement:** When a user creates a project, `ProjectServiceImpl` calls `accountClient.getCurrentSubscribedPlanByUser()` (Feign call to Account Service) to retrieve the `AppPlanDto`. The `maxProjects` field is compared against the user's current owned project count. If the limit is reached, an `AppBadRequestException` is thrown before any database writes occur.

Token usage limits follow the same pattern: `UsageService` tracks daily token consumption per user and is checked at the start of each AI generation request.

[Back to top](#table-of-contents)

---

## 11. Project and Member Management

Projects have a role-based membership model:

| Role     | Permissions                                      |
| -------- | ------------------------------------------------ |
| `OWNER`  | Full control: edit, delete, manage members, view |
| `EDITOR` | Edit project, view members                       |
| `VIEWER` | Read-only access                                 |

**Project creation** automatically creates an `OWNER` `ProjectMember` record for the creator and calls `ProjectTemplateService` to seed the project with a starter file structure in MinIO.

**Member invitation** looks up the invitee by email via the Account Service, creates a `ProjectMember` with `invitedAt` set but `acceptedAt` null (pending acceptance), and returns the member response.

**Soft deletion** sets `deletedAt` on the `Project` entity. Queries use a `@Where` clause or explicit predicates to filter out deleted projects.

**Composite primary keys:** `ProjectMemberId(projectId, userId)` uses `@EmbeddedId` in JPA, ensuring the uniqueness constraint is enforced at both the database and application layer.

[Back to top](#table-of-contents)

---

## 12. Kubernetes Infrastructure

### 12.1 Namespaces

| Namespace                      | Contents                                                          |
| ------------------------------ | ----------------------------------------------------------------- |
| `distributed-lovable-core`     | All Spring Boot microservices, Frontend, Proxy, Config, Discovery |
| `distributed-lovable-previews` | Runner-pool pods (Node.js + MinIO client containers)              |
| `ingress-nginx`                | NGINX Ingress Controller                                          |

Separating preview pods into their own namespace provides resource isolation and makes it straightforward to apply separate resource quotas and RBAC policies to untrusted workloads (preview pods execute user-generated code via `npm run dev`).

[Back to Kubernetes Infrastructure](#12-kubernetes-infrastructure) | [Back to top](#table-of-contents)

---

### 12.2 Ingress

All external traffic enters through a Google Cloud Load Balancer backed by the `ingress-nginx-controller`. Two `Ingress` resources define routing rules:

- `*.YOUR_DOMAIN.dev` wildcard certificate covers both the main domain and all preview subdomains.
- `lovable.YOUR_DOMAIN.dev` routes to the Frontend Service.
- `api.YOUR_DOMAIN.dev` routes to the API Gateway Service.
- `preview-*.YOUR_DOMAIN.dev` routes to the Proxy Service, which then reads Redis to find the target pod.

[Back to Kubernetes Infrastructure](#12-kubernetes-infrastructure) | [Back to top](#table-of-contents)

---

### 12.3 Stripe Webhook Integration

In development, the Stripe CLI (`stripe listen`) establishes a persistent outbound connection to Stripe's servers and receives webhook events over that connection, forwarding them to the local Account Service. In production this is replaced by a publicly registered webhook endpoint on the Account Service, with Stripe's signature verification ensuring authenticity.

[Back to Kubernetes Infrastructure](#12-kubernetes-infrastructure) | [Back to top](#table-of-contents)

---

## 13. Configuration Management

All environment-specific configuration is externalised to the Config Server, which reads from a dedicated configuration repository on GitHub.

Each service bootstraps with a `bootstrap.yml` (or `application.yml` with `spring.config.import`) pointing at the Config Server URL. The Config Server fetches the appropriate YAML file based on the `{application}-{profile}.yml` naming convention. Sensitive values (JWT secret, API keys, database passwords) are stored as Kubernetes Secrets and injected as environment variables that the Config Server YAML references via `${ENV_VAR}` placeholders.

This means deployments can change database hosts, toggle feature flags, or rotate API keys by committing to the config repository and restarting the affected service — without rebuilding any Docker image.

[Back to top](#table-of-contents)

---

## 14. Technology Stack

| Layer                 | Technology                                                                       |
| --------------------- | -------------------------------------------------------------------------------- |
| Language              | Java 21                                                                          |
| Frameworks            | Spring Boot 3, Spring Cloud Gateway, Spring AI, Spring Security, Spring Data JPA |
| Reactive              | Project Reactor (WebFlux), Server-Sent Events                                    |
| Service Mesh          | Eureka (service discovery), Spring Cloud Config                                  |
| LLM Gateway           | OpenRouter (OpenAI-compatible API)                                               |
| Messaging             | Apache Kafka                                                                     |
| Cache / Routing       | Redis                                                                            |
| Object Storage        | MinIO (S3-compatible)                                                            |
| Databases             | PostgreSQL with pg-vector extension                                              |
| Kubernetes Client     | Fabric8 Kubernetes Java Client                                                   |
| Container Build       | Jib (Maven plugin, no Dockerfile)                                                |
| Orchestration         | Google Kubernetes Engine (GKE)                                                   |
| Ingress               | NGINX Ingress Controller                                                         |
| Payments              | Stripe                                                                           |
| Frontend              | React 18, TypeScript, Vite, Tailwind CSS v4, DaisyUI v5                          |
| Code Mapping          | MapStruct                                                                        |
| Boilerplate Reduction | Lombok                                                                           |

[Back to top](#table-of-contents)

---

## 15. Getting Started

### Prerequisites

- Java 21
- Maven 3.9+
- Docker
- A running Kubernetes cluster (local: kind or minikube; production: GKE)
- kubectl configured for your cluster
- A running Config Server pointing at your fork of the config repository

### Clone and Build

```bash
git clone https://github.com/aditya-raj-sde/AgentForge
cd DISTRIBUTED-LOVABLE

# Build all modules (skipping tests for speed)
mvn clean package -DskipTests
```

### Deploy Infrastructure

```bash
# Apply all infrastructure StatefulSets (Kafka, Redis, MinIO, pg-vector)
kubectl apply -f k8s/infra/

# Apply stateful volume claims
kubectl apply -f k8s/stateful/
```

### Deploy Services

```bash
# Build and push images via Jib (configure your registry in each pom.xml)
mvn jib:build -pl config-service
mvn jib:build -pl discovery-service
mvn jib:build -pl api-gateway
mvn jib:build -pl account-service
mvn jib:build -pl workspace-service
mvn jib:build -pl intelligence-service

# Apply service deployments
kubectl apply -f k8s/services/

# Apply proxy deployment
kubectl apply -f k8s/proxy/
```

### Deploy Ingress

```bash
# Install ingress-nginx controller
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/cloud/deploy.yaml

# Apply ingress rules
kubectl apply -f k8s/infra/ingress.yaml
```

### Configuration

Create a configuration repository holding one YAML file per service, populate it with your own values, and point the Config Service at it via its `GIT_URI` environment variable.

For a full walkthrough of the system from zero to a running preview, see the [architecture and demo video](https://www.youtube.com/watch?v=927_hjgAKzk).

[Back to top](#table-of-contents)

---

_Built by Aditya Raj_
