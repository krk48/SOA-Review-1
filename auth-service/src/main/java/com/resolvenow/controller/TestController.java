package com.resolvenow.controller;

import com.resolvenow.dto.ApiResponse;
import com.resolvenow.security.UserDetailsImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/public")
    public ResponseEntity<?> getPublicContent() {
        return ResponseEntity.ok(ApiResponse.success(
                "Public Content: ResolveNow API is active and publicly accessible without authentication."
        ));
    }

    @GetMapping("/user")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('STAFF') or hasRole('ADMIN')")
    public ResponseEntity<?> getUserContent(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", userDetails.getId());
        data.put("name", userDetails.getName());
        data.put("email", userDetails.getEmail());
        data.put("authorities", userDetails.getAuthorities());

        return ResponseEntity.ok(ApiResponse.success(
                "Authenticated User Content: Accessible by any logged-in role.",
                data
        ));
    }

    @GetMapping("/customer")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    public ResponseEntity<?> getCustomerContent(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Map<String, Object> data = new HashMap<>();
        data.put("access", "CUSTOMER_PORTAL");
        data.put("user", userDetails.getName());
        data.put("email", userDetails.getEmail());

        return ResponseEntity.ok(ApiResponse.success(
                "Customer Portal Content: Accessible by CUSTOMER and ADMIN roles.",
                data
        ));
    }

    @GetMapping("/staff")
    @PreAuthorize("hasRole('STAFF') or hasRole('ADMIN')")
    public ResponseEntity<?> getStaffContent(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Map<String, Object> data = new HashMap<>();
        data.put("access", "STAFF_DESK");
        data.put("user", userDetails.getName());
        data.put("email", userDetails.getEmail());

        return ResponseEntity.ok(ApiResponse.success(
                "Staff Service Desk Content: Accessible by STAFF and ADMIN roles.",
                data
        ));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAdminContent(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        Map<String, Object> data = new HashMap<>();
        data.put("access", "ADMIN_CONSOLE");
        data.put("user", userDetails.getName());
        data.put("email", userDetails.getEmail());

        return ResponseEntity.ok(ApiResponse.success(
                "Admin Management Console: Strictly accessible only by ADMIN role.",
                data
        ));
    }
}
