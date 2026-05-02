package crime.system;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static CrimeDB db = new CrimeDB();
    private static User currentUser = null;
    private static EvidenceManager evidenceManager = new EvidenceManager();

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("    CRIME MANAGEMENT SYSTEM v2.0");
        System.out.println("   (With Collections & File Storage)");
        System.out.println("=====================================");

        // Add shutdown hook to save data on exit
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nSaving data before exit...");
            db.saveAllData();
        }));

        while (true) {
            if (currentUser == null) {
                showLogin();
            } else {
                showMainMenu();
            }
        }
    }

    private static void showLogin() {
        System.out.println("\n---------- LOGIN ----------");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        currentUser = db.login(username, password);
        if (currentUser != null) {
            System.out.println("\n✓ Welcome " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        } else {
            System.out.println("\n✗ Invalid username or password! Please try again.");
        }
    }

    private static void showMainMenu() {
        if (currentUser.getRole().equals("ADMIN")) {
            showAdminMenu();
        } else {
            showOfficerMenu();
        }
    }

    private static void showOfficerMenu() {
        System.out.println("\n---------- OFFICER MENU ----------");
        System.out.println("1. Register New Case");
        System.out.println("2. Search Reference Cases");
        System.out.println("3. View All Cases");
        System.out.println("4. View All Officers");
        System.out.println("5. Solve a Case");
        System.out.println("6. View My Dashboard");
        System.out.println("7. View System Statistics");
        System.out.println("8. Upload Evidence (Image/Video)");
        System.out.println("9. View Case Evidence");
        System.out.println("10. Logout");
        System.out.println("11. Exit");
        System.out.print("Enter your choice (1-11): ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1: registerNewCase(); break;
                case 2: searchReferenceCases(); break;
                case 3: viewAllCases(); break;
                case 4: viewAllOfficers(); break;
                case 5: solveCase(); break;
                case 6: viewOfficerDashboard(); break;
                case 7: viewSystemStatistics(); break;
                case 8: uploadEvidence(); break;
                case 9: viewCaseEvidence(); break;
                case 10:
                    currentUser = null;
                    System.out.println("\u2713 Logged out successfully!");
                    break;
                case 11:
                    System.out.println("\nSaving data...");
                    db.saveAllData();
                    System.out.println("Thank you for using Crime Management System!");
                    System.exit(0);
                default:
                    System.out.println("\u2717 Invalid choice! Please enter 1-11.");
            }
        } catch (NumberFormatException e) {
            System.out.println("\u2717 Please enter a valid number.");
        }
    }

    private static void showAdminMenu() {
        System.out.println("\n---------- ADMIN MENU ----------");
        System.out.println("1. Register New Officer");
        System.out.println("2. View All Officers");
        System.out.println("3. View All Users");
        System.out.println("4. Delete User");
        System.out.println("5. View All Cases");
        System.out.println("6. View System Statistics");
        System.out.println("7. View Case Evidence");
        System.out.println("8. Delete Evidence File");
        System.out.println("9. Logout");
        System.out.println("10. Exit");
        System.out.print("Enter your choice (1-10): ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1: registerNewOfficer(); break;
                case 2: viewAllOfficers(); break;
                case 3: viewAllUsers(); break;
                case 4: deleteUser(); break;
                case 5: viewAllCases(); break;
                case 6: viewSystemStatistics(); break;
                case 7: viewCaseEvidence(); break;
                case 8: deleteEvidenceFile(); break;
                case 9:
                    currentUser = null;
                    System.out.println("\u2713 Logged out successfully!");
                    break;
                case 10:
                    System.out.println("\nSaving data...");
                    db.saveAllData();
                    System.out.println("Thank you for using Crime Management System!");
                    System.exit(0);
                default:
                    System.out.println("\u2717 Invalid choice! Please enter 1-10.");
            }
        } catch (NumberFormatException e) {
            System.out.println("\u2717 Please enter a valid number.");
        }
    }

    // ========== OFFICER FUNCTIONS ==========

    private static void registerNewCase() {
        System.out.println("\n---------- REGISTER NEW CASE ----------");
        System.out.print("Enter Criminal Name: ");
        String criminalName = scanner.nextLine();
        System.out.print("Enter Crime Type: ");
        String crimeType = scanner.nextLine();
        System.out.print("Enter Crime Location: ");
        String location = scanner.nextLine();
        System.out.print("Enter Date (DD/MM/YYYY): ");
        String date = scanner.nextLine();
        System.out.print("Enter Brief Description: ");
        String description = scanner.nextLine();

        Case newCase = new Case(
            criminalName, crimeType, location, date,
            description, currentUser.getName()
        );

        db.addCase(newCase);
        System.out.println("\n✓ New Case Registered Successfully!");
        System.out.println("  Case ID: " + newCase.getCaseId());
        System.out.println("  Data saved to file.");
    }

    private static void searchReferenceCases() {
        System.out.println("\n---------- SEARCH REFERENCE CASES ----------");
        System.out.print("Enter Crime Type (or press Enter for all): ");
        String crimeType = scanner.nextLine();
        System.out.print("Enter Officer Name (or press Enter to skip): ");
        String officerName = scanner.nextLine();
        System.out.print("Enter Location (or press Enter to skip): ");
        String location = scanner.nextLine();

        List<Case> references = db.searchReferences(crimeType, officerName, location);

        if (!references.isEmpty()) {
            System.out.println("\n✓ REFERENCE CASES FOUND: " + references.size());
            System.out.println("==========================================================");
            int count = 1;
            for (Case c : references) {
                System.out.println("\nReference Case " + count++ + ":");
                c.displayFullDetails();
                System.out.println("----------------------------------------------------------");
            }
        } else {
            System.out.println("\n✗ No reference cases found matching your criteria.");
        }
    }

    private static void viewAllCases() {
        System.out.println("\n---------- ALL CASES IN SYSTEM ----------");
        List<Case> allCases = db.getAllCases();
        
        if (!allCases.isEmpty()) {
            int count = 1;
            for (Case c : allCases) {
                System.out.println("\nCase " + count++ + ":");
                c.displayFullDetails();
                System.out.println("==========================================================");
            }
            System.out.println("\nTotal Cases: " + allCases.size());
        } else {
            System.out.println("No cases in the system.");
        }
    }

    private static void viewAllOfficers() {
        System.out.println("\n---------- ALL OFFICERS IN SYSTEM ----------");
        List<Officer> allOfficers = db.getAllOfficers();

        if (!allOfficers.isEmpty()) {
            int count = 1;
            for (Officer off : allOfficers) {
                System.out.println("\nOfficer " + count++ + ":");
                off.displayCompleteInfo();
                System.out.println("==========================================================");
            }
            System.out.println("\nTotal Officers: " + allOfficers.size());
        } else {
            System.out.println("No officers in the system.");
        }
    }

    private static void solveCase() {
        System.out.println("\n---------- SOLVE A CASE ----------");
        System.out.print("Enter Case ID to mark as solved: ");
        String caseId = scanner.nextLine();

        Case caseToSolve = db.findCaseById(caseId);
        if (caseToSolve != null) {
            if (!caseToSolve.getInvestigatingOfficer().equals(currentUser.getName())) {
                System.out.println("✗ This case is assigned to " + 
                    caseToSolve.getInvestigatingOfficer() + ", not to you!");
                return;
            }

            if (caseToSolve.getStatus().equals("Solved")) {
                System.out.println("✗ This case is already solved!");
                return;
            }

            System.out.print("Enter Resolution Method/Notes: ");
            String resolutionMethod = scanner.nextLine();

            caseToSolve.solveCase(resolutionMethod, currentUser.getName());
            
            Officer officer = db.findOfficerByName(currentUser.getName());
            if (officer != null) {
                officer.solvedCase();
            }

            db.updateCase(caseToSolve);
            System.out.println("\n✓ Case " + caseId + " has been marked as SOLVED!");
            System.out.println("  Data saved to file.");
        } else {
            System.out.println("\n✗ Case not found with ID: " + caseId);
        }
    }

    private static void viewOfficerDashboard() {
        System.out.println("\n=========================================================================");
        System.out.println("                         YOUR OFFICER DASHBOARD");
        System.out.println("=========================================================================");

        Officer officer = db.findOfficerByName(currentUser.getName());
        if (officer == null) {
            System.out.println("Officer profile not found.");
            return;
        }

        List<Case> myCases = db.getCasesByOfficer(currentUser.getName());
        
        int totalAssigned = myCases.size();
        int solved = (int) myCases.stream().filter(c -> c.getStatus().equals("Solved")).count();
        int open = totalAssigned - solved;

        int solvedPercentage = totalAssigned > 0 ? (solved * 100 / totalAssigned) : 0;

        System.out.println("\n📋 PERSONAL INFORMATION");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
        System.out.printf(" Officer        : %s (%s)%n", officer.getName(), officer.getOfficerId());
        System.out.printf(" Rank           : %s%n", officer.getRank());
        System.out.printf(" Station        : %s%n", officer.getStation());
        System.out.printf(" Specialization : %s%n", officer.getSpecialization());
        System.out.printf(" Experience     : %d years%n", officer.getExperience());

        System.out.println("\n📊 CASE STATISTICS");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
        System.out.printf(" Total Cases Assigned : %d%n", totalAssigned);
        System.out.printf(" Solved Cases         : %d%n", solved);
        System.out.printf(" Open Cases           : %d%n", open);
        System.out.printf(" Clearance Rate       : %d%%%n", solvedPercentage);

        System.out.println("\n📝 MY OPEN CASES");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
        myCases.stream()
            .filter(c -> c.getStatus().equals("Open"))
            .forEach(c -> System.out.println(" • " + c.getCaseId() + " - " + c.getCrimeType() + 
                                            " at " + c.getLocation()));

        System.out.println("\n=========================================================================");
    }

    private static void viewSystemStatistics() {
        System.out.println("\n=========================================================================");
        System.out.println("                       SYSTEM STATISTICS");
        System.out.println("=========================================================================");

        System.out.println("\n📊 CRIME TYPE DISTRIBUTION");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
        Map<String, Integer> crimeStats = db.getCrimeTypeStats();
        crimeStats.forEach((type, count) -> 
            System.out.printf(" %-20s : %d cases%n", type, count));

        System.out.println("\n👮 CASES PER OFFICER");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
        Map<String, Integer> officerStats = db.getOfficerCaseCount();
        officerStats.forEach((officer, count) -> 
            System.out.printf(" %-25s : %d cases%n", officer, count));

        System.out.println("\n📈 OVERALL STATUS");
        System.out.println("─────────────────────────────────────────────────────────────────────────");
        System.out.printf(" Total Cases  : %d%n", db.getAllCases().size());
        System.out.printf(" Open Cases   : %d%n", db.getTotalOpenCases());
        System.out.printf(" Solved Cases : %d%n", db.getTotalSolvedCases());
        System.out.printf(" Total Officers : %d%n", db.getAllOfficers().size());
        System.out.printf(" Total Users    : %d%n", db.getAllUsers().size());

        System.out.println("\n=========================================================================");
    }

    // ========== ADMIN FUNCTIONS ==========

    private static void registerNewOfficer() {
        System.out.println("\n---------- REGISTER NEW OFFICER ----------");
        System.out.print("Enter Officer Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Rank: ");
        String rank = scanner.nextLine();
        System.out.print("Enter Police Station: ");
        String station = scanner.nextLine();
        System.out.print("Enter Specialization: ");
        String specialization = scanner.nextLine();
        System.out.print("Enter Years of Experience: ");
        int experience = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter Username for login: ");
        String username = scanner.nextLine();

        if (db.isUsernameTaken(username)) {
            System.out.println("✗ Username already taken! Please choose another.");
            return;
        }

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        Officer newOfficer = new Officer(name, rank, station, specialization, experience);
        db.addOfficer(newOfficer);

        User newUser = new User(username, password, name, "OFFICER", newOfficer.getOfficerId());
        db.addUser(newUser);

        System.out.println("\n✓ New Officer Registered Successfully!");
        System.out.println("  Officer ID: " + newOfficer.getOfficerId());
        System.out.println("  Username: " + username);
        System.out.println("  Data saved to file.");
    }

    private static void viewAllUsers() {
        System.out.println("\n---------- ALL USERS IN SYSTEM ----------");
        List<User> allUsers = db.getAllUsers();

        if (!allUsers.isEmpty()) {
            int count = 1;
            for (User user : allUsers) {
                System.out.println("\nUser " + count++ + ":");
                System.out.println("Username  : " + user.getUsername());
                System.out.println("Name      : " + user.getName());
                System.out.println("Role      : " + user.getRole());
                System.out.println("OfficerID : " + user.getOfficerId());
                System.out.println("----------------------------------------------------------");
            }
            System.out.println("\nTotal Users: " + allUsers.size());
        } else {
            System.out.println("No users in the system.");
        }
    }

    private static void deleteUser() {
        System.out.println("\n---------- DELETE USER ----------");
        System.out.print("Enter Username to delete: ");
        String username = scanner.nextLine();

        if (username.equals("admin")) {
            System.out.println("✗ Cannot delete admin user!");
            return;
        }

        if (db.deleteUser(username)) {
            System.out.println("✓ User " + username + " deleted successfully!");
            System.out.println("  Data saved to file.");
        } else {
            System.out.println("✗ User not found!");
        }
    }
    // ========== EVIDENCE UPLOAD FUNCTIONS ==========

    /**
     * Upload an image or video file as evidence for a specific case.
     * Available to Officers.
     */
    private static void uploadEvidence() {
        System.out.println("\n---------- UPLOAD CASE EVIDENCE ----------");
        System.out.println("Attach an image or video file to a case.");
        System.out.println();
        EvidenceManager.printSupportedFormats();
        System.out.println();

        // Step 1: Enter Case ID
        System.out.print("Enter Case ID (e.g. C1000): ");
        String caseId = scanner.nextLine().trim();
        if (db.findCaseById(caseId) == null) {
            System.out.println("\u2717 Case not found: " + caseId);
            return;
        }

        // Step 2: Show existing evidence count
        int existing = evidenceManager.getEvidenceCount(caseId);
        System.out.println("  Case found. Currently has " + existing + " evidence file(s).");

        // Step 3: Enter file path
        System.out.println("\nEnter the full path to the evidence file.");
        System.out.println("  Example (Windows): C:\\Users\\YourName\\Desktop\\photo.jpg");
        System.out.println("  Example (Linux)  : /home/user/photos/crime_scene.jpg");
        System.out.print("File path: ");
        String filePath = scanner.nextLine().trim();

        if (filePath.isEmpty()) {
            System.out.println("\u2717 No file path entered. Upload cancelled.");
            return;
        }

        // Step 4: Upload
        System.out.println("\nUploading evidence...");
        boolean success = evidenceManager.uploadEvidence(caseId, filePath, currentUser.getName());

        if (success) {
            System.out.println("\n\u2713 Evidence successfully attached to Case " + caseId + "!");
        }
    }

    /**
     * View all evidence files linked to a case.
     * Available to both Officers and Admin.
     */
    private static void viewCaseEvidence() {
        System.out.println("\n---------- VIEW CASE EVIDENCE ----------");
        System.out.print("Enter Case ID (e.g. C1000): ");
        String caseId = scanner.nextLine().trim();

        if (db.findCaseById(caseId) == null) {
            System.out.println("\u2717 Case not found: " + caseId);
            return;
        }

        // Show case summary
        Case c = db.findCaseById(caseId);
        System.out.println("\nCase: " + caseId + " | " + c.getCrimeType() + " | Status: " + c.getStatus());

        // Show evidence
        evidenceManager.viewEvidenceForCase(caseId);
    }

    /**
     * Delete an evidence file (Admin only).
     */
    private static void deleteEvidenceFile() {
        System.out.println("\n---------- DELETE EVIDENCE FILE ----------");
        System.out.print("Enter Case ID: ");
        String caseId = scanner.nextLine().trim();

        if (db.findCaseById(caseId) == null) {
            System.out.println("\u2717 Case not found: " + caseId);
            return;
        }

        // Show current evidence first
        System.out.println("\nCurrent evidence for case " + caseId + ":");
        evidenceManager.viewEvidenceForCase(caseId);

        if (evidenceManager.getEvidenceCount(caseId) == 0) {
            return;
        }

        System.out.print("\nEnter the exact file name to delete (as shown above): ");
        String fileName = scanner.nextLine().trim();

        if (fileName.isEmpty()) {
            System.out.println("\u2717 No file name entered. Deletion cancelled.");
            return;
        }

        System.out.print("Are you sure you want to delete '" + fileName + "'? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("\u2717 Deletion cancelled.");
            return;
        }

        evidenceManager.deleteEvidence(caseId, fileName);
    }


}