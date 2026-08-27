package com.governance.auditservice.repository;

import com.governance.auditservice.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByPolicyIdOrderByTimestampDesc(Long policyId);
    List<AuditLog> findByEventTypeOrderByTimestampDesc(String eventType);
}
