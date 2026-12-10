package com.airline.audit.service;

import com.airline.audit.entity.AuditLog;
import com.airline.common.dto.PageResponse;
import com.airline.user.entity.User;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

/**
 * Service interface for logging and retrieving administrative audit trail events.
 */
public interface AuditService {

    void logAction(User user, String action, String entityName, String entityId,
                   String oldState, String newState, String ipAddress, String userAgent);

    void logAction(String action, String entityName, String entityId,
                   String oldState, String newState, String ipAddress, String userAgent);

    PageResponse<AuditLog> getAuditLogs(Pageable pageable);

    PageResponse<AuditLog> getAuditLogsByEntity(String entityName, Pageable pageable);

    PageResponse<AuditLog> getAuditLogsByEntityAndId(String entityName, String entityId, Pageable pageable);

    PageResponse<AuditLog> getAuditLogsByDateRange(Instant from, Instant to, Pageable pageable);
}
