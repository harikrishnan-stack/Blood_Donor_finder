package com.blooddonorfinder.model;

/**
 * Concrete blood donation request submitted for a patient at a hospital.
 */
public class DonationRequest extends BloodRequest {

    private String createdDate;

    public DonationRequest(String requestId, String patientName, String requiredBloodGroup,
                           String hospitalName, String city, String contactNumber,
                           int unitsRequired, String status, String requestedByPhone,
                           String createdDate) {
        super(requestId, patientName, requiredBloodGroup, hospitalName, city,
              contactNumber, unitsRequired, status, requestedByPhone);
        this.createdDate = createdDate;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public String getRequestType() {
        return "Standard Blood Request";
    }
}
