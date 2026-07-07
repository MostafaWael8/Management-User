package com.my_company.keycloak.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.my_company.keycloak.entity.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long>{

    Optional<Permission> findByName(String cleanName);
    
}
