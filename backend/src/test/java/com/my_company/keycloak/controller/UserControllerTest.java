//package com.my_company.keycloak.controller;
//
//import com.my_company.keycloak.dto.UserDto;
//import com.my_company.keycloak.entity.User;
//import com.my_company.keycloak.service.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.MediaType;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//import org.springframework.web.context.WebApplicationContext;
//
//import java.util.List;
//import java.util.Optional;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.*;
//import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest
//@DisplayName("UserController Layer Integration QA Tests")
//class UserControllerTest {
//
//    @Autowired
//    private WebApplicationContext context;
//
//    private MockMvc mockMvc;
//
//    @MockitoBean
//    private UserService userService;
//
//    @BeforeEach
//    void setUp() {
//        this.mockMvc = MockMvcBuilders
//                .webAppContextSetup(context)
//                .apply(springSecurity())
//                .build();
//    }
//
//    @Nested
//    @DisplayName("GET /api/user - Fetch All Users")
//    class GetAllUsersTests {
//
//        @Test
//        @DisplayName("TC_01: Should allow USER or ADMIN role to retrieve all user elements")
//        void shouldAllowAuthenticatedUserToGetAllUsers() throws Exception {
//            UserDto account = new UserDto();
//            account.setUsername("mostafa");
//            when(userService.getAllUsers()).thenReturn(List.of(account));
//
//            mockMvc.perform(get("/api/user")
//                            .with(user("caller").roles("USER")))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.size()").value(1))
//                    .andExpect(jsonPath("$[0].username").value("mostafa"));
//        }
//
//        @Test
//        @DisplayName("TC_02: Should block unauthenticated anonymous traffic with a 401 status code")
//        void shouldBlockAnonymousAccess() throws Exception {
//            mockMvc.perform(get("/api/user"))
//                    .andExpect(status().isUnauthorized());
//        }
//    }
//
//    @Nested
//    @DisplayName("GET /api/user/{username} - Fetch Single User Profile")
//    class GetUserByUsernameTests {
//
//        @Test
//        @DisplayName("TC_03: Should return 200 OK with UserDto if caller is ADMIN and user exists")
//        void shouldReturnUserWhenFoundByAdmin() throws Exception {
//            UserDto account = new UserDto();
//            account.setUsername("mostafa");
//            when(userService.getUserByUsername("mostafa")).thenReturn(Optional.of(account));
//
//            mockMvc.perform(get("/api/user/mostafa")
//                            .with(user("adminUser").roles("ADMIN")))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.username").value("mostafa"));
//        }
//
//        @Test
//        @DisplayName("TC_04: Should return 404 Not Found if username path element target missing")
//        void shouldReturn404WhenUserNotFound() throws Exception {
//            when(userService.getUserByUsername("ghost")).thenReturn(Optional.empty());
//
//            mockMvc.perform(get("/api/user/ghost")
//                            .with(user("adminUser").roles("ADMIN")))
//                    .andExpect(status().isNotFound());
//        }
//
//        @Test
//        @DisplayName("TC_05: Should return 403 Forbidden if normal USER attempts custom profile lookup")
//        void shouldBlockRegularUserFromSpecificLookup() throws Exception {
//            mockMvc.perform(get("/api/user/mostafa")
//                            .with(user("regularUser").roles("USER")))
//                    .andExpect(status().isForbidden());
//        }
//    }
//
//    @Nested
//    @DisplayName("POST /api/user - Creation Actions Validation Bounds")
//    class CreateUserTests {
//
//        @Test
//        @DisplayName("TC_06: Should accept payload and return 201 Created under valid ADMIN execution")
//        void shouldAllowAdminToCreateValidUser() throws Exception {
//            UserDto createdDto = new UserDto();
//            createdDto.setUsername("newuser");
//            when(userService.createUser(any(User.class))).thenReturn(createdDto);
//
//            String validPayload = "{\"username\":\"newuser\",\"password\":\"secure123\",\"email\":\"test@company.com\"}";
//
//            mockMvc.perform(post("/api/user")
//                            .with(user("adminUser").roles("ADMIN"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(validPayload))
//                    .andExpect(status().isCreated())
//                    .andExpect(jsonPath("$.username").value("newuser"));
//        }
//
//        @Test
//        @DisplayName("TC_07: Should trap invalid malformed email address and throw 400 Bad Request")
//        void shouldRejectInvalidEmailFormatOnCreation() throws Exception {
//            String badPayload = "{\"username\":\"newuser\",\"password\":\"secure123\",\"email\":\"broken-email-string\"}";
//
//            mockMvc.perform(post("/api/user")
//                            .with(user("adminUser").roles("ADMIN"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(badPayload))
//                    .andExpect(status().isBadRequest());
//
//            verify(userService, never()).createUser(any());
//        }
//
//        @Test
//        @DisplayName("TC_08: Should throw 403 Forbidden when normal USER submits a request payload")
//        void shouldPreventRegularUserFromCreatingProfiles() throws Exception {
//            String validPayload = "{\"username\":\"dummyUser\",\"password\":\"secure123\",\"email\":\"dummy@company.com\"}";
//
//            mockMvc.perform(post("/api/user")
//                            .with(user("regularUser").roles("USER"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(validPayload))
//                    .andExpect(status().isForbidden());
//        }
//    }
//
//    @Nested
//    @DisplayName("PUT /api/user/{username} - Update Mapping Profiles Validation Checks")
//    class UpdateUserTests {
//
//        @Test
//        @DisplayName("TC_09: Should accept payload and return 200 OK under valid parameters modification")
//        void shouldAllowAdminToUpdateUserProperties() throws Exception {
//            UserDto updatedDto = new UserDto();
//            updatedDto.setUsername("mostafa");
//            when(userService.updateUser(eq("mostafa"), any(User.class))).thenReturn(updatedDto);
//
//            String validUpdatePayload = "{\"password\":\"newPassword123\",\"email\":\"updated@company.com\"}";
//
//            mockMvc.perform(put("/api/user/mostafa")
//                            .with(user("adminUser").roles("ADMIN"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(validUpdatePayload))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.username").value("mostafa"));
//        }
//
//        @Test
//        @DisplayName("TC_10: Should drop 400 Bad Request if email format fails pattern metrics validation rules")
//        void shouldRejectInvalidEmailOnUpdate() throws Exception {
//            String badUpdatePayload = "{\"password\":\"newPassword123\",\"email\":\"@missingPrefix.com\"}";
//
//            mockMvc.perform(put("/api/user/mostafa")
//                            .with(user("adminUser").roles("ADMIN"))
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(badUpdatePayload))
//                    .andExpect(status().isBadRequest());
//        }
//    }
//
//    @Nested
//    @DisplayName("DELETE /api/user/{username} - Removal Target Scenarios")
//    class DeleteUserTests {
//
//        @Test
//        @DisplayName("TC_11: Should allow ADMIN to delete profile and return 204 No Content status code")
//        void shouldAllowAdminToDeleteUser() throws Exception {
//            doNothing().when(userService).deleteUser("mostafa");
//            mockMvc.perform(delete("/api/user/mostafa")
//                            .with(user("adminUser").roles("ADMIN")))
//                    .andExpect(status().isNoContent());
//
//            verify(userService, times(1)).deleteUser("mostafa");
//        }
//
//        @Test
//        @DisplayName("TC_12: Should trigger 403 Forbidden boundary when USER role maps removal request")
//        void shouldPreventRegularUserFromDeletingProfiles() throws Exception {
//            mockMvc.perform(delete("/api/user/mostafa")
//                            .with(user("regularUser").roles("USER")))
//                    .andExpect(status().isForbidden());
//
//            verify(userService, never()).deleteUser(anyString());
//        }
//    }
//}