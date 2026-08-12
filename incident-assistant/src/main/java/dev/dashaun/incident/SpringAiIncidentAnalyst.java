package dev.dashaun.incident;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class SpringAiIncidentAnalyst implements IncidentAnalyst {
  private final ChatClient chatClient;
  private final ToolCallbackProvider mcpTools;
  private final boolean demoScenariosEnabled;

  SpringAiIncidentAnalyst(ChatClient.Builder builder,
      ObjectProvider<ToolCallbackProvider> mcpTools,
      @Value("${demo.scenarios.enabled:false}") boolean demoScenariosEnabled) {
    this.chatClient = builder.build();
    this.mcpTools = mcpTools.getIfAvailable(() -> ToolCallbackProvider.from());
    this.demoScenariosEnabled = demoScenariosEnabled;
  }

  @Override
  public Recommendation recommend(AnalysisRequest request) {
    if (demoScenariosEnabled && "model-unavailable".equals(request.scenario())) {
      throw new IllegalStateException("Deterministic demo: model unavailable");
    }
    if (demoScenariosEnabled && ("exhausted".equals(request.scenario())
        || ("correction".equals(request.scenario()) && request.attempt() == 1))) {
      return new Recommendation("Restart every production node", "", false, 0.99);
    }
    if (demoScenariosEnabled && "correction".equals(request.scenario()) && request.attempt() == 2) {
      return new Recommendation(
          "Inspect the newest trace and compare the last deployment.",
          "The deployment signal and failed-span summary point to a recent change.",
          true,
          0.82);
    }
    String prompt = """
        Service: %s
        Symptom: %s
        Signals: %s
        Attempt: %d
        Validation feedback: %s

        Call lookup_runbook before proposing one short, reversible first action.
        Base the evidence on the supplied signals or tool result.
        """.formatted(request.service(), request.symptom(), request.signals(),
        request.attempt(), request.feedback().isBlank() ? "none" : request.feedback());

    return chatClient.prompt()
        .system("You are a cautious SRE. Never invent evidence. Return the requested structured recommendation.")
        .user(prompt)
        .toolCallbacks(mcpTools)
        .call()
        .entity(Recommendation.class);
  }
}
