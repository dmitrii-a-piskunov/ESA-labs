package org.example.tasktracker.jms;

import java.util.Optional;
import java.util.Set;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EntityChangeMessageCodec {
    private static final Logger log = LoggerFactory.getLogger(EntityChangeMessageCodec.class);
    private static final Set<String> ALLOWED_CHANGE_TYPES = Set.of("CREATE", "UPDATE", "DELETE");
    private static final Set<String> ALLOWED_ENTITY_TYPES = Set.of("Project", "Task");

    private final JsonMapper jsonMapper;

    public EntityChangeMessageCodec(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String toJson(EntityChangeEvent event) {
        return jsonMapper.writeValueAsString(event);
    }

    public Optional<EntityChangeEvent> parseAndValidate(Message message) {
        if (!(message instanceof TextMessage textMessage)) {
            log.warn("Пропущено JMS-сообщение неподдерживаемого типа: {}",
                    message != null ? message.getClass().getSimpleName() : "null");
            return Optional.empty();
        }

        String payload;
        try {
            payload = textMessage.getText();
        } catch (JMSException e) {
            log.warn("Не удалось прочитать текст JMS-сообщения", e);
            return Optional.empty();
        }

        if (payload == null || payload.isBlank()) {
            log.warn("Получено пустое текстовое JMS-сообщение");
            return Optional.empty();
        }

        EntityChangeEvent event;
        try {
            event = jsonMapper.readValue(payload, EntityChangeEvent.class);
        } catch (JacksonException e) {
            log.warn("Некорректный JSON в JMS-сообщении: {}", payload, e);
            return Optional.empty();
        }

        if (!isValid(event)) {
            log.warn("Нарушена структура события изменения: {}", event);
            return Optional.empty();
        }

        return Optional.of(event);
    }

    private boolean isValid(EntityChangeEvent event) {
        return event != null
                && event.changeType() != null && ALLOWED_CHANGE_TYPES.contains(event.changeType())
                && event.entityType() != null && ALLOWED_ENTITY_TYPES.contains(event.entityType())
                && event.entityId() != null && event.entityId() > 0
                && event.entityName() != null && !event.entityName().isBlank()
                && event.details() != null && !event.details().isBlank()
                && event.occurredAt() != null;
    }
}
