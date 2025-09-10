package shared;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Service {
	 private String serviceId;
	 private String name;
	 private String repo;
	 private String currentVersion;
	 private String ownerTeam;
	 // Constructor
	 public Service(String serviceId, String name, String repo, String currentVersion, String ownerTeam) {
	 this.serviceId = serviceId;
	 this.name = name;
	 this.repo = repo;
	 this.currentVersion = currentVersion;
	 this.ownerTeam = ownerTeam;
	 }
	 // Getters & setters (encapsulation)
	 public String getServiceId() { return serviceId; }
	 public String getName() { return name; }
	 public String getRepo() { return repo; }
	 public String getCurrentVersion() { return currentVersion; }
	 public String getOwnerTeam() { return ownerTeam; }
	 public void setName(String name) { this.name = name; }
	 public void setRepo(String repo) { this.repo = repo; }
	 public void setCurrentVersion(String v) { this.currentVersion = v; }
	 public void setOwnerTeam(String ownerTeam) { this.ownerTeam = ownerTeam; }
	 public void updateVersion(String newVersion) {
	 this.currentVersion = newVersion;
	 }
	 public String toString() {
		 return String.format("Service[id=%s,name=%s,version=%s,team=%s]", serviceId, name,
		currentVersion, ownerTeam);
	 }
}
