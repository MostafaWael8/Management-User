package com.my_company.keycloak;

import java.util.Set;
import lombok.extern.slf4j.Slf4j;
 
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.my_company.keycloak.entity.Permission;
import com.my_company.keycloak.entity.Role;
import com.my_company.keycloak.entity.User;
import com.my_company.keycloak.repo.PermissionRepository;
import com.my_company.keycloak.repo.RoleRepository;
import com.my_company.keycloak.repo.UserRepository;
import com.my_company.keycloak.service.UserService;


import jakarta.transaction.Transactional;

@Slf4j
@SpringBootApplication
public class KeycloakApplication implements CommandLineRunner {
	private final RoleRepository roleRepository;
	private final UserRepository userRepository;
	private final PermissionRepository permissionRepository;
	private final UserService userService;

	public KeycloakApplication(RoleRepository roleRepository,
	                           UserRepository userRepository,
	                           PermissionRepository permissionRepository,
	                           UserService userService) {
		this.roleRepository = roleRepository;
		this.permissionRepository = permissionRepository;
		this.userRepository = userRepository;
		this.userService = userService;
	}

	public static void main(String[] args) {
		SpringApplication.run(KeycloakApplication.class, args);
	}



	@Override
	@Transactional 
	public void run(String... args) throws Exception {
		log.info("====== System Security Initialization Sequence Started ======");

		Permission userRead = permissionRepository.findByName("user:read")
				.orElseGet(() -> permissionRepository.save(new Permission("user:read")));
		Permission userCreate = permissionRepository.findByName("user:create")
				.orElseGet(() -> permissionRepository.save(new Permission("user:create")));
		Permission userDelete = permissionRepository.findByName("user:delete")
				.orElseGet(() -> permissionRepository.save(new Permission("user:delete")));
		Permission userUpdate = permissionRepository.findByName("user:update")
				.orElseGet(() -> permissionRepository.save(new Permission("user:update")));
		
		Permission roleRead = permissionRepository.findByName("role:read")
				.orElseGet(() -> permissionRepository.save(new Permission("role:read")));
		Permission roleCreate = permissionRepository.findByName("role:create")
				.orElseGet(() -> permissionRepository.save(new Permission("role:create")));
		Permission roleDelete = permissionRepository.findByName("role:delete")
				.orElseGet(() -> permissionRepository.save(new Permission("role:delete")));
		Permission roleUpdate = permissionRepository.findByName("role:update")
				.orElseGet(() -> permissionRepository.save(new Permission("role:update")));


		Permission permRead = permissionRepository.findByName("permission:read")
				.orElseGet(() -> permissionRepository.save(new Permission("permission:read")));


	

		Role adminRole = roleRepository.findByName("ROLE_ADMIN")
				.orElseGet(() -> roleRepository.save(
						Role.builder()
								.name("ROLE_ADMIN")
								.permissions(Set.of(userRead, userCreate, userDelete, userUpdate, roleRead, roleCreate, roleDelete, roleUpdate, permRead))
								.build()
				));

		Role userRole = roleRepository.findByName("ROLE_USER")
				.orElseGet(() -> roleRepository.save(
						Role.builder()
								.name("ROLE_USER")
								.permissions(Set.of(userRead, roleRead, permRead))
								.build()
				));

		roleRepository.save(adminRole);
		roleRepository.save(userRole);



		String adminUsername = "admin";
		if (userRepository.findByUsername(adminUsername).isEmpty()) {
			User adminUser = new User();
			adminUser.setUsername(adminUsername);
			adminUser.setEmail("admin@mycompany.com");
			
			adminUser.setPassword("admin"); 
			adminUser.setRole(adminRole);

			userService.createUser(adminUser);
			log.info("Successfully created default system Admin account paired with initial RBAC matrices!");
		}

		log.info("====== System Security Initialization Sequence Completed Successfully ======");
	}
}
