package com.my_company.keycloak.mapper;

import org.mapstruct.Mapper;

import com.my_company.keycloak.dto.PermissionDto;
import com.my_company.keycloak.entity.Permission;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    
    PermissionDto toDto(Permission permission);

    Permission fromDto(PermissionDto permissionDto);

    List<PermissionDto> toDtoList(List<Permission> permissions);

    List<Permission> fromDtoList(List<PermissionDto> permissionDtos);
}