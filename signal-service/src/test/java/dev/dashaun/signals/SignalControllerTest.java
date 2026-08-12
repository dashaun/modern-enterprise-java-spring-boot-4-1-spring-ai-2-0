package dev.dashaun.signals;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SignalControllerTest {
  private final SignalController controller = new SignalController();

  @Test
  void returns_deterministic_operational_evidence() {
    assertThat(controller.signal("checkout", "deployment").summary())
        .contains("version 42")
        .contains("8 minutes");
  }
}
