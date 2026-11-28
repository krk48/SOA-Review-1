package com.resolvenow.complaint.dto;

import com.resolvenow.complaint.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateStatusRequest {

    @NotNull(message = "Status is required")
    private ComplaintStatus status;

    private String notes;

    public UpdateStatusRequest() {
    }

    public UpdateStatusRequest(ComplaintStatus status, String notes) {
        this.status = status;
        this.notes = notes;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
