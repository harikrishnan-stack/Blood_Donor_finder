package com.blooddonorfinder.service;

import com.blooddonorfinder.exception.DonorNotFoundException;
import com.blooddonorfinder.exception.InvalidInputException;
import com.blooddonorfinder.model.BloodRequest;
import com.blooddonorfinder.model.DonationRequest;
import com.blooddonorfinder.model.Manageable;
import com.blooddonorfinder.util.FileManager;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages blood request submission, status updates, cancellation, and persistence.
 */
public class RequestService implements Manageable<BloodRequest> {

    public static final String[] REQUEST_STATUSES = {
            "Pending", "Approved", "Fulfilled", "Cancelled"
    };

    private static final Set<String> VALID_BLOOD_GROUPS =
            new HashSet<>(Arrays.asList(DonorService.BLOOD_GROUPS));
    private static final Set<String> VALID_STATUSES =
            new HashSet<>(Arrays.asList(REQUEST_STATUSES));

    private final ArrayList<BloodRequest> requestList = new ArrayList<>();
    private final HashMap<String, BloodRequest> requestMap = new HashMap<>();
    private final FileManager fileManager;
    private int nextIdCounter = 1001;

    public RequestService(FileManager fileManager) {
        this.fileManager = fileManager;
        loadFromFile();
    }

    public synchronized void loadFromFile() {
        requestList.clear();
        requestMap.clear();
        try {
            List<BloodRequest> loaded = fileManager.loadRequests();
            for (BloodRequest req : loaded) {
                requestList.add(req);
                requestMap.put(req.getRequestId().toUpperCase(), req);
                updateIdCounter(req.getRequestId());
            }
        } catch (IOException ex) {
            System.err.println("Error loading requests: " + ex.getMessage());
        }
    }

