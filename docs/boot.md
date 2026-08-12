<!-- .slide: data-background-color="#6db33f" -->
# Spring Boot 4.1
## A safer, faster application substrate

Notes:
Eight highlights. Stay high-level here; use Down when the audience wants the details. (0:20)

---

## gRPC Is Now a Boot Feature

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-grpc-server</artifactId>
</dependency>
```

`@GrpcService` + a generated base class = server on `:9090`

Notes:
Boot 4.1 provides server, client, testing, reflection, health, and security integration. Show IncidentGrpcService. (2:00)

---

## One Workflow, Two Entry Points

```java
@GrpcService
class IncidentGrpcService
    extends IncidentServiceGrpc.IncidentServiceImplBase {

  public void analyze(IncidentRequest request,
      StreamObserver<IncidentReply> observer) {
    var result = workflow.analyze(
        request.getService(), request.getSymptom(),
        request.getScenario());
    // map result → protobuf reply
  }
}
```

Notes:
The transport is thin. Business logic remains a normal Spring service, shared with MVC. The scenario field is only a deterministic presentation control; normal is the production path. (1:10)

---

## SSRF Protection Moves Into the Client

```java
var settings = HttpClientSettings.defaults()
    .withInetAddressFilter(
        InetAddressFilter.externalAddresses());

var factory = ClientHttpRequestFactoryBuilder
    .detect().build(settings);
```

> Reject the resolved address—not merely the URL string.

Notes:
Explain metadata endpoints and DNS rebinding. Boot supports InetAddressFilter for blocking and reactive auto-configured clients. The code sample keeps all model access on the known Ollama base URL. (2:00)

---

## Context Crosses Executor Boundaries

```java
@Observed(name = "incident.analyze")
public Result analyze(String service, String symptom) {
  // trace context follows supported async execution
}
```

```properties
spring.task.execution.propagate-context=true
```

Boot decorates its auto-configured executor; three parallel signal calls stay in one trace.

Notes:
The property is the opt-in. No hand-written TaskDecorator is required when using Boot's executor. Demonstrate the incident.analyze span branching into metrics, deployment, and trace calls. (1:30)

[Sources]
- https://docs.spring.io/spring-boot/reference/actuator/observability.html

---

## JPA Starts Work Later—and Smarter

```yaml
spring:
  data:
    jpa:
      repositories:
        bootstrap-mode: deferred
```

The web server can initialize while repository metadata is prepared.

Notes:
Keep this high-level. Deferred boot is visible in application.yml and particularly helpful in repository-heavy applications. (1:30)

---

## Redis Pub/Sub Loses the Plumbing

```java
@Component
class IncidentEvents {

  @RedisListener("incident-updates")
  void onIncident(String event) {
    // react to the message
  }
}
```

Boot supplies a `RedisMessageListenerContainer` when you do not.

Notes:
The starter now includes Spring Messaging. A method annotation is enough for the common case; custom containers can reuse Boot's RedisMessageListenerContainerConfigurer. (0:45)

[Sources]
- https://docs.spring.io/spring-boot/4.1/reference/data/nosql.html

---

## Batch Can Keep Its State in MongoDB

```properties
spring.batch.data.mongodb.schema.initialize=true
```

Spring Batch job metadata can use MongoDB, with collections and indexes initialized at startup.

Notes:
This adds MongoDB alongside in-memory and JDBC job repositories. Boot applies the default schema, or teams can provide a custom newline-delimited JSON schema script. Adding EnableBatchProcessing makes Boot back off, including schema initialization. (0:45)

[Sources]
- https://docs.spring.io/spring-boot/reference/io/spring-batch.html

---

## Transactions Need Not Borrow Yet

```properties
spring.datasource.connection-fetch=lazy
```

The pooled `DataSource` is wrapped with `LazyConnectionDataSourceProxy`.

> Borrow a physical connection when the first JDBC statement needs it.

Notes:
Transaction bookkeeping can begin without immediately communicating with the database. This can reduce unnecessary pool pressure when a transaction never executes SQL. DataSource.unwrap exposes the target. (0:45)

[Sources]
- https://docs.spring.io/spring-boot/4.1-SNAPSHOT/reference/data/sql.html

---

## Imported Configuration Knows Its Encoding

```properties
spring.config.import=classpath:file.properties[encoding=utf-8]
```

Imported `.properties` files otherwise default to ISO-8859-1.

Notes:
The encoding file attribute makes multilingual configuration explicit and portable. It composes with other attributes, such as extension hints for extensionless files. (0:35)

[Sources]
- https://docs.spring.io/spring-boot/4.1-SNAPSHOT/reference/features/external-config.html

---

## Boot 4.1 Raises the Floor

| Concern | What moves into the platform |
|---|---|
| Service-to-service | gRPC auto-configuration |
| Outbound safety | resolved-address filtering |
| Observability | context propagation |
| Startup | deferred JPA work |
| Messaging | `@RedisListener` infrastructure |
| Batch | MongoDB job repository initialization |
| JDBC | connection fetching on first statement |
| Configuration | explicit imported-file encoding |

Notes:
These are small APIs with enterprise-scale consequences. Right arrow: from infrastructure to intelligent components. (0:35)
