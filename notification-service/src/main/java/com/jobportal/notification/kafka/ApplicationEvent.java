package com.jobportal.notification.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationEvent {
    private Long applicationId;
    private Long jobId;
    private String jobTitle;
    private String candidateEmail;
    private String eventType;
    private String status;
}
