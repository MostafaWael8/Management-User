package com.my_company.keycloak.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.my_company.keycloak.entity.Permission;
import com.my_company.keycloak.entity.Role;
import com.my_company.keycloak.entity.User;
import com.my_company.keycloak.repo.UserRepository;
import com.my_company.keycloak.security.JwtUtils;
import com.my_company.keycloak.security.annotation.AuditAction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @AuditAction("USER_LOGIN")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        log.info("Authentication -> Processing login attempt for user: {}", loginRequest.getUsername());

        User user = userRepository.findByUsername(loginRequest.getUsername()).orElse(null);

        if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            log.info("Authentication -> Login attempt failed for user: {}. Invalid username or password.", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password"));
        }

        Role roleEntity = user.getRole();
        String roleName = (roleEntity != null) ? roleEntity.getName() : "ROLE_USER";

        List<String> permissions = Collections.emptyList();

        if (roleEntity != null && roleEntity.getPermissions() != null) {
            permissions = roleEntity.getPermissions().stream()
                    .map(Permission::getName)
                    .distinct()
                    .collect(Collectors.toList());
        }

        String token = jwtUtils.generateToken(user.getUsername(), roleName, permissions);
        log.info("Authentication -> Login successful for user: {}. JWT token generated.", loginRequest.getUsername());
        
        return ResponseEntity.ok(new LoginResponse(token, user.getUsername(), roleName, permissions));
    }


    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class LoginResponse {
        private String token;
        private String username;
        private String role;
        private List<String> permissions;

        public LoginResponse(String token, String username, String role, List<String> permissions) {
            this.token = token;
            this.username = username;
            this.role = role;
            this.permissions = permissions;
        }

        public String getToken() { return token; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public List<String> getPermissions() { return permissions; }
    }
}