package com.my_company.keycloak.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.my_company.keycloak.dto.PermissionDto;
import com.my_company.keycloak.entity.Permission;
import com.my_company.keycloak.mapper.PermissionMapper;
import com.my_company.keycloak.repo.PermissionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    public List<PermissionDto> getAllPermissions() {
        return permissionMapper.toDtoList(permissionRepository.findAll());
    }

    public PermissionDto getPermissionByName(String name) {
        String cleanName = name.trim().toLowerCase();
        Permission permission = permissionRepository.findByName(cleanName)
                .orElseThrow(() -> new RuntimeException("Permission '" + cleanName + "' not found."));
        return permissionMapper.toDto(permission);
    }

    public Optional<Permission> permissionExists(String name) {
        String cleanName = name.trim().toLowerCase();
        return permissionRepository.findByName(cleanName);
    }
}