    private void updateIdCounter(String requestId) {
        if (requestId != null && requestId.toUpperCase().startsWith("REQ-")) {
            try {
                int num = Integer.parseInt(requestId.substring(4).trim());
                if (num >= nextIdCounter) {
                    nextIdCounter = num + 1;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public synchronized String generateNextRequestId() {
        while (requestMap.containsKey(("REQ-" + nextIdCounter).toUpperCase())) {
            nextIdCounter++;
        }
        return "REQ-" + nextIdCounter;
    }

    public synchronized BloodRequest createRequest(String patientName, String bloodGroup,
                                                   String hospitalName, String city,
                                                   String contactNumber, String unitsText,
                                                   String requestedByPhone) throws InvalidInputException {
        int units = parseAndValidateUnits(unitsText);
        validateRequestFields(patientName, bloodGroup, hospitalName, city, contactNumber, units);

        String requestId = generateNextRequestId();
        String today = LocalDate.now().toString();
        String ownerPhone = (requestedByPhone == null || requestedByPhone.trim().isEmpty())
                ? contactNumber.trim()
                : requestedByPhone.trim();

        DonationRequest request = new DonationRequest(
                requestId,
                patientName.trim(),
                bloodGroup.trim().toUpperCase(),
                hospitalName.trim(),
                city.trim(),
                contactNumber.trim(),
                units,
                "Pending",
                ownerPhone,
                today
        );
        add(request);
        return request;
    }

    @Override
    public synchronized void add(BloodRequest item) throws InvalidInputException {
        if (item == null) {
            throw new InvalidInputException("Blood request cannot be null.");
        }
        validateRequestFields(
                item.getPatientName(),
                item.getRequiredBloodGroup(),
                item.getHospitalName(),
                item.getCity(),
                item.getContactNumber(),
                item.getUnitsRequired()
        );
        if (requestMap.containsKey(item.getRequestId().toUpperCase())) {
            throw new InvalidInputException("Duplicate Request ID: " + item.getRequestId());
        }
        requestList.add(item);
        requestMap.put(item.getRequestId().toUpperCase(), item);
        updateIdCounter(item.getRequestId());
        saveToFile();
    }

    @Override
    public synchronized void update(BloodRequest item)
            throws InvalidInputException, DonorNotFoundException {
        if (item == null || item.getRequestId() == null) {
            throw new InvalidInputException("Invalid blood request.");
        }
        BloodRequest existing = findById(item.getRequestId());
        validateRequestFields(
                item.getPatientName(),
                item.getRequiredBloodGroup(),
                item.getHospitalName(),
                item.getCity(),
                item.getContactNumber(),
                item.getUnitsRequired()
        );
        existing.setPatientName(item.getPatientName().trim());
        existing.setRequiredBloodGroup(item.getRequiredBloodGroup().trim().toUpperCase());
        existing.setHospitalName(item.getHospitalName().trim());
        existing.setCity(item.getCity().trim());
        existing.setContactNumber(item.getContactNumber().trim());
        existing.setUnitsRequired(item.getUnitsRequired());
        existing.setStatus(item.getStatus());
        saveToFile();
    }

    public synchronized void updateRequestStatus(String requestId, String newStatus)
            throws InvalidInputException, DonorNotFoundException {
        if (newStatus == null || !VALID_STATUSES.contains(newStatus.trim())) {
            throw new InvalidInputException("Invalid request status: " + newStatus);
        }
        BloodRequest req = findById(requestId);
        req.setStatus(newStatus.trim());
        saveToFile();
    }

    public synchronized void cancelRequest(String requestId)
            throws InvalidInputException, DonorNotFoundException {
        BloodRequest req = findById(requestId);
        if ("Cancelled".equalsIgnoreCase(req.getStatus())) {
            throw new InvalidInputException("Request " + req.getRequestId() + " is already cancelled.");
        }
        if ("Fulfilled".equalsIgnoreCase(req.getStatus())) {
            throw new InvalidInputException("Fulfilled requests cannot be cancelled.");
        }
        req.setStatus("Cancelled");
        saveToFile();
    }

    @Override
    public synchronized void delete(String requestId) throws DonorNotFoundException {
        BloodRequest req = findById(requestId);
        requestMap.remove(req.getRequestId().toUpperCase());
        requestList.remove(req);
        saveToFile();
    }

    @Override
    public synchronized BloodRequest findById(String requestId) throws DonorNotFoundException {
        if (requestId == null || requestId.trim().isEmpty()) {
            throw new DonorNotFoundException("Request ID cannot be empty.");
        }
        BloodRequest req = requestMap.get(requestId.trim().toUpperCase());
        if (req == null) {
            throw new DonorNotFoundException("No blood request found with ID: " + requestId.trim());
        }
        return req;
    }

    @Override
    public synchronized List<BloodRequest> getAll() {
        return new ArrayList<>(requestList);
    }

    public synchronized List<BloodRequest> getRequestsByUserPhone(String userPhone) {
        if (userPhone == null || userPhone.trim().isEmpty()) {
            return getAll();
        }
        String phone = userPhone.trim();
        List<BloodRequest> result = new ArrayList<>();
        for (BloodRequest req : requestList) {
            if (phone.equals(req.getRequestedByPhone()) || phone.equals(req.getContactNumber())) {
                result.add(req);
            }
        }
        return result;
    }

    public synchronized void saveToFile() {
        try {
            fileManager.saveRequests(requestList);
        } catch (IOException ex) {
            throw new RuntimeException("Unable to save blood requests: " + ex.getMessage(), ex);
        }
    }

    public static int parseAndValidateUnits(String unitsText) throws InvalidInputException {
        if (unitsText == null || unitsText.trim().isEmpty()) {
            throw new InvalidInputException("Required blood units is mandatory.");
        }
        try {
            int units = Integer.parseInt(unitsText.trim());
            if (units < 1 || units > 20) {
                throw new InvalidInputException("Required blood units must be between 1 and 20.");
            }
            return units;
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Required blood units must be a valid whole number.", ex);
        }
    }

    public static void validateRequestFields(String patientName, String bloodGroup,
                                             String hospitalName, String city,
                                             String contactNumber, int units) throws InvalidInputException {
        DonorService.validateName(patientName, "Patient name");
        if (bloodGroup == null || !VALID_BLOOD_GROUPS.contains(bloodGroup.trim().toUpperCase())) {
            throw new InvalidInputException("Please select a valid required blood group.");
        }
        if (hospitalName == null || hospitalName.trim().length() < 2) {
            throw new InvalidInputException("Hospital name must contain at least 2 characters.");
        }
        if (city == null || city.trim().length() < 2) {
            throw new InvalidInputException("City must contain at least 2 characters.");
        }
        DonorService.validatePhone(contactNumber, "Contact number");
        if (units < 1 || units > 20) {
            throw new InvalidInputException("Required blood units must be between 1 and 20.");
        }
    }
}
