//package com.my_company.keycloak.service;
//
//import com.my_company.keycloak.dto.UserDto;
//import com.my_company.keycloak.entity.Role;
//import com.my_company.keycloak.entity.User;
//import com.my_company.keycloak.mapper.UserMapper;
//import com.my_company.keycloak.repo.RoleRepository;
//import com.my_company.keycloak.repo.UserRepository;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("UserService Comprehensive QA Unit Tests")
//class UserServiceTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @Mock
//    private RoleRepository roleRepository;
//
//    @Mock
//    private PasswordEncoder passwordEncoder;
//
//    @Mock
//    private UserMapper userMapper;
//
//    @InjectMocks
//    private UserService userService;
//
//    @Nested
//    @DisplayName("GetAllUsers Endpoint Scenarios")
//    class GetAllUsersTests {
//
//        @Test
//        @DisplayName("TC_01: Should return a list of UserDtos when users exist")
//        void shouldReturnUserDtoList() {
//            List<User> users = List.of(new User(), new User());
//            List<UserDto> dtos = List.of(new UserDto(), new UserDto());
//
//            when(userRepository.findAll()).thenReturn(users);
//            when(userMapper.toDtoList(users)).thenReturn(dtos);
//
//            List<UserDto> result = userService.getAllUsers();
//
//            assertEquals(2, result.size());
//            verify(userRepository, times(1)).findAll();
//        }
//    }
//
//    @Nested
//    @DisplayName("GetUserByUsername Endpoint Scenarios")
//    class GetUserByUsernameTests {
//
//        @Test
//        @DisplayName("TC_02: Should return Optional wrapped UserDto when user exists")
//        void shouldReturnUserDtoWhenFound() {
//            User user = new User();
//            user.setUsername("mostafa");
//            UserDto dto = new UserDto();
//            dto.setUsername("mostafa");
//
//            when(userRepository.findByUsername("mostafa")).thenReturn(Optional.of(user));
//            when(userMapper.toDto(user)).thenReturn(dto);
//
//            Optional<UserDto> result = userService.getUserByUsername("mostafa");
//
//            assertTrue(result.isPresent());
//            assertEquals("mostafa", result.get().getUsername());
//        }
//
//        @Test
//        @DisplayName("TC_03: Should throw RuntimeException when user does not exist")
//        void shouldThrowExceptionWhenUserNotFound() {
//            when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());
//
//            RuntimeException exception = assertThrows(RuntimeException.class, () ->
//                    userService.getUserByUsername("unknown")
//            );
//            assertTrue(exception.getMessage().contains("not found"));
//        }
//    }
//
//    @Nested
//    @DisplayName("CreateUser Endpoint Scenarios")
//    class CreateUserTests {
//
//        @Test
//        @DisplayName("TC_04: Should automatically assign ROLE_USER fallback when zero roles are supplied")
//        void shouldCreateUserWithDefaultRoleWhenNoRolesProvided() {
//            User inputUser = new User();
//            inputUser.setUsername("newuser");
//            inputUser.setPassword("rawPassword");
//            inputUser.setRoleEntities(null); // No roles provided
//
//            Role defaultRole = new Role(1L, "ROLE_USER");
//            User savedUser = new User();
//            UserDto expectedDto = new UserDto();
//
//            when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
//            when(passwordEncoder.encode("rawPassword")).thenReturn("hashedPassword");
//            when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(defaultRole));
//            when(userRepository.save(any(User.class))).thenReturn(savedUser);
//            when(userMapper.toDto(savedUser)).thenReturn(expectedDto);
//
//            UserDto result = userService.createUser(inputUser);
//
//            assertNotNull(result);
//            verify(passwordEncoder).encode("rawPassword");
//            verify(userRepository).save(argThat(user ->
//                    user.getId() == null &&
//                            user.getRoleEntities().contains(defaultRole) &&
//                            user.getPassword().equals("hashedPassword")
//            ));
//        }
//
//        @Test
//        @DisplayName("TC_05: Should normalize and validate raw un-prefixed payload roles successfully")
//        void shouldNormalizeAndSaveUserWithValidCustomRoles() {
//            User inputUser = new User();
//            inputUser.setUsername("adminuser");
//            inputUser.setPassword("pass");
//            inputUser.setRoleEntities(Set.of(new Role(null, "admin"))); // Raw lowercase un-prefixed role
//
//            Role managedAdminRole = new Role(2L, "ROLE_ADMIN");
//
//            when(userRepository.findByUsername("adminuser")).thenReturn(Optional.empty());
//            when(passwordEncoder.encode("pass")).thenReturn("encrypted");
//            when(roleRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(managedAdminRole));
//            when(userRepository.save(any(User.class))).thenReturn(new User());
//
//            userService.createUser(inputUser);
//
//            verify(roleRepository).findByName("ROLE_ADMIN");
//            verify(userRepository).save(argThat(user -> user.getRoleEntities().contains(managedAdminRole)));
//        }
//
//        @Test
//        @DisplayName("TC_06: Should throw RuntimeException when username is already taken")
//        void shouldThrowExceptionWhenUsernameIsTaken() {
//            User inputUser = new User();
//            inputUser.setUsername("existingUser");
//            when(userRepository.findByUsername("existingUser")).thenReturn(Optional.of(new User()));
//
//            RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.createUser(inputUser));
//            assertEquals("Username is already taken!", exception.getMessage());
//            verify(userRepository, never()).save(any());
//        }
//
//        @Test
//        @DisplayName("TC_07: Should throw RuntimeException when role name does not exist in the database")
//        void shouldThrowExceptionWhenRoleDoesNotExist() {
//            User inputUser = new User();
//            inputUser.setUsername("user1");
//            inputUser.setRoleEntities(Set.of(new Role(null, "ROLE_INVALID_PROFILES")));
//
//            when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());
//            when(roleRepository.findByName("ROLE_INVALID_PROFILES")).thenReturn(Optional.empty());
//
//            assertThrows(RuntimeException.class, () -> userService.createUser(inputUser));
//            verify(userRepository, never()).save(any());
//        }
//    }
//
//    @Nested
//    @DisplayName("UpdateUser Endpoint Scenarios")
//    class UpdateUserTests {
//
//        @Test
//        @DisplayName("TC_08: Should run a full profile update including password hashing when complete payload matches")
//        void shouldPerformFullUserUpdate() {
//            User existingDbUser = new User();
//            existingDbUser.setUsername("mostafa");
//            existingDbUser.setPassword("oldHash");
//            existingDbUser.setEmail("old@company.com");
//
//            User payloadDetails = new User();
//            payloadDetails.setPassword("newRawPassword");
//            payloadDetails.setEmail("new@company.com");
//            payloadDetails.setRoleEntities(Set.of(new Role(null, "ROLE_USER")));
//
//            Role userRole = new Role(1L, "ROLE_USER");
//
//            when(userRepository.findByUsername("mostafa")).thenReturn(Optional.of(existingDbUser));
//            when(passwordEncoder.encode("newRawPassword")).thenReturn("newHash");
//            when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userRole));
//            when(userRepository.save(existingDbUser)).thenReturn(existingDbUser);
//
//            userService.updateUser("mostafa", payloadDetails);
//
//            assertEquals("newHash", existingDbUser.getPassword());
//            assertEquals("new@company.com", existingDbUser.getEmail());
//            verify(userRepository).save(existingDbUser);
//        }
//
//        @Test
//        @DisplayName("TC_09: Should bypass re-encoding password and updating email when parameters are blank or null")
//        void shouldBypassPasswordAndEmailWhenBlankOrNull() {
//            User existingDbUser = new User();
//            existingDbUser.setUsername("mostafa");
//            existingDbUser.setPassword("preservedHash");
//            existingDbUser.setEmail("preserved@company.com");
//
//            User payloadDetails = new User();
//            payloadDetails.setPassword("   "); // Blank string trigger
//            payloadDetails.setEmail(null);     // Null string trigger
//            payloadDetails.setRoleEntities(null);
//
//            when(userRepository.findByUsername("mostafa")).thenReturn(Optional.of(existingDbUser));
//            when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(new Role(1L, "ROLE_USER")));
//            when(userRepository.save(existingDbUser)).thenReturn(existingDbUser);
//
//            userService.updateUser("mostafa", payloadDetails);
//
//            assertEquals("preservedHash", existingDbUser.getPassword());
//            assertEquals("preserved@company.com", existingDbUser.getEmail());
//            verify(passwordEncoder, never()).encode(any());
//        }
//
//        @Test
//        @DisplayName("TC_10: Should throw RuntimeException when user targeted for update does not exist")
//        void shouldThrowExceptionWhenUpdateTargetUserMissing() {
//            when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());
//            assertThrows(RuntimeException.class, () -> userService.updateUser("missing", new User()));
//        }
//    }
//
//    @Nested
//    @DisplayName("DeleteUser Endpoint Scenarios")
//    class DeleteUserTests {
//
//        @Test
//        @DisplayName("TC_11: Should execute deletion cleanly when user exists")
//        void shouldDeleteUserCleanly() {
//            when(userRepository.findByUsername("mostafa")).thenReturn(Optional.of(new User()));
//
//            assertDoesNotThrow(() -> userService.deleteUser("mostafa"));
//
//            verify(userRepository, times(1)).deleteByUsername("mostafa");
//        }
//
//        @Test
//        @DisplayName("TC_12: Should throw RuntimeException when user targeted for deletion does not exist")
//        void shouldThrowExceptionWhenDeletionTargetMissing() {
//            when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
//
//            RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.deleteUser("ghost"));
//            assertTrue(exception.getMessage().contains("Cannot delete. User not found"));
//            verify(userRepository, never()).deleteByUsername(any());
//        }
//    }
//}