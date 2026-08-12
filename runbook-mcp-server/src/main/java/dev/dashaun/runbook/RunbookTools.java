package dev.dashaun.runbook;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;
@Service
public class RunbookTools {
  @McpTool(
      name="lookup_runbook",
      description="Find the safe first action for a service incident",
      annotations=@McpTool.McpAnnotations(
          readOnlyHint=true,
          destructiveHint=false,
          idempotentHint=true,
          openWorldHint=false))
  public Runbook lookup(String service, String symptom) {
    if (symptom.toLowerCase().contains("latency")) return new Runbook("Check downstream saturation; scale only after confirming load.", "latency-runbook");
    if (symptom.toLowerCase().contains("error")) return new Runbook("Inspect the newest trace and compare the last deployment.", "error-runbook");
    return new Runbook("Collect health, metrics, logs, and traces before changing production.", "default-runbook");
  }
  public record Runbook(String firstAction, String source) {}
}
