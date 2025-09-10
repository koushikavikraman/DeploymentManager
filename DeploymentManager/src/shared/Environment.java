package shared;

public class Environment {
	 public enum Status { ACTIVE, MAINTENANCE, DOWN }
	 private String envName;
	 private String url;
	 private int capacity;
	 private Status status;
	 private String deployedVersion; 
	 public Environment(String envName, String url, int capacity, Status status) {
	 this.envName = envName;
	 this.url = url;
	 this.capacity = capacity;
	 this.status = status;
	 this.deployedVersion = "none";
	 }
	 
	 public String getEnvName() { return envName; }
	 public String getUrl() { return url; }
	 public int getCapacity() { return capacity; }
	 public Status getStatus() { return status; }
	 public String getDeployedVersion() { return deployedVersion; }
	 // Encapsulated state transitions
	 public void setStatus(Status s) {
	 this.status = s;
	 System.out.println("Environment " + envName + " status changed to " + s);
	 }
	 
	 public void deployVersion(String version) {
	 if (status != Status.ACTIVE) {
	 throw new IllegalStateException("Cannot deploy to environment " + envName + " because it's " +
	status);
	 }
	 this.deployedVersion = version;
	 }
	 public void clearVersion() {
	 this.deployedVersion = "none";
	 }
	 public String dashboard() {
	 return String.format("Env: %s | URL: %s | Capacity: %d | Status: %s | Deployed: %s",
	 envName, url, capacity, status, deployedVersion);
	 }
	 
	 public String toString() {
	 return dashboard();
	 }

}

