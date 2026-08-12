package dev.dashaun.incident;

import io.micrometer.observation.annotation.Observed;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.concurrent.CompletableFuture;

@Component
class SignalProbe {
  private final RestClient restClient;

  SignalProbe(RestClient.Builder builder, @Value("${demo.signal-service.url:http://localhost:8081}") String url) {
    this.restClient = builder.baseUrl(url).build();
  }

  @Async
  @Observed(name = "signals.collect")
  CompletableFuture<Signal> collect(String service, String source) {
    Signal signal = restClient.get()
        .uri("/api/signals/{service}/{source}", service, source)
        .retrieve()
        .body(Signal.class);
    return CompletableFuture.completedFuture(signal);
  }
}
