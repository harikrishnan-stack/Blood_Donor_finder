package com.blooddonorfinder.model;

/**
 * Abstract base class representing a blood request submitted by a user.
 */
public abstract class BloodRequest {

    private String requestId;
    private String patientName;
    private String requiredBloodGroup;
    private String hospitalName;
    private String city;
    private String contactNumber;
    private int unitsRequired;
    private String status;
    private String requestedByPhone;

    protected BloodRequest(String requestId, String patientName, String requiredBloodGroup,
                           String hospitalName, String city, String contactNumber,
                           int unitsRequired, String status, String requestedByPhone) {
        this.requestId = requestId;
        this.patientName = patientName;
        this.requiredBloodGroup = requiredBloodGroup;
        this.hospitalName = hospitalName;
        this.city = city;
        this.contactNumber = contactNumber;
        this.unitsRequired = unitsRequired;
        this.status = status;
        this.requestedByPhone = requestedByPhone;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getRequiredBloodGroup() {
        return requiredBloodGroup;
    }

    public void setRequiredBloodGroup(String requiredBloodGroup) {
        this.requiredBloodGroup = requiredBloodGroup;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public int getUnitsRequired() {
        return unitsRequired;
    }

    public void setUnitsRequired(int unitsRequired) {
        this.unitsRequired = unitsRequired;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestedByPhone() {
        return requestedByPhone;
    }

    public void setRequestedByPhone(String requestedByPhone) {
        this.requestedByPhone = requestedByPhone;
    }

    /**
     * Returns the request category label (overridden by concrete subclasses).
     */
    public abstract String getRequestType();
}
