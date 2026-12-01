package com.blooddonorfinder.util;

import com.blooddonorfinder.model.BloodRequest;
import com.blooddonorfinder.model.DonationRequest;
import com.blooddonorfinder.model.Donor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles CSV persistence for donors, blood requests, and user logins.
 */
public class FileManager {

    private static final String DONOR_HEADER =
            "donorId,fullName,age,gender,bloodGroup,phoneNumber,city,available";
    private static final String REQUEST_HEADER =
            "requestId,patientName,requiredBloodGroup,hospitalName,city,contactNumber,unitsRequired,status,requestedByPhone,createdDate";
    private static final String USER_HEADER = "name,phoneNumber,lastLogin";

    private final File donorsFile;
    private final File requestsFile;
    private final File usersFile;

    public FileManager() {
        this("data/donors.txt", "data/requests.txt", "data/users.txt");
    }

    public FileManager(String donorsPath, String requestsPath, String usersPath) {
        this.donorsFile = new File(donorsPath);
        this.requestsFile = new File(requestsPath);
        this.usersFile = new File(usersPath);
        ensureFilesExist();
    }

    public synchronized void ensureFilesExist() {
        createFileWithHeaderIfMissing(donorsFile, DONOR_HEADER);
        createFileWithHeaderIfMissing(requestsFile, REQUEST_HEADER);
        createFileWithHeaderIfMissing(usersFile, USER_HEADER);
    }

    private void createFileWithHeaderIfMissing(File file, String header) {
        BufferedWriter writer = null;
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!file.exists()) {
                if (file.createNewFile()) {
                    writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8));
                    writer.write(header);
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            System.err.println("Failed to initialize file " + file.getPath() + ": " + ex.getMessage());
        } finally {
            closeQuietly(writer);
        }
    }

    public synchronized List<Donor> loadDonors() throws IOException {
        ensureFilesExist();
        List<Donor> donors = new ArrayList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(donorsFile, StandardCharsets.UTF_8));
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (firstLine && line.startsWith("donorId,")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;
                List<String> fields = parseCsvLine(line);
                if (fields.size() < 8) {
                    continue;
                }
                try {
                    String donorId = fields.get(0).trim();
                    String fullName = fields.get(1).trim();
                    int age = Integer.parseInt(fields.get(2).trim());
                    String gender = fields.get(3).trim();
                    String bloodGroup = fields.get(4).trim();
                    String phone = fields.get(5).trim();
                    String city = fields.get(6).trim();
                    String availText = fields.get(7).trim();
                    boolean available = "Available".equalsIgnoreCase(availText)
                            || "true".equalsIgnoreCase(availText);
                    donors.add(new Donor(donorId, fullName, age, gender, bloodGroup, phone, city, available));
                } catch (NumberFormatException ignored) {
                    // Skip malformed numeric row rather than crashing startup
                }
            }
        } finally {
            closeQuietly(reader);
        }
        return donors;
    }

    public synchronized void saveDonors(List<Donor> donors) throws IOException {
        ensureFilesExist();
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(donorsFile, StandardCharsets.UTF_8, false));
            writer.write(DONOR_HEADER);
            writer.newLine();
            for (Donor donor : donors) {
                writer.write(formatCsvRow(
                        donor.getId(),
                        donor.getName(),
                        String.valueOf(donor.getAge()),
                        donor.getGender(),
                        donor.getBloodGroup(),
                        donor.getPhoneNumber(),
                        donor.getCity(),
                        donor.getAvailabilityText()
                ));
                writer.newLine();
            }
        } finally {
            closeQuietly(writer);
        }
    }

    public synchronized List<BloodRequest> loadRequests() throws IOException {
        ensureFilesExist();
        List<BloodRequest> requests = new ArrayList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(requestsFile, StandardCharsets.UTF_8));
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (firstLine && line.startsWith("requestId,")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;
                List<String> fields = parseCsvLine(line);
                if (fields.size() < 8) {
                    continue;
                }
                try {
                    String requestId = fields.get(0).trim();
                    String patientName = fields.get(1).trim();
                    String bloodGroup = fields.get(2).trim();
                    String hospital = fields.get(3).trim();
                    String city = fields.get(4).trim();
                    String contact = fields.get(5).trim();
                    int units = Integer.parseInt(fields.get(6).trim());
                    String status = fields.get(7).trim();
                    String requestedBy = fields.size() > 8 ? fields.get(8).trim() : contact;
                    String createdDate = fields.size() > 9 ? fields.get(9).trim() : "";
                    requests.add(new DonationRequest(
                            requestId, patientName, bloodGroup, hospital, city,
                            contact, units, status, requestedBy, createdDate
                    ));
                } catch (NumberFormatException ignored) {
                    // Skip malformed numeric row
                }
            }
        } finally {
            closeQuietly(reader);
        }
        return requests;
    }

    public synchronized void saveRequests(List<BloodRequest> requests) throws IOException {
        ensureFilesExist();
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(requestsFile, StandardCharsets.UTF_8, false));
            writer.write(REQUEST_HEADER);
            writer.newLine();
            for (BloodRequest req : requests) {
                String createdDate = (req instanceof DonationRequest)
                        ? ((DonationRequest) req).getCreatedDate()
                        : "";
                writer.write(formatCsvRow(
                        req.getRequestId(),
                        req.getPatientName(),
                        req.getRequiredBloodGroup(),
                        req.getHospitalName(),
                        req.getCity(),
                        req.getContactNumber(),
                        String.valueOf(req.getUnitsRequired()),
                        req.getStatus(),
                        req.getRequestedByPhone(),
                        createdDate
                ));
                writer.newLine();
            }
        } finally {
            closeQuietly(writer);
        }
    }

    public synchronized void recordUserLogin(String name, String phone, String date) throws IOException {
        ensureFilesExist();
        List<String[]> existing = new ArrayList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(usersFile, StandardCharsets.UTF_8));
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (firstLine && line.startsWith("name,")) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;
                List<String> fields = parseCsvLine(line);
                if (fields.size() >= 2 && !fields.get(1).trim().equals(phone.trim())) {
                    existing.add(new String[]{
                            fields.get(0).trim(),
                            fields.get(1).trim(),
                            fields.size() > 2 ? fields.get(2).trim() : ""
                    });
                }
            }
        } finally {
            closeQuietly(reader);
        }

        existing.add(new String[]{name.trim(), phone.trim(), date});

        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(usersFile, StandardCharsets.UTF_8, false));
            writer.write(USER_HEADER);
            writer.newLine();
            for (String[] row : existing) {
                writer.write(formatCsvRow(row[0], row[1], row[2]));
                writer.newLine();
            }
        } finally {
            closeQuietly(writer);
        }
    }

    public static String formatCsvRow(String... values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(values[i] == null ? "" : values[i]));
        }
        return sb.toString();
    }

    public static String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private void closeQuietly(BufferedReader reader) {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void closeQuietly(BufferedWriter writer) {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException ignored) {
            }
        }
    }
}
