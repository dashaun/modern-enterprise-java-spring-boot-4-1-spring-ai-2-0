package dev.dashaun.incident;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.docker.compose.enabled=false",
    "spring.ai.mcp.client.enabled=false",
    "spring.grpc.server.port=0"
})
class IncidentPersistenceTest {

  @Autowired IncidentRepository repository;

  @Test
  void persistsAProductionSizedModelRecommendation() {
    String recommendation = "Investigate saturation, correlate traces, and verify the rollback. ".repeat(6);
    Incident incident = new Incident("checkout", "latency spike");
    incident.resolve(recommendation);

    Incident saved = repository.saveAndFlush(incident);

    assertThat(repository.findById(saved.getId()).orElseThrow().getRecommendation())
        .isEqualTo(recommendation);
  }
}
