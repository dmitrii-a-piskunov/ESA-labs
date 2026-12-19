package org.example.tasktracker.jms;

import java.util.List;
import java.util.Locale;

import jakarta.jms.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationListener {
    private static final Logger log = LoggerFactory.getLogger(EmailNotificationListener.class);

    private final EntityChangeMessageCodec codec;
    private final JavaMailSender mailSender;
    private final String from;
    private final List<String> recipients;

    public EmailNotificationListener(
            EntityChangeMessageCodec codec,
            JavaMailSender mailSender,
            @Value("${app.notifications.from}") String from,
            @Value("${app.notifications.recipients}") List<String> recipients) {
        this.codec = codec;
        this.mailSender = mailSender;
        this.from = from;
        this.recipients = recipients;
    }

    @JmsListener(destination = JmsConfig.CHANGES_TOPIC, containerFactory = "topicListenerFactory")
    public void onMessage(Message message) {
        codec.parseAndValidate(message)
                .filter(this::shouldNotify)
                .ifPresent(this::sendEmail);
    }

    private boolean shouldNotify(EntityChangeEvent event) {
        if ("DELETE".equals(event.changeType())) {
            return true;
        }
        if ("Task".equals(event.entityType())) {
            String lowerName = event.entityName().toLowerCase(Locale.ROOT);
            return lowerName.contains("срочно") || lowerName.contains("важно");
        }
        return false;
    }

    private void sendEmail(EntityChangeEvent event) {
        if (recipients == null || recipients.isEmpty()) {
            return;
        }
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(recipients.toArray(String[]::new));
        mail.setSubject("[Task Tracker] " + event.changeType() + " " + event.entityType() + " #" + event.entityId());
        mail.setText("Событие: " + event.changeType() + "\n"
                + "Сущность: " + event.entityType() + " #" + event.entityId() + "\n"
                + "Название: " + event.entityName() + "\n"
                + "Подробности: " + event.details() + "\n"
                + "Время (UTC): " + event.occurredAt());
        try {
            mailSender.send(mail);
        } catch (MailException e) {
            log.warn("Не удалось отправить email-уведомление для события {}", event, e);
        }
    }
}
