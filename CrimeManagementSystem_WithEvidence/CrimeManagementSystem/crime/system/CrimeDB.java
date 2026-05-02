package crime.system;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.*;

public class CrimeDB {
    
    // Collections instead of arrays
    private ArrayList<User> users;
    private ArrayList<Case> cases;
    private ArrayList<Officer> officers;
    
    // HashMaps for quick lookups
    private HashMap<String, User> userMap;        // username -> User
    private HashMap<String, Case> caseMap;        // caseId -> Case
    private HashMap<String, Officer> officerMap;  // officerId -> Officer
    private HashMap<String, Officer> officerNameMap; // name -> Officer
    
    // File paths
    private static final String DATA_DIR = "data/";
    private static final String USERS_FILE = DATA_DIR + "users.txt";
    private static final String CASES_FILE = DATA_DIR + "cases.txt";
    private static final String OFFICERS_FILE = DATA_DIR + "officers.txt";

    public CrimeDB() {
        users = new ArrayList<>();
        cases = new ArrayList<>();
        officers = new ArrayList<>();
        
        userMap = new HashMap<>();
        caseMap = new HashMap<>();
        officerMap = new HashMap<>();
        officerNameMap = new HashMap<>();
        
        // Create data directory if not exists
        createDataDirectory();
        
        // Load data from files or initialize defaults
        if (!loadAllData()) {
            initializeSystemData();
            saveAllData();
        }
    }

