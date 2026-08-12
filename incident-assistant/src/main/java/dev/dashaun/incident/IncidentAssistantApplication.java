package dev.dashaun.incident;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
@SpringBootApplication(proxyBeanMethods = false)
@EnableAsync
public class IncidentAssistantApplication {
  public static void main(String[] args) { SpringApplication.run(IncidentAssistantApplication.class, args); }
}
