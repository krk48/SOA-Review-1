package com.resolvenow.assignment.repository;

import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    Optional<Assignment> findByComplaintId(Long complaintId);

    List<Assignment> findByDepartment(Department department);
}
