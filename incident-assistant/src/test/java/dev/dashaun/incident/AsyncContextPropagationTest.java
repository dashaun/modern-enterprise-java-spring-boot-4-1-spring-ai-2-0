package dev.dashaun.incident;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
    "spring.docker.compose.enabled=false",
    "spring.ai.mcp.client.enabled=false",
    "spring.grpc.server.port=0"
})
@Import(AsyncContextPropagationTest.TraceWitness.class)
class AsyncContextPropagationTest {
  @Autowired ObservationRegistry registry;
  @Autowired TraceWitness witness;

  @Test
  void trace_context_crosses_the_auto_configured_async_executor() {
    var observation = Observation.start("test-root", registry);
    try (var ignored = observation.openScope()) {
      assertThat(witness.hasCurrentObservation().join()).isTrue();
    }
    finally {
      observation.stop();
    }
  }

  @Component
  public static class TraceWitness {
    private final ObservationRegistry registry;

    public TraceWitness(ObservationRegistry registry) {
      this.registry = registry;
    }

    @Async
    public CompletableFuture<Boolean> hasCurrentObservation() {
      return CompletableFuture.completedFuture(registry.getCurrentObservation() != null);
    }
  }
}
