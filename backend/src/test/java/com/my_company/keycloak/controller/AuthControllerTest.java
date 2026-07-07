package com.my_company.keycloak.controller;

import com.my_company.keycloak.entity.Role;
import com.my_company.keycloak.entity.User;
import com.my_company.keycloak.repo.UserRepository;
import com.my_company.keycloak.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DisplayName("AuthController QA Integration Tests (Manual MockMvc)")
class AuthControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("TC_01: Should login successfully and return JWT credentials payload when password matches")
    void shouldLoginSuccessfully() throws Exception {
        User mockUser = new User();
        mockUser.setUsername("mostafa");
        mockUser.setPassword("hashed_string");

        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        mockUser.setRole(adminRole);

        when(userRepository.findByUsername("mostafa")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("raw_password", "hashed_string")).thenReturn(true);
        when(jwtUtils.generateToken(eq("mostafa"), anyList())).thenReturn("mocked.jwt.token");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"mostafa\",\"password\":\"raw_password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked.jwt.token"))
                .andExpect(jsonPath("$.username").value("mostafa"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_ADMIN"));

        verify(userRepository, times(1)).findByUsername("mostafa");
        verify(passwordEncoder, times(1)).matches("raw_password", "hashed_string");
    }

    @Test
    @DisplayName("TC_02: Should reject authorization with 401 when username target is missing from H2")
    void shouldReturn401WhenUserNotFound() throws Exception {
        when(userRepository.findByUsername("ghostUser")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ghostUser\",\"password\":\"anyPassword\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("TC_03: Should reject authorization with 401 when password mismatch occurs")
    void shouldReturn401WhenPasswordIsIncorrect() throws Exception {
        User mockUser = new User();
        mockUser.setUsername("mostafa");
        mockUser.setPassword("correct_hash");

        when(userRepository.findByUsername("mostafa")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("wrong_password", "correct_hash")).thenReturn(false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"mostafa\",\"password\":\"wrong_password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));

        verify(jwtUtils, never()).generateToken(anyString(), anyList());
    }
}