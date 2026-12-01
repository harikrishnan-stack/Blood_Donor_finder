package com.blooddonorfinder.service;

import com.blooddonorfinder.exception.DonorNotFoundException;
import com.blooddonorfinder.exception.InvalidInputException;
import com.blooddonorfinder.model.Donor;
import com.blooddonorfinder.model.Manageable;
import com.blooddonorfinder.util.FileManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages donor registration, search, profile updates, deletion, and persistence.
 */
public class DonorService implements Manageable<Donor> {

    public static final String[] BLOOD_GROUPS = {
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    };

    private static final Set<String> VALID_BLOOD_GROUPS =
            new HashSet<>(Arrays.asList(BLOOD_GROUPS));
    private static final Set<String> VALID_GENDERS =
            new HashSet<>(Arrays.asList("Male", "Female", "Other"));

    private final ArrayList<Donor> donorList = new ArrayList<>();
    private final HashMap<String, Donor> donorMap = new HashMap<>();
    private final FileManager fileManager;
    private int nextIdCounter = 1001;

    public DonorService(FileManager fileManager) {
        this.fileManager = fileManager;
        loadFromFile();
    }

    public synchronized void loadFromFile() {
        donorList.clear();
        donorMap.clear();
        try {
            List<Donor> loaded = fileManager.loadDonors();
            for (Donor donor : loaded) {
                donorList.add(donor);
                donorMap.put(donor.getId().toUpperCase(), donor);
                updateIdCounter(donor.getId());
            }
        } catch (IOException ex) {
            System.err.println("Error loading donors: " + ex.getMessage());
        }
    }

