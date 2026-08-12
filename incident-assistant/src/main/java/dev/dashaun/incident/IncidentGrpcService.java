package dev.dashaun.incident;
import dev.dashaun.incident.grpc.*;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;
@GrpcService
public class IncidentGrpcService extends IncidentServiceGrpc.IncidentServiceImplBase {
  private final IncidentWorkflow workflow; public IncidentGrpcService(IncidentWorkflow workflow){this.workflow=workflow;}
  @Override public void analyze(IncidentRequest request, StreamObserver<IncidentReply> observer){
    var r=workflow.analyze(request.getService(),request.getSymptom(),request.getScenario());
    observer.onNext(IncidentReply.newBuilder().setIncidentId(r.incidentId()).setStatus(r.status()).setRecommendation(r.recommendation()).build()); observer.onCompleted();
  }
}
