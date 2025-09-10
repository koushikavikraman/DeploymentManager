package shared;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Deployment {
	
	public enum State { PENDING, RUNNING, SUCCESS, FAILED, ROLLED_BACK }
	 protected static int idCounter = 1000;
	 protected final String deployId;
	 protected Service service;
	 protected Environment environment;
	 protected String version;
	 protected State state;
	 protected LocalDateTime timestamp;
	 // Constructor
	 public Deployment(Service service, Environment environment, String version) {
	 this.deployId = "DEP-" + (++idCounter);
	 this.service = service;
	 this.environment = environment;
	 this.version = version;
	 this.state = State.PENDING;
	 this.timestamp = LocalDateTime.now();
	 }
	 
	 public String getDeployId() { return deployId; }
	 public Service getService() { return service; }
	 public Environment getEnvironment() { return environment; }
	 public String getVersion() { return version; }
	 public State getState() { return state; }
	 
	 public void setState(State s) {
		 state = s;
	 }
	 
	 
	 public LocalDateTime getTimestamp() { return timestamp; }
	 public void setVersion(String version) { this.version = version; }
	 public void setEnvironment(Environment env) { this.environment = env; }
	 // Start a deployment (simple baseline)
	 public void start() {
	 if (environment.getStatus() != Environment.Status.ACTIVE) {
	 throw new IllegalStateException("Environment not ACTIVE for deployment");
	 }
	 this.state = State.RUNNING;
	 this.timestamp = LocalDateTime.now();
	 System.out.println("[" + deployId + "] Starting deployment of " + service.getName() + " -> " +
	environment.getEnvName() + " : " + version);
	 }
	 
	 public void rollback() {
		 System.out.println("[" + deployId + "] Rolling back deployment " + deployId + " on env " +
		environment.getEnvName());
		 this.state = State.ROLLED_BACK;
		 // For base Deployment we'll reset environment to previous (unknown here); just clear version for demo
		 environment.clearVersion();
		 }
	 
	 
	 public boolean healthCheck() {
		 // Basic random health check (50/50) — strategies will override with different logic
		 boolean healthy = new Random().nextBoolean();
		 System.out.println("[" + deployId + "] Base healthCheck -> " + (healthy ? "PASS" : "FAIL"));
		 if (!healthy) this.state = State.FAILED;
		 return healthy;
		 }
	 
	 public String releaseNotes() {
	 return "Release notes for " + service.getName() + " version " + version + " (deployed at " +
			 formatTimestamp() + ")";
	 }
	 // Promotion hook (for strategies)
	 public boolean promote() {
	 // Base just writes version to environment if HEALTHY
	 if (this.state == State.SUCCESS) {
	 environment.deployVersion(version);
	 service.updateVersion(version);
	 return true;
	 }
	 return false;
	 }
	 
	 protected String formatTimestamp() {
	 return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
	 }
	 public String toString() {
	 return String.format("%s | %s -> %s | ver=%s | state=%s | at=%s",
	 deployId, service.getName(), environment.getEnvName(), version, state, formatTimestamp());
	 }		



}
