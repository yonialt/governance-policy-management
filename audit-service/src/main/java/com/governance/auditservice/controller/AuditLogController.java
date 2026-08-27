package com.governance.auditservice.controller;

import com.governance.auditservice.model.AuditLog;
import com.governance.auditservice.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit-logs")
@Tag(name = "Audit Log Management", description = "APIs for querying governance audit logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "Get all audit logs")
    public ResponseEntity<List<AuditLog>> getAllAuditLogs() {
        return ResponseEntity.ok(auditLogService.getAllAuditLogs());
    }

    @GetMapping("/policy/{policyId}")
    @Operation(summary = "Get audit logs for a specific policy")
    public ResponseEntity<List<AuditLog>> getAuditLogsByPolicyId(@PathVariable Long policyId) {
        return ResponseEntity.ok(auditLogService.getAuditLogsByPolicyId(policyId));
    }

    @GetMapping("/event/{eventType}")
    @Operation(summary = "Get audit logs by event type")
    public ResponseEntity<List<AuditLog>> getAuditLogsByEventType(@PathVariable String eventType) {
        return ResponseEntity.ok(auditLogService.getAuditLogsByEventType(eventType));
    }
}
