//package com.my_company.keycloak.service;
//
//import com.my_company.keycloak.dto.RoleDto;
//import com.my_company.keycloak.entity.Role;
//import com.my_company.keycloak.mapper.RoleMapper;
//import com.my_company.keycloak.repo.RoleRepository;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.util.Collections;
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("RoleService Unit Tests")
//class RoleServiceTest {
//
//    @Mock
//    private RoleRepository roleRepository;
//
//    @Mock
//    private RoleMapper roleMapper;
//
//    @InjectMocks
//    private RoleService roleService;
//
//    @Nested
//    @DisplayName("GetAllRoles Endpoint Scenarios")
//    class GetAllRolesTests {
//
//        @Test
//        @DisplayName("TC_01: Should return an empty list when no roles exist")
//        void shouldReturnEmptyListWhenNoRolesExist() {
//            when(roleRepository.findAll()).thenReturn(Collections.emptyList());
//            when(roleMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());
//
//            List<RoleDto> result = roleService.getAllRoles();
//
//            assertNotNull(result);
//            assertTrue(result.isEmpty());
//            verify(roleRepository, times(1)).findAll();
//        }
//
//        @Test
//        @DisplayName("TC_02: Should return list of RoleDtos when roles exist")
//        void shouldReturnRoleDtoListWhenRolesExist() {
//            List<Role> roles = List.of(new Role(1L, "ROLE_ADMIN"), new Role(2L, "ROLE_USER"));
//            List<RoleDto> dtos = List.of(new RoleDto("ROLE_ADMIN"), new RoleDto("ROLE_USER"));
//
//            when(roleRepository.findAll()).thenReturn(roles);
//            when(roleMapper.toDtoList(roles)).thenReturn(dtos);
//
//            List<RoleDto> result = roleService.getAllRoles();
//
//            assertEquals(2, result.size());
//            assertEquals("ROLE_ADMIN", result.get(0).getName());
//            verify(roleRepository, times(1)).findAll();
//        }
//    }
//
//    @Nested
//    @DisplayName("CreateRole Endpoint Scenarios")
//    class CreateRoleTests {
//
//        @Test
//        @DisplayName("TC_03 & TC_04: Should format name and create role successfully")
//        void shouldCreateRoleSuccessfullyWithFormatting() {
//            Role inputRole = new Role(99L, "manager"); // ID passed shouldn't matter
//            Role savedRole = new Role(1L, "ROLE_MANAGER");
//            RoleDto expectedDto = new RoleDto("ROLE_MANAGER");
//
//            when(roleRepository.findRoleByName("ROLE_MANAGER")).thenReturn(Optional.empty());
//            when(roleRepository.save(any(Role.class))).thenReturn(savedRole);
//            when(roleMapper.toDto(savedRole)).thenReturn(expectedDto);
//
//            RoleDto result = roleService.createRole(inputRole);
//
//            assertNotNull(result);
//            assertEquals("ROLE_MANAGER", result.getName());
//
//            verify(roleRepository).save(argThat(role -> role.getId() == null && role.getName().equals("ROLE_MANAGER")));
//        }
//
//        @Test
//        @DisplayName("TC_05: Should throw RuntimeException when role already exists")
//        void shouldThrowExceptionWhenRoleAlreadyExists() {
//            Role inputRole = new Role(null, "ROLE_ADMIN");
//            when(roleRepository.findRoleByName("ROLE_ADMIN")).thenReturn(Optional.of(new Role(1L, "ROLE_ADMIN")));
//
//            RuntimeException exception = assertThrows(RuntimeException.class, () -> roleService.createRole(inputRole));
//            assertTrue(exception.getMessage().contains("Role already exists"));
//            verify(roleRepository, never()).save(any());
//        }
//
//        @Test
//        @DisplayName("TC_06: Should throw IllegalArgumentException when name is blank")
//        void shouldThrowExceptionWhenCreateNameIsBlank() {
//            Role inputRole = new Role(null, "   ");
//
//            assertThrows(IllegalArgumentException.class, () -> roleService.createRole(inputRole));
//            verify(roleRepository, never()).findRoleByName(any());
//        }
//    }
//
//    @Nested
//    @DisplayName("UpdateRole Endpoint Scenarios")
//    class UpdateRoleTests {
//
//        @Test
//        @DisplayName("TC_07: Should find and update role name successfully")
//        void shouldUpdateRoleSuccessfully() {
//            Role currentDbRole = new Role(1L, "ROLE_OLD_NAME");
//            Role payloadDetails = new Role(null, "new_name");
//            Role updatedDbRole = new Role(1L, "ROLE_NEW_NAME");
//            RoleDto expectedDto = new RoleDto("ROLE_NEW_NAME");
//
//            when(roleRepository.findRoleByName("ROLE_ADMIN")).thenReturn(Optional.of(currentDbRole));
//            when(roleRepository.save(currentDbRole)).thenReturn(updatedDbRole);
//            when(roleMapper.toDto(updatedDbRole)).thenReturn(expectedDto);
//
//            RoleDto result = roleService.updateRole("admin", payloadDetails);
//
//            assertNotNull(result);
//            assertEquals("ROLE_NEW_NAME", result.getName());
//            verify(roleRepository, times(1)).save(currentDbRole);
//        }
//
//        @Test
//        @DisplayName("TC_08: Should throw RuntimeException when role to update isn't found")
//        void shouldThrowExceptionWhenUpdateTargetNotFound() {
//            Role payloadDetails = new Role(null, "ROLE_NEW");
//            when(roleRepository.findRoleByName("ROLE_NOT_EXIST")).thenReturn(Optional.empty());
//
//            RuntimeException exception = assertThrows(RuntimeException.class, () ->
//                    roleService.updateRole("not_exist", payloadDetails)
//            );
//            assertTrue(exception.getMessage().contains("Role not found"));
//            verify(roleRepository, never()).save(any());
//        }
//    }
//
//    @Nested
//    @DisplayName("DeleteRole Endpoint Scenarios")
//    class DeleteRoleTests {
//
//        @Test
//        @DisplayName("TC_10: Should run clean deletion when role exists")
//        void shouldDeleteRoleSuccessfully() {
//            when(roleRepository.findRoleByName("ROLE_USER")).thenReturn(Optional.of(new Role(2L, "ROLE_USER")));
//
//            assertDoesNotThrow(() -> roleService.deleteRole("user"));
//
//            verify(roleRepository, times(1)).deleteByName("ROLE_USER");
//        }
//
//        @Test
//        @DisplayName("TC_11: Should throw RuntimeException when trying to delete non-existent role")
//        void shouldThrowExceptionWhenDeletionTargetMissing() {
//            when(roleRepository.findRoleByName("ROLE_GUEST")).thenReturn(Optional.empty());
//
//            RuntimeException exception = assertThrows(RuntimeException.class, () -> roleService.deleteRole("guest"));
//            assertTrue(exception.getMessage().contains("Cannot delete. Role not found"));
//            verify(roleRepository, never()).deleteByName(any());
//        }
//    }
//}