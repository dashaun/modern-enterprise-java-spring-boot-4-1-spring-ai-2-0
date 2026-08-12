package dev.dashaun.incident;
import org.springframework.stereotype.Component;
@Component
class JpaIncidentStore implements IncidentStore {
  private final IncidentRepository repository;
  JpaIncidentStore(IncidentRepository repository){this.repository=repository;}
  public Incident save(Incident incident){return repository.save(incident);}
}
