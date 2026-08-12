package dev.dashaun.incident;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/incidents")
class IncidentController {
  private final IncidentWorkflow workflow; IncidentController(IncidentWorkflow workflow){this.workflow=workflow;}
  @PostMapping IncidentWorkflow.Result analyze(@RequestBody Request request,
      @RequestHeader(value="X-Demo-Scenario", defaultValue="normal") String scenario){
    return workflow.analyze(request.service(),request.symptom(),scenario);
  }
  record Request(String service,String symptom){}
}
