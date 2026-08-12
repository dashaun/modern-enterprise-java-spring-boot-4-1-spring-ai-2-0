package dev.dashaun.incident;

record ModelPrimingResult(int inputTokens, int outputTokens) {
  int totalTokens() {
    return inputTokens + outputTokens;
  }
}
