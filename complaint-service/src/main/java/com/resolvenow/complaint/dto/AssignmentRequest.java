package com.resolvenow.complaint.dto;

public class AssignmentRequest {

    private Long complaintId;
    private Long userId;
    private String department;
    private String assignedTo;
    private String notes;

    public AssignmentRequest() {
    }

    public AssignmentRequest(Long complaintId, Long userId, String department, String assignedTo, String notes) {
        this.complaintId = complaintId;
        this.userId = userId;
        this.department = department;
        this.assignedTo = assignedTo;
        this.notes = notes;
    }

    public Long getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Long complaintId) {
        this.complaintId = complaintId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
