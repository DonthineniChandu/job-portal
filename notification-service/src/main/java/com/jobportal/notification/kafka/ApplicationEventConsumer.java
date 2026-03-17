package com.jobportal.notification.kafka;

import com.jobportal.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
        topics = "${kafka.topic.application-events}",
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload ApplicationEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {

        log.info("Received event from partition={}, offset={}: type={}, candidate={}",
                partition, offset, event.getEventType(), event.getCandidateEmail());

        try {
            notificationService.processApplicationEvent(event);
            acknowledgment.acknowledge();
            log.info("Successfully processed and acknowledged event at offset={}", offset);
        } catch (Exception e) {
            log.error("Error processing event at offset={}: {}", offset, e.getMessage());
            // Nack — Kafka will retry based on retry config
            acknowledgment.nack(java.time.Duration.ofMillis(5000));
        }
    }
}
