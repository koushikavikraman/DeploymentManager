package app;

import java.util.*;
import shared.Service;
import shared.Environment;
import  shared.Deployment;

public class DevOpsManager {
	
	private List<Service> services;
	 private List<Environment> environments;
	 private List<Deployment> deployments;
	 private Map<String, List<Deployment>> releaseHistoryByService;
	 public DevOpsManager() {
	 this.services = new ArrayList<>();
	 this.environments = new ArrayList<>();
	 this.deployments = new ArrayList<>();
	 this.releaseHistoryByService = new HashMap<>();
	 }
	 
	 public void addService(Service s) { services.add(s); }
	 public void addEnvironment(Environment e) { environments.add(e); }
	 
	 public Service findServiceById(String id) {
	 for (Service s : services) if (s.getServiceId().equals(id)) return s;
	 return null;
	 }
	 public Environment findEnvByName(String name) {
	 for (Environment e : environments) if (e.getEnvName().equalsIgnoreCase(name)) return e;
	 return null;
	 }
	 
	 public boolean build(Service s, String version) {
	 System.out.println("Building " + s.getName() + " version " + version + " from repo " + s.getRepo() + "...");
	 try {
	 Thread.sleep(300); // simulate
	 } catch (InterruptedException ignored) {}
	 boolean success = new Random().nextInt(100) < 95; // 95% build success
	 System.out.println("Build " + (success ? "SUCCEEDED" : "FAILED"));
	 return success;
	 }
	 
	 public Deployment deploy(Service service, Environment env, String version) {
	 Deployment d = new Deployment(service, env, version);
	 return runDeployment(d);
	 }
	 // Overloaded deploy: by version + trafficPercent -> create CanaryDeployment
	 public Deployment deploy(Service service, Environment env, String version, int trafficPercent) {
	 CanaryDeployment d = new CanaryDeployment(service, env, version, trafficPercent);
	 return runDeployment(d);
	 }
	 // Deploy a blue-green explicitly
	 public Deployment deployBlueGreen(Service service, Environment env, String version) {
	 BlueGreenDeployment d = new BlueGreenDeployment(service, env, version);
	 return runDeployment(d);
	 }
	 
	 private Deployment runDeployment(Deployment d) {
		 // ensure environment is ACTIVE
		 if (d.getEnvironment().getStatus() != Environment.Status.ACTIVE) {
		 System.out.println("Cannot deploy: environment " + d.getEnvironment().getEnvName() + " status="
		+ d.getEnvironment().getStatus());
		 d.setState(Deployment.State.FAILED);
		 deployments.add(d);
		 addToHistory(d);
		 return d;
		 }
		 
		 d.start(); // strategy-specific start may be invoked (overridden in Canary)

		 // Simulate some runtime
		 try { Thread.sleep(200); } catch (InterruptedException ignored) {}
		 boolean healthy = d.healthCheck(); 
		 if (!healthy) {
		 System.out.println("[" + d.getDeployId() + "] Health check failed. Initiating rollback...");
		 d.rollback();
		 deployments.add(d);
		 addToHistory(d);
		 return d;
		 }
		 d.setState(Deployment.State.SUCCESS);
		 boolean promoted = d.promote();
		 if (!promoted) {
		 System.out.println("[" + d.getDeployId() + "] Promotion failed.");
		 } else {
		 System.out.println("[" + d.getDeployId() + "] Deployment SUCCESS and promoted.");
		 }
		 deployments.add(d);
		 
		 addToHistory(d);
		 return d;
		 }
	 
	 public boolean rollback(String deployId) {
		 for (Deployment d : deployments) {
		 if (d.getDeployId().equals(deployId)) {
		 d.rollback();
		 System.out.println("Rolled back " + deployId);
		 addToHistory(d);
		 return true;
		 }
		 }
		 System.out.println("Deployment " + deployId + " not found for rollback.");
		 return false;
		 }
		 
	 public void runHealthChecks() {
		 System.out.println("Running health checks for all RUNNING/RECENT deployments...");
		 for (Deployment d : deployments) {
		 if (d.getState() == Deployment.State.RUNNING || d.getState() == Deployment.State.PENDING) {
		 boolean ok = d.healthCheck();
			 if (!ok) {
			 d.rollback();
			 } else {
			 d.setState(Deployment.State.SUCCESS);
			 d.promote();
			 }
		 
		 
		 }
		 }
	 }
		 
	 
	 public void printReleaseNotes(String serviceId) {
		 Service s = findServiceById(serviceId);
		 if (s == null) {
		 System.out.println("Service not found");
		 return;
		 }
		 System.out.println("Release notes for service " + s.getName() + ":");
		 List<Deployment> history = releaseHistoryByService.getOrDefault(serviceId,
		Collections.emptyList());
		 for (Deployment d : history) {
		 System.out.println("- " + d.getDeployId() + " | ver=" + d.getVersion() + " | state=" + d.getState() + " |" + d.releaseNotes());
		 }
		 }

		 
		 public void printEnvDashboards() {
			 System.out.println("=== Environment Dashboards ===");
			 for (Environment e : environments) {
			 System.out.println(e.dashboard());
			 }
			 }
			 // Print release history (all)
			 public void printReleaseHistory() {
			 System.out.println("=== Release History (All Deployments) ===");
			 for (Deployment d : deployments) {
			 System.out.println(d);
			 }
			 }
			 
			 private void addToHistory(Deployment d) {
				 String sid = d.getService().getServiceId();
				 releaseHistoryByService.computeIfAbsent(sid, k -> new ArrayList<>()).add(d);
				 }
				
			 
			 






}
