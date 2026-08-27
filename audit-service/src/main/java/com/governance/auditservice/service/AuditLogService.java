package com.governance.auditservice.service;

import com.governance.auditservice.model.AuditLog;
import com.governance.auditservice.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog saveAuditLog(AuditLog auditLog) {
        AuditLog saved = auditLogRepository.save(auditLog);
        log.info("Audit log saved: id={}, eventType={}, policyId={}, actor={}",
                saved.getId(), saved.getEventType(), saved.getPolicyId(), saved.getActor());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByPolicyId(Long policyId) {
        return auditLogRepository.findByPolicyIdOrderByTimestampDesc(policyId);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogsByEventType(String eventType) {
        return auditLogRepository.findByEventTypeOrderByTimestampDesc(eventType);
    }
}
