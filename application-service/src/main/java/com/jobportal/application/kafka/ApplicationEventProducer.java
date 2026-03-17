package com.jobportal.application.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationEventProducer {

    private final KafkaTemplate<String, ApplicationEvent> kafkaTemplate;

    @Value("${kafka.topic.application-events}")
    private String topic;

    public void publishApplicationEvent(ApplicationEvent event) {
        kafkaTemplate.send(topic, event.getCandidateEmail(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish application event for candidateEmail={}, jobId={}: {}",
                                event.getCandidateEmail(), event.getJobId(), ex.getMessage());
                    } else {
                        log.info("Published application event: type={}, candidateEmail={}, jobId={}",
                                event.getEventType(), event.getCandidateEmail(), event.getJobId());
                    }
                });
    }
}
