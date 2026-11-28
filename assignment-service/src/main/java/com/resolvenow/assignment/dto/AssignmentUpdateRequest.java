package com.resolvenow.assignment.dto;

import com.resolvenow.assignment.entity.AssignmentStatus;

public class AssignmentUpdateRequest {

    private AssignmentStatus status;
    private String assignedTo;
    private String notes;

    public AssignmentUpdateRequest() {
    }

    public AssignmentUpdateRequest(AssignmentStatus status, String assignedTo, String notes) {
        this.status = status;
        this.assignedTo = assignedTo;
        this.notes = notes;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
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
