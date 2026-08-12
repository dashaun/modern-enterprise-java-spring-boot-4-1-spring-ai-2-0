package dev.dashaun.incident;

import java.util.List;

public record AnalysisRequest(
    String service,
    String symptom,
    List<Signal> signals,
    String feedback,
    int attempt,
    String scenario) {
}
