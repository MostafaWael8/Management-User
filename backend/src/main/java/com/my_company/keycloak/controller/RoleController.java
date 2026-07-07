package com.my_company.keycloak.controller;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.my_company.keycloak.dto.PermissionDto;
import com.my_company.keycloak.dto.RoleDto;
import com.my_company.keycloak.security.annotation.AuditAction;
import com.my_company.keycloak.service.RoleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/management/roles")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @AuditAction("VIEW_ROLES")
    @PreAuthorize("hasAuthority('role:read')")
    @GetMapping
    public ResponseEntity<List<RoleDto>> getAllRoles() {
        log.info("Role Administration -> Fetching a complete index directory of system security roles.");
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @AuditAction("CREATE_ROLE")
    @PreAuthorize("hasAuthority('role:create')")
    @PostMapping
    public ResponseEntity<RoleDto> createRole(@Valid @RequestBody RoleRequest roleRequest) {
        log.info("Role Administration -> Initiating provisioning sequence for a new security role: {}", roleRequest.name());
        RoleDto createdRole = roleService.createRoleFromRequest(roleRequest);
        
        log.info("Role Administration -> Security role context successfully initialized for: {}", createdRole.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRole);
    }

    @AuditAction("UPDATE_ROLE")
    @PreAuthorize("hasAuthority('role:update')")
    @PutMapping("/{name}")
    public ResponseEntity<RoleDto> updateRole(
            @PathVariable String name,
            @Valid @RequestBody RoleRequest roleRequest) {

        log.info("Role Administration -> Processing structural configuration modifications for role entity: {}", name);
        RoleDto updatedRole = roleService.updateRoleFromRequest(name.trim(), roleRequest);
        return ResponseEntity.ok(updatedRole);
    }

    @AuditAction("DELETE_ROLE")
    @PreAuthorize("hasAuthority('role:delete')")
    @DeleteMapping("/{name}")
    public ResponseEntity<Void> deleteRole(@PathVariable String name) {
        if (name == null || name.isBlank()) {
            log.warn("Role Administration -> Rejected role deletion execution due to blank path argument input maps.");
            return ResponseEntity.badRequest().build();
        }

        log.warn("Role Administration -> Executing permanent cascading data storage elimination on role profile: {}", name);
        roleService.deleteRole(name.trim());
        return ResponseEntity.noContent().build();
    }

    public record RoleRequest(
            @NotBlank(message = "Role name field cannot be empty.")
            @Size(min = 3, max = 30, message = "Role name must be between 3 and 30 characters.")
            @Pattern(
                    regexp = "^[a-zA-Z0-9_]+$",
                    message = "Role name can only contain alphanumeric characters and underscores (No spaces or special symbols allowed)."
                )
            String name,

            Set<PermissionDto> permissions
    ) {}
}