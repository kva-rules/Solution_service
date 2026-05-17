# Solution Service

Knowledge-base solutions microservice. Engineers submit candidate solutions to tickets, contributors collaborate, users vote and comment, and file attachments are supported. **GET endpoints are public** per `SecurityConfig`; mutations require JWT.

---

## At a glance
| | |
|---|---|
| **Port** | 8084 |
| **Database** | postgres-solution (`solution_db`) |
| **Kafka topics (out)** | `solution.created`, `solution.approved`, `solution.voted` |
| **Kafka topics (in)** | none |
| **Swagger UI (direct)** | http://localhost:8084/swagger-ui.html |
| **Swagger UI (via gateway)** | http://localhost:8080/swagger-ui.html?urls.primaryName=solution-service |
| **OpenAPI JSON** | http://localhost:8084/v3/api-docs |
| **Java** | 21 (Temurin) |
| **Spring Boot** | 3.2.0 |

---

## What it does
- **Solutions** CRUD with approve/reject workflow (managers only)
- **Comments** threaded under a solution
- **Contributors** — multi-engineer collaboration
- **Votes** — one up/down vote per user per solution
- **Attachments** — files uploaded to a solution
- **Internal** — reward-service looks up contributors-by-solutionId to split points

---

## API surface

### Solutions (`/api/solutions/**`)
| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/solutions` | JWT | Create a new solution |
| GET | `/api/solutions` | public | List solutions |
| GET | `/api/solutions/{id}` | public | Fetch one solution |
| GET | `/api/solutions/by-ticket/{ticketId}` | public | All solutions on a ticket |
| GET | `/api/solutions/statistics` | public | Aggregate counts |
| PUT | `/api/solutions/{id}` | JWT | Update a solution |
| DELETE | `/api/solutions/{id}` | JWT + ADMIN | Delete |
| PUT | `/api/solutions/{id}/approve` | JWT + MANAGER | Approve → emits `solution.approved` (+30 pts) |
| PUT | `/api/solutions/{id}/reject` | JWT + MANAGER | Reject |

### Comments (`/api/solutions/{solutionId}/comments`)
| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/solutions/{solutionId}/comments` | JWT | Add comment |
| GET | `/api/solutions/{solutionId}/comments` | JWT | List comments |
| GET | `/api/solutions/{solutionId}/comments/paginated` | JWT | Paginated list |
| PUT | `/api/solutions/comments/{id}` | JWT | Update own comment |
| DELETE | `/api/solutions/comments/{id}` | JWT | Delete own comment |

### Contributors (`/api/solutions/{solutionId}/contributors`)
| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/solutions/{solutionId}/contributors` | JWT | Add collaborator |
| GET | `/api/solutions/{solutionId}/contributors` | JWT | List collaborators |
| DELETE | `/api/solutions/{solutionId}/contributors/{userId}` | JWT | Remove collaborator |

### Votes (`/api/solutions/{solutionId}/votes`)
| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/solutions/{solutionId}/votes` | JWT | Up/down vote (upsert) → emits `solution.voted` |
| GET | `/api/solutions/{solutionId}/votes` | JWT | List votes |
| DELETE | `/api/solutions/{solutionId}/votes` | JWT | Remove own vote |

### Attachments (`/api/solutions/{solutionId}/attachments`)
| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/api/solutions/{solutionId}/attachments` | JWT | Upload file |
| GET | `/api/solutions/{solutionId}/attachments` | JWT | List attachments |
| DELETE | `/api/solutions/attachments/{id}` | JWT | Delete attachment |

### Internal (`/internal/**`) — service-to-service
| Method | Path | Purpose |
|---|---|---|
| GET | `/internal/solutions/by-ticket/{ticketId}` | Fetch for reward-service |
| GET | `/internal/solutions/{id}/contributors` | Split reward points |

Live: **http://localhost:8084/swagger-ui.html**.

---

## Configuration
| Env var | Yaml key | Default | Purpose |
|---|---|---|---|
| `SERVER_PORT` | `server.port` | `8084` | |
| `SPRING_DATASOURCE_URL` | | `jdbc:postgresql://postgres-solution:5432/solution_db` | |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | | `kafka:9092` | |
| `JWT_SECRET` | `jwt.secret` | (shared) | |

---

## Kafka events produced
- **`solution.created`** — on POST /api/solutions
- **`solution.approved`** — on approve endpoint; **two messages are published to this topic**:
  1. A local `SolutionEvent` (no `__TypeId__` header) with `contributors: List<UUID>` — consumed by `reward-service` via its `solutionApprovedContainerFactory`
  2. A `SolutionApprovedEvent` from the common-library (with `__TypeId__` header) with `contributorIds: List<String>` — consumed by `notification-service`
- **`solution.voted`** — on each up/down vote (triggers reward +5 pts to author on upvote)

---

## Build & run
```bash
./services.sh start solution-service
```

## Docker
```bash
docker build -t solution-service:latest .
docker run --rm -p 8084:8084 solution-service:latest
```

## Kubernetes
- Manifest: `k8s/solution-service.yaml` (part of `k8s/services.yaml`)
- Namespace: `ticketing-system`
- Service DNS (intra-cluster): `solution-service:8084`
- Access via ingress: `http://ticketing.local/api/solutions/**`

```bash
# View logs (shows Kafka publish events for solution.approved)
./services.sh k8s-logs solution-service
# or: kubectl logs -n ticketing-system deployment/solution-service -f

# Restart the pod
kubectl rollout restart deployment/solution-service -n ticketing-system
```

---

## Troubleshooting

**Upload returns 413 Payload Too Large**
Spring's default multipart cap is 1 MB. Bump `spring.servlet.multipart.max-file-size`/`max-request-size`.

**Approve endpoint returns 403 even for manager**
JWT role claim must be `ROLE_MANAGER` or `ROLE_ADMIN`. Decode at jwt.io and check the `role` field.

**GETs succeed but POSTs 403**
GETs are permitAll; POSTs need `Authorization: Bearer …`. Verify the frontend is attaching the header.

**`POST /api/solutions/{id}/votes` returns 400 even with a valid body**
`VoteRequestDTO` is validated with `@Valid` before the path variable is applied. The `solutionId`
field in the request body is `@NotNull` — even though the controller also reads it from the path,
the `@Valid` check fires first. Always include `"solutionId": "<uuid>"` in the JSON body.

**Downstream consumers (`knowledge-service`, `notification-service`) don't receive `solution.approved`**
`KafkaConfig.java` has two producer factories. `genericProducerFactory` (used for the
`solution.approved` event) must have `ADD_TYPE_INFO_HEADERS = true` so the `__TypeId__` Kafka header
is set. Without it, consumers using type-header-based deserialization silently drop the message.

---

## Tech stack
- Java 21 (Temurin)
- Spring Boot 3.2.0
- Spring Security + JJWT
- Spring Data JPA + PostgreSQL 16
- Spring Kafka
- springdoc-openapi 2.6.0
- Lombok 1.18.34
- `com.kva:common-library` 1.0.0
