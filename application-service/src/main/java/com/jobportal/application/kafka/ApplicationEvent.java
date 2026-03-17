package com.jobportal.application.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationEvent {
    private Long applicationId;
    private Long jobId;
    private String jobTitle;
    private String candidateEmail;
    private String eventType; // APPLICATION_SUBMITTED, STATUS_UPDATED
    private String status;
}
