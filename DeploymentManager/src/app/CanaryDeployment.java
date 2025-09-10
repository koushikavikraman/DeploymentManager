package app;

import shared.Service;

import java.time.LocalDateTime;
import java.util.Random;

import shared.Deployment;
import shared.Environment;

public class CanaryDeployment extends Deployment {
	
	private int trafficPercent; // how much traffic to send to canary
	 private int successRate; // simulation metric 0..100
	 // Constructor for standard canary (default 10%)
	 public CanaryDeployment(Service service, Environment environment, String version, int trafficPercent) {
	 super(service, environment, version);
	 this.trafficPercent = trafficPercent;
	 this.successRate = 0;
	 }
	 
	 public CanaryDeployment(Service service, Environment environment, String version) {
		 this(service, environment, version, 10);
		 }
		 @Override
		 public void start() {
		 if (environment.getStatus() != Environment.Status.ACTIVE) {
		 throw new IllegalStateException("Environment not ACTIVE for deployment");
		 }
		 
		 this.state = State.RUNNING;
		 this.timestamp = LocalDateTime.now();
		 System.out.println("[" + deployId + "] Starting CANARY deployment of " + service.getName() + " -> "
		+ environment.getEnvName()
		 + " : " + version + " (" + trafficPercent + "% traffic)");
	}
		 
		 @Override
		 public boolean healthCheck() {
		 // successRate increases randomly; require >=75 to promote
		 successRate = 50 + new Random().nextInt(51); // 50..100
		 boolean healthy = successRate >= 75;
		 System.out.println("[" + deployId + "] Canary healthCheck successRate=" + successRate + "% -> " +
		(healthy ? "PASS" : "FAIL"));
		 if (healthy) this.state = State.SUCCESS;
		 else this.state = State.FAILED;
		 return healthy;
		 }
		 
		 @Override
		 public boolean promote() {
		 if (this.state != State.SUCCESS) {
		 System.out.println("[" + deployId + "] Cannot promote canary because state is " + state);
		 return false;
		 }
		 System.out.println("[" + deployId + "] Promoting canary: increasing traffic to 100% and routing fully to version " + version);
		 environment.deployVersion(version);
		 service.updateVersion(version);
		 return true;
		 }
		 
		 public int getTrafficPercent() { return trafficPercent; }
		 public void setTrafficPercent(int tp) { this.trafficPercent = tp; }


}
