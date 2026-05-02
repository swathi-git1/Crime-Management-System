package crime.system;

import java.io.Serializable;
import java.time.LocalDate;

public class Case implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private static int caseCounter = 1000;
    private String caseId;
    private String criminalName;
    private String crimeType;
    private String location;
    private String date;
    private String description;
    private String investigatingOfficer;
    private String officerStation;
    private String status;
    private String resolutionMethod;
    private String dateSolved;

    public Case(String criminalName, String crimeType, String location,
                String date, String description, String investigatingOfficer) {
        this.caseId = "C" + caseCounter++;
        this.criminalName = criminalName;
        this.crimeType = crimeType;
        this.location = location;
        this.date = date;
        this.description = description;
        this.investigatingOfficer = investigatingOfficer;
        this.officerStation = getStationForOfficer(investigatingOfficer);
        this.status = "Open";
        this.resolutionMethod = "Under Investigation";
        this.dateSolved = "Not yet solved";
    }

    // Constructor for loading from file
    public Case(String caseId, String criminalName, String crimeType, String location,
                String date, String description, String investigatingOfficer,
                String officerStation, String status, String resolutionMethod, String dateSolved) {
        this.caseId = caseId;
        this.criminalName = criminalName;
        this.crimeType = crimeType;
        this.location = location;
        this.date = date;
        this.description = description;
        this.investigatingOfficer = investigatingOfficer;
        this.officerStation = officerStation;
        this.status = status;
        this.resolutionMethod = resolutionMethod;
        this.dateSolved = dateSolved;
        
        // Update counter to avoid ID conflicts
        int idNum = Integer.parseInt(caseId.replace("C", ""));
        if (idNum >= caseCounter) {
            caseCounter = idNum + 1;
        }
    }

    private String getStationForOfficer(String officerName) {
        if (officerName.contains("Kumar")) return "Central Police Station";
        if (officerName.contains("Sharma")) return "North District Station";
        if (officerName.contains("Singh")) return "South Division Station";
        if (officerName.contains("Patel")) return "East Zone Station";
        if (officerName.contains("Verma")) return "West Side Station";
        return "City Police Station";
    }

    public void displayFullDetails() {
        System.out.println("Case ID           : " + caseId);
        System.out.println("Crime Type        : " + crimeType);
        System.out.println("Criminal Name     : " + criminalName);
        System.out.println("Location          : " + location);
        System.out.println("Date of Crime     : " + date);
        System.out.println("Description       : " + description);
        System.out.println("Investigating Officer: " + investigatingOfficer);
        System.out.println("Police Station    : " + officerStation);
        System.out.println("Current Status    : " + status);
        if (status.equals("Solved")) {
            System.out.println("Resolution Method : " + resolutionMethod);
            System.out.println("Date Solved       : " + dateSolved);
        }
    }

    public void solveCase(String resolutionMethod, String solvedBy) {
        this.status = "Solved";
        this.resolutionMethod = resolutionMethod;
        this.dateSolved = LocalDate.now().toString();
        System.out.println("Case solved by: " + solvedBy);
    }

    // Convert to file format
    public String toFileString() {
        return caseId + "|" + criminalName + "|" + crimeType + "|" + location + "|" +
               date + "|" + description + "|" + investigatingOfficer + "|" +
               officerStation + "|" + status + "|" + resolutionMethod + "|" + dateSolved;
    }

    // Create from file format
    public static Case fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length == 11) {
            return new Case(
                parts[0], parts[1], parts[2], parts[3], parts[4],
                parts[5], parts[6], parts[7], parts[8], parts[9], parts[10]
            );
        }
        return null;
    }

    public String getCaseId() { return caseId; }
    public String getCriminalName() { return criminalName; }
    public String getCrimeType() { return crimeType; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public String getInvestigatingOfficer() { return investigatingOfficer; }
    public String getStatus() { return status; }
    public String getOfficerStation() { return officerStation; }
}