    private void updateIdCounter(String donorId) {
        if (donorId != null && donorId.toUpperCase().startsWith("DNR-")) {
            try {
                int num = Integer.parseInt(donorId.substring(4).trim());
                if (num >= nextIdCounter) {
                    nextIdCounter = num + 1;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public synchronized String generateNextDonorId() {
        while (donorMap.containsKey(("DNR-" + nextIdCounter).toUpperCase())) {
            nextIdCounter++;
        }
        return "DNR-" + nextIdCounter;
    }

    public Donor registerDonor(String fullName, String ageText, String gender,
                               String bloodGroup, String phoneNumber, String city,
                               boolean available) throws InvalidInputException {
        int age = parseAndValidateAge(ageText);
        validateDonorFields(fullName, age, gender, bloodGroup, phoneNumber, city);

        synchronized (this) {
            ensureNoDuplicatePhone(phoneNumber.trim(), null);
            String donorId = generateNextDonorId();
            Donor donor = new Donor(
                    donorId,
                    fullName.trim(),
                    age,
                    gender.trim(),
                    bloodGroup.trim().toUpperCase(),
                    phoneNumber.trim(),
                    city.trim(),
                    available
            );
            add(donor);
            return donor;
        }
    }

    @Override
    public synchronized void add(Donor donor) throws InvalidInputException {
        if (donor == null) {
            throw new InvalidInputException("Donor record cannot be null.");
        }
        validateDonorFields(
                donor.getName(),
                donor.getAge(),
                donor.getGender(),
                donor.getBloodGroup(),
                donor.getPhoneNumber(),
                donor.getCity()
        );
        if (donorMap.containsKey(donor.getId().toUpperCase())) {
            throw new InvalidInputException("Duplicate Donor ID: " + donor.getId());
        }
        ensureNoDuplicatePhone(donor.getPhoneNumber().trim(), null);

        donorList.add(donor);
        donorMap.put(donor.getId().toUpperCase(), donor);
        updateIdCounter(donor.getId());
        saveToFile();
    }

    @Override
    public synchronized void update(Donor updated)
            throws InvalidInputException, DonorNotFoundException {
        if (updated == null || updated.getId() == null) {
            throw new InvalidInputException("Invalid donor record.");
        }
        Donor existing = findById(updated.getId());
        validateDonorFields(
                updated.getName(),
                updated.getAge(),
                updated.getGender(),
                updated.getBloodGroup(),
                updated.getPhoneNumber(),
                updated.getCity()
        );
        ensureNoDuplicatePhone(updated.getPhoneNumber().trim(), existing.getId());

        existing.setName(updated.getName().trim());
        existing.setAge(updated.getAge());
        existing.setGender(updated.getGender().trim());
        existing.setBloodGroup(updated.getBloodGroup().trim().toUpperCase());
        existing.setPhoneNumber(updated.getPhoneNumber().trim());
        existing.setCity(updated.getCity().trim());
        existing.setAvailable(updated.isAvailable());
        saveToFile();
    }

    public synchronized void updateAvailability(String donorId, boolean available)
            throws DonorNotFoundException {
        Donor existing = findById(donorId);
        existing.setAvailable(available);
        saveToFile();
    }

    @Override
    public synchronized void delete(String donorId) throws DonorNotFoundException {
        Donor existing = findById(donorId);
        donorMap.remove(existing.getId().toUpperCase());
        donorList.remove(existing);
        saveToFile();
    }

    @Override
    public synchronized Donor findById(String donorId) throws DonorNotFoundException {
        if (donorId == null || donorId.trim().isEmpty()) {
            throw new DonorNotFoundException("Please enter a valid Donor ID.");
        }
        Donor donor = donorMap.get(donorId.trim().toUpperCase());
        if (donor == null) {
            throw new DonorNotFoundException("No donor found with ID: " + donorId.trim());
        }
        return donor;
    }

    public synchronized Donor findByPhone(String phone) throws DonorNotFoundException {
        if (phone == null || phone.trim().isEmpty()) {
            throw new DonorNotFoundException("Please enter a valid phone number.");
        }
        String target = phone.trim();
        for (Donor donor : donorList) {
            if (donor.getPhoneNumber().equals(target)) {
                return donor;
            }
        }
        throw new DonorNotFoundException("No donor found with phone number: " + target);
    }

    public synchronized Donor findByIdOrPhone(String query) throws DonorNotFoundException {
        if (query == null || query.trim().isEmpty()) {
            throw new DonorNotFoundException("Enter a Donor ID or 10-digit Phone Number.");
        }
        String trimmed = query.trim();
        Donor byId = donorMap.get(trimmed.toUpperCase());
        if (byId != null) {
            return byId;
        }
        for (Donor donor : donorList) {
            if (donor.getPhoneNumber().equals(trimmed)) {
                return donor;
            }
        }
        throw new DonorNotFoundException("No donor found matching: " + trimmed);
    }

    @Override
    public synchronized List<Donor> getAll() {
        return new ArrayList<>(donorList);
    }

    /**
     * Overloaded search: finds available donors matching the specified blood group.
     */
    public synchronized List<Donor> searchDonors(String bloodGroup) {
        return searchDonors(bloodGroup, "", true);
    }

    /**
     * Overloaded search: finds available donors matching blood group and/or city.
     */
    public synchronized List<Donor> searchDonors(String bloodGroup, String city) {
        return searchDonors(bloodGroup, city, true);
    }

    /**
     * Overloaded search: finds donors matching blood group and/or city, optionally filtering by availability.
     */
    public synchronized List<Donor> searchDonors(String bloodGroup, String city, boolean availableOnly) {
        String bgFilter = bloodGroup == null ? "" : bloodGroup.trim();
        String cityFilter = city == null ? "" : city.trim().toLowerCase();
        boolean matchAnyBg = bgFilter.isEmpty() || "All".equalsIgnoreCase(bgFilter);

        List<Donor> matches = new ArrayList<>();
        for (Donor donor : donorList) {
            if (availableOnly && !donor.isAvailable()) {
                continue;
            }
            if (!matchAnyBg && !donor.getBloodGroup().equalsIgnoreCase(bgFilter)) {
                continue;
            }
            if (!cityFilter.isEmpty() && !donor.getCity().toLowerCase().contains(cityFilter)) {
                continue;
            }
            matches.add(donor);
        }
        return matches;
    }

    public synchronized void saveToFile() {
        try {
            fileManager.saveDonors(donorList);
        } catch (IOException ex) {
            throw new RuntimeException("Unable to save donor records: " + ex.getMessage(), ex);
        }
    }

    public static int parseAndValidateAge(String ageText) throws InvalidInputException {
        if (ageText == null || ageText.trim().isEmpty()) {
            throw new InvalidInputException("Age is required.");
        }
        try {
            int age = Integer.parseInt(ageText.trim());
            if (age < 18 || age > 65) {
                throw new InvalidInputException("Donor age must be between 18 and 65 years.");
            }
            return age;
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Age must be a valid whole number.", ex);
        }
    }

    public static void validatePhone(String phone, String label) throws InvalidInputException {
        if (phone == null || !phone.trim().matches("\\d{10}")) {
            throw new InvalidInputException(label + " must be a valid 10-digit number.");
        }
    }

    public static void validateName(String name, String label) throws InvalidInputException {
        if (name == null || name.trim().length() < 2) {
            throw new InvalidInputException(label + " must contain at least 2 characters.");
        }
        if (!name.trim().matches("[a-zA-Z .'-]+")) {
            throw new InvalidInputException(label + " may only contain letters, spaces, dots, or hyphens.");
        }
    }

    public static void validateDonorFields(String fullName, int age, String gender,
                                           String bloodGroup, String phoneNumber,
                                           String city) throws InvalidInputException {
        validateName(fullName, "Full name");
        if (age < 18 || age > 65) {
            throw new InvalidInputException("Donor age must be between 18 and 65 years.");
        }
        if (gender == null || !VALID_GENDERS.contains(gender.trim())) {
            throw new InvalidInputException("Please select a valid gender (Male, Female, or Other).");
        }
        if (bloodGroup == null || !VALID_BLOOD_GROUPS.contains(bloodGroup.trim().toUpperCase())) {
            throw new InvalidInputException("Please select a valid blood group (e.g., A+, O-, AB+).");
        }
        validatePhone(phoneNumber, "Phone number");
        if (city == null || city.trim().length() < 2) {
            throw new InvalidInputException("City must contain at least 2 characters.");
        }
    }

    private void ensureNoDuplicatePhone(String phone, String excludeDonorId) throws InvalidInputException {
        for (Donor existing : donorList) {
            if (existing.getPhoneNumber().equals(phone)) {
                if (excludeDonorId == null || !existing.getId().equalsIgnoreCase(excludeDonorId)) {
                    throw new InvalidInputException(
                            "A donor with phone number " + phone + " is already registered (" + existing.getId() + ")."
                    );
                }
            }
        }
    }
}
