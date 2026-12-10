package com.airline.audit.service.impl;

import com.airline.audit.entity.AuditLog;
import com.airline.audit.repository.AuditLogRepository;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.PageResponse;
import com.airline.common.utils.SecurityUtils;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Production implementation of AuditService providing asynchronous and transaction-isolated logging.
 */
@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(User user, String action, String entityName, String entityId,
                          String oldState, String newState, String ipAddress, String userAgent) {
        AuditLog auditLog = new AuditLog(user, action, entityName, entityId, oldState, newState, ipAddress, userAgent);
        auditLogRepository.save(auditLog);
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(String action, String entityName, String entityId,
                          String oldState, String newState, String ipAddress, String userAgent) {
        User currentUser = SecurityUtils.getCurrentUserEmail()
                .flatMap(userRepository::findByEmail)
                .orElse(null);

        AuditLog auditLog = new AuditLog(currentUser, action, entityName, entityId, oldState, newState, ipAddress, userAgent);
        auditLogRepository.save(auditLog);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLog> getAuditLogs(Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findAll(pageable);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLog> getAuditLogsByEntity(String entityName, Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findByEntityNameOrderByTimestampDesc(entityName, pageable);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLog> getAuditLogsByEntityAndId(String entityName, String entityId, Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findByEntityNameAndEntityIdOrderByTimestampDesc(entityName, entityId, pageable);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLog> getAuditLogsByDateRange(Instant from, Instant to, Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(from, to, pageable);
        return PageResponse.from(page);
    }
}
