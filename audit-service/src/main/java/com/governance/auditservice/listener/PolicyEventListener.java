package com.governance.auditservice.listener;

import com.governance.auditservice.event.PolicyEvent;
import com.governance.auditservice.model.AuditLog;
import com.governance.auditservice.service.AuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(ConcurrentKafkaListenerContainerFactory.class)
public class PolicyEventListener {

    private static final Logger log = LoggerFactory.getLogger(PolicyEventListener.class);

    private final AuditLogService auditLogService;

    public PolicyEventListener(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @KafkaListener(
        topics = "governance-events",
        groupId = "audit-service-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handlePolicyEvent(PolicyEvent event) {
        log.info("Received governance event: {}", event);

        AuditLog auditLog = new AuditLog(
            event.getEventType(),
            event.getPolicyId(),
            event.getActor(),
            event.getTimestamp()
        );

        auditLogService.saveAuditLog(auditLog);
        log.info("Audit record created for event '{}' on policyId={}", event.getEventType(), event.getPolicyId());
    }
}
