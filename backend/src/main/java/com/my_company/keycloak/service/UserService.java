package com.my_company.keycloak.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.my_company.keycloak.controller.UserController.UserCreationRequest;
import com.my_company.keycloak.controller.UserController.UserUpdateRequest;
import com.my_company.keycloak.dto.UserDto;
import com.my_company.keycloak.entity.Role;
import com.my_company.keycloak.entity.User;
import com.my_company.keycloak.mapper.UserMapper;
import com.my_company.keycloak.repo.RoleRepository;
import com.my_company.keycloak.repo.UserRepository;
import com.my_company.keycloak.security.annotation.AuditAction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public List<UserDto> getAllUsers() {
        return userMapper.toDtoList(userRepository.findAll());
    }

    public UserDto getUserByUsername(String username) {
        String cleanUsername = username.trim();
        User user = userRepository.findByUsername(cleanUsername)
                .orElseThrow(() -> new RuntimeException("Username '" + cleanUsername + "' not found."));
        return userMapper.toDto(user);
    }

    @Transactional
    @AuditAction("CREATE_USER")
    public UserDto createUser(User user) {
        String cleanUsername = user.getUsername().trim();
        if (userRepository.findByUsername(cleanUsername).isPresent()) {
            throw new RuntimeException("Username is already taken!");
        }
        
        user.setUsername(cleanUsername);
        if (user.getEmail() != null) {
            user.setEmail(user.getEmail().trim());
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        user.setRole(extractAndValidateRoleFromEntity(user.getRole()));
        
        log.info("Persisting raw user model context profile: {}", cleanUsername);
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    @Transactional
    @AuditAction("CREATE_USER")
    public UserDto createUserFromRequest(UserCreationRequest request) {
        String cleanUsername = request.username().trim();
        
        if (userRepository.findByUsername(cleanUsername).isPresent()) {
            throw new RuntimeException("Username '" + cleanUsername + "' is already taken!");
        }

        User user = new User();
        user.setUsername(cleanUsername);
        user.setEmail(request.email().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        
        Role managedRole = extractAndValidateRole(request.role());
        user.setRole(managedRole);

        log.info("Successfully creating and persisting user from API request: {}", user.getUsername());
        
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    @Transactional
    @AuditAction("UPDATE_USER")
    public UserDto updateUserFromRequest(String username, UserUpdateRequest request) {
        String cleanUsername = username.trim();
        User user = userRepository.findByUsername(cleanUsername)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + cleanUsername));

        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        
        if (request.email() != null) {
            user.setEmail(request.email().trim());
        }

        if (request.role() != null && !request.role().isBlank()) {
            Role managedRole = extractAndValidateRole(request.role());
            user.setRole(managedRole);
        }

        log.info("Successfully updating state configuration profiles for user target: {}", cleanUsername);
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    @Transactional
    @AuditAction("DELETE_USER")
    public void deleteUser(String username) {
        String cleanUsername = username.trim();
        if (userRepository.findByUsername(cleanUsername).isEmpty()) {
            throw new RuntimeException("Cannot delete. User not found with username: " + cleanUsername);
        }
        
        log.warn("Revoking privileges and permanently eliminating user registration entry: {}", cleanUsername);
        userRepository.deleteByUsername(cleanUsername);
    }


    private Role extractAndValidateRoleFromEntity(Role role) {
        if (role == null || role.getName() == null || role.getName().isBlank()) {
            return getDefaultRole();
        }
        return lookupAndFormatRole(role.getName());
    }

    private Role extractAndValidateRole(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            return getDefaultRole();
        }
        return lookupAndFormatRole(roleName);
    }

    private Role getDefaultRole() {
        return roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Default ROLE_USER has not been initialized in database."));
    }

    private Role lookupAndFormatRole(String roleName) {
        String formattedName = roleName.toUpperCase().trim();
        if (!formattedName.startsWith("ROLE_")) {
            formattedName = "ROLE_" + formattedName;
        }
        return roleRepository.findByName(formattedName)
                .orElseThrow(() -> new RuntimeException("Role '" + roleName + "' does not exist in the system database index."));
    }
}