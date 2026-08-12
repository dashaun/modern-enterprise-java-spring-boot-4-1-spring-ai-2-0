package dev.dashaun.incident;

import java.util.List;
import java.util.concurrent.CompletableFuture;

interface SignalCollector {
  CompletableFuture<List<Signal>> collect(String service, String symptom);
}
