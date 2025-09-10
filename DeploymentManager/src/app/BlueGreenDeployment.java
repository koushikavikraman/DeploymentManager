package app;

import shared.Service;
import java.util.Random;

import shared.Deployment;
import shared.Environment;

public class BlueGreenDeployment extends Deployment{
	private String blueVersion;
	 private String greenVersion;
	 private boolean usingBlue; // indicates which color currently active in this env (for simulation)
	 private int validationScore; // 0..100 to simulate health
	 public BlueGreenDeployment(Service service, Environment environment, String version) {
		 super(service, environment, version);
	 this.blueVersion = environment.getDeployedVersion().equals("none") ? "none" :
	environment.getDeployedVersion();
	 this.greenVersion = version; // green is new
	 this.usingBlue = true; // assume blue active initially
	 this.validationScore = 0;
	 }
	 
	 @Override
	 public boolean healthCheck() {
	 // Simulate more thorough checks: compute score; pass if >= 70
	 validationScore = 60 + new Random().nextInt(41); // 60..100
	 boolean healthy = validationScore >= 70;
	 System.out.println("[" + deployId + "] BlueGreen healthCheck score=" + validationScore + " -> " +
	(healthy ? "PASS" : "FAIL"));
	 if (healthy) this.state = State.SUCCESS;
	 else this.state = State.FAILED;
	 return healthy;
	 }
	 
	 @Override
	 public boolean promote() {
	 if (this.state != State.SUCCESS) {
	 System.out.println("[" + deployId + "] Cannot promote because state is " + state);
	 return false;
	 }
	 // switch active version to green
	 String toActivate = greenVersion;
	 environment.deployVersion(toActivate);
	 service.updateVersion(toActivate);
	 System.out.println("[" + deployId + "] Blue-Green promotion: activated " + toActivate + " on " +
	environment.getEnvName());
	 return true;
	 }
	 
	 public String getBlueVersion() { return blueVersion; }
	 public String getGreenVersion() { return greenVersion; }

}
