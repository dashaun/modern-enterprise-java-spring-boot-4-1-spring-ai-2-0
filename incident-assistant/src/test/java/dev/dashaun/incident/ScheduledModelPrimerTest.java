package dev.dashaun.incident;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduledModelPrimerTest {

  @Test
  void primes_the_model_with_actuator_data_and_records_token_usage() throws Exception {
    var metrics = new RecordingMetricSource("{\"name\":\"jvm.memory.used\",\"measurements\":[{\"value\":42}]}");
    var model = new RecordingPrimingClient(new ModelPrimingResult(31, 7));
    var registry = new SimpleMeterRegistry();
    var primer = new ScheduledModelPrimer(metrics, model, registry);

    primer.primeModel();

    assertThat(model.lastMetrics).contains("jvm.memory.used").contains("42");
    assertThat(registry.get("demo.model.primer.tokens").tag("type", "input").counter().count())
        .isEqualTo(31);
    assertThat(registry.get("demo.model.primer.tokens").tag("type", "output").counter().count())
        .isEqualTo(7);
    assertThat(registry.get("demo.model.primer.tokens").tag("type", "total").counter().count())
        .isEqualTo(38);
    assertThat(registry.get("demo.model.primer.runs").tag("outcome", "success").counter().count())
        .isEqualTo(1);

    var scheduled = ScheduledModelPrimer.class.getDeclaredMethod("primeModel")
        .getAnnotation(Scheduled.class);
    assertThat(scheduled.fixedRateString()).isEqualTo("${demo.model-primer.interval:3m}");
  }

  @Test
  void records_a_failure_without_leaking_it_from_the_scheduler() {
    MetricSnapshotSource unavailable = () -> { throw new IllegalStateException("service unavailable"); };
    var registry = new SimpleMeterRegistry();
    var primer = new ScheduledModelPrimer(unavailable, ignored -> new ModelPrimingResult(0, 0), registry);

    primer.primeModel();

    assertThat(registry.get("demo.model.primer.runs").tag("outcome", "failure").counter().count())
        .isEqualTo(1);
  }

  private static final class RecordingMetricSource implements MetricSnapshotSource {
    private final String snapshot;

    private RecordingMetricSource(String snapshot) {
      this.snapshot = snapshot;
    }

    @Override
    public String snapshot() {
      return snapshot;
    }
  }

  private static final class RecordingPrimingClient implements ModelPrimingClient {
    private final ModelPrimingResult result;
    private String lastMetrics;

    private RecordingPrimingClient(ModelPrimingResult result) {
      this.result = result;
    }

    @Override
    public ModelPrimingResult prime(String metrics) {
      lastMetrics = metrics;
      return result;
    }
  }
}
