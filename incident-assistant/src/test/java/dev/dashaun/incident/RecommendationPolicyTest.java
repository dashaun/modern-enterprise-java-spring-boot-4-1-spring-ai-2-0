package dev.dashaun.incident;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationPolicyTest {

  private final RecommendationPolicy policy = new RecommendationPolicy();

  @Test
  void explains_every_rejected_constraint() {
    var result = policy.validate(new Recommendation("Restart production", "", false, 1.2));

    assertThat(result.accepted()).isFalse();
    assertThat(result.violations())
        .contains("Action must be reversible")
        .contains("Evidence is required")
        .contains("Confidence must be between 0.0 and 1.0");
  }
}
