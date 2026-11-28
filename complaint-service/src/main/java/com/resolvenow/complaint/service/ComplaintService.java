
package com.resolvenow.complaint.service;

import com.resolvenow.complaint.client.AssignmentClient;
import com.resolvenow.complaint.dto.AssignmentRequest;
import com.resolvenow.complaint.dto.CreateComplaintRequest;
import com.resolvenow.complaint.dto.UpdateStatusRequest;
import com.resolvenow.complaint.entity.Complaint;
import com.resolvenow.complaint.entity.ComplaintCategory;
import com.resolvenow.complaint.entity.ComplaintStatus;
import com.resolvenow.complaint.repository.ComplaintRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ComplaintService {

    private static final Logger logger =
            LoggerFactory.getLogger(ComplaintService.class);

    private final ComplaintRepository complaintRepository;
    private final AssignmentClient assignmentClient;

    @Autowired
    public ComplaintService(
            ComplaintRepository complaintRepository,
            AssignmentClient assignmentClient) {

        this.complaintRepository = complaintRepository;
        this.assignmentClient = assignmentClient;
    }

    // CREATE COMPLAINT
    @Transactional
    public Complaint createComplaint(CreateComplaintRequest request) {

        Complaint complaint = new Complaint(
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getPriority(),
                request.getUserId()
        );

        String targetDepartment = resolveDepartment(request.getCategory());
        complaint.setAssignedDepartment(targetDepartment);

        Complaint saved = complaintRepository.save(complaint);

        logger.info("Complaint created [ID: {}] for User [{}] - Category: {}",
                saved.getId(), saved.getUserId(), saved.getCategory());

        // Automatically communicate with Assignment Service
        try {
            AssignmentRequest assignmentRequest = new AssignmentRequest(
                    saved.getId(),
                    saved.getUserId(),
                    targetDepartment,
                    targetDepartment + " Support Team",
                    "Auto-assigned upon complaint registration"
            );

            assignmentClient.createAssignment(assignmentRequest);

            saved.setStatus(ComplaintStatus.ASSIGNED);
            saved = complaintRepository.save(saved);

            logger.info("Complaint [ID: {}] assigned to [{}] via Assignment Service",
                    saved.getId(), targetDepartment);

        } catch (Exception e) {
            logger.warn("Could not reach Assignment Service for complaint [{}]: {}",
                    saved.getId(), e.getMessage());
        }

        return saved;
    }

    // GET COMPLAINT BY ID
    public Optional<Complaint> getComplaintById(Long id) {
        return complaintRepository.findById(id);
    }

    // GET COMPLAINTS BY USER
    public List<Complaint> getComplaintsByUser(Long userId) {
        return complaintRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // GET ALL COMPLAINTS
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    // UPDATE COMPLAINT STATUS
    @Transactional
    public Complaint updateComplaintStatus(
            Long id, UpdateStatusRequest request) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Complaint not found with id: " + id));

        complaint.setStatus(request.getStatus());
        complaint.setUpdatedAt(LocalDateTime.now());

        Complaint updated = complaintRepository.save(complaint);

        logger.info("Complaint [ID: {}] status updated to [{}]",
                updated.getId(), updated.getStatus());

        return updated;
    }

    // DELETE COMPLAINT
    @Transactional
    public void deleteComplaint(Long id) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Complaint not found with id: " + id));

        complaintRepository.delete(complaint);

        logger.info("Complaint [ID: {}] deleted successfully", id);
    }

    // RESOLVE DEPARTMENT
    private String resolveDepartment(ComplaintCategory category) {

        switch (category) {
            case IT:
                return "IT";

            case BILLING:
                return "BILLING";

            case NETWORK:
                return "NETWORK";

            case TECHNICAL:
                return "TECHNICAL";

            case CUSTOMER_SUPPORT:
            case OTHER:
            default:
                return "CUSTOMER_SUPPORT";
        }
    }
}