    private void createDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            System.out.println("Created data directory: " + DATA_DIR);
        }
    }

    // ==================== FILE HANDLING ====================
    
    public boolean loadAllData() {
        File usersFile = new File(USERS_FILE);
        File officersFile = new File(OFFICERS_FILE);
        File casesFile = new File(CASES_FILE);
        
        // Check if data files exist
        if (!usersFile.exists() || !officersFile.exists() || !casesFile.exists()) {
            System.out.println("Data files not found. Initializing with default data...");
            return false;
        }
        
        try {
            loadUsers();
            loadOfficers();
            loadCases();
            System.out.println("Data loaded successfully from files.");
            System.out.println("  - Users: " + users.size());
            System.out.println("  - Officers: " + officers.size());
            System.out.println("  - Cases: " + cases.size());
            return true;
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
            return false;
        }
    }

    private void loadUsers() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    User user = User.fromFileString(line);
                    if (user != null) {
                        users.add(user);
                        userMap.put(user.getUsername(), user);
                    }
                }
            }
        }
    }

    private void loadOfficers() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(OFFICERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Officer officer = Officer.fromFileString(line);
                    if (officer != null) {
                        officers.add(officer);
                        officerMap.put(officer.getOfficerId(), officer);
                        officerNameMap.put(officer.getName(), officer);
                    }
                }
            }
        }
    }

    private void loadCases() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(CASES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Case c = Case.fromFileString(line);
                    if (c != null) {
                        cases.add(c);
                        caseMap.put(c.getCaseId(), c);
                    }
                }
            }
        }
    }

    public void saveAllData() {
        try {
            saveUsers();
            saveOfficers();
            saveCases();
            System.out.println("All data saved to files.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void saveUsers() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                writer.write(user.toFileString());
                writer.newLine();
            }
        }
    }

    private void saveOfficers() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(OFFICERS_FILE))) {
            for (Officer officer : officers) {
                writer.write(officer.toFileString());
                writer.newLine();
            }
        }
    }

    private void saveCases() throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CASES_FILE))) {
            for (Case c : cases) {
                writer.write(c.toFileString());
                writer.newLine();
            }
        }
    }

    // ==================== INITIALIZATION ====================
    
    private void initializeSystemData() {
        // Add admin user
        User admin = new User("admin", "admin123", "System Administrator", "ADMIN", "ADMIN001");
        users.add(admin);
        userMap.put(admin.getUsername(), admin);

        // Default officers
        Officer[] defaultOfficers = {
            new Officer("Inspector Kumar", "Senior Inspector", "Central Station", "Theft/Robbery", 12),
            new Officer("Inspector Sharma", "Inspector", "North Station", "Fraud/Cyber Crime", 8),
            new Officer("Inspector Singh", "Inspector", "South Station", "Assault/Murder", 10),
            new Officer("Inspector Patel", "Sub-Inspector", "East Station", "Theft/Burglary", 5),
            new Officer("Inspector Verma", "Inspector", "West Station", "Cyber Crime/Fraud", 7)
        };

        for (Officer off : defaultOfficers) {
            officers.add(off);
            officerMap.put(off.getOfficerId(), off);
            officerNameMap.put(off.getName(), off);
            
            User officerUser = new User(
                off.generateUsername(),
                "pass@123",
                off.getName(),
                "OFFICER",
                off.getOfficerId()
            );
            users.add(officerUser);
            userMap.put(officerUser.getUsername(), officerUser);
        }

        // Reference cases
        initializeReferenceCases();
        
        System.out.println("System initialized with default data.");
    }

    private void initializeReferenceCases() {
        Case[] referenceCases = {
            new Case("C101", "Raju", "Theft", "Mumbai Central", "15/01/2024",
                "Stole jewelry from shop during daytime", "Inspector Kumar",
                "Central Station", "Solved", "CCTV footage identified culprit", "20/01/2024"),
            new Case("C102", "Shyam", "Theft", "Delhi NCR", "22/02/2024",
                "Bike theft from parking lot", "Inspector Sharma",
                "North Station", "Solved", "Informant network led to recovery", "25/02/2024"),
            new Case("C103", "Gopal", "Theft", "Pune", "05/03/2024",
                "Mobile phone snatching", "Inspector Patel",
                "East Station", "Solved", "Patrol team caught suspect", "05/03/2024"),
            new Case("C104", "Baburao", "Robbery", "Bangalore", "12/01/2024",
                "Bank robbery, took 5 lakhs", "Inspector Singh",
                "South Station", "Solved", "Forensic evidence matched", "18/01/2024"),
            new Case("C105", "Ghanshyam", "Robbery", "Chennai", "28/02/2024",
                "Jewelry store robbery", "Inspector Kumar",
                "Central Station", "Solved", "Mobile tower tracking", "05/03/2024"),
            new Case("C106", "David", "Fraud", "Kolkata", "10/03/2024",
                "Online shopping fraud", "Inspector Verma",
                "West Station", "Solved", "Bank records and IP tracking", "15/03/2024"),
            new Case("C107", "Peter", "Fraud", "Hyderabad", "18/01/2024",
                "Credit card fraud", "Inspector Sharma",
                "North Station", "Solved", "Undercover operation", "25/01/2024"),
            new Case("C108", "John", "Cyber Crime", "Ahmedabad", "25/02/2024",
                "Phishing attack on bank customers", "Inspector Verma",
                "West Station", "Solved", "Cyber cell collaboration", "10/03/2024"),
            new Case("C109", "Ahmed", "Cyber Crime", "Lucknow", "05/03/2024",
                "Social media hacking", "Inspector Singh",
                "South Station", "Solved", "Digital forensics", "12/03/2024"),
            new Case("C110", "Ravi", "Murder", "Patna", "20/02/2024",
                "Domestic dispute murder", "Inspector Singh",
                "South Station", "Solved", "Witness testimony", "28/02/2024")
        };

        for (Case c : referenceCases) {
            cases.add(c);
            caseMap.put(c.getCaseId(), c);
        }
    }

    // ==================== USER OPERATIONS ====================
    
    public boolean isUsernameTaken(String username) {
        return userMap.containsKey(username);
    }

    public void addUser(User user) {
        users.add(user);
        userMap.put(user.getUsername(), user);
        saveAllData();
    }

    public boolean deleteUser(String username) {
        User user = userMap.get(username);
        if (user != null) {
            users.remove(user);
            userMap.remove(username);
            saveAllData();
            return true;
        }
        return false;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    public User login(String username, String password) {
        User user = userMap.get(username);
        if (user != null && user.authenticate(username, password)) {
            return user;
        }
        return null;
    }

    // ==================== OFFICER OPERATIONS ====================
    
    public void addOfficer(Officer newOfficer) {
        officers.add(newOfficer);
        officerMap.put(newOfficer.getOfficerId(), newOfficer);
        officerNameMap.put(newOfficer.getName(), newOfficer);
        saveAllData();
    }

    public Officer findOfficerByName(String name) {
        return officerNameMap.get(name);
    }

    public Officer findOfficerById(String officerId) {
        return officerMap.get(officerId);
    }

    public List<Officer> getAllOfficers() {
        return new ArrayList<>(officers);
    }

    // ==================== CASE OPERATIONS ====================
    
    public void addCase(Case newCase) {
        cases.add(newCase);
        caseMap.put(newCase.getCaseId(), newCase);
        saveAllData();
    }

    public Case findCaseById(String caseId) {
        return caseMap.get(caseId);
    }

    public List<Case> getAllCases() {
        return new ArrayList<>(cases);
    }

    public void updateCase(Case updatedCase) {
        saveAllData();
    }

    // ==================== SEARCH WITH COLLECTIONS ====================
    
    public List<Case> searchReferences(String crimeType, String officerName, String location) {
        return cases.stream()
            .filter(c -> c.getStatus().equals("Solved"))
            .filter(c -> crimeType == null || crimeType.isEmpty() || 
                         c.getCrimeType().toLowerCase().contains(crimeType.toLowerCase()))
            .filter(c -> officerName == null || officerName.isEmpty() || 
                         c.getInvestigatingOfficer().toLowerCase().contains(officerName.toLowerCase()))
            .filter(c -> location == null || location.isEmpty() || 
                         c.getLocation().toLowerCase().contains(location.toLowerCase()))
            .limit(20)
            .collect(Collectors.toList());
    }

    // Advanced search using HashMap
    public List<Case> getCasesByOfficer(String officerName) {
        return cases.stream()
            .filter(c -> c.getInvestigatingOfficer().equals(officerName))
            .collect(Collectors.toList());
    }

    public List<Case> getCasesByStatus(String status) {
        return cases.stream()
            .filter(c -> c.getStatus().equals(status))
            .collect(Collectors.toList());
    }

    public List<Case> getCasesByCrimeType(String crimeType) {
        return cases.stream()
            .filter(c -> c.getCrimeType().toLowerCase().contains(crimeType.toLowerCase()))
            .collect(Collectors.toList());
    }

    // ==================== STATISTICS ====================
    
    public Map<String, Integer> getCrimeTypeStats() {
        Map<String, Integer> stats = new HashMap<>();
        for (Case c : cases) {
            stats.merge(c.getCrimeType(), 1, Integer::sum);
        }
        return stats;
    }

    public Map<String, Integer> getOfficerCaseCount() {
        Map<String, Integer> stats = new HashMap<>();
        for (Case c : cases) {
            stats.merge(c.getInvestigatingOfficer(), 1, Integer::sum);
        }
        return stats;
    }

    public int getTotalOpenCases() {
        return (int) cases.stream().filter(c -> c.getStatus().equals("Open")).count();
    }

    public int getTotalSolvedCases() {
        return (int) cases.stream().filter(c -> c.getStatus().equals("Solved")).count();
    }
}
