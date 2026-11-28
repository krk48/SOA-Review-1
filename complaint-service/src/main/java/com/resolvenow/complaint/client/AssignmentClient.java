package com.resolvenow.complaint.client;

import com.resolvenow.complaint.dto.AssignmentRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "assignment-service", configuration = FeignAuthConfig.class)
public interface AssignmentClient {

    @PostMapping("/api/assignments")
    Object createAssignment(@RequestBody AssignmentRequest request);
}
