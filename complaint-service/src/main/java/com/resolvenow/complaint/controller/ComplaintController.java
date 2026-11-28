
package com.resolvenow.complaint.controller;

import com.resolvenow.complaint.dto.ApiResponse;
import com.resolvenow.complaint.dto.CreateComplaintRequest;
import com.resolvenow.complaint.dto.UpdateStatusRequest;
import com.resolvenow.complaint.entity.Complaint;
import com.resolvenow.complaint.service.ComplaintService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    @Value("${server.port}")
    private String serverPort;

    @Autowired
    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<ApiResponse<Complaint>> createComplaint(
            @Valid @RequestBody CreateComplaintRequest request) {

        Complaint created = complaintService.createComplaint(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Complaint created (Handled by port: " + serverPort + ")",
                        created));
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Complaint>> getComplaintById(
            @PathVariable Long id) {

        return complaintService.getComplaintById(id)
                .map(complaint -> ResponseEntity.ok(ApiResponse.success(
                        "Complaint found (Instance port: " + serverPort + ")",
                        complaint)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(
                                "Complaint not found with id: " + id)));
    }

    // READ BY USER
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Complaint>>> getComplaintsByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(ApiResponse.success(
                "Complaints retrieved for user (Instance port: " + serverPort + ")",
                complaintService.getComplaintsByUser(userId)));
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<ApiResponse<List<Complaint>>> getAllComplaints() {

        return ResponseEntity.ok(ApiResponse.success(
                "Complaints retrieved (Instance port: " + serverPort + ")",
                complaintService.getAllComplaints()));
    }

    // UPDATE
    @PutMapping({"/{id}", "/{id}/status"})
    public ResponseEntity<ApiResponse<Complaint>> updateComplaintStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {

        try {
            Complaint updated =
                    complaintService.updateComplaintStatus(id, request);

            return ResponseEntity.ok(ApiResponse.success(
                    "Complaint status updated (Instance port: " + serverPort + ")",
                    updated));

        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(ex.getMessage()));
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteComplaint(
            @PathVariable Long id) {

        try {
            complaintService.deleteComplaint(id);

            return ResponseEntity.ok(ApiResponse.success(
                    "Complaint deleted successfully (Instance port: "
                            + serverPort + ")"));

        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(ex.getMessage()));
        }
    }

    // INSTANCE INFORMATION
    @GetMapping("/instance-info")
    public ResponseEntity<ApiResponse<String>> getInstanceInfo() {

        return ResponseEntity.ok(ApiResponse.success(
                "Handled by Complaint Service on port: " + serverPort));
    }
}
