package com.jobportal.application.dto;

import com.jobportal.application.model.Application;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class ApplicationDto {

    @Data
    public static class ApplicationRequest {
        @NotNull(message = "Job ID is required")
        private Long jobId;

        @NotNull(message = "Job title is required")
        private String jobTitle;

        private String coverLetter;
        private String resumeUrl;
    }

    @Data
    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private Application.ApplicationStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplicationResponse {
        private Long id;
        private Long jobId;
        private String jobTitle;
        private String candidateEmail;
        private String coverLetter;
        private String resumeUrl;
        private Application.ApplicationStatus status;
        private LocalDateTime appliedAt;
        private LocalDateTime updatedAt;
    }
}
