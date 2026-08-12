<!-- .slide: data-background-color="#191e1e" -->
# Spring AI 2.0
## Models become Spring components

Notes:
Define the vocabulary slowly: model, tool, advisor, MCP. (0:30)

---

## A Prompt Is a Request—not an Application

```java
String answer = chatClient.prompt()
    .user("Fix production")
    .call()
    .content();
```

No domain boundary. No trusted tools. No stop condition. No proof.

Notes:
Java developers know this smell: a remote call embedded directly in business logic. (1:30)

---

## ToolCallingAdvisor Owns the Loop

<p class="flow">request → model → tool call<br>↖ tool result ← execute<br>↓<br>final answer</p>

One advisor-owned execution path for supported chat models.

Notes:
In 2.0 the tool loop moved out of individual model implementations and into the advisor chain. DefaultChatClient auto-registers it. (2:00)

[Sources]
- https://docs.spring.io/spring-ai/reference/api/tools.html

---

## A Tool Can Live in Another Process

```java
@McpTool(
  name = "lookup_runbook",
  description = "Find the safe first action")
public Runbook lookup(String service, String symptom) {
  return new Runbook(
      "Inspect the newest trace", "error-runbook");
}
```

`:8082/mcp` → discovery → `ToolCallback` → `ToolCallingAdvisor`

Notes:
The runbook server is a separate Boot application. The assistant's MCP client discovers its annotation and exposes the remote capability to ChatClient as a ToolCallback. (1:30)

[Sources]
- https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html

---

## MCP Is a Boundary, Not Magic

| Inside the service | Across MCP |
|---|---|
| Java types | JSON Schema |
| Spring bean | discoverable tool |
| method call | protocol request |
| policy + tests | explicit capability |

Notes:
MCP standardizes capability discovery. It does not remove authentication, authorization, input validation, or audit obligations. (1:45)

---

## Correction Is a Bounded Domain Policy

```java
for (int attempt = 1; attempt <= 2; attempt++) {
  var candidate = analyst.recommend(context, feedback);
  var result = policy.validate(candidate);
  if (result.accepted()) return candidate;
  feedback = result.violations();
}
return runbookFallback;
```

> Propose → validate → explain → retry once → fall back

Notes:
Recommendation is structured: action, evidence, reversible, confidence. Java owns validation and the retry budget. In the normal path, violations become feedback for the next model request. For a reliable stage demo, correction uses scripted attempt one and attempt two while exercising the same policy loop; the unit test proves the feedback contract. (2:00)

---

## Three Applications, One Decision

<p class="flow">Incident Assistant :8080 / :9090<br>↙ signals &nbsp;&nbsp;&nbsp; ↓ Ollama &nbsp;&nbsp;&nbsp; ↘ MCP<br>Signal Service :8081 &nbsp;&nbsp;&nbsp; Runbook Server :8082</p>

Every boundary exports OTLP to the same trace backend.

Notes:
The signal service is deterministic. The MCP server owns the trusted capability. The assistant orchestrates both and persists only an accepted or fallback recommendation. (1:00)

---

## Observability Includes the AI Boundary

Spring AI observations + `@Observed` + OTLP

<p class="big">Which model?<br>Which tools?<br>How long?<br>What failed?</p>

Notes:
Do not log sensitive prompts by default. Trace structure and metrics first; add content only with an explicit privacy policy. Preview the scheduled primer: it turns model usage into a normal observed operation and gives us token data to revisit at the end. (1:30)
