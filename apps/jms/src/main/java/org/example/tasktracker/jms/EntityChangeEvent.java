package org.example.tasktracker.jms;

import java.time.Instant;

public record EntityChangeEvent(
        String changeType,
        String entityType,
        Integer entityId,
        String entityName,
        String details,
        Instant occurredAt) {
}
