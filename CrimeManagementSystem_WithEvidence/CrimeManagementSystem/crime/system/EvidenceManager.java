package crime.system;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * EvidenceManager - Handles uploading and managing image/video evidence files
 * for crime cases. Supports: JPG, JPEG, PNG, GIF, BMP (images) and
 * MP4, AVI, MOV, MKV, WMV (videos).
 */
public class EvidenceManager {

    // Allowed file types
    private static final Set<String> ALLOWED_IMAGE_TYPES = new HashSet<>(Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp"
    ));
    private static final Set<String> ALLOWED_VIDEO_TYPES = new HashSet<>(Arrays.asList(
        "mp4", "avi", "mov", "mkv", "wmv"
    ));

    // Max file size: 100 MB (in bytes)
    private static final long MAX_FILE_SIZE = 100L * 1024 * 1024;

    // Evidence storage directory
    private static final String EVIDENCE_BASE_DIR = "data/evidence/";

    // Evidence log file to track all uploaded files
    private static final String EVIDENCE_LOG_FILE = "data/evidence_log.txt";

    public EvidenceManager() {
        createEvidenceDirectory();
    }

    // ==================== DIRECTORY SETUP ====================

    private void createEvidenceDirectory() {
        File dir = new File(EVIDENCE_BASE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void createCaseEvidenceDirectory(String caseId) {
        File dir = new File(EVIDENCE_BASE_DIR + caseId + "/");
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // ==================== UPLOAD EVIDENCE ====================

    /**
     * Upload an evidence file (image or video) for a specific case.
     * @param caseId      The case ID to attach evidence to.
     * @param filePath    Full path of the file to upload.
     * @param uploadedBy  Name of the officer uploading the file.
     * @return            true if upload was successful, false otherwise.
     */
    public boolean uploadEvidence(String caseId, String filePath, String uploadedBy) {
        File sourceFile = new File(filePath);

        // --- Validation 1: File must exist ---
        if (!sourceFile.exists()) {
            System.out.println("  ✗ Error: File not found at path: " + filePath);
            return false;
        }

        // --- Validation 2: Must be a file, not a directory ---
        if (!sourceFile.isFile()) {
            System.out.println("  ✗ Error: Path does not point to a valid file.");
            return false;
        }

        // --- Validation 3: File size check ---
        long fileSizeMB = sourceFile.length() / (1024 * 1024);
        if (sourceFile.length() > MAX_FILE_SIZE) {
            System.out.println("  ✗ Error: File size (" + fileSizeMB + " MB) exceeds the 100 MB limit.");
            return false;
        }

        // --- Validation 4: Extension check ---
        String extension = getFileExtension(sourceFile.getName()).toLowerCase();
        String fileCategory = getFileCategory(extension);
        if (fileCategory == null) {
            System.out.println("  ✗ Error: Unsupported file type '." + extension + "'.");
            System.out.println("  Allowed image types : jpg, jpeg, png, gif, bmp");
            System.out.println("  Allowed video types : mp4, avi, mov, mkv, wmv");
            return false;
        }

        // --- Create case-specific directory ---
        createCaseEvidenceDirectory(caseId);

        // --- Generate unique destination filename ---
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String destFileName = caseId + "_" + fileCategory + "_" + timestamp + "." + extension;
        File destFile = new File(EVIDENCE_BASE_DIR + caseId + "/" + destFileName);

        // --- Copy file to evidence storage ---
        try {
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.out.println("  ✗ Error: Failed to store evidence file: " + e.getMessage());
            return false;
        }

        // --- Log the uploaded evidence ---
        logEvidence(caseId, destFileName, fileCategory, sourceFile.length(), uploadedBy);

        System.out.println("  ✓ Evidence uploaded successfully!");
        System.out.println("    File     : " + destFileName);
        System.out.println("    Type     : " + fileCategory.toUpperCase());
        System.out.println("    Size     : " + formatFileSize(sourceFile.length()));
        System.out.println("    Stored at: " + destFile.getPath());

        return true;
    }

    // ==================== VIEW EVIDENCE ====================

    /**
     * List all evidence files linked to a case.
     * @param caseId The case ID to look up.
     */
    public void viewEvidenceForCase(String caseId) {
        List<String[]> records = getEvidenceRecordsForCase(caseId);

        if (records.isEmpty()) {
            System.out.println("  No evidence files found for Case " + caseId + ".");
            return;
        }

        System.out.println("\n  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║           EVIDENCE FILES FOR CASE " + padRight(caseId, 28) + "║");
        System.out.println("  ╠══════════════════════════════════════════════════════════════╣");

        int count = 1;
        for (String[] record : records) {
            // record format: caseId|fileName|type|size|uploadedBy|timestamp
            System.out.printf("  ║  [%d] File     : %-46s║%n", count, record[1]);
            System.out.printf("  ║      Type     : %-46s║%n", record[2].toUpperCase());
            System.out.printf("  ║      Size     : %-46s║%n", formatFileSize(Long.parseLong(record[3])));
            System.out.printf("  ║      Uploaded : %-46s║%n", record[4]);
            System.out.printf("  ║      Date     : %-46s║%n", record[5]);
            if (count < records.size()) {
                System.out.println("  ╠══════════════════════════════════════════════════════════════╣");
            }
            count++;
        }
        System.out.println("  ╚══════════════════════════════════════════════════════════════╝");
        System.out.println("  Total evidence files: " + records.size());
    }

    /**
     * Get count of evidence files for a case (for displaying in case details).
     */
    public int getEvidenceCount(String caseId) {
        return getEvidenceRecordsForCase(caseId).size();
    }

    // ==================== DELETE EVIDENCE ====================

    /**
     * Delete a specific evidence file for a case (Admin only).
     * @param caseId   The case ID.
     * @param fileName The file name to delete (as shown in the evidence list).
     * @return true if deleted, false otherwise.
     */
    public boolean deleteEvidence(String caseId, String fileName) {
        File evidenceFile = new File(EVIDENCE_BASE_DIR + caseId + "/" + fileName);

        if (!evidenceFile.exists()) {
            System.out.println("  ✗ Evidence file not found: " + fileName);
            return false;
        }

        if (evidenceFile.delete()) {
            removeEvidenceLogEntry(caseId, fileName);
            System.out.println("  ✓ Evidence file deleted: " + fileName);
            return true;
        } else {
            System.out.println("  ✗ Failed to delete evidence file.");
            return false;
        }
    }

    // ==================== HELPER METHODS ====================

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastDot + 1);
    }

    private String getFileCategory(String extension) {
        if (ALLOWED_IMAGE_TYPES.contains(extension)) return "image";
        if (ALLOWED_VIDEO_TYPES.contains(extension)) return "video";
        return null;
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }

    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    // ==================== LOG MANAGEMENT ====================

    private void logEvidence(String caseId, String fileName, String type, long size, String uploadedBy) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String logEntry = caseId + "|" + fileName + "|" + type + "|" + size + "|" + uploadedBy + "|" + timestamp;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(EVIDENCE_LOG_FILE, true))) {
            writer.write(logEntry);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("  Warning: Could not write to evidence log: " + e.getMessage());
        }
    }

    private List<String[]> getEvidenceRecordsForCase(String caseId) {
        List<String[]> records = new ArrayList<>();
        File logFile = new File(EVIDENCE_LOG_FILE);
        if (!logFile.exists()) return records;

        try (BufferedReader reader = new BufferedReader(new FileReader(EVIDENCE_LOG_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length == 6 && parts[0].equals(caseId)) {
                        records.add(parts);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("  Warning: Could not read evidence log.");
        }
        return records;
    }

    private void removeEvidenceLogEntry(String caseId, String fileName) {
        File logFile = new File(EVIDENCE_LOG_FILE);
        if (!logFile.exists()) return;

        List<String> remainingLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(EVIDENCE_LOG_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Keep lines that do NOT match the deleted entry
                if (!line.startsWith(caseId + "|" + fileName + "|")) {
                    remainingLines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("  Warning: Could not read evidence log for cleanup.");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(EVIDENCE_LOG_FILE))) {
            for (String line : remainingLines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("  Warning: Could not update evidence log after deletion.");
        }
    }

    // ==================== STATIC HELPER for Main.java ====================

    /**
     * Print supported file types — call this in help menus.
     */
    public static void printSupportedFormats() {
        System.out.println("  Supported file types:");
        System.out.println("    Images : jpg, jpeg, png, gif, bmp");
        System.out.println("    Videos : mp4, avi, mov, mkv, wmv");
        System.out.println("  Maximum file size: 100 MB");
    }
}
