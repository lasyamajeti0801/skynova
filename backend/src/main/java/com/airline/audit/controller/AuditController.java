package com.airline.audit.controller;

import com.airline.audit.entity.AuditLog;
import com.airline.audit.service.AuditService;
import com.airline.common.dto.ApiResponse;
import com.airline.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for Super Admin governance and forensics query of system-wide audit records.
 */
@RestController
@RequestMapping("/api/audit")
@Tag(name = "Audit & Forensics", description = "System-wide immutable audit trail exploration")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @Operation(summary = "Get paginated system audit logs")
    public ResponseEntity<ApiResponse<PageResponse<AuditLog>>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        PageResponse<AuditLog> logs = auditService.getAuditLogs(PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }

    @GetMapping("/entity/{entityName}")
    @Operation(summary = "Get audit logs filtered by entity name")
    public ResponseEntity<ApiResponse<PageResponse<AuditLog>>> getLogsByEntity(
            @PathVariable String entityName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<AuditLog> logs = auditService.getAuditLogsByEntity(entityName, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }

    @GetMapping("/entity/{entityName}/{entityId}")
    @Operation(summary = "Get audit logs for a specific entity record instance")
    public ResponseEntity<ApiResponse<PageResponse<AuditLog>>> getLogsByEntityAndId(
            @PathVariable String entityName,
            @PathVariable String entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<AuditLog> logs = auditService.getAuditLogsByEntityAndId(entityName, entityId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }
}
