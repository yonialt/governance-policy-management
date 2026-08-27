package com.governance.auditservice;

import org.springframework.boot.test.context.TestConfiguration;

@TestConfiguration
public class TestConfig {
    // No-op - Kafka beans are conditionally excluded via @ConditionalOnBean
}
