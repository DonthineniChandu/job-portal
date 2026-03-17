package com.jobportal.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void sendApplicationConfirmation(String toEmail, String jobTitle) {
        log.info("[MOCK EMAIL] Confirmation sent to: {} for job: {}", toEmail, jobTitle);
    }

    public void sendStatusUpdateEmail(String toEmail, String jobTitle, String newStatus) {
        log.info("[MOCK EMAIL] Status update sent to: {} for job: {}, status: {}", toEmail, jobTitle, newStatus);
    }
}
