package dev.dashaun.incident;

import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IncidentWorkflow {
  private static final Logger log = LoggerFactory.getLogger(IncidentWorkflow.class);
  private static final int MAX_ATTEMPTS = 2;

  private final IncidentStore repository;
  private final RecommendationPolicy policy;
  private final IncidentAnalyst analyst;
  private final SignalCollector signalCollector;

  IncidentWorkflow(IncidentStore repository, RecommendationPolicy policy,
      IncidentAnalyst analyst, SignalCollector signalCollector) {
    this.repository = repository;
    this.policy = policy;
    this.analyst = analyst;
    this.signalCollector = signalCollector;
  }

  @Observed(name = "incident.analyze")
  public Result analyze(String service, String symptom, String scenario) {
    var incident = repository.save(new Incident(service, symptom));
    List<Signal> signals = signalCollector.collect(service, symptom).join();
    String feedback = "";

    for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
      try {
        var recommendation = analyst.recommend(
            new AnalysisRequest(service, symptom, signals, feedback, attempt, scenario));
        var validation = policy.validate(recommendation);
        if (validation.accepted()) {
          incident.resolve(recommendation.action());
          repository.save(incident);
          return new Result(incident.getId(), incident.getStatus(), recommendation.action(),
              attempt, attempt > 1, false);
        }
        feedback = validation.feedback();
        log.info("Recommendation rejected on attempt {}: {}", attempt, validation.violations());
      }
      catch (RuntimeException unavailable) {
        log.warn("AI or MCP unavailable; using tested fallback", unavailable);
        break;
      }
    }

    String fallback = fallback(symptom);
    incident.resolve(fallback);
    repository.save(incident);
    return new Result(incident.getId(), incident.getStatus(), fallback, MAX_ATTEMPTS, false, true);
  }

  private String fallback(String symptom) {
    String normalized = symptom.toLowerCase();
    if (normalized.contains("latency")) {
      return "Check downstream saturation; scale only after confirming load.";
    }
    if (normalized.contains("error")) {
      return "Inspect the newest trace and compare the last deployment.";
    }
    return "Collect health, metrics, logs, and traces before changing production.";
  }

  public record Result(String incidentId, String status, String recommendation,
                       int attempts, boolean corrected, boolean fallback) {
  }
}
