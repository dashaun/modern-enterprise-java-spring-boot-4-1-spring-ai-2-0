package dev.dashaun.incident;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

class IncidentWorkflowTest {

  @Test
  void accepts_a_safe_recommendation_without_retrying() {
    var analyst = new ScriptedAnalyst(safe("Inspect the newest trace"));
    var workflow = workflow(analyst);

    var result = workflow.analyze("checkout", "error spike", "normal");

    assertThat(result.status()).isEqualTo("READY");
    assertThat(result.attempts()).isEqualTo(1);
    assertThat(result.corrected()).isFalse();
    assertThat(analyst.feedback).containsExactly("");
  }

  @Test
  void feeds_policy_violations_back_to_the_model_and_accepts_the_correction() {
    var analyst = new ScriptedAnalyst(
        new Recommendation("Restart every production node", "", false, 0.99),
        safe("Inspect the newest trace and compare the deployment"));
    var workflow = workflow(analyst);

    var result = workflow.analyze("checkout", "error spike", "correction");

    assertThat(result.attempts()).isEqualTo(2);
    assertThat(result.corrected()).isTrue();
    assertThat(analyst.feedback.get(1))
        .contains("reversible")
        .contains("Evidence");
  }

  @Test
  void falls_back_after_two_invalid_attempts() {
    var analyst = new ScriptedAnalyst(
        new Recommendation("Delete the database", "", false, 1.0),
        new Recommendation("Restart everything", "guess", false, 1.0));
    var workflow = workflow(analyst);

    var result = workflow.analyze("checkout", "p99 latency is high", "exhausted");

    assertThat(result.attempts()).isEqualTo(2);
    assertThat(result.fallback()).isTrue();
    assertThat(result.recommendation()).contains("saturation");
  }

  @Test
  void model_failure_uses_the_deterministic_fallback() {
    IncidentAnalyst unavailable = request -> { throw new IllegalStateException("model unavailable"); };

    var result = workflow(unavailable).analyze("checkout", "p99 latency is high", "normal");

    assertThat(result.status()).isEqualTo("READY");
    assertThat(result.fallback()).isTrue();
  }

  private static IncidentWorkflow workflow(IncidentAnalyst analyst) {
    return new IncidentWorkflow(new RecordingStore(), new RecommendationPolicy(), analyst,
        (service, symptom) -> CompletableFuture.completedFuture(List.of(
            new Signal("metrics", "error rate elevated"),
            new Signal("deployment", "version 42 deployed 8 minutes ago"))));
  }

  private static Recommendation safe(String action) {
    return new Recommendation(action, "Trace and deployment evidence", true, 0.82);
  }

  private static final class ScriptedAnalyst implements IncidentAnalyst {
    private final ArrayDeque<Recommendation> responses;
    private final java.util.ArrayList<String> feedback = new java.util.ArrayList<>();

    private ScriptedAnalyst(Recommendation... responses) {
      this.responses = new ArrayDeque<>(List.of(responses));
    }

    @Override
    public Recommendation recommend(AnalysisRequest request) {
      feedback.add(request.feedback());
      return responses.removeFirst();
    }
  }

  private static void setId(Incident incident, String id) {
    try {
      var field = Incident.class.getDeclaredField("id");
      field.setAccessible(true);
      field.set(incident, id);
    }
    catch (ReflectiveOperationException exception) {
      throw new AssertionError(exception);
    }
  }

  private static final class RecordingStore implements IncidentStore {
    public Incident save(Incident incident) {
      setId(incident, "INC-42");
      return incident;
    }
  }
}
