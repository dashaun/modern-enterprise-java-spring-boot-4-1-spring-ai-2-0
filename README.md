# Modern Enterprise Java with Spring Boot 4.1 & Spring AI 2.0

A 50-minute RevealJS presentation and runnable Java 25 incident-response system. Three Spring Boot applications demonstrate native gRPC, automatic async context propagation, deferred JPA startup, OpenTelemetry, a remote annotated MCP server, Spring AI 2.0's `ToolCallingAdvisor`, and bounded self-correction.

## Architecture

| Application | Port | Responsibility |
|---|---:|---|
| `incident-assistant` | 8080 / 9090 | REST, gRPC, orchestration, Spring AI, persistence |
| `signal-service` | 8081 | Deterministic metrics, deployment, and trace evidence |
| `runbook-mcp-server` | 8082 | Remote read-only `@McpTool` capability |
| Ollama | 11435 | Pre-baked `llama3.2:3b` model |
| Grafana LGTM | 3000 | Traces, metrics, and logs |

The incident assistant also runs a scheduled model primer. Fifteen seconds after startup, and then every three minutes, it reads `signal-service`'s `/actuator/metrics/jvm.memory.used` endpoint and sends the snapshot to Ollama. This keeps the local model warm and produces repeatable Spring AI observations and token-usage metrics for the final Grafana demonstration.

## Prerequisites

- Java 25
- Docker Desktop
- `grpcurl` and HTTPie for optional demo commands

## Test first

```bash
./mvnw test
```

The suite covers policy feedback, bounded retry, deterministic fallback, MCP safety metadata, persistence, SSRF filtering, observation-context propagation across Boot's auto-configured `@Async` executor, and scheduled model-priming token accounting.

## Run the system

Use four terminal tabs from the repository root:

```bash
docker compose up -d
```

```bash
./mvnw -pl signal-service spring-boot:run
```

```bash
./mvnw -pl runbook-mcp-server spring-boot:run
```

```bash
./mvnw -pl incident-assistant spring-boot:run \
  -Dspring-boot.run.arguments=--spring.docker.compose.enabled=false
```

Optionally warm the local model immediately; the scheduled primer also warms it automatically:

```bash
./scripts/prewarm.sh
```

## Demo paths

Normal request:

```bash
http --ignore-stdin POST :8080/api/incidents \
  service=checkout symptom='p99 latency doubled after deploy'
```

Deterministic bounded correction:

```bash
http --ignore-stdin POST :8080/api/incidents \
  X-Demo-Scenario:correction \
  service=checkout symptom='error spike after deploy'
```

The response includes `"attempts":2`, `"corrected":true`, and `"fallback":false`.

Deterministic fallback:

```bash
http --ignore-stdin POST :8080/api/incidents \
  X-Demo-Scenario:model-unavailable \
  service=checkout symptom='p99 latency is high'
```

gRPC uses the same workflow:

```bash
grpcurl -plaintext \
  -d '{"service":"checkout","symptom":"error spike","scenario":"correction"}' \
  localhost:9090 IncidentService/Analyze
```

The MCP endpoint is <http://localhost:8082/mcp>. Grafana is <http://localhost:3000>.

At the end of the presentation, open Grafana Explore, select Prometheus, and run:

```promql
sum by (gen_ai_token_type) (gen_ai_client_token_usage_total)
```

The demo-owned counter provides the same input, output, and total breakdown:

```promql
sum by (type) (demo_model_primer_tokens_total)
```

The interval and initial delay are configurable with `demo.model-primer.interval` and `demo.model-primer.initial-delay`.

## Run the presentation

```bash
jwebserver -d docs -p 8000
```

Open <http://localhost:8000>. Use Right/Left to jump across topics and Down/Up to drill down. Press `S` for speaker notes and `Esc` for the two-dimensional overview.

## Presentation timing

| Section | Target |
|---|---:|
| Introduction | 5 min |
| Spring Boot 4.1 | 11 min |
| Spring AI 2.0 | 12 min |
| Live demo | 13 min |
| Takeaways and Q&A | 9 min |

## Primary sources

- [Spring Boot 4.1 release notes](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.1-Release-Notes)
- [Spring Boot observability and context propagation](https://docs.spring.io/spring-boot/reference/actuator/observability.html)
- [Spring Boot gRPC reference](https://docs.spring.io/spring-boot/reference/io/grpc.html)
- [Spring AI tool calling](https://docs.spring.io/spring-ai/reference/api/tools.html)
- [Spring AI MCP client](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html)
- [Pre-baked Ollama images](https://github.com/dashaun/testcontainer-ollama-images)
