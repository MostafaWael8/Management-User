package com.my_company.keycloak.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.my_company.keycloak.dto.UserDto;
import com.my_company.keycloak.security.annotation.AuditAction;
import com.my_company.keycloak.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @AuditAction("VIEW_USERS")
    @PreAuthorize("hasAuthority('user:read')")
    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        log.info("Account Management -> Fetching full index directory of registered application users.");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @AuditAction("VIEW_USER")
    @PreAuthorize("hasAuthority('user:read')")
    @GetMapping("/{username}")
    public ResponseEntity<UserDto> getUserByUsername(@PathVariable String username) {
        if (username == null || username.isBlank()) {
            log.warn("Account Management -> Rejected lookup request due to blank username parameter parameter mapping.");
            return ResponseEntity.badRequest().build();
        }
        log.info("Account Management -> Retrieving explicit master metadata profile record for user: {}", username);
        UserDto userDto = userService.getUserByUsername(username);
        return ResponseEntity.ok(userDto);
    }

    @AuditAction("CREATE_USER")
    @PreAuthorize("hasAuthority('user:create')")
    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody UserCreationRequest request) {
        log.info("Account Management -> Initiating creation workflow sequence for target profile entry: {}", request.username());
        UserDto createdUser = userService.createUserFromRequest(request);
        log.info("Account Management -> User account context successfully initialized for: {}", request.username());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @AuditAction("UPDATE_USER")
    @PreAuthorize("hasAuthority('user:update')")
    @PutMapping("/{username}")
    public ResponseEntity<UserDto> updateUser(
            @PathVariable String username,
            @Valid @RequestBody UserUpdateRequest request) {
        if (username == null || username.isBlank()) {
            log.warn("Account Management -> Rejected batch modification patch target update request due to empty address identifier path variable.");
            return ResponseEntity.badRequest().build();
        }
        
        log.info("Account Management -> Processing master property updates tracking payload state maps for user: {}", username);
        UserDto updatedUser = userService.updateUserFromRequest(username, request);
        return ResponseEntity.ok(updatedUser);
    }

    @AuditAction("VIEW_CURRENT_USER")
    @PreAuthorize("hasAuthority('user:read')")
    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(Principal principal) {
        if (principal == null) {
            log.warn("Security Session Context -> An anonymous request vector attempted an unauthenticated probe on self user-profile maps.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        log.info("Security Session Context -> Resolving logged-in identity context framework credentials for active session path user: {}", principal.getName());
        UserDto userDto = userService.getUserByUsername(principal.getName());
        return ResponseEntity.ok(userDto);
    }

    @AuditAction("DELETE_USER")
    @PreAuthorize("hasAuthority('user:delete')")
    @DeleteMapping("/{username}")
    public ResponseEntity<Void> deleteUser(@PathVariable String username) {
        if (username == null || username.isBlank()) {
            log.warn("Account Management -> Cancelled purge operation sequence due to faulty path tracking variable arguments.");
            return ResponseEntity.badRequest().build();
        }
        
        log.warn("Account Management -> Executing final data storage elimination sequence targeting user profile: {}", username);
        userService.deleteUser(username);
        return ResponseEntity.noContent().build();
    }

    public record UserCreationRequest(
        @NotBlank(message = "Username cannot be empty.")
        String username,

        @NotBlank(message = "Password cannot be empty.")
        String password,

        @NotBlank(message = "Email address cannot be empty.")
        @Email(message = "Please provide a valid email format structure.")
        String email,

        @NotEmpty(message = "Roles cannot be empty.")
        String role
    ) {}

    public record UserUpdateRequest(
            String password,
            @Email(message = "Please provide a valid email format structure.")
            String email,
            String role
    ) {}
}