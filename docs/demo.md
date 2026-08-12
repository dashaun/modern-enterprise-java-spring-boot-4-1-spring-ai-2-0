<!-- .slide: data-background-color="#6db33f" -->
# Live Demo
## One incident, end to end

Notes:
Budget thirteen minutes. The README contains the exact commands and recovery paths. (0:20)

---

## Start Infrastructure, Then Three Apps

```bash
docker compose up -d
./mvnw -pl signal-service spring-boot:run
./mvnw -pl runbook-mcp-server spring-boot:run
./mvnw -pl incident-assistant spring-boot:run \
  -Dspring-boot.run.arguments=--spring.docker.compose.enabled=false
```

Docker Compose starts:

- preloaded `llama3.2:3b`
- Grafana LGTM on `localhost:3000`

Notes:
Do not type startup live. Use four prepared terminal tabs. Compose supplies Ollama and Grafana LGTM; the flag prevents the assistant from trying to manage an already-running Compose stack. Confirm all three health endpoints before presenting. (1:00)

---

## Test Before the Model Speaks

```bash
./mvnw test
```

```java
@Test
void feedsViolationsBackAndAcceptsCorrection() {
  var result = workflow.analyze(
      "checkout", "error spike", "correction");
  assertThat(result.attempts()).isEqualTo(2);
  assertThat(result.corrected()).isTrue();
}
```

Notes:
The deterministic rail is tested without Docker or a model. Open IncidentWorkflowTest and point to the assertion that the second request contains the exact policy violations. This is the center of the TDD story. (1:15)

---

## Call It Over HTTP

```bash
http --ignore-stdin POST :8080/api/incidents \
  service=checkout \
  symptom='p99 latency doubled after deploy'
```

```json
{
  "incidentId": "…",
  "status": "READY",
  "recommendation": "…"
}
```

Notes:
This is the real local model path. Show the response and point to the persisted Incident entity. A safe READY fallback is acceptable with a small local model; that demonstrates containment, not a failed demo. (1:45)

---

## Call the Same Workflow Over gRPC

```bash
grpcurl -plaintext \
  -d '{"service":"checkout","symptom":"error spike","scenario":"correction"}' \
  localhost:9090 IncidentService/Analyze
```

Notes:
Reflection makes grpcurl convenient; no proto path is required. Compare this thin adapter with the MVC controller. The reply is deliberately transport-small: incident ID, status, and recommendation. (1:15)

---

## Inspect the MCP Capability

```bash
curl -s http://localhost:8082/mcp \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json, text/event-stream' \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list"}'
```

Response includes: `lookup_runbook`

Notes:
Show the @McpTool annotation and the returned schema, then SpringAiIncidentAnalyst.toolCallbacks(mcpTools). The assistant discovers the same remote capability as a ToolCallback. The graphical MCP Inspector is optional, not required for the stage path. (1:30)

---

## Follow the Trace

Open `http://localhost:3000`

Search traces for service: `incident-assistant`

Look for: `incident.analyze` → three parallel signal calls

Notes:
Expand one trace across incident-assistant and signal-service. Point out the shared trace ID across @Async and HTTP boundaries. Model observations may appear; an MCP tool span appears only when the model chooses the tool, so do not promise it. Use the separate tools/list call to prove MCP discovery. (2:00)

---

## Make the First Answer Fail

```bash
http --ignore-stdin POST :8080/api/incidents \
  X-Demo-Scenario:correction \
  service=checkout symptom='error spike after deploy'
```

```json
{"attempts":2,"corrected":true,"fallback":false}
```

Notes:
Attempt one is deterministically unsafe. Java rejects it and the same bounded workflow accepts the scripted safe second attempt. The unit test—not this scripted stage profile—proves violations are passed as feedback. Then repeat the HTTP command with `X-Demo-Scenario:model-unavailable` and point to `fallback:true` to close the safety story. (1:45)

---

## End on Token Usage

```java
@Scheduled(fixedRateString = "${demo.model-primer.interval:3m}")
@Observed(name = "model.primer")
public void primeModel() {
  model.prime(metrics.snapshot());
}
```

Grafana Explore → Prometheus

```promql
sum by (gen_ai_token_type) (gen_ai_client_token_usage_total)
```

Notes:
This has been running quietly since startup: after a fifteen-second initial delay, it reads signal-service's `/actuator/metrics/jvm.memory.used` endpoint and sends one bounded prompt every three minutes. Open Grafana Explore, choose Prometheus, and run the query. Point to input, output, and total token usage. If you want the demo-owned counter instead, use `sum by (type) (demo_model_primer_tokens_total)`. The scheduled `model.primer` observation also gives you a trace to inspect. This closes the talk with evidence that AI operations are ordinary observable Spring operations. (1:30)
