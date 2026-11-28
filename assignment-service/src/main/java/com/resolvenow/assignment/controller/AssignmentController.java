package com.resolvenow.assignment.controller;

import com.resolvenow.assignment.dto.ApiResponse;
import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.dto.AssignmentUpdateRequest;
import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    @Value("${server.port}")
    private String serverPort;

    @Autowired
    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Assignment>> createAssignment(@Valid @RequestBody AssignmentRequest request) {
        Assignment created = assignmentService.createAssignment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Assignment created (Handled by port: " + serverPort + ")", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Assignment>> getAssignmentById(@PathVariable Long id) {
        return assignmentService.getAssignmentById(id)
                .map(a -> ResponseEntity.ok(ApiResponse.success("Assignment found (Instance port: " + serverPort + ")", a)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Assignment not found with id: " + id)));
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<Assignment>> getAssignmentByComplaintId(@PathVariable Long complaintId) {
        return assignmentService.getAssignmentByComplaintId(complaintId)
                .map(a -> ResponseEntity.ok(ApiResponse.success("Assignment found (Instance port: " + serverPort + ")", a)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("No assignment found for complaint id: " + complaintId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Assignment>>> getAllAssignments() {
        List<Assignment> list = assignmentService.getAllAssignments();
        return ResponseEntity.ok(ApiResponse.success("Assignments retrieved (Instance port: " + serverPort + ")", list));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Assignment>> updateAssignment(@PathVariable Long id,
                                                                   @RequestBody AssignmentUpdateRequest request) {
        try {
            Assignment updated = assignmentService.updateAssignment(id, request);
            return ResponseEntity.ok(ApiResponse.success("Assignment updated (Instance port: " + serverPort + ")", updated));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/instance-info")
    public ResponseEntity<ApiResponse<String>> getInstanceInfo() {
        return ResponseEntity.ok(ApiResponse.success("Handled by Assignment Service on port: " + serverPort));
    }
}
