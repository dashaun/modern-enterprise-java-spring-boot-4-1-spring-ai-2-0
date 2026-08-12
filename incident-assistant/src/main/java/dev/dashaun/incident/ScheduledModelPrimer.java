package dev.dashaun.incident;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class ScheduledModelPrimer {
  private static final Logger logger = LoggerFactory.getLogger(ScheduledModelPrimer.class);

  private final MetricSnapshotSource metrics;
  private final ModelPrimingClient model;
  private final Counter inputTokens;
  private final Counter outputTokens;
  private final Counter totalTokens;
  private final Counter successes;
  private final Counter failures;

  ScheduledModelPrimer(MetricSnapshotSource metrics, ModelPrimingClient model,
      MeterRegistry registry) {
    this.metrics = metrics;
    this.model = model;
    this.inputTokens = tokenCounter(registry, "input");
    this.outputTokens = tokenCounter(registry, "output");
    this.totalTokens = tokenCounter(registry, "total");
    this.successes = runCounter(registry, "success");
    this.failures = runCounter(registry, "failure");
  }

  @Scheduled(
      fixedRateString = "${demo.model-primer.interval:3m}",
      initialDelayString = "${demo.model-primer.initial-delay:15s}")
  @Observed(name = "model.primer", contextualName = "prime model from actuator metrics")
  public void primeModel() {
    try {
      var result = model.prime(metrics.snapshot());
      inputTokens.increment(result.inputTokens());
      outputTokens.increment(result.outputTokens());
      totalTokens.increment(result.totalTokens());
      successes.increment();
      logger.info("Model primed from Actuator metrics using {} tokens", result.totalTokens());
    }
    catch (RuntimeException exception) {
      failures.increment();
      logger.warn("Model priming skipped; the next scheduled run will retry: {}",
          exception.getMessage());
    }
  }

  private static Counter tokenCounter(MeterRegistry registry, String type) {
    return Counter.builder("demo.model.primer.tokens")
        .description("Tokens used by scheduled model priming")
        .tag("type", type)
        .register(registry);
  }

  private static Counter runCounter(MeterRegistry registry, String outcome) {
    return Counter.builder("demo.model.primer.runs")
        .description("Scheduled model priming runs")
        .tag("outcome", outcome)
        .register(registry);
  }
}
