package com.governance.governanceservice.repository;

import com.governance.governanceservice.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    List<Policy> findByStatus(com.governance.governanceservice.model.PolicyStatus status);
}
