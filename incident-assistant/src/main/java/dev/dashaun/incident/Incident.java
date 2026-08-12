package dev.dashaun.incident;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class Incident {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private String id;
  private String serviceName; private String symptom; private String status;
  @Column(length = 512) private String recommendation;
  private Instant createdAt;
  protected Incident() {}
  Incident(String serviceName, String symptom) { this.serviceName=serviceName; this.symptom=symptom; this.status="OPEN"; this.createdAt=Instant.now(); }
  void resolve(String recommendation) { this.recommendation=recommendation; this.status="READY"; }
  public String getId(){return id;} public String getServiceName(){return serviceName;} public String getSymptom(){return symptom;} public String getStatus(){return status;} public String getRecommendation(){return recommendation;}
}
