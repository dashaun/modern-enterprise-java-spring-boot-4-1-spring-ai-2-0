package dev.dashaun.incident;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
class SpringAiModelPrimingClient implements ModelPrimingClient {
  private final ChatClient chatClient;

  SpringAiModelPrimingClient(ChatClient.Builder builder) {
    this.chatClient = builder.build();
  }

  @Override
  public ModelPrimingResult prime(String metrics) {
    var response = chatClient.prompt()
        .system("You are monitoring a Java service. Reply with one short factual sentence. Do not call tools.")
        .user("Summarize this Spring Boot Actuator metric snapshot without recommending an action:\n" + metrics)
        .call()
        .chatResponse();
    var usage = response.getMetadata().getUsage();
    return new ModelPrimingResult(valueOrZero(usage.getPromptTokens()),
        valueOrZero(usage.getCompletionTokens()));
  }

  private int valueOrZero(Integer value) {
    return value == null ? 0 : value;
  }
}
