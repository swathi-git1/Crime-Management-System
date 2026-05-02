package crime.system;

import java.io.Serializable;

public class Officer implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private static int idCounter = 100;
    private String officerId;
    private String name;
    private String rank;
    private String station;
    private String specialization;
    private int experience;
    private int casesSolved;

    public Officer(String name, String rank, String station, String specialization, int experience) {
        this.officerId = "OFF" + idCounter++;
        this.name = name;
        this.rank = rank;
        this.station = station;
        this.specialization = specialization;
        this.experience = experience;
        this.casesSolved = 0;
    }

    // Constructor for loading from file
    public Officer(String officerId, String name, String rank, String station, 
                   String specialization, int experience, int casesSolved) {
        this.officerId = officerId;
        this.name = name;
        this.rank = rank;
        this.station = station;
        this.specialization = specialization;
        this.experience = experience;
        this.casesSolved = casesSolved;
        
        // Update counter to avoid ID conflicts
        int idNum = Integer.parseInt(officerId.replace("OFF", ""));
        if (idNum >= idCounter) {
            idCounter = idNum + 1;
        }
    }

    public String generateUsername() {
        String[] parts = name.split(" ");
        String lastName = parts[parts.length - 1].toLowerCase();
        lastName = lastName.replace("inspector", "").replace("sub-inspector", "").trim();
        return lastName.isEmpty() ? "officer" + officerId : lastName;
    }

    public void solvedCase() {
        casesSolved++;
        System.out.println("    Congratulations! Total cases solved: " + casesSolved);
    }

    public void displayCompleteInfo() {
        System.out.println("Officer ID    : " + officerId);
        System.out.println("Name          : " + name);
        System.out.println("Rank          : " + rank);
        System.out.println("Station       : " + station);
        System.out.println("Specialization: " + specialization);
        System.out.println("Experience    : " + experience + " years");
        System.out.println("Cases Solved  : " + casesSolved);
    }

    // Convert to file format
    public String toFileString() {
        return officerId + "|" + name + "|" + rank + "|" + station + "|" + 
               specialization + "|" + experience + "|" + casesSolved;
    }

    // Create from file format
    public static Officer fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length == 7) {
            return new Officer(
                parts[0], parts[1], parts[2], parts[3], 
                parts[4], Integer.parseInt(parts[5]), Integer.parseInt(parts[6])
            );
        }
        return null;
    }

    public String getOfficerId() { return officerId; }
    public String getName() { return name; }
    public String getRank() { return rank; }
    public String getStation() { return station; }
    public String getSpecialization() { return specialization; }
    public int getExperience() { return experience; }
    public int getCasesSolved() { return casesSolved; }
}
