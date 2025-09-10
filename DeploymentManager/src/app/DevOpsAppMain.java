package app;

import shared.Deployment;
import shared.Environment;
import shared.Service;

public class DevOpsAppMain {
	public static void main(String[] args) {
		 DevOpsManager manager = new DevOpsManager();
		 // Define services
		 Service svc1 = new Service("SVC-001", "UserService", "git://repo/usersvc", "1.0.0", "Team-A");
		 Service svc2 = new Service("SVC-002", "OrderService", "git://repo/ordersvc", "2.1.3", "Team-B");
		 manager.addService(svc1);
		 manager.addService(svc2);
		 // Define environments
		 Environment dev = new Environment("Dev", "http://dev.example.com", 10,
		Environment.Status.ACTIVE);
		 Environment qa = new Environment("QA", "http://qa.example.com", 50,
		Environment.Status.ACTIVE);
		 Environment prod = new Environment("Prod", "https://prod.example.com", 200,
		Environment.Status.ACTIVE);
		 
		 manager.addEnvironment(dev);
		 manager.addEnvironment(qa);
		 manager.addEnvironment(prod);
		 
		 manager.printEnvDashboards();
		 System.out.println();
		 
		 String newVersion1 = "1.1.0";
		 if (manager.build(svc1, newVersion1)) {
		 Deployment d1 = manager.deploy(svc1, dev, newVersion1); // uses base Deployment
		 System.out.println("Deployment result: " + d1);
		 }
		 System.out.println();
		 // Simulate Canary deployment to QA: overloaded method with trafficPercent
		 String canaryVersion = "1.2.0-canary";
		 if (manager.build(svc1, canaryVersion)) {
		 Deployment canary = manager.deploy(svc1, qa, canaryVersion, 20); // 20% traffic
		 System.out.println("Canary deployment recorded: " + canary);
		 if (canary.getState() == Deployment.State.FAILED) {
		 System.out.println("Canary failed -> rollback was executed.");
		 } else {
		 System.out.println("Canary succeeded -> promoted to full traffic.");
		 }
		 }
		 System.out.println();
		 
		 String bgVersion = "1.2.0";
		 if (manager.build(svc1, bgVersion)) {
		 Deployment bg = manager.deployBlueGreen(svc1, prod, bgVersion);
		 System.out.println("Blue-Green deployment recorded: " + bg);
		 if (bg.getState() == Deployment.State.FAILED) {
		 System.out.println("Blue-Green failed -> rollback performed.");
		 } else {
		 System.out.println("Blue-Green succeeded -> green promoted.");
		 }
		 }
		 
		 System.out.println();
		 // Another service canary flow and forced rollback demo
		 String orderNew = "2.2.0";
		 if (manager.build(svc2, orderNew)) {
		 Deployment orderCanary = manager.deploy(svc2, qa, orderNew, 15);
		 // force simulate a bad health by invoking rollback manually if failed
		 if (orderCanary.getState() == Deployment.State.FAILED) {
		 manager.rollback(orderCanary.getDeployId());}}
		 System.out.println();
		 // Show release history & dashboards after operations
		 manager.printReleaseHistory();
		 System.out.println();
		 manager.printEnvDashboards();
		 // Print release notes for a service
		 System.out.println();
		 manager.printReleaseNotes("SVC-001");}
}
