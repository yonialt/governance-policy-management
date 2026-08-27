package com.governance.governanceservice.service;

import com.governance.governanceservice.event.PolicyEvent;
import com.governance.governanceservice.event.PolicyEventPublisher;
import com.governance.governanceservice.model.Policy;
import com.governance.governanceservice.model.PolicyStatus;
import com.governance.governanceservice.repository.PolicyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PolicyService {

    private static final Logger log = LoggerFactory.getLogger(PolicyService.class);

    private final PolicyRepository policyRepository;
    private final Optional<PolicyEventPublisher> eventPublisher;

    public PolicyService(PolicyRepository policyRepository,
                         @Autowired(required = false) Optional<PolicyEventPublisher> eventPublisher) {
        this.policyRepository = policyRepository;
        this.eventPublisher = eventPublisher;
    }

    private void publishEvent(String eventType, Long policyId, String actor) {
        eventPublisher.ifPresent(publisher ->
            publisher.publishEvent(new PolicyEvent(eventType, policyId, actor, LocalDateTime.now()))
        );
    }

    public Policy createPolicy(Policy policy) {
        policy.setStatus(PolicyStatus.DRAFT);
        Policy saved = policyRepository.save(policy);
        log.info("Policy created: id={}, title='{}', createdBy='{}'", saved.getId(), saved.getTitle(), saved.getCreatedBy());

        publishEvent("policy-created", saved.getId(), saved.getCreatedBy());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Policy getPolicyById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Policy not found with id: " + id));
    }

    public Policy submitPolicy(Long id, String actor) {
        Policy policy = getPolicyById(id);
        if (policy.getStatus() != PolicyStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT policies can be submitted. Current status: " + policy.getStatus());
        }
        policy.setStatus(PolicyStatus.PENDING_APPROVAL);
        Policy saved = policyRepository.save(policy);

        log.info("Policy submitted for approval: id={}", id);
        publishEvent("policy-submitted", saved.getId(), actor);
        return saved;
    }

    public Policy approvePolicy(Long id, String actor) {
        Policy policy = getPolicyById(id);
        if (policy.getStatus() != PolicyStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Only PENDING_APPROVAL policies can be approved. Current status: " + policy.getStatus());
        }
        policy.setStatus(PolicyStatus.APPROVED);
        Policy saved = policyRepository.save(policy);

        log.info("Policy approved: id={}", id);
        publishEvent("policy-approved", saved.getId(), actor);
        return saved;
    }

    public Policy rejectPolicy(Long id, String actor) {
        Policy policy = getPolicyById(id);
        if (policy.getStatus() != PolicyStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Only PENDING_APPROVAL policies can be rejected. Current status: " + policy.getStatus());
        }
        policy.setStatus(PolicyStatus.REJECTED);
        Policy saved = policyRepository.save(policy);

        log.info("Policy rejected: id={}", id);
        publishEvent("policy-rejected", saved.getId(), actor);
        return saved;
    }
}
