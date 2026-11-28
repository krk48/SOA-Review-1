package com.resolvenow.assignment.dto;

import com.resolvenow.assignment.entity.Department;
import jakarta.validation.constraints.NotNull;

public class AssignmentRequest {

    @NotNull(message = "complaintId is required")
    private Long complaintId;

    @NotNull(message = "userId is required")
    private Long userId;

    @NotNull(message = "department is required")
    private Department department;

    private String assignedTo;
    private String notes;

    public AssignmentRequest() {
    }

    public AssignmentRequest(Long complaintId, Long userId, Department department, String assignedTo, String notes) {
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

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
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
