package dev.dashaun.incident;
import org.springframework.data.jpa.repository.JpaRepository;
interface IncidentRepository extends JpaRepository<Incident,String> {}
