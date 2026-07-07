package com.my_company.keycloak.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.my_company.keycloak.dto.PermissionDto;
import com.my_company.keycloak.security.annotation.AuditAction;
import com.my_company.keycloak.service.PermissionService;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/management/permissions")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @AuditAction("VIEW_PERMISSIONS")
    @PreAuthorize("hasAuthority('permission:read')")
    @GetMapping
    public ResponseEntity<List<PermissionDto>> getAllPermissions() {
        log.info("Permission Administration -> Fetching a complete index directory of system authorization flags.");
        return ResponseEntity.ok(permissionService.getAllPermissions());
    }

    @AuditAction("VIEW_PERMISSIONs")
    @PreAuthorize("hasAuthority('permission:read')")
    @GetMapping("/{name}")
    public ResponseEntity<PermissionDto> getPermissionByName(@PathVariable String name) {
        log.info("Permission Administration -> Retrieving master metadata record for explicit permission: {}", name);
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        if (!permissionService.permissionExists(name.trim()).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(permissionService.getPermissionByName(name.trim()));
    }

    public record PermissionRequest(
            @NotBlank(message = "Permission name field cannot be empty.")
            @Size(min = 3, max = 50, message = "Permission name must be between 3 and 50 characters.")
            @Pattern(
                    regexp = "^[a-z0-9_:]+$",
                    message = "Permission name must be lowercase and can only contain letters, numbers, underscores, and colons (e.g., 'user:read')."
            )
            String name
    ) {}
}