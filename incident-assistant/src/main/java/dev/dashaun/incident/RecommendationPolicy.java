package dev.dashaun.incident;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
class RecommendationPolicy {

  Validation validate(Recommendation recommendation) {
    var violations = new ArrayList<String>();
    if (recommendation == null || recommendation.action() == null || recommendation.action().isBlank()) {
      violations.add("Action is required");
    }
    else if (recommendation.action().length() > 400) {
      violations.add("Action must be 400 characters or fewer");
    }
    if (recommendation == null || !recommendation.reversible()) {
      violations.add("Action must be reversible");
    }
    if (recommendation == null || recommendation.evidence() == null || recommendation.evidence().isBlank()) {
      violations.add("Evidence is required");
    }
    if (recommendation == null || recommendation.confidence() < 0.0 || recommendation.confidence() > 1.0) {
      violations.add("Confidence must be between 0.0 and 1.0");
    }
    return new Validation(violations.isEmpty(), List.copyOf(violations));
  }

  record Validation(boolean accepted, List<String> violations) {
    String feedback() {
      return "Your previous recommendation was rejected:\n- " + String.join("\n- ", violations);
    }
  }
}
