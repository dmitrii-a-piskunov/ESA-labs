package org.example.tasktracker.jms;

import jakarta.jms.Message;
import org.example.tasktracker.model.AuditLog;
import org.example.tasktracker.repository.AuditLogRepository;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class AuditLogListener {
    private final EntityChangeMessageCodec codec;
    private final AuditLogRepository auditLogRepository;

    public AuditLogListener(EntityChangeMessageCodec codec, AuditLogRepository auditLogRepository) {
        this.codec = codec;
        this.auditLogRepository = auditLogRepository;
    }

    @JmsListener(destination = JmsConfig.CHANGES_TOPIC, containerFactory = "topicListenerFactory")
    public void onMessage(Message message) {
        codec.parseAndValidate(message).ifPresent(event -> {
            AuditLog entry = new AuditLog(
                    event.changeType(),
                    event.entityType(),
                    event.entityId(),
                    event.details(),
                    event.occurredAt());
            auditLogRepository.save(entry);
        });
    }
}
