package com.governance.governanceservice.event;

import java.time.LocalDateTime;

public class PolicyEvent {

    private String eventType;
    private Long policyId;
    private String actor;
    private LocalDateTime timestamp;

    public PolicyEvent() {}

    public PolicyEvent(String eventType, Long policyId, String actor, LocalDateTime timestamp) {
        this.eventType = eventType;
        this.policyId = policyId;
        this.actor = actor;
        this.timestamp = timestamp;
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getPolicyId() { return policyId; }
    public void setPolicyId(Long policyId) { this.policyId = policyId; }

    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "PolicyEvent{eventType='" + eventType + "', policyId=" + policyId +
               ", actor='" + actor + "', timestamp=" + timestamp + "}";
    }
}
