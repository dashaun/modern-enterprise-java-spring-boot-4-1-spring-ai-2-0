package dev.dashaun.runbook;
import org.junit.jupiter.api.Test;
import org.springframework.ai.mcp.annotation.McpTool;
import static org.assertj.core.api.Assertions.assertThat;
class RunbookToolsTest {
  private final RunbookTools tools=new RunbookTools();
  @Test void chooses_latency_runbook(){ assertThat(tools.lookup("checkout","p99 latency is high").firstAction()).contains("saturation"); }
  @Test void defaults_to_observe_before_act(){ assertThat(tools.lookup("checkout","unknown").firstAction()).startsWith("Collect"); }
  @Test void advertises_read_only_safe_mcp_semantics() throws Exception {
    McpTool metadata = RunbookTools.class.getDeclaredMethod("lookup", String.class, String.class).getAnnotation(McpTool.class);
    assertThat(metadata.annotations().readOnlyHint()).isTrue();
    assertThat(metadata.annotations().destructiveHint()).isFalse();
    assertThat(metadata.annotations().idempotentHint()).isTrue();
    assertThat(metadata.annotations().openWorldHint()).isFalse();
  }
}
