package com.my_company.keycloak.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String action; // Tracks operations like "CREATE_USER", "DELETE_ROLE"

    @Column(name = "performed_by", nullable = false)
    private String performedBy; // The username extracted from the security principal context

    @Column(nullable = false)
    private LocalDateTime timestamp; // The exact operational execution time

    @Column(length = 1000)
    private String details; // Automated target parameter reflection traces
}