package com.my_company.keycloak.security.aspect;

import java.time.LocalDateTime;
import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.my_company.keycloak.entity.AuditLog;
import com.my_company.keycloak.repo.AuditLogRepository;
import com.my_company.keycloak.security.annotation.AuditAction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogRepository auditLogRepository;

    @AfterReturning(pointcut = "@annotation(auditAction)", returning = "result")
    public void logBusinessAction(JoinPoint joinPoint, AuditAction auditAction, Object result) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUser = (authentication != null && authentication.isAuthenticated()) 
                    ? authentication.getName() 
                    : "SYSTEM";

            String methodName = joinPoint.getSignature().getName();
            String arguments = Arrays.toString(joinPoint.getArgs());
            String actionDetails = String.format("Executed: %s() with arguments: %s", methodName, arguments);

            AuditLog auditRecord = AuditLog.builder()
                    .action(auditAction.value())
                    .performedBy(currentUser)
                    .timestamp(LocalDateTime.now())
                    .details(actionDetails)
                    .build();

            auditLogRepository.save(auditRecord);
            log.debug("Async database audit log saved for action: {}", auditAction.value());

        } catch (Exception e) {
            log.error("Failed to persist security audit record for tracking context", e);
        }
    }
}