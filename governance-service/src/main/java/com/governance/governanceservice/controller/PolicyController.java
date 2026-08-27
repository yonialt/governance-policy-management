package com.governance.governanceservice.controller;

import com.governance.governanceservice.model.Policy;
import com.governance.governanceservice.service.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/policies")
@Tag(name = "Policy Management", description = "APIs for managing governance policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping
    @Operation(summary = "Create a new governance policy")
    public ResponseEntity<Policy> createPolicy(@RequestBody CreatePolicyRequest request) {
        Policy policy = new Policy(request.title(), request.description(), request.createdBy());
        Policy created = policyService.createPolicy(policy);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Operation(summary = "Get all governance policies")
    public ResponseEntity<List<Policy>> getAllPolicies() {
        return ResponseEntity.ok(policyService.getAllPolicies());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a policy by ID")
    public ResponseEntity<Policy> getPolicyById(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.getPolicyById(id));
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit a policy for approval (DRAFT -> PENDING_APPROVAL)")
    public ResponseEntity<Policy> submitPolicy(@PathVariable Long id,
                                               @RequestBody(required = false) ActorRequest request) {
        String actor = request != null ? request.actor() : "system";
        return ResponseEntity.ok(policyService.submitPolicy(id, actor));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a pending policy (PENDING_APPROVAL -> APPROVED)")
    public ResponseEntity<Policy> approvePolicy(@PathVariable Long id,
                                                @RequestBody(required = false) ActorRequest request) {
        String actor = request != null ? request.actor() : "system";
        return ResponseEntity.ok(policyService.approvePolicy(id, actor));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a pending policy (PENDING_APPROVAL -> REJECTED)")
    public ResponseEntity<Policy> rejectPolicy(@PathVariable Long id,
                                               @RequestBody(required = false) ActorRequest request) {
        String actor = request != null ? request.actor() : "system";
        return ResponseEntity.ok(policyService.rejectPolicy(id, actor));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalStateException(IllegalStateException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    public record CreatePolicyRequest(String title, String description, String createdBy) {}
    public record ActorRequest(String actor) {}
}
