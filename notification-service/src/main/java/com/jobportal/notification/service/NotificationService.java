package com.jobportal.notification.service;

import com.jobportal.notification.kafka.ApplicationEvent;
import com.jobportal.notification.model.NotificationLog;
import com.jobportal.notification.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final EmailService emailService;
    private final NotificationLogRepository notificationLogRepository;

    public void processApplicationEvent(ApplicationEvent event) {
        log.info("Processing event: type={}, candidateEmail={}, jobId={}",
                event.getEventType(), event.getCandidateEmail(), event.getJobId());

        String notificationStatus = "SENT";

        try {
            if ("APPLICATION_SUBMITTED".equals(event.getEventType())) {
                emailService.sendApplicationConfirmation(event.getCandidateEmail(), event.getJobTitle());
            } else if ("STATUS_UPDATED".equals(event.getEventType())) {
                emailService.sendStatusUpdateEmail(event.getCandidateEmail(), event.getJobTitle(), event.getStatus());
            } else {
                log.warn("Unknown event type: {}", event.getEventType());
                notificationStatus = "SKIPPED";
            }
        } catch (Exception e) {
            log.error("Failed to process notification for event {}: {}", event.getEventType(), e.getMessage());
            notificationStatus = "FAILED";
        }

        // Always log the event regardless of outcome
        notificationLogRepository.save(NotificationLog.builder()
                .applicationId(event.getApplicationId())
                .jobId(event.getJobId())
                .jobTitle(event.getJobTitle())
                .candidateEmail(event.getCandidateEmail())
                .eventType(event.getEventType())
                .status(event.getStatus())
                .notificationStatus(notificationStatus)
                .build());
    }
}
