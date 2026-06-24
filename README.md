# MLOps Pipeline Management API

A fully-featured RESTful API built with **JAX-RS (Jersey 2.41)** and an embedded **Grizzly HTTP server**, implementing an MLOps platform to manage Machine Learning Workspaces and Models.

---

## Table of Contents
1. [API Design Overview](#api-design-overview)
2. [Technology Stack](#technology-stack)
3. [Build & Run Instructions](#build--run-instructions)
4. [API Endpoints Reference](#api-endpoints-reference)
5. [Sample curl Commands](#sample-curl-commands)
6. [Report: Answers to Coursework Questions](#report-answers-to-coursework-questions)

---

## API Design Overview

The API follows REST architectural principles across three primary resource collections:

| Resource | Base Path | Description |
|---|---|---|
| Discovery | `GET /api/v1` | API metadata and resource map |
| Workspaces | `/api/v1/workspaces` | Manage ML Workspaces |
| Models | `/api/v1/models` | Manage Machine Learning Models |
| Metrics (sub-resource) | `/api/v1/models/{modelId}/metrics` | Evaluation history per model |

**Data is stored entirely in-memory** using `HashMap` and `ArrayList` — no database is used.

**Resource Hierarchy:**
```
/api/v1
├── /workspaces
│   ├── GET     → List all workspaces
│   ├── POST    → Create a workspace
│   └── /{id}
│       ├── GET    → Get workspace by ID
│       ├── HEAD   → Check existence (no body)
│       └── DELETE → Delete (fails if models exist → 409)
└── /models
    ├── GET     → List all models (optional ?status= filter)
    ├── POST    → Register a model (validates workspaceId → 422 if invalid)
    └── /{id}
        ├── GET    → Get model by ID
        ├── DELETE → Delete model
        └── /metrics
            ├── GET  → List evaluation history
            └── POST → Append metric (fails if DEPRECATED → 403)
```

---

## Technology Stack

- **Java 11**
- **JAX-RS via Jersey 2.41** (only permitted framework — Spring Boot is NOT used)
- **Grizzly HTTP Server** (embedded, no external servlet container needed)
- **Jackson** (JSON serialisation via `jersey-media-json-jackson`)
- **Maven** with the Shade plugin (produces a self-contained fat JAR)

---

## Build & Run Instructions

### Prerequisites
- Java 11 or higher (`java -version`)
- Maven 3.6+ (`mvn -version`)

### Step 1: Clone the repository
```bash
git clone https://github.com/your-username/mlops-api.git
cd mlops-api
```

### Step 2: Build the fat JAR
```bash
mvn clean package -q
```
This produces `target/mlops-api-1.0-SNAPSHOT.jar` containing all dependencies.

### Step 3: Run the server
```bash
java -jar target/mlops-api-1.0-SNAPSHOT.jar
```

The server starts on **http://localhost:8080**. You should see:
```
INFO: MLOps API server started at http://localhost:8080/api/v1
INFO: Press ENTER to stop the server...
```

### Step 4: Verify it's running
```bash
curl http://localhost:8080/api/v1
```

### Step 5: Stop the server
Press **ENTER** in the terminal where the server is running.

---

## API Endpoints Reference

### Discovery
| Method | Path | Description |
|---|---|---|
| GET | `/api/v1` | API metadata, version, contact, resource links |

### Workspaces
| Method | Path | Description | Success Code |
|---|---|---|---|
| GET | `/api/v1/workspaces` | List all workspaces | 200 |
| POST | `/api/v1/workspaces` | Create a new workspace | 201 |
| GET | `/api/v1/workspaces/{id}` | Get workspace by ID | 200 |
| HEAD | `/api/v1/workspaces/{id}` | Check existence, no body | 200/404 |
| DELETE | `/api/v1/workspaces/{id}` | Delete (empty only) | 204 |

### Models
| Method | Path | Description | Success Code |
|---|---|---|---|
| GET | `/api/v1/models` | List all models | 200 |
| GET | `/api/v1/models?status=DEPLOYED` | Filter by status | 200 |
| POST | `/api/v1/models` | Register a model | 201 |
| GET | `/api/v1/models/{id}` | Get model by ID | 200 |
| DELETE | `/api/v1/models/{id}` | Delete model | 204 |

### Metrics (Sub-Resource)
| Method | Path | Description | Success Code |
|---|---|---|---|
| GET | `/api/v1/models/{id}/metrics` | List evaluation history | 200 |
| POST | `/api/v1/models/{id}/metrics` | Append evaluation metric | 201 |

### Error Codes Summary
| Code | Scenario |
|---|---|
| 404 | Workspace or Model not found |
| 409 | Delete workspace that still has models |
| 422 | Create model with non-existent workspaceId |
| 403 | Post metric to a DEPRECATED model |
| 500 | Any unexpected runtime error |

---

## Sample curl Commands

### 1. Discovery Endpoint
```bash
curl -s http://localhost:8080/api/v1 | python3 -m json.tool
```

### 2. List all Workspaces
```bash
curl -s http://localhost:8080/api/v1/workspaces | python3 -m json.tool
```

### 3. Create a new Workspace
```bash
curl -s -X POST http://localhost:8080/api/v1/workspaces \
  -H "Content-Type: application/json" \
  -d '{
    "teamName": "Reinforcement Learning Team",
    "storageQuotaGb": 250
  }' | python3 -m json.tool
```

### 4. Get a specific Workspace by ID (use a seeded ID)
```bash
curl -s http://localhost:8080/api/v1/workspaces/WS-VISION-01 | python3 -m json.tool
```

### 5. Attempt to delete a Workspace that still has models (expect 409)
```bash
curl -s -X DELETE http://localhost:8080/api/v1/workspaces/WS-VISION-01
```

### 6. Delete an empty Workspace (expect 204)
```bash
curl -s -o /dev/null -w "%{http_code}" -X DELETE http://localhost:8080/api/v1/workspaces/WS-EMPTY-03
```

### 7. List all Models
```bash
curl -s http://localhost:8080/api/v1/models | python3 -m json.tool
```

### 8. Filter Models by status=DEPLOYED
```bash
curl -s "http://localhost:8080/api/v1/models?status=DEPLOYED" | python3 -m json.tool
```

### 9. Create a new Model (valid workspaceId)
```bash
curl -s -X POST http://localhost:8080/api/v1/models \
  -H "Content-Type: application/json" \
  -d '{
    "framework": "PyTorch",
    "status": "TRAINING",
    "latestAccuracy": 0.0,
    "workspaceId": "WS-VISION-01"
  }' | python3 -m json.tool
```

### 10. Create Model with invalid workspaceId (expect 422)
```bash
curl -s -X POST http://localhost:8080/api/v1/models \
  -H "Content-Type: application/json" \
  -d '{
    "framework": "TensorFlow",
    "workspaceId": "WS-NONEXISTENT-99"
  }'
```

### 11. Get evaluation metrics for a model
```bash
curl -s http://localhost:8080/api/v1/models/MOD-0001/metrics | python3 -m json.tool
```

### 12. Post a new evaluation metric (expect 201)
```bash
curl -s -X POST http://localhost:8080/api/v1/models/MOD-0001/metrics \
  -H "Content-Type: application/json" \
  -d '{"accuracyScore": 0.97}' | python3 -m json.tool
```

### 13. Post metric to a DEPRECATED model (expect 403)
```bash
curl -s -X POST http://localhost:8080/api/v1/models/MOD-0003/metrics \
  -H "Content-Type: application/json" \
  -d '{"accuracyScore": 0.70}'
```

### 14. Check if workspace exists using HEAD (no body returned)
```bash
curl -s -o /dev/null -w "%{http_code}" -I http://localhost:8080/api/v1/workspaces/WS-NLP-02
```

### 15. Request a non-existent resource (expect 404)
```bash
curl -s http://localhost:8080/api/v1/workspaces/WS-DOES-NOT-EXIST
```

---

## Report: Answers to Coursework Questions

---

### Part 1.1 — Role of MessageBodyWriter / JSON Provider (Jackson)

When a JAX-RS resource method returns a Java object (e.g., `MLWorkspace`), the framework needs to serialise that object into a format the client can consume — typically JSON. This is handled by a **`MessageBodyWriter`**, which is an interface that JAX-RS uses to transform a Java type into an output stream.

Jackson acts as a **JSON provider** by registering a concrete `MessageBodyWriter<Object>` (specifically `JacksonJsonProvider`) with the JAX-RS runtime. When a response is about to be sent, the runtime inspects the method's `@Produces` annotation (e.g., `APPLICATION_JSON`), selects the appropriate `MessageBodyWriter` that can handle that media type and the return Java type, and delegates serialisation to it. Jackson then uses reflection to enumerate the object's fields (via getters) and converts them to a JSON string that is written to the response entity body. Without this provider, the runtime would have no way to automatically convert a `MachineLearningModel` POJO into `{"id":"MOD-0001","framework":"TensorFlow",...}`.

---

### Part 1.2 — Statelessness in REST

In REST, **statelessness** means that every HTTP request from a client must contain **all the information needed** to process that request. The server retains no session or client context between requests — each request is entirely self-contained.

This makes cloud APIs easier to scale horizontally because **any server instance can handle any request** without needing access to session state stored on a specific node. You can add servers behind a load balancer freely, and a client whose request was handled by Server A can seamlessly have its next request handled by Server B. If the server maintained session state, all requests from a client would have to be "sticky" — routed to the same server — which severely limits elasticity and fault tolerance in cloud environments.

---

### Part 2.1 — HTTP Cache-Control Headers

Adding `Cache-Control: max-age=60, must-revalidate` to the `GET /workspaces` response instructs HTTP clients and intermediate proxies (CDNs, reverse proxies) that the response is valid and may be reused for 60 seconds without re-contacting the server. During that window, repeated requests are served from the local or proxy cache, which:
- **Reduces client latency** (no round-trip to the server)
- **Reduces server CPU/memory load** (workspace list retrieval and JSON serialisation are skipped)
- **Reduces network bandwidth** consumption

When the 60 seconds expire, the `must-revalidate` directive tells caches they must revalidate with the origin server (e.g., using `If-None-Match` / ETag) before serving a stale response. This is appropriate for the workspace list, which changes infrequently but should not be stale indefinitely.

---

### Part 2.2 — HEAD Method for Existence Check

If a client needs to verify that a specific workspace exists without downloading the full JSON body, it should use the **`HEAD`** method. `HEAD` is semantically identical to `GET` — the server processes the request and would return the same headers — but it explicitly omits the response body. This saves bandwidth (especially significant if the workspace has many models) and is ideal for health-checks, link validation, or conditional logic where only the HTTP status code matters (200 = exists, 404 = not found).

---

### Part 3.1 — Server-Generated IDs: Security & Integrity

Allowing clients to specify their own `id` in a POST request introduces several risks:

1. **ID collision / overwrite attacks**: A malicious client could supply the ID of an existing model (`MOD-0001`) in a POST request, effectively overwriting that model's data without going through a proper update (PUT/PATCH) path.
2. **Namespace pollution**: Clients could inject IDs that conflict with internal naming conventions or future auto-generated IDs, causing unpredictable collisions.
3. **Enumeration attacks**: Predictable sequential IDs reveal information about data volume and structure.
4. **Referential integrity**: The server is the authoritative source of truth. Allowing external ID injection undermines that authority and makes it harder to enforce constraints (e.g., linking a model to a workspace).

By using `UUID.randomUUID()` server-side, IDs are guaranteed to be globally unique, unpredictable, and generated in a controlled namespace — satisfying both security and data integrity requirements.

---

### Part 3.2 — URL Encoding for Special Characters

If a user searches for a framework containing spaces or special characters — e.g., `?framework=Scikit Learn & Tools` — the client must **percent-encode** the value: `?framework=Scikit%20Learn%20%26%20Tools`.

This is necessary because:
- A **space** has no legal representation in a URL (it terminates a token). Percent-encoding represents it as `%20`.
- The **`&`** character is the query-parameter delimiter in URLs. An unescaped `&` would be interpreted as the start of a new key-value pair, corrupting the intended value. It must be encoded as `%26`.

Percent-encoding (`%XX` where `XX` is the hex ASCII value) is the standardised mechanism defined in RFC 3986 to safely include arbitrary data in URLs by replacing reserved or unsafe characters with their encoded equivalents.

---

### Part 4.1 — Class-Level vs Method-Level @Produces

Placing `@Produces(MediaType.APPLICATION_JSON)` at the **class level** means it applies as a default to every resource method in that class. This is the DRY (Don't Repeat Yourself) principle in action — you declare the content type once rather than repeating it on every method, reducing boilerplate and ensuring consistency.

**Method-level overriding**: If a specific method needs to return a different media type, it can declare its own `@Produces` annotation which **overrides** the class-level one for that method only. For example:

```java
@GET
@Path("/export")
@Produces(MediaType.TEXT_PLAIN) // overrides class-level APPLICATION_JSON
public String exportAsCsv() { ... }
```

The JAX-RS runtime applies the most specific (method-level) annotation when present, and falls back to the class-level annotation otherwise.

---

### Part 5.2 — Why Validation Failures Must Return 4xx, Not 5xx

HTTP status code classes have well-defined semantics:
- **4xx (Client Error)**: The request was syntactically valid but semantically incorrect — the **client is responsible** for the error.
- **5xx (Server Error)**: The server encountered an unexpected condition that prevented it from fulfilling a valid request — the **server is responsible**.

When a client POSTs a model with a `workspaceId` that does not exist, the server is functioning perfectly — it correctly validated the input and found it to be invalid. The error is in the **client's data**. Returning a `5xx` would falsely signal a server malfunction, misleading monitoring tools, alerting systems, and retry logic (5xx errors often trigger automatic retries, which would be pointless here). A `422 Unprocessable Entity` precisely conveys: "I understood your request, but the data inside it is semantically invalid."

---

### Part 5.4 — JAX-RS Exception Mapper Resolution Order

When a specific custom exception (e.g., `LinkedWorkspaceNotFoundException`) is thrown and both a specific mapper and a global `ExceptionMapper<Throwable>` are registered, the JAX-RS runtime applies the **most specific type match** rule:

The runtime walks the exception's class hierarchy and registered mappers, selecting the mapper whose generic type parameter is the **closest ancestor** to the thrown exception type. Since `LinkedWorkspaceNotFoundException` extends `RuntimeException` extends `Exception` extends `Throwable`, the runtime finds `LinkedWorkspaceNotFoundExceptionMapper` — which is registered for exactly `LinkedWorkspaceNotFoundException` — and selects it because it is a more specific match than `ExceptionMapper<Throwable>`. The global mapper only fires when **no more-specific mapper** can be found for the thrown type.

---

### Part 5.5 — Valuable HTTP Metadata from Filter Contexts

From **`ContainerRequestContext`**:
1. **`getUriInfo().getRequestUri()`** — The full request URI including path and query parameters. This is invaluable for debugging because it tells you exactly what the client was requesting, including any filter values that may have caused unexpected behaviour.
2. **`getHeaders()`** — All HTTP request headers (e.g., `Content-Type`, `Accept`, `Authorization`, `User-Agent`). These reveal whether the client sent the correct content type, authentication credentials, or is a known client — critical for diagnosing `415 Unsupported Media Type` errors or auth failures.

From **`ContainerResponseContext`**:
1. **`getStatus()`** — The HTTP response status code. Essential for monitoring: you can track error rates (4xx/5xx) and alert on anomalies.
2. **`getHeaders()`** — The response headers (e.g., `Content-Type`, `Location` on 201 Created). Verifying these in logs confirms the server is returning the correct media type and redirect locations.
