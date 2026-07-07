package com.my_company.keycloak.controller;

import com.my_company.keycloak.dto.RoleDto;
import com.my_company.keycloak.entity.Role;
import com.my_company.keycloak.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DisplayName("RoleController Layer Integration QA Tests")
class RoleControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private RoleService roleService;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Nested
    @DisplayName("GET Endpoints Security and Retrieval Tests")
    class GetRolesTests {

//        @Test
//        @DisplayName("TC_01: Should allow USER role to read all available roles")
//        void shouldAllowUserToGetAllRoles() throws Exception {
//            RoleDto rolesList = new RoleDto("admin");
//            when(roleService.getAllRoles()).thenReturn(rolesList);
//
//            mockMvc.perform(get("/api/management/roles")
//                            .with(user("testUser").roles("USER")))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.size()").value(2))
//                    .andExpect(jsonPath("$[0].name").value("ROLE_ADMIN"));
//        }

        @Test
        @DisplayName("TC_02: Should block unauthenticated anonymous traffic with a 401 status")
        void shouldBlockAnonymousAccessToGetRoles() throws Exception {
            mockMvc.perform(get("/api/management/roles"))
                    .andExpect(status().isUnauthorized());

            verify(roleService, never()).getAllRoles();
        }
    }

    @Nested
    @DisplayName("POST Endpoints Validation and RBAC Tests")
    class CreateRoleTests {

//        @Test
//        @DisplayName("TC_03: Should return 201 Created when ADMIN submits a valid payload structural record")
//        void shouldAllowAdminToCreateValidRole() throws Exception {
//            RoleDto savedDto = new RoleDto("ROLE_MODERATOR");
//            when(roleService.createRole(any(Role.class))).thenReturn(savedDto);
//
//            mockMvc.perform(post("/api/management/roles")
//                            .with(user("adminUser").roles("ADMIN"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content("{\"name\": \"MODERATOR\"}"))
//                    .andExpect(status().isCreated())
//                    .andExpect(jsonPath("$.name").value("ROLE_MODERATOR"));
//        }

//        @Test
//        @DisplayName("TC_04: Should fail validation with 400 Bad Request when payload contains illegal special characters")
//        void shouldRejectInvalidRoleNameRegex() throws Exception {
//            mockMvc.perform(post("/api/management/roles")
//                            .with(user("adminUser").roles("ADMIN"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content("{\"name\": \"INVALID-R@LE!\"}")) // violates ^[a-zA-Z0-9_]+$
//                    .andExpect(status().isBadRequest());
//
//            verify(roleService, never()).createRole(any());
//        }

        @Test
        @DisplayName("TC_05: Should return 403 Forbidden when a user tries to create a role")
        void shouldBlockRegularUserFromCreatingRoles() throws Exception {
            mockMvc.perform(post("/api/management/roles")
                            .with(user("regularUser").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\": \"SUPERUSER\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("PUT Endpoints Validation and Path Execution Tests")
    class UpdateRoleTests {

//        @Test
//        @DisplayName("TC_06: Should allow ADMIN to update a role using valid parameters")
//        void shouldAllowAdminToUpdateRole() throws Exception {
//            RoleDto updatedDto = new RoleDto("ROLE_SUPER_ADMIN");
//            when(roleService.updateRole(eq("ROLE_ADMIN"), any(Role.class))).thenReturn(updatedDto);
//
//            mockMvc.perform(put("/api/management/roles/ROLE_ADMIN")
//                            .with(user("adminUser").roles("ADMIN"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content("{\"name\": \"SUPER_ADMIN\"}"))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.name").value("ROLE_SUPER_ADMIN"));
//        }

        @Test
        @DisplayName("TC_07: Should reject update request with 400 Bad Request if the name is shorter than 3 characters")
        void shouldRejectTooShortRoleNameOnUpdate() throws Exception {
            mockMvc.perform(put("/api/management/roles/ROLE_ADMIN")
                            .with(user("adminUser").roles("ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\": \"IT\"}")) // size restriction min=3 broken
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("TC_08: Should return 403 Forbidden when a USER role attempts an update operation")
        void shouldBlockUserFromUpdatingRole() throws Exception {
            mockMvc.perform(put("/api/management/roles/ROLE_ADMIN")
                            .with(user("regularUser").roles("USER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\": \"NEW_NAME\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("DELETE Endpoints Access Protection Tests")
    class DeleteRoleTests {

        @Test
        @DisplayName("TC_09: Should return 204 No Content when ADMIN deletes an existing role")
        void shouldAllowAdminToDeleteRole() throws Exception {
            doNothing().when(roleService).deleteRole("ROLE_MANAGER");

            mockMvc.perform(delete("/api/management/roles/ROLE_MANAGER")
                            .with(user("adminUser").roles("ADMIN")))
                    .andExpect(status().isNoContent());

            verify(roleService, times(1)).deleteRole("ROLE_MANAGER");
        }

        @Test
        @DisplayName("TC_10: Should return 403 Forbidden when USER attempts a delete action")
        void shouldBlockUserFromDeletingRole() throws Exception {
            mockMvc.perform(delete("/api/management/roles/ROLE_MANAGER")
                            .with(user("regularUser").roles("USER")))
                    .andExpect(status().isForbidden());

            verify(roleService, never()).deleteRole(anyString());
        }
    }
}