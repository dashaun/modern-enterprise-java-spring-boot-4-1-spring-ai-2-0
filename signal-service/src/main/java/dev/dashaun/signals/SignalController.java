package dev.dashaun.signals;

import io.micrometer.observation.annotation.Observed;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/signals")
class SignalController {
  @GetMapping("/{service}/{source}")
  @Observed(name = "signals.read")
  Signal signal(@PathVariable String service, @PathVariable String source) {
    return switch (source) {
      case "metrics" -> new Signal(source, "error rate 8.2%; p99 latency 1.8s");
      case "deployment" -> new Signal(source, "version 42 deployed 8 minutes ago");
      case "traces" -> new Signal(source, "payment-gateway dominates failed spans");
      default -> new Signal(source, "no signal available for " + service);
    };
  }

  record Signal(String source, String summary) {
  }
}
