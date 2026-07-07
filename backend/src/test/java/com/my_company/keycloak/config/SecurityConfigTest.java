package com.my_company.keycloak.config;

import com.my_company.keycloak.dto.UserDto;
import com.my_company.keycloak.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DisplayName("SecurityConfig Filter Chain Integration Tests")
class SecurityConfigTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        UserDto dummyDto = new UserDto();
        dummyDto.setUsername("simulatedUser");

//        when(userService.getUserByUsername(anyString())).thenReturn(Optional.of(dummyDto));
    }

    @TestConfiguration
    static class SecurityTestConfig {
        @Bean
        public UserDetailsService userDetailsService() {
            return new InMemoryUserDetailsManager();
        }
    }

    @Nested
    @DisplayName("Public Path PermitAll Scenarios")
    class PublicPathAccessTests {

        @Test
        @DisplayName("TC_01: Should allow anonymous entry to Swagger UI assets")
        void shouldAllowSwaggerAccessAnonymously() throws Exception {
            mockMvc.perform(get("/swagger-ui/index.html"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("TC_02: Should allow anonymous entry to v3 OpenAPI documentation definitions")
        void shouldAllowOpenApiDocsAnonymously() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("TC_03: Should unrestricted public entry to auth login path")
        void shouldAllowLoginAnonymously() throws Exception {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"admin\",\"password\":\"admin\"}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Invalid username or password"));
        }

        @Test
        @DisplayName("TC_04: Should permit public entry to local H2 console gateway path")
        void shouldAllowH2ConsoleAccessAnonymously() throws Exception {
            mockMvc.perform(get("/h2-console"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("TC_05: Should permit internal error dispatches to clear filter chain unblocked")
        void shouldAllowErrorEndpointAnonymously() throws Exception {
            mockMvc.perform(get("/error"))
                    .andExpect(status().is5xxServerError());
        }
    }

    @Nested
    @DisplayName("User Context Profile Endpoints Mappings")
    class UserMeEndpointTests {

        @Test
        @DisplayName("TC_06: Should drop a 401 Unauthorized for /api/user/me if token attributes are missing")
        void shouldBlockUserMeAnonymously() throws Exception {
            mockMvc.perform(get("/api/user/me"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("TC_07: Should grant 200 OK access to /api/user/me when authentication possesses ROLE_USER")
        void shouldAllowUserMeWithUserRole() throws Exception {
            mockMvc.perform(get("/api/user/me")
                            .with(user("userProfile").roles("USER")))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("TC_08: Should grant 200 OK access to /api/user/me when authentication possesses ROLE_ADMIN")
        void shouldAllowUserMeWithAdminRole() throws Exception {
            mockMvc.perform(get("/api/user/me")
                            .with(user("adminProfile").roles("ADMIN")))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Management Sub-system Boundaries Access Controls")
    class ManagementEndpointTests {

        @Test
        @DisplayName("TC_09: Should drop a 401 Unauthorized for /api/management routes if token fields are missing")
        void shouldBlockManagementAnonymously() throws Exception {
            mockMvc.perform(get("/api/management/roles"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("TC_10: Should throw a 403 Forbidden for management modifications when client only holds ROLE_USER")
        void shouldRejectManagementForUserRole() throws Exception {
            mockMvc.perform(post("/api/management/roles")
                            .with(user("regularUser").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\": \"NEW_TEST_ROLE\"}"))
                    .andExpect(status().isForbidden()); // This will now successfully catch a 403!
        }

        @Test
        @DisplayName("TC_11: Should allow access to /api/management routes when client carries ROLE_ADMIN")
        void shouldAllowManagementForAdminRole() throws Exception {
            mockMvc.perform(get("/api/management/roles")
                            .with(user("systemAdmin").roles("ADMIN")))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Global Fallback Filter Boundary Verifications")
    class FallbackBarrierTests {

        @Test
        @DisplayName("TC_12: Should drop a 401 Unauthorized for unmapped paths if caller is anonymous")
        void shouldBlockUnmappedRoutesAnonymously() throws Exception {
            mockMvc.perform(get("/api/random-unmapped-resource-path"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("TC_13: Should permit entry past filters for unmapped paths when request is authenticated")
        void shouldAllowUnmappedRoutesWhenAuthenticated() throws Exception {
            mockMvc.perform(get("/api/random-unmapped-resource-path")
                            .with(user("authenticatedUser").roles("USER")))
                    .andExpect(status().isNotFound()); // 404 = PASS (Bypassed security, but path doesn't exist)
        }
    }
}