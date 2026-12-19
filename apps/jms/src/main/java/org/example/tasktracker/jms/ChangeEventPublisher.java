package org.example.tasktracker.jms;

import jakarta.jms.TextMessage;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ChangeEventPublisher {
    private final JmsTemplate jmsTemplate;
    private final EntityChangeMessageCodec codec;

    public ChangeEventPublisher(JmsTemplate jmsTemplate, EntityChangeMessageCodec codec) {
        this.jmsTemplate = jmsTemplate;
        this.codec = codec;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishAfterCommit(EntityChangeEvent event) {
        String payload = codec.toJson(event);
        jmsTemplate.send(JmsConfig.CHANGES_TOPIC, session -> {
            TextMessage message = session.createTextMessage(payload);
            message.setStringProperty("changeType", event.changeType());
            message.setStringProperty("entityType", event.entityType());
            return message;
        });
    }
}
