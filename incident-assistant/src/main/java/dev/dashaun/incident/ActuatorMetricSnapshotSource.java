package dev.dashaun.incident;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class ActuatorMetricSnapshotSource implements MetricSnapshotSource {
  private final RestClient restClient;

  ActuatorMetricSnapshotSource(RestClient.Builder builder,
      @Value("${demo.model-primer.metrics-url}") String metricsUrl) {
    this.restClient = builder.baseUrl(metricsUrl).build();
  }

  @Override
  public String snapshot() {
    return restClient.get().retrieve().body(String.class);
  }
}
