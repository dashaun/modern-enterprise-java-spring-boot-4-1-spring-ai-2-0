package dev.dashaun.incident;

public record Recommendation(String action, String evidence, boolean reversible, double confidence) {
}
