package com.resolvenow.assignment.service;

import com.resolvenow.assignment.client.NotificationClient;
import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.dto.AssignmentUpdateRequest;
import com.resolvenow.assignment.dto.NotificationRequest;
import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.entity.AssignmentStatus;
import com.resolvenow.assignment.repository.AssignmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AssignmentService {

    private static final Logger logger = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final NotificationClient notificationClient;

    @Autowired
    public AssignmentService(AssignmentRepository assignmentRepository, NotificationClient notificationClient) {
        this.assignmentRepository = assignmentRepository;
        this.notificationClient = notificationClient;
    }

    @Transactional
    public Assignment createAssignment(AssignmentRequest request) {
        // Check if an assignment already exists for this complaint
        Optional<Assignment> existing = assignmentRepository.findByComplaintId(request.getComplaintId());
        if (existing.isPresent()) {
            Assignment assign = existing.get();
            assign.setDepartment(request.getDepartment());
            if (request.getAssignedTo() != null && !request.getAssignedTo().isBlank()) {
                assign.setAssignedTo(request.getAssignedTo());
            }
            if (request.getNotes() != null) {
                assign.setNotes(request.getNotes());
            }
            Assignment updated = assignmentRepository.save(assign);
            notifyUser(updated.getUserId(), updated.getComplaintId(),
                    "Complaint #" + updated.getComplaintId() + " reassigned to " + updated.getDepartment() + " Department.",
                    "ASSIGNED");
            return updated;
        }

        Assignment assignment = new Assignment(
                request.getComplaintId(),
                request.getUserId(),
                request.getDepartment(),
                request.getAssignedTo(),
                request.getNotes()
        );

        Assignment saved = assignmentRepository.save(assignment);
        logger.info("Assignment [ID: {}] created for Complaint [{}] to Department [{}]",
                saved.getId(), saved.getComplaintId(), saved.getDepartment());

        // Notify customer through Notification Service via OpenFeign
        notifyUser(saved.getUserId(), saved.getComplaintId(),
                "Your complaint #" + saved.getComplaintId() + " has been assigned to " + saved.getDepartment() + " Department.",
                "ASSIGNED");

        return saved;
    }

    public Optional<Assignment> getAssignmentById(Long id) {
        return assignmentRepository.findById(id);
    }

    public Optional<Assignment> getAssignmentByComplaintId(Long complaintId) {
        return assignmentRepository.findByComplaintId(complaintId);
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    @Transactional
    public Assignment updateAssignment(Long id, AssignmentUpdateRequest updateRequest) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found with id: " + id));

        if (updateRequest.getStatus() != null) {
            assignment.setStatus(updateRequest.getStatus());
        }
        if (updateRequest.getAssignedTo() != null && !updateRequest.getAssignedTo().isBlank()) {
            assignment.setAssignedTo(updateRequest.getAssignedTo());
        }
        if (updateRequest.getNotes() != null) {
            assignment.setNotes(updateRequest.getNotes());
        }

        Assignment updated = assignmentRepository.save(assignment);
        logger.info("Assignment [ID: {}] updated to Status [{}] - Assignee [{}]",
                updated.getId(), updated.getStatus(), updated.getAssignedTo());

        // Trigger notification for assignment status update
        String notifType = updated.getStatus() == AssignmentStatus.COMPLETED ? "RESOLVED" : "STATUS_UPDATED";
        notifyUser(updated.getUserId(), updated.getComplaintId(),
                "Assignment update for Complaint #" + updated.getComplaintId() + ": Status is now " + updated.getStatus(),
                notifType);

        return updated;
    }

    private void notifyUser(Long userId, Long complaintId, String message, String type) {
        try {
            notificationClient.createNotification(new NotificationRequest(userId, complaintId, message, type));
            logger.info("Successfully notified User [{}] via Notification Service", userId);
        } catch (Exception e) {
            logger.warn("Could not dispatch notification to user [{}]: {}", userId, e.getMessage());
        }
    }
}
