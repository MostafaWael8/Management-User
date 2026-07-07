package com.my_company.keycloak.mapper;

import com.my_company.keycloak.dto.RoleDto;
import com.my_company.keycloak.entity.Role;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleDto toDto(Role role);

    Role fromDto(RoleDto roleDto);

    List<RoleDto> toDtoList(List<Role> roles);

    List<Role> fromDtoList(List<RoleDto> roleDtos);

}
