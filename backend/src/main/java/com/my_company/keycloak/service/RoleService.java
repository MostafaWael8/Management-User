package com.my_company.keycloak.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.my_company.keycloak.controller.RoleController.RoleRequest;
import com.my_company.keycloak.dto.PermissionDto;
import com.my_company.keycloak.dto.RoleDto;
import com.my_company.keycloak.entity.Permission;
import com.my_company.keycloak.entity.Role;
import com.my_company.keycloak.mapper.RoleMapper;
import com.my_company.keycloak.repo.PermissionRepository;
import com.my_company.keycloak.repo.RoleRepository;

import com.my_company.keycloak.security.annotation.AuditAction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleMapper roleMapper;

    public List<RoleDto> getAllRoles() {
        return roleMapper.toDtoList(roleRepository.findAll());
    }

    @Transactional
    @AuditAction("CREATE_ROLE") // 💡 Triggers automated DB Auditing tracking
    public RoleDto createRoleFromRequest(RoleRequest request) {
        String formattedName = formatRoleName(request.name());

        if (roleRepository.findByName(formattedName).isPresent()) {
            throw new RuntimeException("Role '" + formattedName + "' already exists!");
        }

        Set<Permission> validatedPermissions = extractAndValidatePermissions(request.permissions());

        Role newRole = Role.builder()
                .name(formattedName)
                .permissions(validatedPermissions)
                .build();

        log.info("Persisting custom application context profile role: {}", formattedName);
        return roleMapper.toDto(roleRepository.save(newRole));
    }

    @Transactional
    @AuditAction("UPDATE_ROLE") // 💡 Triggers automated DB Auditing tracking
    public RoleDto updateRoleFromRequest(String currentRoleName, RoleRequest request) {
        String targetLookupName = formatRoleName(currentRoleName);
        
        Role existingRole = roleRepository.findByName(targetLookupName)
                .orElseThrow(() -> new RuntimeException("Role metadata profile '" + targetLookupName + "' not found."));

        String newFormattedName = formatRoleName(request.name());
        if (!targetLookupName.equals(newFormattedName) && roleRepository.findByName(newFormattedName).isPresent()) {
            throw new RuntimeException("Cannot rename. Role target payload '" + newFormattedName + "' already exists.");
        }
        existingRole.setName(newFormattedName);

        Set<Permission> updatedPermissions = extractAndValidatePermissions(request.permissions());
        existingRole.setPermissions(updatedPermissions);

        log.info("Synchronized structural configuration states on modified security role target: {}", newFormattedName);
        return roleMapper.toDto(roleRepository.save(existingRole));
    }

    @Transactional
    @AuditAction("DELETE_ROLE")
    public void deleteRole(String name) {
        String formattedName = formatRoleName(name);
        Role role = roleRepository.findByName(formattedName)
                .orElseThrow(() -> new RuntimeException("Cannot delete. Role '" + formattedName + "' not found."));
        
        log.warn("Revoking and permanently removing system role entity context: {}", formattedName);
        roleRepository.delete(role);
    }


    private String formatRoleName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new RuntimeException("Role validation parameters cannot be empty.");
        }
        String formatted = rawName.toUpperCase().trim();
        if (!formatted.startsWith("ROLE_")) {
            formatted = "ROLE_" + formatted;
        }
        return formatted;
    }

    private Set<Permission> extractAndValidatePermissions(Set<PermissionDto> incomingPermissions) {
        if (incomingPermissions == null || incomingPermissions.isEmpty()) {
            return java.util.Collections.emptySet();
        }

        return incomingPermissions.stream()
                .map(dto -> {
                    String permName = dto.getName();
                    if (permName == null || permName.isBlank()) {
                        throw new RuntimeException("Target system permission token flags cannot be empty.");
                    }
                    String cleanPerm = permName.trim().toLowerCase();
                    return permissionRepository.findByName(cleanPerm)
                            .orElseThrow(() -> new RuntimeException("Permission authority flag '" + permName + "' does not exist."));
                })
                .collect(Collectors.toSet());
    }
}