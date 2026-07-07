package com.my_company.keycloak.mapper;

import com.my_company.keycloak.dto.UserDto;
import com.my_company.keycloak.entity.User;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);

    List<UserDto> toDtoList(List<User> users);

    User fromDto(UserDto userDto);

    List<User> fromDtoList(List<UserDto> userDtos);
}