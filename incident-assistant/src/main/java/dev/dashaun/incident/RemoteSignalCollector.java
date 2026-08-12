package dev.dashaun.incident;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
class RemoteSignalCollector implements SignalCollector {
  private final SignalProbe probe;

  RemoteSignalCollector(SignalProbe probe) {
    this.probe = probe;
  }

  @Override
  public CompletableFuture<List<Signal>> collect(String service, String symptom) {
    var metrics = probe.collect(service, "metrics");
    var deployment = probe.collect(service, "deployment");
    var traces = probe.collect(service, "traces");
    return CompletableFuture.allOf(metrics, deployment, traces)
        .thenApply(ignored -> List.of(metrics.join(), deployment.join(), traces.join()));
  }
}
